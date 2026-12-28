package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenJavaVisitor extends CodegenGenericLanguageVisitor
{
    /******************************************************************************
     * Scalar value types used in the meta language are:
     * <void>, <bool>, <byte>, <char>, <short>/<int16>, <int>/<int32>, <long>/<int64>,
     * <double>, <string>, <getbyte_t>, <codepoint_t>, <number_format_exception>
     *
     * CodePoint <codepoint_t> is a signed 32-bit int for C++, Java, JavaScript, 
     * Perl, Python and a UInt32 for Swift
     *
     * Character <char> is a char/wchar_t for C++, and a String for all others
     *
     * ORD(c) and CHR(x) convert between <codepoint_t> and <char>
     *
     * <getbyte_t> is unsigned char for C++, UInt8 for Swift and int for others
     *
     * looping on a <string> produces <char> for C++, <codepoint_t> for Java 
     * (using s.codePoints().toArray()), Character for Swift and <char> for others
     *****************************************************************************/

    public CodegenJavaVisitor() {
        language = "java";
        hasAuto = false;
        hasSwitchOnStrings = true;
        hasFunctionDefThrows = true;
        supportsInoutScalars = false;
        hasFunctionDefNoExcept = false;
        hasStaticGlobalFunctions = true;  // These will be static member functions
        hasClassAccessPrefix = true;
        charTypeIsNumber = false;
        useBareEnumConsts = true;
        STATIC = "static ";
        CONST = "final ";
        setPragma("language", language);
        info(true, "Language: " + language);

       actualTypes = Utils.map(new Object[][] { 
            { "void", "void"}, 
            { "bool", "boolean" }, 
            { "byte", "int" },          // unsigned 0..255 like the other languages (Java byte is signed)
            { "byte_buffer", "byte[]" },
            { "char", "String" },
            { "short", "short" }, 
            { "int16", "short" }, 
            { "int", "int" }, 
            { "uint", "int" }, 
            { "int32", "int" }, 
            { "long", "long" }, 
            { "int64", "long" }, 
            { "double", "double" }, 
            { "char*", "String" }, 
            { "string", "String" }, 
            { "getbyte_t", "int" }, 
            { "codepoint_t", "int" }, 
            { "basic_exception", "Exception" },
            { "number_format_exception", "NumberFormatException" },
            { "runtime_exception", "RuntimeException" },
            { "invalid_argument_exception", "IllegalArgumentException" },
            { "io_exception", "IOException" },
            { "regex", "Pattern" },
            { "filehandle", "xxx" },
            { "ifilehandle", "BufferedReader" },
            { "ofilehandle", "BufferedWriter" },
            { "ifilehandleBinary", "BufferedInputStream" },
            { "ofilehandleBinary", "BufferedOutputStream" },
        });
        
        literals = Utils.map(new Object[][] {
            { "NULL", "null" },
            { "STDIN", "System.in" },
            { "STDOUT", "System.out" },
            { "STDERR", "System.err" },
            { "EOF", "-1 -> <int>" },
            { "ARGC", "args.length -> <int>" },
            { "PROGRAM_NAME", "TBD" },
            { "TRUE", "true" },
            { "FALSE", "false" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        });

        UTILS_IMPORT = "import org.pureprogrammer.Utils;";
        stdRequires = Utils.map(new Object[][] { 
            { "Utils.", UTILS_IMPORT},
            { "Tuple.", "import org.pureprogrammer.Tuple;"},
            { "BufferedReader", "import java.io.BufferedReader;"},
            { "BufferedWriter", "import java.io.BufferedWriter;"},
            { "Charset", "import java.nio.charset.Charset;"},
            { "FileSystems", "import java.nio.file.FileSystems;"},
            { "IOException", "import java.io.IOException;"},
            { "FileInputStream", "import java.io.FileInputStream;"},
            { "FileOutputStream", "import java.io.FileOutputStream;"},
            { "BufferedInputStream", "import java.io.BufferedInputStream;"},
            { "BufferedOutputStream", "import java.io.BufferedOutputStream;"},
            });

        wrappers = Utils.map(new Object[][] {
            { "boolean", "Boolean" },
            { "byte", "Byte" },
            { "char", "Character" },
            { "short", "Short" },
            { "int", "Integer" },
            { "long", "Long" },
            { "float", "Float" },
            { "double", "Double" }
        });

        interfaces = Utils.map(new Object[][] {
            { "Byte", "Number" },
            { "Short", "Number" },
            { "Integer", "Number" },
            { "Long", "Number" },
            { "Float", "Number" },
            { "Double", "Number" },
            { "ArrayList", "List" },
            { "HashMap", "Map" }
        });

        varReplacements = Utils.map(new Object[][] { 
            { "_", "_temp"},
            {"this", "this"},
            {"this_", ""}            // Optional this
        });

        // Can be UpperCamelCase, lowerCamelCase, SCREAMING_SNAKE_CASE, snake_case
        codeStyles = Utils.map(new Object[][] {
                {"_P", "lowerCamelCase"},               // Package, Module
                {"_C", "UpperCamelCase"},               // Types
                {"_I", "UpperCamelCase"},               // Interfaces
                {"_E", "SCREAMING_SNAKE_CASE"},         // Enum Constants
                {"_F", "lowerCamelCase"},               // Functions
                {"_M", "lowerCamelCase"},               // Methods
                {"_V", "lowerCamelCase"},               // Function Arguments
                {"_v", "lowerCamelCase"},               // Local Variables
                {"_m", "lowerCamelCase"},               // Members
                {"_K", "SCREAMING_SNAKE_CASE"},         // Constants
                {"_S", "SCREAMING_SNAKE_CASE"},         // Statics
                {"_T", "UpperCamelCase"},               // Type Parameters
        });

        backtickStringFormat = new MessageFormat("Utils.exec(\"{0}\")");

        enumCode = new String[]{
                "private static Map<Integer, {0}> byValue = new HashMap<>();",
                "static {",
                "    for ({0} e: values()) {",
                "        byValue.put(e.value, e);",
                "    }",
                "}",
                "public final int value;",
                "private {0}(int v) { value = v; }",
                "public int value() { return value; }",
                "public static {0} valueOf(int i) {",
                "    {0} result = byValue.get(i);",
                "    return result;",
                "}"
        };
        enumInitializerFormat = "({0})";
        enumInitializerMethod = EnumInitializerMethod.ALL_IF_ONE;
    }

//////////////////////////////////////////////////////////////////////////////
// Parser Rules
//////////////////////////////////////////////////////////////////////////////
    
//////////////////////////////////////////////////////////////////////////////
// Statements and sub-rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String composeVarDecl(String name, TypeData type, SymbolStyle style, boolean isFunctionReturnType, boolean isConstructor, boolean isConst, boolean isStatic, boolean useInterface, String initializerList, String singleInitializer) {
        StringBuilder result = new StringBuilder();
        String realtype = type.getActualTypeName();
        // Java style: final local variables are lowerCamelCase, not SCREAMING_SNAKE_CASE.
        // This also avoids clashing with a global constant that has the same name in another case.
        if (style == SymbolStyle.Constant && !isStatic && !isClassDefScope() && !isGlobalScope())
            style = SymbolStyle.LocalVariable;
        SymbolInfo info = addLocalSymbol(type, name, isStatic, accessLevel, style);
        if (isClassDefScope() && hasClassAccessPrefix) {
            result.append(accessLevel + " ");
        }
        if (type.isScalarType() || type.isUserType()) {
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            if (realtype.length() > 0)
                result.append(realtype + " ");
            result.append(tempName(info.getStyledName()));
            if (initializerList != null)
                precondition(true, "Scalars/UserTypes can't be initialized with a list");
            else if (singleInitializer != null)
                result.append(" = " + castToNarrow(realtype, singleInitializer));
        } else if (type.isListType()) {
            requires.add("import java.util.Arrays;");
            requires.add("import java.util.List;");
            requires.add("import java.util.ArrayList;");
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            result.append(realtype + " " + tempName(info.getStyledName()));
            if (initializerList != null) {
                String subtype = type.getSubtype(1).getActualTypeName();
                result.append(" = Utils.listFrom" + convertToWrappers(subtype)
                    + "s(new " + subtype + "[]{");
                result.append("byte".equals(subtype) ? castByteLiterals(initializerList) : initializerList);
                result.append("})");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer);
            }
        } else if (type.isMapType()) {
            requires.add("import java.util.Map;");
            requires.add("import java.util.HashMap;");
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            realtype = convertToWrappers(realtype);
            result.append(realtype + " " + tempName(info.getStyledName()));
            if (initializerList != null) {
               result.append(" = Utils.map(new Object[][] {\n");
               result.append(initializerList);
               result.append("\n" + indent);
               result.append("})");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
        } else if (type.isTupleType()) {
            requires.add("import org.pureprogrammer.Tuple;");
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            result.append(realtype + " " + tempName(info.getStyledName()));
            if (initializerList != null) {
               result.append(" = Tuple.makeTuple(");
               result.append(initializerList);
               result.append(")");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
        } else if (type.isVoid()) {
            if (isStatic) result.append(STATIC);
            if (!isConstructor)
                result.append("void ");
            result.append(tempName(info.getStyledName()));
        }
        return result.toString();
    }

    /**
     * Java doesn't implicitly narrow int expressions to short or byte, so add an explicit
     * cast when a value is stored into one of them.
     */
    /**
     * Prefixes integer literals (decimal or hexadecimal) outside -128..127 with a (byte) cast in a
     * comma-separated byte array initializer, so javac doesn't report a lossy conversion.
     * Only top-level elements that are plain literals are changed.
     */
    private static String castByteLiterals(String list) {
        StringBuilder out = new StringBuilder();
        int depth = 0;
        int start = 0;
        char quote = 0;
        for (int i = 0; i <= list.length(); i++) {
            char c = i < list.length() ? list.charAt(i) : ',';
            if (quote != 0) {
                if (c == '\\') i++;
                else if (c == quote) quote = 0;
                continue;
            }
            if (c == '"' || c == '\'') quote = c;
            else if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (c == ',' && depth == 0) {
                out.append(castByteLiteral(list.substring(start, Math.min(i, list.length()))));
                if (i < list.length()) out.append(',');
                start = i + 1;
            }
        }
        return out.toString();
    }

    private static String castByteLiteral(String element) {
        String t = element.trim();
        if (!t.matches("-?(0[xX][0-9a-fA-F]+|[0-9]+)")) return element;
        boolean negative = t.startsWith("-");
        String digits = negative ? t.substring(1) : t;
        java.math.BigInteger value = digits.matches("0[xX].*")
            ? new java.math.BigInteger(digits.substring(2), 16)
            : new java.math.BigInteger(digits);
        if (negative) value = value.negate();
        if (value.compareTo(java.math.BigInteger.valueOf(-128)) >= 0 && value.compareTo(java.math.BigInteger.valueOf(127)) <= 0) return element;
        String lead = element.substring(0, element.indexOf(t));
        return lead + "(byte)" + t;
    }

    private String castToNarrow(String targetType, String value) {
        if (!"short".equals(targetType))
            return value;
        String cast = "(" + targetType + ")";
        if (value.startsWith(cast))
            return value;
        return value.matches("[\\w.]+") ? cast + " " + value : cast + " (" + value + ")";
    }

    @Override
    public String visitListDecl(CodegenParser.ListDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String initList = null;
        String init = null;
        if (ctx.exprList() != null) {
            initList = ctx.exprList().accept(this);
            debug(true, "ListDeclStat: " + ctx.newID().accept(this) + "{" + initList + "}");
        } else {
            init = "new ArrayList<>()";
            debug(true, "ListDeclStat: " + ctx.newID().accept(this) + init);
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.listType().accept(this);
        TypeData type = getNodeType(ctx.listType());
        result.append(composeVarDecl(ctx.newID().accept(this), type,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override
    public String visitListDecl3Stat(CodegenParser.ListDecl3StatContext ctx) {
        setCurrentContext(ctx);
        debug(true, "ListDecl3Stat: " + ctx.listDecl3().newID().accept(this) + "[" + ctx.listDecl3().expr().getText() + "]");
        requires.add("import java.util.Collections;");
        StringBuilder result = new StringBuilder(indent);
        String defaultValue = getLiteral("NULL");
        boolean isStatic = isGlobalScope() ? true : ctx.listDecl3().isStatic != null;
        String init = "new ArrayList<>(Collections.nCopies(" + ctx.listDecl3().expr().accept(this)+ ", " + defaultValue + "))";
        ctx.listDecl3().listType().accept(this);
        TypeData type = getNodeType(ctx.listDecl3().listType());
        result.append(composeVarDecl(ctx.listDecl3().newID().accept(this), type,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.listDecl3().isFinal != null, isStatic, false, null, init));
        appendStatementEnd(result);
        return result.toString();
    }

    @Override
    public String visitMapDecl(CodegenParser.MapDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String initList = null;
        String init = null;
        if (ctx.mapExprList() != null) {
            initList = ctx.mapExprList().accept(this);
        } else {
            init = "new HashMap<>()";
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.mapType().accept(this);
        TypeData type = getNodeType(ctx.mapType());
        result.append(composeVarDecl(ctx.newID().accept(this), type,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override
    public String visitProgram(CodegenParser.ProgramContext ctx) {
        if (pragmaDefined(USE_UTILS_PRAGMA))
            requires.add(UTILS_IMPORT);
        info(true, "Creating program: " + ctx.ID().getText());
        literals.put("PROGRAM_NAME", "\"" + ctx.ID().getText() + "\" -> <string>");
        setCurrentContext(ctx);
        newScope(GLOBAL_SCOPE_NAME);
        String namespacesHere = "<<<<NAMESPACES_HERE>>>>";      // TODO Use for package statement
        String requiresHere = "<<<<REQUIRES_HERE>>>>";
        StringBuilder result = new StringBuilder();
        result.append(requiresHere + "\n\n");
        result.append(namespacesHere + "\n\n");
        result.append(indent + "public class " + ctx.ID().getText() + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(visitChildren(ctx));
        decrIndentLevel();
        appendBlockEnd(result);

        String program = result.toString();
        checkForStdRequires(program);
        String[] uniqueRequires = new TreeSet<String>(requires).toArray(new String[0]);
        String[] uniqueNamespaces = new TreeSet<String>(namespaces).toArray(new String[0]);
        return program.replaceFirst(requiresHere, String.join("\n", uniqueRequires))
                .replaceFirst(namespacesHere, String.join("\n", uniqueNamespaces));
    }

    @Override
    public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope(MAIN_SCOPE_TYPE, "");
        StringBuilder result = new StringBuilder();

        result.append(indent + "public static void main(String[] args) ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(visitChildren(ctx));
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
        setCurrentContext(ctx);
        String className = ctx.newID().getText();
        SymbolInfo info = newScope(CLASS_DEF_SCOPE_TYPE, className);
        addLocalSymbol("≤"+className+"≥", "this", false, "", SymbolStyle.LocalVariable);
        addLocalSymbol("≤"+className+"≥", "this_", false, "", SymbolStyle.LocalVariable);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("static class ");
        result.append(info.getStyledName());
        if (ctx.extendsClause() != null) result.append(" " + ctx.extendsClause().accept(this));
        if (ctx.implementsClause() != null) result.append(" " + ctx.implementsClause().accept(this));
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.ClassMemberContext s : ctx.classMember()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        setCurrentContext(ctx);
        requires.add("import java.util.Map;");
        requires.add("import java.util.HashMap;");
        String enumName = ctx.newID().getText();
        SymbolInfo info = newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        String actualName = info.getStyledName();
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("enum ");
        result.append(actualName);
        result.append(' ');
        appendBlockBegin(result);
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        boolean hasInitializers = false;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (ctx.scalarInit(i).expr() != null) {
                hasInitializers = true;
                break;
            }
        }
        boolean isFirst = true;
        int enumValue = -1;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) {
                result.append(",");
                if (hasInitializers) {
                    result.append("\n");
                    result.append(indent);
                }
            } else {
                result.append(indent);
            }

            String name = ctx.scalarInit(i).newID().getText();
            info = addLocalSymbol(scalarInitType, name, isEnumDefScope(), null, SymbolStyle.EnumConstant);
            result.append(info.getStyledName());
            if (ctx.scalarInit(i).expr() != null)
                enumValue = Integer.parseInt(ctx.scalarInit(i).expr().accept(this));
            else
                ++enumValue;
            if (hasInitializers) {
                result.append("(");
                result.append(enumValue);
                result.append(")");
            }
            isFirst = false;
        }
        if (hasInitializers) {
            result.append(";\n\n");
            for (String s : enumCode) {
                result.append(indent);
                result.append(Utils.format(s, actualName));
                result.append("\n");
            }
        } else {
            result.append("\n");
        }
        decrIndentLevel();
        appendBlockEnd(result);
        scalarInitType = null;
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitNewList(CodegenParser.NewListContext ctx) {
        setCurrentContext(ctx);
        String result;
        String type = ctx.listType().accept(this);
        type = type.replaceFirst("List", "ArrayList");
        if (ctx.expr0List() != null && ctx.expr0List().getText().length() != 0) {
            String args = ctx.expr0List().accept(this);
            result = "Utils.listFromIntegers(new int[]{" + args + "})";
        } else {
            result = "new " + type  + "()";
        }
        setNodeType(ctx, ctx.listType().accept(this));
        return result;
    }

    @Override
    public String visitNewMap(CodegenParser.NewMapContext ctx) {
        setCurrentContext(ctx);
        String result;
        String type = ctx.mapType().accept(this);
        type = type.replaceFirst("Map", "HashMap");
        if (ctx.mapExprList() != null && ctx.mapExprList().getText().length() != 0) {
            String args = ctx.mapExprList().accept(this);
            result = "Utils.map(new Object[][] {\n" + args + "})";
        } else {
            result = "new " + type  + "()";
        }
        setNodeType(ctx, ctx.mapType().accept(this));
        return result;
    }

    @Override
    public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("System.out.print(");
        result.append(concatExprArrayAsString(ctx.expr()));
        result.append(')');
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override
    public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("System.out.println(");
        result.append(concatExprArrayAsString(ctx.expr()));
        result.append(')');
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override
    public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = tempName(ctx.newID().accept(this));
        TypeData loopVarType = null;
        TypeData autoVarType = null;
        String range = ctx.range().accept(this);

        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            loopVarType = getNodeType(ctx.foreachType());
            autoVarType = getNodeType(ctx.range());
            if (!hasAuto && loopVarType.isAuto()) {
                loopVarType = autoVarType;
            }
        }

        newScope("For", ctx.range().getText());
        SymbolInfo info;
        if (loopVarType != null) {
            info = addLocalSymbol(loopVarType.isAuto() ?
                autoVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        } else {
            info = getSymbolInfo(loopVar);
        }
        String rangeType = ctx.range().getChild(0).getText();
        boolean countDown = ctx.range().expr(2) != null && ctx.range().expr(2).getText().startsWith("-");
        result.append(indent + "for (");
        if (loopVarType != null) {
            result.append(loopVarType.getActualTypeName() + " ");
        }
        result.append(info.getStyledName());
        result.append(" = ");
        result.append(ctx.range().expr(0).accept(this));
        result.append("; ");
        if (rangeType.equalsIgnoreCase("FRANGE")) {
            result.append(info.getStyledName());
            result.append(countDown ? " > " : " < ");
            result.append(ctx.range().expr(1).accept(this));
        } else if (rangeType.equalsIgnoreCase("IRANGE")) {
            result.append(info.getStyledName());
            result.append(countDown ? " >= " : " <= ");
            result.append(ctx.range().expr(1).accept(this));
        } else {
            result.append(info.getStyledName());
            result.append(countDown ? " > " : " < ");
            result.append(ctx.range().expr(1).accept(this));
        }
        result.append("; ");
        String expr2 = ctx.range().expr(2) == null ? "1" : ctx.range().expr(2).accept(this);
        if (expr2.equals("1")) {
            result.append("++");
            result.append(info.getStyledName());
        } else if (expr2.equals("-1")) {
            result.append("--");
            result.append(info.getStyledName());
        } else if (countDown) {
            result.append(info.getStyledName());
            result.append(" -= ");
            result.append(expr2.substring(1));
        } else {
            result.append(info.getStyledName());
            result.append(" += ");
            result.append(expr2);
        }
        result.append(") ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitDoForEach(CodegenParser.DoForEachContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.newID().accept(this);
        String list = ctx.expr().accept(this);
        TypeData listType = getNodeType(ctx.expr());
        TypeData loopVarType = null;
        TypeData listVarType = null;
        newScope("ForEach", list);

        if (listType.isMapType()) {
            fatal(true, "Can't use FOREACH on map type!");
        } else if (listType.isListType()) {
            listVarType = listType.getSubtype(1);
        } else if (listType.isStringType()){
            listVarType = listType.getSubtype(1);
            requires.add(UTILS_IMPORT);
            list = "new Utils.StringCodepointsIterable(" + list + ")" ;
        } else {
            fatal(true, "Can't use FOREACH on type " + listType + "!");
        }
        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            loopVarType = getNodeType(ctx.foreachType());
            if (!hasAuto && loopVarType.isAuto()) {
                loopVarType = listVarType;
            }
        }
        if (loopVarType != null && loopVar != null) {
            addLocalSymbol(loopVarType.isAuto() ? 
                listVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        }
        result.append(indent + "for (");
        if (loopVarType != null)
            result.append(loopVarType.getActualTypeName() + " ");
        result.append(baseName(loopVar));
        result.append(" : ");
        result.append(list);
        result.append(") ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        setCurrentContext(ctx);
        TypeData type = new TypeData("basic_exception", this);
        String id = ctx.newID() == null ? "ex" : ctx.newID().getText();
        if (ctx.scalarType() != null) {
            ctx.scalarType().accept(this);
            type = getNodeType(ctx.scalarType());
        } else if (ctx.userType() != null) {
            ctx.userType().accept(this);
            type = getNodeType(ctx.userType());
        }
        newScope("Catch", type.getGenericTypeName());
        SymbolInfo info = addLocalSymbol(type, id, false, null, SymbolStyle.LocalVariable);
        StringBuilder result = new StringBuilder();
        result.append(indent).append(blockClose).append(" catch (");
        // Catch: ... catches everything, so use Throwable. Exception would be an error
        // when it follows a clause that already caught Exception.
        boolean catchAll = ctx.scalarType() == null && ctx.userType() == null;
        result.append(catchAll ? "Throwable" : type.getActualTypeName());
        result.append(" ").append(info.getStyledName()).append(") ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitThrow(CodegenParser.ThrowContext ctx) {
        String type = ctx.getChild(1).accept(this);
        if (ctx.scalarType() != null)
            type = convertToWrappers(type);
        StringBuilder result = new StringBuilder(indent);
        result.append("throw new ");
        result.append(type);
        result.append("(" + (ctx.expr() != null ? ctx.expr().accept(this) : "") + ")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override
    public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + " : " + msg);
            } else {
                return simpleStatement("assert " + expr + " : \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override
    public String visitInvariant(CodegenParser.InvariantContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + " : " + msg);
            } else {
                return simpleStatement("assert " + expr + " : \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override
    public String visitPrecondition(CodegenParser.PreconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + " : " + msg);
            } else {
                return simpleStatement("assert " + expr + " : \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override
    public String visitPostcondition(CodegenParser.PostconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + " : " + msg);
            } else {
                return simpleStatement("assert " + expr + " : \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitListSubscript(CodegenParser.ListSubscriptContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.variable().accept(this);
        debug(true, "visitListSubscript name: " + name);
        TypeData lvalueType = getNodeType(ctx.variable());
        debug(true, "visitListSubscript lvalueType: " + lvalueType);
        debug(true, "visitListSubscript getSubtype: " + lvalueType.getSubtype(1));
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(decorateMember(name));
        result.append(".get(");
        result.append(ctx.expr().accept(this));
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx) {
        setCurrentContext(ctx);
        String list = ctx.expr(0).accept(this);
        debug(true, "visitListSubscript name: " + list);
        TypeData listtype = getNodeType(ctx.expr(0));
        debug(true, "visitListSubscript lvalueType: " + listtype);
        debug(true, "visitListSubscript getSubtype: " + listtype.getSubtype(1));
        if (listtype != null) {
            setNodeType(ctx, listtype.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(list);
        result.append(".get(");
        result.append(ctx.expr(1).accept(this));
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitMapLookup(CodegenParser.MapLookupContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.variable().accept(this);
        TypeData lvalueType = getNodeType(ctx.variable());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(decorateMember(name));
        result.append(".get(");
        result.append(ctx.expr().accept(this));
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx) {
        setCurrentContext(ctx);
        String map = ctx.expr(0).accept(this);
        TypeData maptype = getNodeType(ctx.expr(0));
        if (maptype != null) {
            setNodeType(ctx, maptype.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(map);
        result.append(".get(");
        result.append(ctx.expr(1).accept(this));
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitListSubscriptLValue(CodegenParser.ListSubscriptLValueContext ctx) {
        setCurrentContext(ctx);
        String list = ctx.lvalue().accept(this);
        String index = ctx.expr().accept(this);
        TypeData listType = getNodeType(ctx.lvalue());
        TypeData indexType = getNodeType(ctx.expr());
        precondition(indexType.isIntegerType(), "List subscript must be integer not " + indexType);
        setNodeType(ctx, listType != null ? listType.getSubtype(1) : undefinedType);
        return list + ".get(" + index + ")";
    }

    @Override
    public String visitMapLookupLValue(CodegenParser.MapLookupLValueContext ctx) {
        setCurrentContext(ctx);
        String map = ctx.lvalue().accept(this);
        String key = ctx.expr().accept(this);
        TypeData mapType = getNodeType(ctx.lvalue());
        setNodeType(ctx, mapType != null ? mapType.getSubtype(2) : undefinedType);
        return map + ".get(" + key + ")";
    }

    @Override
    public String visitMapItem(CodegenParser.MapItemContext ctx) {
        setCurrentContext(ctx);
        return "{" + ctx.expr(0).accept(this) + ", " + ctx.expr(1).accept(this) + "}";
    }

//////////////////////////////////////////////////////////////////////////////
// Assignment Expression Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitAssignExpr(CodegenParser.AssignExprContext ctx) {
        setCurrentContext(ctx);
        String op = ctx.getChild(1).getText();
        String op1 = ctx.getChild(0).accept(this);
        String op2 = ctx.expr().accept(this);
        TypeData opType1 = getNodeType(ctx.getChild(0));
        TypeData opType2 = getNodeType(ctx.expr());
        setNodeType(ctx, opType1);
        if (!(ctx.lvalue() instanceof CodegenParser.ListSubscriptLValueContext) &&
            !(ctx.lvalue() instanceof CodegenParser.MapLookupLValueContext)) {
            if (op.equals("=") && opType1 != null) {
                String narrowed = castToNarrow(opType1.getActualTypeName(), op2);
                if (!narrowed.equals(op2))
                    return op1 + " = " + narrowed;
            }
            return super.visitAssignExpr(ctx);
        }
        String setFunc = "", collectionName = "", indexOrKey = "";
        if (ctx.lvalue() instanceof CodegenParser.ListSubscriptLValueContext) {
            CodegenParser.ListSubscriptLValueContext list = (CodegenParser.ListSubscriptLValueContext) ctx.lvalue();
            setFunc = "set";  // index, value
            collectionName = list.lvalue().accept(this);
            indexOrKey = list.expr().accept(this);
        }
        if (ctx.lvalue() instanceof CodegenParser.MapLookupLValueContext) {
            CodegenParser.MapLookupLValueContext map = (CodegenParser.MapLookupLValueContext) ctx.lvalue();
            setFunc = "put";  // key, value
            collectionName = map.lvalue().accept(this);
            indexOrKey = map.expr().accept(this);
        }
        setNodeType(ctx, getNodeType(ctx.getChild(0)));
        StringBuilder result = new StringBuilder();
        if (op.equals("&&&=")) {    // String append
            fatal(!getNodeType(ctx.getChild(0)).isStringType(), "String append not on string type");
            op = "+";
            result.append(collectionName);
            result.append(".");
            result.append(setFunc);
            result.append("(");
            result.append(indexOrKey);
            result.append(", ");
            result.append(op1);
            result.append(" ");
            result.append(op);
            result.append(" ");
            result.append(op2);
            result.append(")");
        } else if (op.equals("=")) {
            result.append(collectionName);
            result.append(".");
            result.append(setFunc);
            result.append("(");
            result.append(indexOrKey);
            result.append(", ");
            result.append(op2);
            result.append(")");
        } else {
            // convert x += y to x = x + y
            op = op.substring(0, op.length() - 1);
            result.append(collectionName);
            result.append(".");
            result.append(setFunc);
            result.append("(");
            result.append(indexOrKey);
            result.append(", ");
            result.append(op1);
            result.append(" ");
            result.append(op);
            result.append(" ");
            result.append(op2);
            result.append(")");
        }
        return result.toString();
    }

//////////////////////////////////////////////////////////////////////////////
// Expression Rules
//////////////////////////////////////////////////////////////////////////////
    
    @Override
    public String visitFormat(CodegenParser.FormatContext ctx) {
        requires.add(UTILS_IMPORT);
        setNodeType(ctx, stringType);
        StringBuilder result = new StringBuilder();
        result.append("Utils.format(");
        boolean first = true;
        for (CodegenParser.ExprContext s : ctx.expr()) {
            if (!first) result.append(", ");
            result.append(s.accept(this));
            first = false;
        }
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitStringCast(CodegenParser.StringCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, stringType);
        String expr = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        if (type.isCharType()) {
            return expr;       // A <char> is already a String in Java
        } else if (type.isStringType()) {
            return expr;
        } else {
            return "String.valueOf(" + expr + ")";
        }
    }

    @Override
    public String visitCharCast(CodegenParser.CharCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + type + ")(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        String expr = ctx.expr().accept(this);
        return expr.matches("[\\w.]+") ? "(" + expr + " & 0xFF)" : "((" + expr + ") & 0xFF)";
    }

    @Override
    public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + type + ")(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        String expr = ctx.expr().accept(this);
        boolean alreadyInt = "int".equals(getNodeType(ctx.expr()).getActualTypeName());
        setNodeType(ctx, "<int>");
        String type = getNodeType(ctx).getActualTypeName();
        // <byte> and <int> are both int in Java, so a cast would be redundant (javac -Xlint:cast).
        // Keep it when the value could be a boxed Integer (e.g. list.get()), where it unboxes.
        if (alreadyInt && (expr.matches("[\\w.]+") || isFullyParenthesized(expr) || expr.matches("\\w+\\(.*\\)") && isFullyParenthesized(expr.substring(expr.indexOf('(')))))
            return expr;
        return "(" + type + ")(" + expr + ")";
    }

    /** True if s is "(...)" where the first '(' is closed by the final ')'. */
    private static boolean isFullyParenthesized(String s) {
        if (!s.startsWith("(") || !s.endsWith(")")) return false;
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote != 0) {
                if (c == '\\') i++;
                else if (c == quote) quote = 0;
                continue;
            }
            if (c == '"' || c == '\'') quote = c;
            else if (c == '(') depth++;
            else if (c == ')' && --depth == 0 && i < s.length() - 1) return false;
        }
        return depth == 0;
    }

    /**
     * Program header comments and comments inside function bodies don't document a declaration,
     * so a "/**" opening would be a dangling doc comment (javac -Xlint:dangling-doc-comments).
     * Those are written as plain block comments; comments before members keep the doc comment form.
     */
    @Override
    public String visitSharedCommentBlock(CodegenParser.SharedCommentBlockContext ctx) {
        String result = super.visitSharedCommentBlock(ctx);
        if (result.startsWith("/**") && !documentsDeclaration(ctx))
            result = "/* " + result.substring(3);
        return result;
    }

    private static boolean documentsDeclaration(CodegenParser.SharedCommentBlockContext ctx) {
        org.antlr.v4.runtime.ParserRuleContext holder = ctx.getParent();
        if (holder == null || holder.getParent() == null) return false;
        org.antlr.v4.runtime.ParserRuleContext container = holder.getParent();
        if (!(container instanceof CodegenParser.ProgramContext) && !(container instanceof CodegenParser.SharedClassDefContext))
            return false;
        int i = container.children.indexOf(holder);
        for (int j = i + 1; j < container.children.size(); j++) {
            org.antlr.v4.runtime.tree.ParseTree next = container.children.get(j);
            if (next instanceof CodegenParser.BlankLineContext || next instanceof CodegenParser.ClassBlankLineContext
                    || next instanceof CodegenParser.CommentStatContext || next instanceof CodegenParser.ClassCommentStatContext)
                continue;
            return next instanceof CodegenParser.FunctionDefContext || next instanceof CodegenParser.ClassDefContext
                || next instanceof CodegenParser.EnumDefContext || next instanceof CodegenParser.MainBlockContext
                || next instanceof CodegenParser.ScalarDeclStatContext || next instanceof CodegenParser.ListDeclStatContext
                || next instanceof CodegenParser.ListDecl2StatContext || next instanceof CodegenParser.ListDecl3StatContext
                || next instanceof CodegenParser.MapDeclStatContext || next instanceof CodegenParser.MapDecl2StatContext
                || next instanceof CodegenParser.TupleDeclStatContext || next instanceof CodegenParser.TupleDecl2StatContext
                || next instanceof CodegenParser.UserTypeDeclStatContext
                || next instanceof CodegenParser.ClassFunctionDefContext || next instanceof CodegenParser.ClassEnumDefContext
                || next instanceof CodegenParser.ClassScalarDeclStatContext || next instanceof CodegenParser.ClassListDeclStatContext
                || next instanceof CodegenParser.ClassListDecl2StatContext || next instanceof CodegenParser.ClassListDecl3StatContext
                || next instanceof CodegenParser.ClassMapDeclStatContext || next instanceof CodegenParser.ClassMapDecl2StatContext
                || next instanceof CodegenParser.ClassTupleDeclStatContext || next instanceof CodegenParser.ClassUserTypeDeclStatContext
                || next instanceof CodegenParser.PublicContext || next instanceof CodegenParser.PrivateContext
                || next instanceof CodegenParser.ProtectedContext;
        }
        return false;
    }

    @Override
    public String visitLongCast(CodegenParser.LongCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<long>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + type + ")(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + type + ")(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return mapname + ".keySet()";
    }

    @Override
    public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return "List.copyOf(" + mapname + ".keySet())";
    }

//////////////////////////////////////////////////////////////////////////////
// Operator Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitExponentiation(CodegenParser.ExponentiationContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Exponentiation operands must be numbers not " + opType1 + " and " + opType2);
        String operator = "Math.pow";
        if (opType1.isDoubleType() || opType2.isDoubleType()) {
            setNodeType(ctx, "<double>");
        } else if (opType1.isInt64Type() || opType2.isInt64Type()) {
            setNodeType(ctx, "<long>");
            operator = "Utils.lpow";
            requires.add(UTILS_IMPORT);
        } else {
            setNodeType(ctx, "<int>");
            operator = "Utils.ipow";
            requires.add(UTILS_IMPORT);
        }
        StringBuilder result = new StringBuilder();
        result.append(operator);
        result.append("(");
        result.append(op1);
        result.append(", ");
        result.append(op2);
        result.append(')');
        
        return result.toString();
    }

    @Override
    public String visitMultOps(CodegenParser.MultOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        String op = ctx.getChild(1).getText();
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Multiplication/Division/Mod operands must be numbers not " + opType1 + " and " + opType2);

        StringBuilder result = new StringBuilder();
        if (op.equals("//")) {
            if (!opType1.isIntegerType() || !opType2.isIntegerType()) {
                result.append("(int)(");
                result.append(op1);
                result.append(" / ");
                result.append(op2);
                result.append(')');
                setNodeType(ctx, "<int>");
            } else {
                result.append(op1);
                result.append(" / ");
                result.append(op2);
                setNodeType(ctx, opType1, opType2);
            }
        } else if (op.equals("/") && !opType1.isDoubleType() && !opType2.isDoubleType()) {
            result.append(op1);
            result.append(" / (double)(");
            result.append(op2);
            result.append(")");
            setNodeType(ctx, "<double>");
        } else {
            result.append(op1);
            result.append(' ');
            result.append(op);
            result.append(' ');
            result.append(op2);
            setNodeType(ctx, opType1, opType2);
        }
        return result.toString();
    }

    @Override
    public String concatExprArrayAsString(List<ExprContext> expr) {
        StringBuilder result = new StringBuilder();
        if (expr.size() == 0) {
            return "";
        } else if (expr.size() == 1) {
            return expr.get(0).accept(this);
        }
        result.append("Utils.join(\"\", ");
        for (int i = 0; i < expr.size(); ++i) {
        	String s = expr.get(i).accept(this);
            TypeData type = getNodeType(expr.get(i));
            if (i != 0)
            	result.append(", ");
            result.append(s);
        }
        result.append(")");
        return result.toString();
    }

    // 'lt'|'gt'|'le'|'ge'
    @Override
    public String visitStringCompOps(CodegenParser.StringCompOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isStringType() && opType2.isStringType()
                || opType1.isCharType() && opType2.isCharType(), "String equivalence operands must be char or strings not " + opType1 + " and " + opType2);
        if (charTypeIsNumber && opType1.isCharType() && opType2.isCharType())
        	return super.visitStringCompOps(ctx);

        StringBuilder result = new StringBuilder();
        result.append(op1);
        result.append(".compareTo(");
        result.append(op2);
        result.append(") ");
        switch(ctx.getChild(1).getText()) {
            case "lt":
                result.append("< 0");
                break;
            case "gt":
                result.append("> 0");
                break;
            case "le":
                result.append("<= 0");
                break;
            case "ge":
                result.append(">= 0");
                break;
        }
        
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    @Override
    public String visitEquivalenceOps(CodegenParser.EquivalenceOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(' ');
        result.append(ctx.getChild(1).getText());
        result.append(' ');
        result.append(ctx.expr(1).accept(this));
        
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        debug(true, "EquivalenceOps: 1:" + opType1 + " 2:" + opType2);
        precondition(opType1 == null || opType2 == null
                || !opType1.isDefined() || !opType2.isDefined()
                || opType1.isNumberType() && opType2.isNumberType() 
                || opType1.isBooleanType() && opType2.isBooleanType()
                || opType1.isEnumType() && opType2.isEnumType(), "Equivalence operands must be numbers, booleans, char or enums not " + opType1 + " and " + opType2);
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    // 'eq'|'ne'
    @Override
    public String visitStringEquivOps(CodegenParser.StringEquivOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isStringType() && opType2.isStringType()
                || opType1.isCharType() && opType2.isCharType(), "String equivalence operands must be char or strings not " + opType1 + " and " + opType2);
        if (charTypeIsNumber && opType1.isCharType() && opType2.isCharType())
        	return super.visitStringEquivOps(ctx);
        String operator = operandConversions.get(ctx.getChild(1).getText()) ;

        StringBuilder result = new StringBuilder();
        result.append(op1);
        result.append(".equals(");
        result.append(op2);
        result.append(") ");

        setNodeType(ctx, "<bool>");

        String finalResult = result.toString();
        if ("ne".equals(ctx.getChild(1).getText())) {
            finalResult = '!' + finalResult;
        }
        return finalResult;
    }

//////////////////////////////////////////////////////////////////////////////
//Lexer Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String processEscapes(String s) {
        String patternString = "\\\\u\\{([0-9a-fA-F]+)\\}";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(s);
        StringBuilder result = new StringBuilder();
        while(matcher.find()){
            String h = matcher.group(1);
            int codePoint = Integer.parseInt(h, 16);
            if (Character.charCount(codePoint) == 1) {
                h = "0000" + h;
                h = h.substring(h.length() - 4);
                h = "\\u" + h;
                matcher.appendReplacement(result, Matcher.quoteReplacement(h));
            } else {
                char[] surrogatePair = Character.toChars(codePoint);
                matcher.appendReplacement(result, Matcher.quoteReplacement(String.format("\\u%04x\\u%04x", 
                    (int)(surrogatePair[0]), (int)(surrogatePair[1]))));
            }

        }
        matcher.appendTail(result);
        // Replace printf() newline \N with regular newline
        return result.toString().replaceAll("\\\\N", "\\\\n");
    }

    @Override
    public String visitRegex(CodegenParser.RegexContext ctx) {
        setCurrentContext(ctx);
        requires.add("import java.util.regex.Pattern;");
        setNodeType(ctx, "<regex>");
        String regex = ctx.REGEX().getText();
        boolean isGlobal = false;
        boolean isCaseInsensitive = false;
        if (regex.endsWith("i")) {
            regex = regex.substring(0, regex.length() - 1);
            isCaseInsensitive = true;
        }
        if (regex.endsWith("g")) {
            regex = regex.substring(0, regex.length() - 1);
            isGlobal = true;
        }
        if (regex.startsWith("qr/"))
            regex = regex.substring(3, regex.length() - 1);
        if (regex.startsWith("m/"))
            regex = regex.substring(2, regex.length() - 1);

        regex = escapeRegex(regex);
        regex = '"' + regex + '"';
        String flag = "";
        if (isCaseInsensitive) {
            flag = pragmaDefined(UNICODE_PRAGMA) ? "Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE" : "Pattern.CASE_INSENSITIVE";
        }
        StringBuilder result = new StringBuilder("Pattern.compile(");
        result.append(regex);
        if (isCaseInsensitive) {
            result.append(", ");
            result.append(flag);
        }
        result.append(")");
        return result.toString();

    }

    @Override
    public String visitTupleType(CodegenParser.TupleTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        StringBuilder result = new StringBuilder();
        result.append("Tuple.T");
        result.append(ctx.anyType().size());
        result.append("<");
        boolean first = true;
        for (CodegenParser.AnyTypeContext x : ctx.anyType()) {
            if (!first) result.append(", ");
            result.append(convertToWrappers(x.accept(this)));
            first = false;
        }
        result.append(">");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    public static void main(String[] args) throws Exception {
        CodegenJavaVisitor visitor = new CodegenJavaVisitor();
        genericMain(args, visitor);
    }

    /** Java: global functions are static methods of the program class, so qualify the call with it. */
    @Override
    protected String globalFunctionCall(CodegenParser.StaticMethodAccessContext ctx, String styledName, String call) {
        return getProgramName(ctx) + "." + call;
    }
}
