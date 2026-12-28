package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenCPPVisitor extends CodegenGenericLanguageVisitor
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

    public CodegenCPPVisitor() {
        language = "cpp";
        hasAuto = true;
        hasSwitchOnStrings = false;
        hasFunctionDefThrows = false;
        hasFunctionDefNoExcept = true;
        hasDelete = false;                  // use shared_ptr<> so we don't need delete
        charTypeIsNumber = true;
        classMemberAccessOp = "::";
        instanceMemberAccessOp = "->";
        STATIC = "static ";
        CONST = "const ";

        setPragma("language", language);
        info(true, "Language: " + language);

        actualTypes = Stream.of(new Object[][] { 
            { "void", "void"}, 
            { "bool", "bool" }, 
            { "byte", "uint8_t" },
            { "byte_buffer", "shared_ptr<uint8_t[]>" },
            { "char", "char" },
            { "short", "short" }, 
            { "int16", "int16_t" },
            { "int", "int" }, 
            { "uint", "unsigned int" }, 
            { "int32", "int32_t" },
            { "long", "long" }, 
            { "int64", "int64_t" },
            { "double", "double" }, 
            { "char*", "const char*" }, 
            { "string", "string" }, 
            { "getbyte_t", "unsigned char" }, 
            { "codepoint_t", "int" }, 
            { "basic_exception", "exception" },
            { "runtime_exception", "runtime_error" },
            { "number_format_exception", "invalid_argument" },
            { "invalid_argument_exception", "invalid_argument" },
            { "io_exception", "ios_base::failure" },
            { "regex", "regex" },
            { "filehandle", "fstream" },
            { "ifilehandle", "ifstream" },
            { "ofilehandle", "ofstream" },
            { "ifilehandleBinary", "ifstream" },
            { "ofilehandleBinary", "ofstream" },
       }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));
        
        literals = Stream.of(new Object[][] {
            { "NULL", "NULL" },
            { "STDIN", "cin" },
            { "STDOUT", "cout" },
            { "STDERR", "cerr" },
            { "EOF", "EOF -> <int>" },
            { "ARGC", "(argc - 1) -> <int>" },
            { "PROGRAM_NAME", "argv[0] -> <string>" },
            { "TRUE", "true" },
            { "FALSE", "false" },
            { "STRING_NOT_FOUND", "string::npos -> <int>"}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));
        
        UTILS_IMPORT = "#include \"Utils.hpp\"";
        stdRequires = Stream.of(new Object[][] { 
            { "Utils::", UTILS_IMPORT}, 
            { "assert(", "#include <cassert>"}, 
            { "Filesystem::", "#include \"<filesystem>\""}, 
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        // Can be UpperCamelCase, lowerCamelCase, SCREAMING_SNAKE_CASE, snake_case
        codeStyles = Utils.map(new Object[][] {
                {"_P", "UpperCamelCase"},               // Package, Module
                {"_C", "UpperCamelCase"},               // Types
                {"_I", "UpperCamelCase"},               // Interfaces
                {"_E", "SCREAMING_SNAKE_CASE"},         // Enum Constants
                {"_F", "snake_case"},                   // Functions
                {"_M", "snake_case"},                   // Methods
                {"_V", "snake_case"},                   // Function Arguments
                {"_v", "snake_case"},                   // Local Variables
                {"_m", "snake_case"},                   // Members
                {"_K", "SCREAMING_SNAKE_CASE"},         // Constants
                {"_S", "SCREAMING_SNAKE_CASE"},         // Statics
                {"_T", "SCREAMING_SNAKE_CASE"},         // Type Parameters
        });

        backtickStringFormat = new MessageFormat("Utils::exec(\"{0}\")");
        backtickStringFormatUnicode = new MessageFormat("Utils::UTF8_to_wstring(Utils::exec(\"{0}\"))");
    }        
    
    /**
     * Returns the language specific type for a value type.
     * Only works for scalars and user types
     * @param Value type to convert
     * @return Language specific type
     */
    @Override
    public String getLanguageSpecificTypeName(String s) {
        String type = "";
        type = super.getLanguageSpecificTypeName(s);
        if (pragmaDefined(UNICODE_PRAGMA)) {
            type = type.replaceAll("\\bstring\\b", "wstring");
            type = type.replaceAll("(?<!unsigned )char\\b", "wchar_t");
            type = type.replaceAll("regex", "wregex");
            if (!baseName(s).contains("Binary"))
                type = type.replaceAll("([io]?)fstream", "w$1fstream");
        }
        return type;
    }

//////////////////////////////////////////////////////////////////////////////
// Parser Rules
//////////////////////////////////////////////////////////////////////////////
    
//////////////////////////////////////////////////////////////////////////////
// Statements and sub-rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitPragma(CodegenParser.PragmaContext ctx) {
        super.visitPragma(ctx);
        if (ctx.name.getText().equals(UNICODE_PRAGMA))
            literals.put("PROGRAM_NAME", "Utils::UTF8_to_wstring(argv[0])");
        return "";
    }

    private List<String> deferredStaticDecls = new ArrayList<String>();
    private void clearDeferredStaticDecls() { deferredStaticDecls.clear(); }
    private void addDeferredStaticDecl(String s) { deferredStaticDecls.add(s); }
    @Override
    public String composeVarDecl(String name, TypeData type, SymbolStyle style, boolean isFunctionReturnType, boolean isConstructor, boolean isConst, boolean isStatic, boolean useInterface, String initializerList, String singleInitializer) {
        debug(true, "composeVarDecl(" + String.join(", ", name, type.toString()) + ")");
        StringBuilder result = new StringBuilder();
        String realtype = type.getActualTypeName();
        boolean needsDeferredDecl = (isClassDefScope() && isStatic  && !isFunctionReturnType);
        boolean needsConstDecl = false;
        SymbolInfo info = addLocalSymbol(type, removePrefix(name, "&"), isStatic, accessLevel, style);
        if (type.isScalarType() || type.isUserType()) {
            if (isStatic) result.append(STATIC);
            if (isConst) {
                if (isClassDefScope() && isPrivate() && !type.isClassType() && !isFunctionReturnType) {
                    result.append("constexpr ");
                    needsDeferredDecl = false;
                } else
                    needsConstDecl = true;
            }
            if (realtype.length() > 0) {
                if (type.isUserType() && !type.isEnumType() && !realtype.startsWith("shared_ptr")) {
                    boolean b = type.isEnumType();
                    result.append("shared_ptr<" + realtype + "> ");
                } else {
                    result.append(realtype + " ");
                }
            }
            if (needsConstDecl)
                result.append(CONST);
            result.append(info.getStyledName());
            if (initializerList != null)
                precondition(true, "Scalars/UserTypes can't be initialized with a list");
            else if (singleInitializer != null && !needsDeferredDecl)
                if (type.isClassType())
                    result.append("(" + singleInitializer + ")");
                else
                    result.append(" = " + singleInitializer);
            if (needsDeferredDecl) {
                StringBuilder deferredDecl = new StringBuilder();
                if (isConst) {
                    deferredDecl.append(CONST);
                }
                deferredDecl.append(realtype + " ");
                deferredDecl.append(getScope().getStyledName() + classMemberAccessOp +  info.getStyledName());
                if (singleInitializer != null) {
                    if (type.isClassType())
                        deferredDecl.append("(" + singleInitializer + ")");
                    else
                        deferredDecl.append(" = " + singleInitializer);
                }
                addDeferredStaticDecl(deferredDecl.toString());
            }
        } else if (type.isListType()) {
            requires.add("#include <vector>");
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            result.append(realtype + " " + info.getStyledName());
            if (!needsDeferredDecl) {
                if (initializerList != null) {
                   result.append(" = {");
                   result.append(initializerList);
                   result.append("}");
                } else if (singleInitializer != null) {
                    result.append(" = ");
                    result.append(singleInitializer);
                }
            } else if (!(getCurrentContext() instanceof CodegenParser.SharedFunctionDefContext)) {
                StringBuilder deferredDecl = new StringBuilder();
                if (isConst) {
                    deferredDecl.append(CONST);
                }
                deferredDecl.append(realtype + " ");
                deferredDecl.append(getScope().getStyledName() + classMemberAccessOp +  info.getStyledName());
                if (initializerList != null) {
                    deferredDecl.append(" = {");
                    deferredDecl.append(initializerList);
                    deferredDecl.append("}");
                } else if (singleInitializer != null) {
                    deferredDecl.append(" = ");
                    deferredDecl.append(singleInitializer);
                }
                addDeferredStaticDecl(deferredDecl.toString());
            }
        } else if (type.isMapType()) {
            requires.add("#include <unordered_map>");
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            result.append(realtype + " " + info.getStyledName());
            if (!needsDeferredDecl) {
                if (initializerList != null) {
                   // TODO fix so init list is list of 2 element list { {a,b}, {c,d},...
                   result.append(" = {");
                   result.append(initializerList);
                   result.append("\n");
                   result.append(indent);
                   result.append("}");
                } else if (singleInitializer != null) {
                    result.append(" = ");
                    result.append(singleInitializer); 
                }
            } else if (!(getCurrentContext() instanceof CodegenParser.SharedFunctionDefContext)) {
                StringBuilder deferredDecl = new StringBuilder();
                if (isConst) {
                    deferredDecl.append(CONST);
                }
                deferredDecl.append(realtype + " ");
                deferredDecl.append(getScope().getStyledName() + classMemberAccessOp +  info.getStyledName());
                if (initializerList != null) {
                    deferredDecl.append(" = {\n");
                    deferredDecl.append(initializerList);
                    deferredDecl.append("}");
                } else if (singleInitializer != null) {
                    deferredDecl.append(" = ");
                    deferredDecl.append(singleInitializer);
                }
                addDeferredStaticDecl(deferredDecl.toString());
            }
        } else if (type.isTupleType()) {
            requires.add("#include <tuple>");
            if (isStatic) result.append(STATIC);
            if (isConst) result.append(CONST);
            result.append(realtype + " " + info.getStyledName());
            if (!needsDeferredDecl) {
                if (initializerList != null) {
                   result.append(" = make_tuple(");
                   result.append(initializerList);
                   result.append(")");
                } else if (singleInitializer != null) {
                    result.append(" = ");
                    result.append(singleInitializer); 
                }
            } else if (!(getCurrentContext() instanceof CodegenParser.SharedFunctionDefContext)) {
                StringBuilder deferredDecl = new StringBuilder();
                if (isConst) {
                    deferredDecl.append(CONST);
                }
                deferredDecl.append(realtype + " ");
                deferredDecl.append(getScope().getStyledName() + classMemberAccessOp +  info.getStyledName());
                if (initializerList != null) {
                    deferredDecl.append(" = make_tuple(");
                    deferredDecl.append(initializerList);
                    deferredDecl.append(")");
                } else if (singleInitializer != null) {
                    deferredDecl.append(" = ");
                    deferredDecl.append(singleInitializer);
                }
                addDeferredStaticDecl(deferredDecl.toString());
            }
        } else if (type.isVoid()) {
            if (isStatic) result.append(STATIC);
            if (!isConstructor)
                result.append("void ");
            result.append(info.getStyledName());
        }
        return result.toString();
    }

    @Override
    public String visitScalarDecl(CodegenParser.ScalarDeclContext ctx) {
        setCurrentContext(ctx);
        String result = super.visitScalarDecl(ctx);
        if (!Pattern.compile("^(\\s*(bool|char|int|double) (\\w+)) = \\2\\(").matcher(result).find()) {
            // Simplify type var = type(..) idiom to type var(...), but only if the
            // call is the whole initializer and not just the start of a longer expression
            Matcher m = Pattern.compile("^(\\s*(\\w+) (\\w+)) = \\2\\(").matcher(result);
            if (m.find()) {
                int depth = 1;
                int i = m.end();
                while (i < result.length() && depth > 0) {
                    char c = result.charAt(i++);
                    if (c == '(') ++depth;
                    else if (c == ')') --depth;
                }
                String rest = result.substring(i).replace(";", "").trim();
                if (depth == 0 && rest.isEmpty())
                    result = m.replaceFirst("$1(");
            }
        }
        return result;
    }

    @Override
    public String visitListDecl3(CodegenParser.ListDecl3Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        String init = "(" + ctx.expr().accept(this)+ ")";
        ctx.listType().accept(this);
        TypeData type = getNodeType(ctx.listType());
        result.append(composeVarDecl(ctx.newID().accept(this), type,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, null, init));
        return result.toString().replace(" = ", "");
    }

    // tie({-1}) = {1}
    @Override
    public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder(indent);
        result.append("tie(");
        String tuple = ctx.tupleExpr.accept(this);
        for (int i = 1; i < ctx.expr().size(); ++i) {
            if (i != 1) result.append(", ");
            result.append(ctx.expr(i).accept(this));
        }
        result.append(") = ");
        result.append(tuple);
        appendStatementEnd(result);
        return result.toString();
    }

    @Override
    public String visitProgram(CodegenParser.ProgramContext ctx) {
        defines.add("#undef NDEBUG");
        requires.add("#include <iostream>");
        requires.add("#include <string>");
        if (pragmaDefined(UNICODE_PRAGMA)) {
            requires.add("#include <clocale>");
            requires.add("#include <codecvt>");
        }
        namespaces.add("using namespace std;");
        if (pragmaDefined(USE_UTILS_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            namespaces.add("using namespace Utils;");
        }
        if (pragmaDefined(UNICODE_PRAGMA)) {
            namespaces.add("std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);");
        }
        return super.visitProgram(ctx);
    }

    @Override
    public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = ctx.newID().accept(this);
        setNodeType(ctx, type);
        String decoration = "";
        if (!type.isScalarType() && !type.isEnumType() ||
                type.getGenericTypeName().contains("filehandle") ||
                ctx.isInOut != null)
            decoration = "&";
        String decl = composeVarDecl(decoration + name, type, SymbolStyle.FunctionArgument, false,
                false, !type.isScalarType() && ctx.isInOut == null, false, false, null, null);
        if (!decoration.isEmpty()) {
            // composeVarDecl drops the reference marker, so put it back in front of the name
            String styled = getLocalSymbol(removePrefix(name, "&")).getStyledName();
            int at = decl.lastIndexOf(styled);
            if (at >= 0) decl = decl.substring(0, at) + decoration + decl.substring(at);
        }
        return decl;
    }

    @Override
    public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope(MAIN_SCOPE_TYPE, "");
        StringBuilder result = new StringBuilder();
        result.append("int main(int argc, char **argv) ");
        appendBlockBegin(result);
        incrIndentLevel();
        if (pragmaDefined(UNICODE_PRAGMA)) {
            result.append(indent + "setlocale(LC_ALL, \"en_US.UTF-8\");\n");
            result.append(indent + "wcout.imbue(utf8loc);\n");
            result.append(indent + "wcin.imbue(utf8loc);\n\n");
        }
        result.append(visitChildren(ctx));
        result.append(indent + "return 0;\n");
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitExtendsClause(CodegenParser.ExtendsClauseContext ctx) {
        return ": public " + registerSuperclass(ctx);
    }

    @Override
    public String visitImplementsClause(CodegenParser.ImplementsClauseContext ctx) {
        String bases = implementsNames(ctx).stream().map(n -> "public " + n).collect(Collectors.joining(", "));
        return (classHasExtends(ctx) ? ", " : ": ") + bases;
    }

    @Override
    public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
        setCurrentContext(ctx);
        clearDeferredStaticDecls();
        String className = ctx.newID().accept(this);
        SymbolInfo scope = newScope(CLASS_DEF_SCOPE_TYPE, className);
        addLocalSymbol("≤"+className+"≥", "this", false, "", SymbolStyle.LocalVariable);
        addLocalSymbol("≤"+className+"≥", "this_", false, "", SymbolStyle.LocalVariable);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("class ");
        result.append(scope.getStyledName());
        if (ctx.extendsClause() != null) result.append(" " + ctx.extendsClause().accept(this));
        if (ctx.implementsClause() != null) result.append(" " + ctx.implementsClause().accept(this));
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.ClassMemberContext s : ctx.classMember()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockStatementEnd(result);
        deleteScope();
        for (String s : deferredStaticDecls) {
            result.append(simpleStatement(s));
        }
        clearDeferredStaticDecls();
        return result.toString();
    }

   @Override
    public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        requires.add("#include <memory>");
        setCurrentContext(ctx);
        boolean isDecl = ctx.getParent().getParent() instanceof CodegenParser.UserTypeDeclContext;
        StringBuilder result = new StringBuilder();
        if (ctx.existingID().getText().equals("byte_buffer")) {
            result.append("shared_ptr<unsigned char[]>(");
            result.append("new unsigned char[");
            result.append(ctx.expr0List().accept(this));
            result.append("])");
        } else {
            if (!isDecl) {
                result.append("shared_ptr<");
                result.append(ctx.existingID().accept(this));
                result.append(">(");
            }
            result.append("new ");
            result.append(ctx.existingID().accept(this));
            result.append("(");
            result.append(ctx.expr0List().accept(this));
            result.append(")");
            if (!isDecl) {
                result.append(")");
            }
        }
        setNodeType(ctx, "≤" + ctx.existingID().getText() + "≥");
        return result.toString();
    }

    @Override
    public String visitNewList(CodegenParser.NewListContext ctx) {
        setCurrentContext(ctx);
        String result = ctx.listType().accept(this) +
                "{" + ctx.expr0List().accept(this) + "}";
        setNodeType(ctx, ctx.listType().accept(this));
        return result;
    }

    @Override
    public String visitNewMap(CodegenParser.NewMapContext ctx) {
        setCurrentContext(ctx);
        String result;
        if (ctx.mapExprList() != null) {
            String args = ctx.mapExprList().accept(this);
            result = ctx.mapType().accept(this) + "{\n" + args + "}";
        } else {
            result = ctx.mapType().accept(this) + "{}";
        }
        setNodeType(ctx, ctx.mapType().accept(this));
        return result;
    }

/*    @Override
    public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        String result = super.visitSharedEnumDef(ctx);
        return result.replaceFirst("enum", "enum class")
                     .replaceFirst("}\n$", "};\n");
    }
 */
    @Override
    public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        setCurrentContext(ctx);
        requires.add("#include <map>");
        String string_t = pragmaDefined(UNICODE_PRAGMA) ? "wstring" : "string";
        String stream_t = pragmaDefined(UNICODE_PRAGMA) ? "wostream" : "ostream";
        String enumName = ctx.newID().getText();
        // Inside a class the helpers must be static and the stream operator a friend (a member operator<< takes 3 parameters)
        boolean inClass = isClassDefScope();
        SymbolInfo info = newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("enum class ");
        result.append(info.getStyledName());
        result.append(' ');
        appendBlockBegin(result);
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        boolean isFirst = true;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) result.append(",\n");
            result.append(indent);
            result.append(ctx.scalarInit(i).accept(this));
            isFirst = false;
        }
        result.append("\n");
        decrIndentLevel();
        appendBlockStatementEnd(result);
        result.append(indent + (inClass ? "static " : "") + string_t +
                (getPragma(UNICODE_PRAGMA) != null ? " to_wstring(" : " to_string(")
                + info.getStyledName() + " e ) {\n");
        incrIndentLevel();
        result.append(indent + "static const map<int, " + string_t + "> m = {\n");
        incrIndentLevel();
        int lastValue = 0;
        isFirst = true;
        for (int i =0; i < ctx.scalarInit().size(); ++i) {
            if (ctx.scalarInit(i).expr() != null) {
                lastValue = Integer.parseInt(ctx.scalarInit(i).expr().accept(this));
            }
            if (!isFirst) result.append(",\n");
            SymbolInfo enumInfo = getSymbolInfo(ctx.scalarInit(i).newID().accept(this));
            result.append(indent + "{" +
                    Integer.toString(lastValue) + ", " + (pragmaDefined(UNICODE_PRAGMA) ? "L" : "") + "\""  +
                    enumInfo.getStyledName() + "\"}");
            ++lastValue;
            isFirst = false;
        }
        result.append("\n");
        decrIndentLevel();
        appendBlockStatementEnd(result);
        result.append(simpleStatement("return m.at(static_cast<int>(e))"));
        decrIndentLevel();
        appendBlockEnd(result);

        result.append(indent + (inClass ? "friend " : "") + stream_t + " &operator<<(" + stream_t + "& os, " + info.getStyledName() + " e ) {\n");
        incrIndentLevel();
        result.append(simpleStatement("return os << " +
                (getPragma(UNICODE_PRAGMA) != null ? "to_wstring" : "to_string") + "(e)"));
        decrIndentLevel();
        appendBlockEnd(result);

        scalarInitType = null;
        deleteScope();
        return result.toString();
    }

    /** Operators that bind more loosely than << need parentheses when used as an output argument. */
    private String printArg(ExprContext e) {
        String text = e.accept(this);
        boolean loose = e instanceof CodegenParser.BitShiftOpsContext
            || e instanceof CodegenParser.ComparisonOpsContext
            || e instanceof CodegenParser.StringCompOpsContext
            || e instanceof CodegenParser.EquivalenceOpsContext
            || e instanceof CodegenParser.StringEquivOpsContext
            || e instanceof CodegenParser.BitwiseAndContext
            || e instanceof CodegenParser.BitwiseOrContext
            || e instanceof CodegenParser.BitwiseXorContext
            || e instanceof CodegenParser.LogicalAndContext
            || e instanceof CodegenParser.LogicalOrContext
            || e instanceof CodegenParser.TernaryContext;
        return loose && !text.startsWith("(") ? "(" + text + ")" : text;
    }

    /** Prefix that makes bool values print as true/false when the statement prints any bool. */
    private String boolalphaIfNeeded(List<ExprContext> exprs) {
        for (ExprContext e : exprs) {
            TypeData type = getNodeType(e);
            if (type != null && type.isBooleanType()) return " << boolalpha";
        }
        return "";
    }

    @Override
    public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        List<String> args = new ArrayList<>();
        for (ExprContext e : ctx.expr()) args.add(printArg(e));
        result.append(pragmaDefined(UNICODE_PRAGMA) ? "wcout" : "cout");
        result.append(boolalphaIfNeeded(ctx.expr()));
        for (String arg : args) {
            result.append(" << ");
            result.append(arg);
        }
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override
    public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        List<String> args = new ArrayList<>();
        for (ExprContext e : ctx.expr()) args.add(printArg(e));
        result.append(pragmaDefined(UNICODE_PRAGMA) ? "wcout" : "cout");
        result.append(boolalphaIfNeeded(ctx.expr()));
        for (String arg : args) {
            result.append(" << ");
            result.append(arg);
        }
        result.append(" << endl");
        appendStatementEnd(result);

        return indent + result.toString();
    }


    @Override
    public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.newID().accept(this);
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
    public String visitFinallyClause(CodegenParser.FinallyClauseContext ctx) {
        warning(true, "C++ doesn't support finally/defer blocks!");
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        appendBlockEnd(result);
        result.append(indent + "// C++ doesn't support true finally blocks\n");
        result.append(indent);
        appendBlockBegin(result);
        newScope("Finally", "");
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
        ctx.getChild(1).accept(this);
        TypeData type = getNodeType(ctx.getChild(1));
        if ("exception".equals(type.getActualTypeName()))
            return simpleStatement("throw exception()");
        StringBuilder result = new StringBuilder(indent);
        result.append("throw ");
        result.append(type.getActualTypeName());
        result.append("(");
        if (pragmaDefined(UNICODE_PRAGMA)) result.append("Utils::wchar_to_UTF8(");
        result.append(ctx.expr() != null ? ctx.expr().accept(this) : "");
        if (pragmaDefined(UNICODE_PRAGMA)) result.append(")");
        result.append(")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override
    public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assertion(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("assertion(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override
    public String visitInvariant(CodegenParser.InvariantContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("invariant(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("invariant(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override
    public String visitPrecondition(CodegenParser.PreconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("precondition(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("precondition(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override
    public String visitPostcondition(CodegenParser.PostconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("postcondition(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("postcondition(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override
    public String visitDebug(CodegenParser.DebugContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            String condExpr = "true, ";
            List<ExprContext> list = ctx.expr();
            if (ctx.condExpr != null) {
            	condExpr = ctx.condExpr.accept(this) + ", ";
            	list = new ArrayList<>(list);
            	list.remove(0);
            }
            return simpleStatement("debug(" + condExpr + concatExprArrayAsString(list) + ")");
        }
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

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
        result.append('[');
        result.append(ctx.expr().accept(this));
        result.append(']');
        return result.toString(); 
    }

    @Override
    public String visitTupleSubscript(CodegenParser.TupleSubscriptContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.variable().accept(this);
        int which = Integer.valueOf(ctx.expr().accept(this));
        TypeData lvalueType = getNodeType(ctx.variable());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(which));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append("std::get<");
        result.append(which - 1);
        result.append(">(");
        result.append(decorateMember(name));
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitTupleSubscriptRValue(CodegenParser.TupleSubscriptRValueContext ctx) {
        setCurrentContext(ctx);
        String tuple = ctx.expr(0).accept(this);
        int which = Integer.valueOf(ctx.expr(1).accept(this));
        TypeData tupletype = getNodeType(ctx.expr(0));
        if (tupletype != null) {
            setNodeType(ctx, tupletype.getSubtype(which));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append("std::get<");
        result.append(which - 1);
        result.append(">(");
        result.append(tuple);
        result.append(")");
        return result.toString();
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
    public String visitIsNull(CodegenParser.IsNullContext ctx) {
        String mapResult = isNullOfMapLookup(ctx);
        if (mapResult != null) return mapResult;
        setNodeType(ctx, "<bool>");
        String op = ctx.expr().accept(this);
        TypeData opType = getNodeType(ctx.expr());
        String value = getLiteral("NULL");
        if (opType.isCharType()) value = "'\\0'";
        else if (opType.isNumberType()) value = "0";
        return op + " == " + value;
    }

    @Override
    public String visitAssignExpr(CodegenParser.AssignExprContext ctx) {
        setCurrentContext(ctx);
        String op = ctx.getChild(1).getText();
        String op1 = ctx.getChild(0).accept(this);
        String op2 = ctx.expr().accept(this);
        TypeData opType1 = getNodeType(ctx.getChild(0));
        TypeData opType2 = getNodeType(ctx.expr());
        setNodeType(ctx, opType1);
        if (op.equals(">>>=")) {    // logical right shift
            precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);
            StringBuilder result = new StringBuilder();
            String op1Cast = "(unsigned " + opType1.getActualTypeName() + ")(" + op1 + ")";
            result.append(op1);
            result.append(" = ");
            result.append(op1Cast);
            result.append(" >> ");
            result.append(op2);
            return result.toString();
/*        } else if (opType2.isClassType() && op2.startsWith("new ")) {
            op2 = "shared_ptr<" + opType2.getActualTypeName() + ">(" + op2 + ")";
            StringBuilder result = new StringBuilder();
            result.append(op1);
            result.append(' ');
            result.append(op);
            result.append(' ');
            result.append(op2);
            return result.toString();
*/
        } else {
            return super.visitAssignExpr(ctx);
        }
    }

//////////////////////////////////////////////////////////////////////////////
// Expression Rules
//////////////////////////////////////////////////////////////////////////////
    
    /** A catch-all clause that names its variable (Catch: ... ex) catches the base exception type so the name exists. */
    @Override
    public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        if (ctx.catchAll == null || ctx.newID() == null)
            return super.visitCatchClause(ctx);
        setCurrentContext(ctx);
        TypeData type = new TypeData("basic_exception", this);
        String id = ctx.newID().accept(this);
        newScope("Catch", type.getGenericTypeName());
        SymbolInfo info = addLocalSymbol(type, id, false, null, SymbolStyle.LocalVariable);
        StringBuilder result = new StringBuilder();
        result.append(indent).append(blockClose).append(" catch (");
        result.append(type.getActualTypeName()).append(" ").append(info.getStyledName());
        result.append(") ");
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
    public String visitFormat(CodegenParser.FormatContext ctx) {
        requires.add("#include <format>");
//        if (pragmaDefined(UNICODE_PRAGMA))
//            requires.add("#include <fmt/xchar.h>");
        setNodeType(ctx, "<string>");
        StringBuilder result = new StringBuilder();
        boolean isLiteral = ctx.expr(0) instanceof CodegenParser.StringContext
                || ctx.expr(0) instanceof CodegenParser.Backtick_StringContext;
        if (isLiteral) {
            result.append("format(");
            boolean first = true;
            for (CodegenParser.ExprContext s : ctx.expr()) {
                if (!first) result.append(", ");
                result.append(s.accept(this));
                first = false;
            }
            result.append(")");
        } else {
            // std::format needs a compile-time format string; use vformat when it is a variable or constant
            result.append("vformat(");
            result.append(ctx.expr(0).accept(this));
            result.append(pragmaDefined(UNICODE_PRAGMA) ? ", make_wformat_args(" : ", make_format_args(");
            for (int i = 1; i < ctx.expr().size(); ++i) {
                if (i != 1) result.append(", ");
                result.append(ctx.expr(i).accept(this));
            }
            result.append("))");
        }
        return result.toString();
    }

    @Override
    public String visitStringCast(CodegenParser.StringCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String expr = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        if (type.isCharType()) {
            if (pragmaDefined(UNICODE_PRAGMA))
                return "wstring(1, " + expr + ")";
            else
                return "string(1, " + expr + ")";
        } else if (type.isStringType() && type.isReferenceType()) {
            if (pragmaDefined(UNICODE_PRAGMA))
                return "wstring(" + expr + ")";
            else
                return "string(" + expr + ")";
        } else if (type.isStringType()) {
            return expr;
        } else {
            if (pragmaDefined(UNICODE_PRAGMA)) 
                return "to_wstring(" + expr + ")";
            else
                return "to_string(" + expr + ")";
        }
    }

    @Override
    public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return "Utils::keys(" + mapname + ")";
    }

    @Override
    public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return "Utils::keys(" + mapname + ")";
    }

    @Override
    public String visitMapLookupLValue(CodegenParser.MapLookupLValueContext ctx) {
        setCurrentContext(ctx);
        String list = ctx.lvalue().accept(this);
        TypeData listtype = getNodeType(ctx.lvalue());
        if (listtype != null) {
            setNodeType(ctx, listtype.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(list);
        result.append('[');
        result.append(ctx.expr().accept(this));
        result.append(']');
        return result.toString();
    }

    @Override
    public String visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx) { 
        setCurrentContext(ctx);
        String name = ctx.expr(0).accept(this);
        TypeData expr0type = getNodeType(ctx.expr(0));
        if (expr0type != null) {
            setNodeType(ctx, expr0type.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(name);
        result.append(".at(");
        result.append(ctx.expr(1).accept(this));
        result.append(')');
        return result.toString(); 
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
        String operator = "pow";
        if (opType1.isDoubleType() || opType2.isDoubleType()) {
            requires.add("#include <cmath>");
            setNodeType(ctx, "<double>");
        } else if (opType1.isInt64Type() || opType2.isInt64Type()) {
            setNodeType(ctx, "<long>");
            operator = "Utils::lpow";
            requires.add(UTILS_IMPORT);
        } else {
            setNodeType(ctx, "<int>");
            operator = "Utils::ipow";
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
                result.append("int(");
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
            result.append(" / double(");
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
        for (int i = 0; i < expr.size(); ++i) {
        	String s = expr.get(i).accept(this);
            TypeData type = getNodeType(expr.get(i));
            if (type.isCharType()) {
                String typecast = getPragma(UNICODE_PRAGMA) != null ? "wstring" : "string";
                s = typecast + "(1, " + s + ")";
            } else if (type.isStringType() && type.isReferenceType()) {
                String typecast = getPragma(UNICODE_PRAGMA) != null ? "wstring" : "string";
                s = typecast + "(" + s + ")";
            } else if (type.isBooleanType()) {
                s = getPragma(UNICODE_PRAGMA) != null ? "wstring(" + s + " ? L\"true\" : L\"false\")" : "string(" + s + " ? \"true\" : \"false\")";
            } else if (!type.isStringType()) {
                String typecast = getPragma(UNICODE_PRAGMA) != null ? "to_wstring" : "to_string";
                s = typecast + "(" + s + ")";
            }
            if (i != 0)
            	result.append(" + ");
            result.append(s);
        }
        return result.toString();
    }

    @Override
    public String visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        String op = ctx.getChild(1).getText();

        if (op.equals(">>>")) {
            op1 = "(unsigned " + opType1.getActualTypeName() + ")(" + op1 + ")";
            op = ">>";
        }
        
        StringBuilder result = new StringBuilder();
        result.append(op1);
        result.append(' ');
        result.append(op);
        result.append(' ');
        result.append(op2);

        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1);

        return result.toString();
    }

//////////////////////////////////////////////////////////////////////////////
//Lexer Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitChar(CodegenParser.CharContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String s = processEscapes(ctx.CHAR().getText());
        return pragmaDefined(UNICODE_PRAGMA) ? "L" + s : s;
    }
    @Override
    public String visitString(CodegenParser.StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char*>");
        String s = ctx.STRING().getText();
        s = s.charAt(0) == '"' ? s : s.substring(1);
        s = processEscapes(s);
        return pragmaDefined(UNICODE_PRAGMA) ? "L" + s : s;
    }

    @Override
    public String visitRegex(CodegenParser.RegexContext ctx) {
        setCurrentContext(ctx);
        requires.add("#include <regex>");
        setNodeType(ctx, "<regex>");
        String regex = ctx.REGEX().getText();
        boolean isGlobal = false;
        boolean isCaseInsensitive = false;
        if (regex.endsWith("i")) {
            regex = regex.substring(0, regex.length() - 1);
            isCaseInsensitive = true;
            namespaces.add("using namespace std::regex_constants;");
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
        regex = pragmaDefined(UNICODE_PRAGMA) ? "L" + regex : regex;
        StringBuilder result = new StringBuilder(getLanguageSpecificTypeName("<regex>") + "(");
        result.append(regex);
        if (isCaseInsensitive) {
            result.append(", ECMAScript | icase");
        }
        result.append(")");
        return result.toString();
    }

    private static MessageFormat backtickStringFormatUnicode;
    @Override
    public String visitBacktick_String(CodegenParser.Backtick_StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String s = processEscapes(ctx.BACKTICK_STRING().getText());
        int len = s.length();
        s = s.substring(1, len - 1);
        Object[] args = {s};
        if (pragmaDefined(UNICODE_PRAGMA)) {
            s = backtickStringFormatUnicode.format(args);
        } else {
            s = backtickStringFormat.format(args);
        }
        return s;
    }

    @Override
    public String visitListType(CodegenParser.ListTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("vector<");
        result.append(actualType);
        result.append(">");
        actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitMapType(CodegenParser.MapTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType1 = ctx.scalarType().accept(this);
        String actualType2 = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("unordered_map<");
        result.append(actualType1);
        result.append(", ");
        result.append(actualType2);
        result.append(">");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitTupleType(CodegenParser.TupleTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        StringBuilder result = new StringBuilder();
        result.append("tuple<");
        boolean first = true;
        for (CodegenParser.AnyTypeContext x : ctx.anyType()) {
            if (!first) result.append(", ");
            result.append(x.accept(this));
            first = false;
        }
        result.append(">");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitUserType(CodegenParser.UserTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = "≤" + ctx.existingID().getText() + "≥";
        String actualType = getLanguageSpecificTypeName(genericType);
        TypeData type = new TypeData(ctx, this, actualType, genericType);
        if (type.isClassType()) {
            type = new TypeData(ctx, this, "shared_ptr<" + actualType + ">", genericType);
        }
        setNodeType(ctx, type);
        return type.getActualTypeName();
    }

    public static void main(String[] args) throws Exception {
        CodegenCPPVisitor visitor = new CodegenCPPVisitor();
        genericMain(args, visitor);
    }

    /** C++: the :: scope operator names the global function. */
    @Override
    protected String globalFunctionCall(CodegenParser.StaticMethodAccessContext ctx, String styledName, String call) {
        return "::" + call;
    }
}
