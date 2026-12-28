package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenSwiftVisitor extends CodegenGenericLanguageVisitor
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

    public CodegenSwiftVisitor() {
        language = "swift";
        hasAuto = false;
        hasSwitchOnStrings = false;
        hasFunctionDefNoExcept = false;
        hasFunctionDefThrows = true;
        hasClassAccessPrefix = true;
        alwaysPrefixThis = false;
        alwaysPrefixStaticClass = true;
        protectedAccess = "";
        useFullyQualifiedMemberAccess = true;
        setPragma("language", language);
        info(true, "Language: " + language);

        statementEnd = "\n";

        actualTypes = Utils.map(new Object[][] { 
            { "void", "Void"}, 
            { "bool", "Bool" }, 
            { "byte", "UInt8" },
            { "byte_buffer", "[UInt8]" },
            { "char", "Character" },
            { "short", "Int16" }, 
            { "int16", "Int16" }, 
            { "int", "Int" }, 
            { "uint", "Int" }, 
            { "int32", "Int32" }, 
            { "long", "Int64" }, 
            { "int64", "Int64" }, 
            { "double", "Double" }, 
            { "char*", "String" }, 
            { "string", "String" }, 
            { "getbyte_t", "UInt8" }, 
            { "codepoint_t", "Int" }, 
            { "basic_exception", "BaseError" },
            { "runtime_exception", "RuntimeError" },
            { "number_format_exception", "NumberFormatError" },
            { "invalid_argument_exception", "InvalidArgumentError" },
            { "io_exception", "RuntimeError" },
            { "regex", "NSRegularExpression" },
            { "filehandle", "FileHandle?" },
            { "ifilehandle", "StreamReader?" },
            { "ofilehandle", "FileHandle?" },
            { "ifilehandleBinary", "FileHandle?" },
            { "ofilehandleBinary", "FileHandle?" },
        });
        
        literals = Utils.map(new Object[][] {
            { "NULL", "nil" },
            { "STDIN", "FileHandle.standardInput" },
            { "STDOUT", "FileHandle.standardOutput" },
            { "STDERR", "FileHandle.standardError" },
            { "EOF", "nil" },
            { "ARGC", "(CommandLine.arguments.count - 1) -> <int>" },
            { "PROGRAM_NAME", "CommandLine.arguments[0] -> <string>" },
            { "TRUE", "true" },
            { "FALSE", "false" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        });

        operandConversions = Utils.map(new Object[][] {
            { "eq", "=="}, 
            { "ne", "!="}, 
            { "lt", "<"}, 
            { "le", "<="}, 
            { "gt", ">"}, 
            { "ge", ">="},
            { "ceq", "=="}, 	// Character comparison ops
            { "cne", "!="}, 
            { "clt", "<"}, 
            { "cle", "<="}, 
            { "cgt", ">"}, 
            { "cge", ">="},
            { "!", "!"},
            { "||", "||"},
            { "&&", "&&"},
            { "~", "~"},
            { "&", "&"}
        });

        UTILS_IMPORT = "";
        stdRequires = Utils.map(new Object[][] { 
        });

        varReplacements = Utils.map(new Object[][] { 
            {"this", "self"},
            {"this_", ""},           // Optional this
            {"_this", ""}            // Optional this, needed because of Swift tempname()
        });

        // Can be UpperCamelCase, lowerCamelCase, SCREAMING_SNAKE_CASE, snake_case
        codeStyles = Utils.map(new Object[][] {
                {"_P", "UpperCamelCase"},                   // Package, Module
                {"_C", "UpperCamelCase"},                   // Types
                {"_I", "UpperCamelCase"},                   // Interfaces
                {"_E", "UpperCamelCase"},                   // Enum Constants
                {"_F", "lowerCamelCase"},                   // Functions
                {"_M", "lowerCamelCase"},                   // Methods
                {"_V", "lowerCamelCase"},                   // Function Arguments
                {"_v", "lowerCamelCase"},                   // Local Variables
                {"_m", "lowerCamelCase"},                   // Members
                {"_K", "SCREAMING_SNAKE_CASE"},             // Constants
                {"_S", "lowerCamelCase"},                   // Statics
                {"_T", "UpperCamelCase"},                   // Type Parameters
        });

        backtickStringFormat = new MessageFormat("Utils.exec(\"{0}\")");
    }

    // takes the reference of an expression
    @Override
    public String visitExtendsClause(CodegenParser.ExtendsClauseContext ctx) {
        return ": " + registerSuperclass(ctx);
    }

    @Override
    public String visitImplementsClause(CodegenParser.ImplementsClauseContext ctx) {
        // Protocols follow the superclass in the same list
        return (classHasExtends(ctx) ? ", " : ": ") + String.join(", ", implementsNames(ctx));
    }

    @Override
    public String composeReference(String expr) {
        String result = "&" + expr;
        return result;
    }

    @Override
    public String tempName(String s) {
        if (s != null && s.endsWith("_")) {
            s = "_";
        }
        return s;
    }

    @Override
    protected String preamble() {
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// Parser Rules
//////////////////////////////////////////////////////////////////////////////
    
//////////////////////////////////////////////////////////////////////////////
// Statements and sub-rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String composeVarDecl(String name, TypeData type, SymbolStyle style, boolean isFunctionReturnType, boolean isConstructor, boolean isConst, boolean isStatic, boolean useInterface, String initializerList, String singleInitializer) {
        debug(true, "composeVarDecl(" + name + ", type:" + type + ", isConst:" + isConst + ", isStatic: " + isStatic + ")");
        StringBuilder result = new StringBuilder();
        final String CONST = "let ";
        final String GLOBAL = "var ";
        final String LOCAL = "var ";
        final boolean isOptional = type.isOptionalType();
        if (isClassDefScope() && hasClassAccessPrefix) {
            if (accessLevel.length() > 0) 
                result.append(accessLevel + " ");
        }
        SymbolInfo info = addLocalSymbol(type, name, isStatic, accessLevel, style);
        if (isStatic && isClassDefScope()) result.append("static ");
        if (type.isScalarType() || type.isUserType()) {
            if (isConst) result.append(CONST);
            else if (isStatic) result.append(GLOBAL);
            else result.append(LOCAL);
            result.append(info.getStyledName());
            if (type.isDefined()) result.append(":" + type.getActualTypeName());
            if (initializerList != null)
                precondition(true, "Scalars/UserTypes can't be initialized with a list");
            else if (singleInitializer != null)
                result.append(" = " + singleInitializer);
        } else if (type.isListType()) {
            if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            result.append(":" + type.getActualTypeName());
            if (initializerList != null) {
               result.append(" = [");
               result.append(initializerList);
               result.append("]");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer);
            }
        } else if (type.isMapType()) {
            if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            result.append(":" + type.getActualTypeName());
            if (initializerList != null) {
               // TODO fix so init list is list of 2 element list { {a,b}, {c,d},...
               result.append(" = [\n");
               result.append(initializerList);
               result.append("\n" + indent);
               result.append("]");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
        } else if (type.isTupleType()) {
            if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            if (initializerList != null) {
               result.append(" = (");
               result.append(initializerList);
               result.append(")");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            } else {
                result.append(":" + type.getActualTypeName());
            }
        } else if (type.isVoid()) {
            if (isStatic) result.append(STATIC);
            if (!isConstructor)
                result.append("void ");
            result.append(name);
        }
        return result.toString();
    }

    @Override public String visitScalarInit(CodegenParser.ScalarInitContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String name = ctx.newID().getText();
        if (scalarInitType.isDefined()) {
            SymbolInfo info = addLocalSymbol(scalarInitType, name, isEnumDefScope() || scalarInitIsStatic, null,
                    scalarInitIsConst ? SymbolStyle.Constant: scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
            name = info.getStyledName();
        }
        result.append(name);
        if (scalarInitType.isDefined()) result.append(":" + scalarInitType.getActualTypeName());
        if (ctx.expr() != null) {
            result.append(" = ");
            String init = ctx.expr().accept(this);
            TypeData initType = getNodeType(ctx.expr());
            if (scalarInitType.isCharType() && !scalarInitType.isOptionalType() && initType != null && initType.isStringType()) {
                // Swift won't convert a String to a Character implicitly
                if (ctx.expr() instanceof CodegenParser.StringCastContext
                        && getNodeType(((CodegenParser.StringCastContext) ctx.expr()).expr()).isCharType()) {
                    init = ((CodegenParser.StringCastContext) ctx.expr()).expr().accept(this);
                } else {
                    init = "Character(" + init + ")";
                }
            }
            init = byteConv(init, initType, scalarInitType);
            if (scalarInitType.getActualTypeName().equals("Int16") && init.matches("0x[0-9A-Fa-f]+") && Long.decode(init) > 0x7FFF)
                init = "Int16(truncatingIfNeeded: " + init + ")";
            result.append(init);
        }
        return result.toString();
    }

    @Override public String visitScalarDecl(CodegenParser.ScalarDeclContext ctx) {
        setCurrentContext(ctx);
        scalarInitIsStatic = isGlobalScope() || ctx.isStatic != null;
        scalarInitIsConst = ctx.isFinal != null;
        scalarInitIsMember = isClassDefScope();
        StringBuilder result = new StringBuilder();
        if (isClassDefScope() && hasClassAccessPrefix) {
            if (accessLevel.length() > 0) 
                result.append(accessLevel + " ");
        }
        if (scalarInitIsStatic && isClassDefScope()) result.append("static ");
        result.append(ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null ? "let " : "var ");
        scalarInitIsConst = ctx.isFinal != null || ctx.isFinalOpt != null;
        ctx.scalarType().accept(this);
        scalarInitType = getNodeType(ctx.scalarType());
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (i != 0) result.append(", ");
            result.append(ctx.scalarInit(i).accept(this));
        }
        scalarInitType = null;
        return result.toString();
    }

    @Override public String visitListDecl(CodegenParser.ListDeclContext ctx) {
        if (ctx.exprList() == null) {
            StringBuilder result = new StringBuilder();
            boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
            ctx.listType().accept(this);
            TypeData type = getNodeType(ctx.listType());
            result.append(composeVarDecl(ctx.newID().accept(this), type,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                    false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, false, null, "[]"));
            return result.toString();
        } else {
            setCurrentContext(ctx);
            StringBuilder result = new StringBuilder();
            String initList = ctx.exprList().accept(this);
            boolean isStatic = isGlobalScope() || ctx.isStatic != null;
            result.append(composeVarDecl(ctx.newID().accept(this), new TypeData(ctx.listType(), this),
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                    false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, false, initList, null));
            return result.toString();
        }
    }

    @Override public String visitListDecl3(CodegenParser.ListDecl3Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.listType().accept(this);
        TypeData type = getNodeType(ctx.listType());
        TypeData baseType = type.getSubtype(1);
        String initializer = "nil";
        if (baseType.isNumberType())
            initializer = "0";
        else if (baseType.isBooleanType())
            initializer = getLiteral("false");
        String size = ctx.expr().accept(this);
        String init = size.equals("0") ? "[]" : "Array(repeating: " + initializer + 
                ", count: " + size + ")";
        result.append(composeVarDecl(ctx.newID().accept(this), type,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, false, null, init));
        return result.toString();
    }

    @Override public String visitMapDecl(CodegenParser.MapDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String initList = null;
        String init = null;
        if (ctx.mapExprList() != null) {
            initList = ctx.mapExprList().accept(this);
        } else {
            init = "[:]";
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.mapType().accept(this);
        TypeData type = getNodeType(ctx.mapType());
        result.append(composeVarDecl(ctx.newID().accept(this), type,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override public String visitListDecl2(CodegenParser.ListDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        debug(true, "ListDecl2: " + ctx.newID().accept(this) + "=" + ctx.getChild(lastChild).getText());
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        result.append(composeVarDecl(ctx.newID().accept(this), new TypeData(ctx.listType(), this),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, true, null, init));
        return result.toString();
    }

    @Override public String visitMapDecl2(CodegenParser.MapDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        debug(true, "visitMapDecl2Stat:" + lastChild + " - " + init);
        result.append(composeVarDecl(ctx.newID().accept(this), new TypeData(ctx.mapType(), this),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, true, null, init));
        return result.toString();
    }

    @Override public String visitTupleDecl(CodegenParser.TupleDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String init = null;
        if (ctx.exprList() != null) {
            init = ctx.exprList().accept(this);
        }
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        result.append(composeVarDecl(ctx.newID().accept(this), new TypeData(ctx.tupleType(), this),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, false, init, null));
        return result.toString();
    }

    @Override public String visitTupleDecl2(CodegenParser.TupleDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        result.append(composeVarDecl(ctx.newID().accept(this), new TypeData(ctx.tupleType(), this),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null, isStatic, false, null, init));
        return result.toString();
    }

    @Override public String visitUserTypeDecl(CodegenParser.UserTypeDeclContext ctx) {
        setCurrentContext(ctx);
        scalarInitType = new TypeData(ctx.userType(), this);
        StringBuilder result = new StringBuilder();
        String init = null;
        if (!ctx.scalarInit().isEmpty() && ctx.scalarInit(0).expr() != null) {
            init = ctx.scalarInit(0).expr().accept(this);
        }
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        boolean isConst = ctx.isFinal != null || ctx.isFinalOpt != null || ctx.isLet != null;
        result.append(composeVarDecl(ctx.scalarInit(0).newID().getText(), scalarInitType,
                isConst ? SymbolStyle.Constant : scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, isConst, isStatic, false, null, init));
        for (int i = 1; i < ctx.scalarInit().size(); ++i) {
            result.append(", ");
            result.append(ctx.scalarInit(i).accept(this));
        }
        scalarInitType = null;
        return result.toString();
    }

    @Override public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String tuple = ctx.tupleExpr.accept(this);
        result.append(indent);
        result.append("(");
        for (int i = 1; i < ctx.expr().size(); ++i) {
            if (i != 1) result.append(", ");
            result.append(ctx.expr(i).accept(this));
        }
        result.append(") = ");
        result.append(tuple);
        appendStatementEnd(result);
        return result.toString();
    }

    @Override public String visitProgram(CodegenParser.ProgramContext ctx) {
        requires.add("import Foundation");
        info(true, "Creating program: " + ctx.ID().getText());
        setCurrentContext(ctx);
        newScope(GLOBAL_SCOPE_NAME);
        String namespacesHere = "<<<<NAMESPACES_HERE>>>>";      // TODO Use for package statement
        String requiresHere = "<<<<REQUIRES_HERE>>>>";
        StringBuilder result = new StringBuilder();
        result.append(requiresHere + "\n\n");
        result.append(namespacesHere + "\n\n");
        result.append(visitChildren(ctx));

        // A <filehandle>? variable would otherwise become a double optional
        String program = result.toString().replace("FileHandle??", "FileHandle?").replace("StreamReader??", "StreamReader?");
        checkForStdRequires(program);
        String[] uniqueRequires = new TreeSet<String>(requires).toArray(new String[0]);
        String[] uniqueNamespaces = new TreeSet<String>(namespaces).toArray(new String[0]);
        List<String> namespaceLines = new ArrayList<>(Arrays.asList(uniqueNamespaces));
        if (!globalFunctionAliases.isEmpty()) {
            namespaceLines.add("// Aliases for global functions that a class member with the same name would hide");
            for (Map.Entry<String, String> alias : globalFunctionAliases.entrySet())
                namespaceLines.add("fileprivate let " + alias.getValue() + " = " + alias.getKey());
        }
        return program.replaceFirst(requiresHere, String.join("\n", uniqueRequires))
                .replaceFirst(namespacesHere, String.join("\n", namespaceLines));
    }

    /** Global function name to the file-scope alias used for _::name(...) calls. */
    protected Map<String, String> globalFunctionAliases = new TreeMap<>();

    /**
     * Swift: a class member hides a global function with the same base name, and the only
     * qualifier is the module name, which depends on how the file is compiled. So _::name(...)
     * calls a file-scope alias of the global function instead.
     */
    @Override
    protected String globalFunctionCall(CodegenParser.StaticMethodAccessContext ctx, String styledName, String call) {
        String alias = "global" + Character.toUpperCase(styledName.charAt(0)) + styledName.substring(1);
        globalFunctionAliases.put(styledName, alias);
        return alias + call.substring(styledName.length());
    }

    @Override public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = ctx.newID().getText();
        boolean isInOut = ctx.isInOut != null || implicitInoutParams.contains(name);
        setNodeType(ctx, type);
        return "_ " + applyCodeStyle(name, SymbolStyle.FunctionArgument) + ":" + (isInOut ? "inout " : "") + type.getActualTypeName();
    }

    // 'BeginFunction:' returnType ID '(' argDeclClause? (',' (argDeclClause | '...'))* ')' NL stat+ 'EndFunction' # FunctionDef
    /** True if the statement assigns to a stored property declared in the class being defined. */
    private boolean isOwnPropertyAssignment(CodegenParser.StatContext st) {
        if (!(st instanceof CodegenParser.AssignStatContext)) return false;
        String target = ((CodegenParser.AssignStatContext) st).assignExpr().getChild(0).getText();
        if (target.startsWith("this.")) target = target.substring(5);
        SymbolInfo own = getScope(1).members == null ? null : getScope(1).members.get(baseName(target));
        return own != null && own.style == SymbolStyle.Member;
    }

    protected Map<String, Integer> constructorArgCounts = new HashMap<>();

    @Override public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        ctx.returnType().accept(this);
        TypeData returnType;
        if (ctx.returnType().VOID() == null) {
            returnType = new TypeData(getAnyType(ctx.returnType().anyType()), this);
        } else {
            returnType = new TypeData(ctx.returnType().getText(), this);
        }
        String name = ctx.newID().accept(this);
        boolean isStatic = ctx.isStatic != null && !isGlobalScope();
        SymbolInfo info = addLocalSymbol(returnType, name, isStatic, accessLevel, SymbolStyle.Function);
        result.append(indent);
        if (isClassDefScope() && hasClassAccessPrefix) {
            result.append(accessLevel + " ");
        }
        if (isStatic) result.append("static ");
        boolean isConstructor = isClassDefScope() && CONSTRUCTOR_NAME.equals(name);
        debug(true, "isConstructor: " + isConstructor);
        SymbolInfo superScope = getScope(0).superclass;
        // Methods that redefine an inherited method need 'override'
        if (superScope != null && !isConstructor && !isStatic) {
            SymbolInfo inherited = superScope.getMember(name);
            if (inherited != null && inherited.style == SymbolStyle.Function) {
                result.append("override ");
            }
        }
        if (superScope != null && isConstructor) {
            // A derived initializer with the same parameter list as the base initializer overrides it
            Integer baseCount = constructorArgCounts.get(superScope.name);
            int count = ctx.argDeclList() == null ? 0 : ctx.argDeclList().argDeclClause().size();
            if (baseCount != null && baseCount == count) result.append("override ");
        }
        if (isConstructor) {
            constructorArgCounts.put(getScope(0).name, ctx.argDeclList() == null ? 0 : ctx.argDeclList().argDeclClause().size());
        }
        implicitInoutParams = isClassDefScope() ? new java.util.HashSet<>() : findMutatedBufferParams(ctx);
        if (!isClassDefScope() && ctx.argDeclList() != null) {
            List<Integer> positions = new ArrayList<>();
            int idx = 0;
            for (CodegenParser.ArgDeclClauseContext c : ctx.argDeclList().argDeclClause()) {
                if (implicitInoutParams.contains(c.newID().getText())
                        || (c.isInOut != null && c.anyType().getText().contains("byte_buffer"))) positions.add(idx);
                ++idx;
            }
            if (!positions.isEmpty()) implicitInoutPositions.put(name, positions);
        }
        result.append(isConstructor ? "init" : "func " + info.getStyledName());
        if (hasFunctionDefThrows && ctx.exceptionTypes != null && !isConstructor && !isClassDefScope())
            throwingFunctions.add(name);
        result.append("(");
        newScope(FUNCTION_DEF_SCOPE_TYPE, name);
        if (ctx.argDeclList() != null) {
            result.append(String.join(", ", ctx.argDeclList().argDeclClause().stream().map(e -> e.accept(this)).collect(Collectors.toList())));
        }
        if (ctx.argDeclList().vararg != null)
            result.append(", ...");
        result.append(") ");
        if (hasFunctionDefThrows && ctx.exceptionTypes != null) {
            result.append("throws ");
        }
        if (!isConstructor) {
            result.append("-> ");
            result.append(returnType.getActualTypeName());
            result.append(' ');
        }
        appendBlockBegin(result);
        if (ctx.argDeclList() != null) {
            for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                addLocalSymbol(getNodeType(decl), decl.newID().accept(this), false, null, SymbolStyle.FunctionArgument);
            }
        }
        incrIndentLevel();
        // A derived class initializer must call the base class initializer, after it has set
        // its own stored properties and before it touches anything inherited
        boolean addSuperInit = isConstructor && superScope != null && !ctx.getText().contains("super.init(");
        boolean superInitDone = !addSuperInit;
        for (CodegenParser.StatContext st : ctx.stat()) {
            if (!superInitDone && !isOwnPropertyAssignment(st)) {
                result.append(simpleStatement("super.init()"));
                superInitDone = true;
            }
            result.append(st.accept(this));
        }
        if (!superInitDone) result.append(simpleStatement("super.init()"));
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope(MAIN_SCOPE_TYPE, "");
        StringBuilder result = new StringBuilder();
        result.append("\n@main struct App ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(indent);
        result.append("static func main() ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(visitChildren(ctx));
        result.append(simpleStatement("exit(EXIT_SUCCESS)"));
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        setCurrentContext(ctx);
        String enumName = ctx.newID().accept(this);
        SymbolInfo info = newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("enum ");
        result.append(info.getStyledName());
        result.append(" : Int ");
        appendBlockBegin(result);
        incrIndentLevel();
        scalarInitType = undefinedType;
        boolean isFirst = true;
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) result.append("\n");
            result.append(indent);
            result.append("case ");
            String enumname = ctx.scalarInit(i).newID().getText();
            result.append(applyCodeStyle(enumname, SymbolStyle.EnumConstant));
            if (ctx.scalarInit(i).expr() != null) {
                result.append(" = ");
                result.append(ctx.scalarInit(i).expr().accept(this));
            }
            addLocalSymbol("≤" + enumName + "≥", ctx.scalarInit(i).newID().getText(), true, null, SymbolStyle.EnumConstant);
            isFirst = false;
        }
        result.append("\n");
        // The case names are restyled, so keep the original names for enumToString()
        result.append(indent + "var name:String ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(indent + "switch self ");
        appendBlockBegin(result);
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            String enumname = ctx.scalarInit(i).newID().getText();
            result.append(indent + "case ." + applyCodeStyle(enumname, SymbolStyle.EnumConstant) + ": return \"" + enumname + "\"\n");
        }
        appendBlockEnd(result);
        decrIndentLevel();
        appendBlockEnd(result);
        decrIndentLevel();
        appendBlockEnd(result);
        scalarInitType = null;
        deleteScope();
        return result.toString();
}

    @Override public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        if (ctx.existingID().getText().equals("byte_buffer")) {
            result.append("[UInt8](repeating: 0, count: " + ctx.expr0List().accept(this) + ")");
            setNodeType(ctx, "<" + ctx.existingID().getText() + ">");
        } else {
            if (ctx.isTry != null)
                result.append("try ");
            result.append(ctx.existingID().accept(this));
            result.append("(");
            result.append(ctx.expr0List().accept(this));
            result.append(")");
            setNodeType(ctx, "≤" + ctx.existingID().getText() + "≥");
        }
        return result.toString();
    }

    @Override
    public String visitNewList(CodegenParser.NewListContext ctx) {
        setCurrentContext(ctx);
        String result;
        if (ctx.expr0List() != null && ctx.expr0List().getText().length() != 0) {
            String args = ctx.expr0List().accept(this);
            result = "[" + args + "]";
        } else {
            result = "[]";
        }
        setNodeType(ctx, ctx.listType().accept(this));
        return result;
    }

    @Override
    public String visitNewMap(CodegenParser.NewMapContext ctx) {
        setCurrentContext(ctx);
        String result;
        if (ctx.mapExprList() != null && ctx.mapExprList().getText().length() != 0) {
            String args = ctx.mapExprList().accept(this);
            result = "[\n" + args + "]";
        } else {
            result = "[:]";
        }
        setNodeType(ctx, ctx.mapType().accept(this));
        return result;
    }

    @Override public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("print(");
        result.append(concatExprArrayAsString(ctx.expr()));
        result.append(", terminator: \"\")");
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("print(");
        result.append(concatExprArrayAsString(ctx.expr()));
        result.append(')');
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override public String visitIfClause(CodegenParser.IfClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + "if " + expr + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("If", expr);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        return result.toString();
    }

    @Override public String visitElseIfClause(CodegenParser.ElseIfClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + blockClose + " else if " + expr + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("ElseIf", expr);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        return result.toString();
    }

    @Override public String visitElseClause(CodegenParser.ElseClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + blockClose + " else ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("Else");
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        return result.toString();
    }

    @Override public String visitWhile(CodegenParser.WhileContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + "while " + expr + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("While", expr);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();        
    }

    @Override public String visitDoWhile(CodegenParser.DoWhileContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + "repeat ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("DoWhile", expr);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        result.append(simpleStatement(blockClose + " while (" + expr + ")"));
        return result.toString();
    }

    @Override public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.newID().accept(this);
        String range = ctx.range().accept(this);
        TypeData loopVarType = getNodeType(ctx.range());
        TypeData autoVarType = getNodeType(ctx.range());

        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            loopVarType = getNodeType(ctx.foreachType());
            if (!hasAuto && loopVarType.isAuto()) {
                loopVarType = autoVarType;
            }
        }

        SymbolInfo info;
        if (loopVarType != null) {
            info = addLocalSymbol(loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        } else {
            info = getSymbolInfo(loopVar);
        }
        result.append(indent + "for ");
        result.append(info.getStyledName());
        result.append(":");
        result.append(loopVarType.getActualTypeName());
        result.append(" in ");
        result.append(range);
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("For", ctx.range().getText());
        if (loopVarType != null) {
            addLocalSymbol(loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        }
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override public String visitRange(CodegenParser.RangeContext ctx) {
        setCurrentContext(ctx);
        char rangeType = ctx.getChild(0).getText().charAt(0);
        StringBuilder result = new StringBuilder();
        String start = ctx.expr(0).accept(this);
        String stop = ctx.expr(1).accept(this);
        TypeData startType = getNodeType(ctx.expr(0));
        TypeData stopType = getNodeType(ctx.expr(1));
        String incr = "1";
        if (ctx.expr().size() > 2) incr = ctx.expr(2).accept(this);
        if (incr.equals("1") && !startType.isDoubleType()) {
            if (rangeType == 'I') {
                result.append(start + "..." + stop);
            } else {
                result.append(start + "..<" + stop);
            }
        } else {
            result.append("stride(from: ");
            result.append(start);
            if (rangeType != 'I')
                result.append(", to: ");
            else
                result.append(", through: ");
            result.append(stop);
            result.append(", by: ");
            result.append(incr);
            result.append(")");
        }
        if (rangeType == 'F') {
            setNodeType(ctx, "<double>");
        } else {
            setNodeType(ctx, "<int>");
        }
        return result.toString();
    }

    @Override public String visitDoFor(CodegenParser.DoForContext ctx) {
        String loopVar = ctx.forexpr().initExpr != null ? ctx.forexpr().initExpr.lvalue().getText() : null;
        TypeData loopVarType = null;
        TypeData autoVarType = null;

        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            if (ctx.foreachType() != null) {
                loopVarType = getNodeType(ctx.foreachType());
                if ("auto".equals(loopVarType)) {
                    ctx.forexpr().initExpr.expr().accept(this);
                    autoVarType = getNodeType(ctx.forexpr().initExpr.expr());
                    if (!hasAuto) {
                        loopVarType = autoVarType;
                    }
                }
            }
        }
        
        newScope("For", ctx.forexpr().getText());
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        if (loopVarType != null && loopVar != null) {
            result.append(composeVarDecl(baseName(loopVar), autoVarType != null ? autoVarType : loopVarType,
                    SymbolStyle.LocalVariable, false, false, false, false, false, null,
                    ctx.forexpr().initExpr.expr().accept(this)));
            appendStatementEnd(result);
        } else if (loopVar != null) {
            result.append(baseName(loopVar) + " = " + ctx.forexpr().initExpr.expr().accept(this));
            appendStatementEnd(result);
        }
 
        result.append(indent + "while ");
        if (ctx.forexpr().condExpr != null) {
            result.append(ctx.forexpr().condExpr.accept(this));
        } else {
            result.append(getLiteral("true"));
        }
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        if (ctx.forexpr().incrExpr != null) {
            result.append(indent + ctx.forexpr().incrExpr.accept(this));
            appendStatementEnd(result);
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }
        
    @Override public String visitDoFor2(CodegenParser.DoFor2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        newScope("For", ctx.forexpr2().getText());
        if (ctx.forexpr2().initExpr != null) {
            result.append(indent + ctx.forexpr2().initExpr.accept(this));
            appendStatementEnd(result);
        }
        result.append(indent + "while ");
        if (ctx.forexpr2().condExpr != null) {
            result.append(ctx.forexpr2().condExpr.accept(this));
        } else {
            result.append(getLiteral("true"));
        }
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        if (ctx.forexpr2().incrExpr != null) {
            result.append(indent + ctx.forexpr2().incrExpr.accept(this));
            appendStatementEnd(result);
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }
        
    @Override public String visitDoForEach(CodegenParser.DoForEachContext ctx) {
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

        SymbolInfo info;
        if (loopVarType != null && loopVar != null) {
            info = addLocalSymbol(loopVarType.isAuto() ?
                listVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        } else {
            info = getLocalSymbol(loopVar);
        }

        result.append(indent + "for ");
        result.append(info.getStyledName());
        result.append(" in ");
        result.append(list);
        result.append(" ");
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
    public String visitContinue(CodegenParser.ContinueContext ctx) {
        StringBuilder result = new StringBuilder();
        // Find parent While, DoWhile, DoForRange, DoFor, DoFor2 or DoForEach
        org.antlr.v4.runtime.ParserRuleContext parent = ctx.getParent();
        while (!(parent instanceof CodegenParser.WhileContext) &&
                !(parent instanceof CodegenParser.DoWhileContext) &&
                !(parent instanceof CodegenParser.DoForRangeContext) &&
                !(parent instanceof CodegenParser.DoForContext) &&
                !(parent instanceof CodegenParser.DoFor2Context) &&
                !(parent instanceof CodegenParser.DoForEachContext)) {
            assertion(!(parent instanceof CodegenParser.ProgramContext), "Continue used outside of a loop");
            parent = parent.getParent();
        }
        if (parent instanceof CodegenParser.DoForContext) {
            CodegenParser.DoForContext loop_ctx = (CodegenParser.DoForContext)parent;
            String incrStmt = "";
            if (loop_ctx.forexpr().incrExpr != null) {
                incrStmt = loop_ctx.forexpr().incrExpr.accept(this);
                return simpleStatement(incrStmt) + simpleStatement("continue");
            }
        } else if (parent instanceof CodegenParser.DoFor2Context) {
            CodegenParser.DoFor2Context loop_ctx = (CodegenParser.DoFor2Context) parent;
            String incrStmt = "";
            if (loop_ctx.forexpr2().incrExpr != null) {
                incrStmt = loop_ctx.forexpr2().incrExpr.accept(this);
                return simpleStatement(incrStmt) + simpleStatement("continue");
            }
        }
        return simpleStatement("continue");
    }

    // 'Switch:' expr NL caseClause+ defaultClause? 'EndSwitch' NL     # Switch
    @Override public String visitSwitch(CodegenParser.SwitchContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        newScope("Switch", ctx.expr().getText());
        String switchExpr = ctx.expr().accept(this);
        TypeData switchType = getNodeType(ctx.expr());
        if (!hasSwitchOnStrings && switchType.isStringType()) {
            return convertSwitchToIfElse(ctx, "==");
        }
        result.append(indent + "switch " + switchExpr + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.CaseClauseContext s : ctx.caseClause()) {
            result.append(s.accept(this));
        }
        if (ctx.defaultClause() != null) 
            result.append(ctx.defaultClause().accept(this));
        else if (!switchType.isEnumType()) {
            result.append(indent);
            result.append("default:\n");
            incrIndentLevel();
            result.append(simpleStatement("break"));
            decrIndentLevel();
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    // 'Case:' expr (',' expr)* NL stat+ ;
    @Override public String visitCaseClause(CodegenParser.CaseClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "case ");
        result.append(String.join(", ", ctx.expr().stream().map(e -> {return e.accept(this);}).collect(Collectors.toList())));
        result.append(":\n");
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        return result.toString();
    }

    @Override public String visitDefaultClause(CodegenParser.DefaultClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "default:\n");
        incrIndentLevel();
        result.append(visitChildren(ctx));
        decrIndentLevel();
        return result.toString();
    }

    // 'BeginTry:' NL finallyClause? stat+ catchClause+ 'EndTry' NL
    @Override public String visitTryCatch(CodegenParser.TryCatchContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "do ");
        appendBlockBegin(result);
        incrIndentLevel();
        if (ctx.finallyClause() != null) result.append(ctx.finallyClause().accept(this));
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        for (CodegenParser.CatchClauseContext s : ctx.catchClause()) {
            result.append(s.accept(this));
        }
        if (ctx.catchClause().stream().noneMatch(c -> c.catchAll != null)) {
            // Swift requires do/catch to be exhaustive unless the enclosing function throws.
            // Other errors propagate (throwing function) or stop the program, as an uncaught
            // exception would in the other languages.
            result.append(indent + blockClose + " catch ");
            appendBlockBegin(result);
            incrIndentLevel();
            if (enclosingFunctionThrows(ctx))
                result.append(indent + "throw error\n");
            else
                result.append(indent + "fatalError(\"Unhandled error: \\(error)\")\n");
            decrIndentLevel();
        }
        appendBlockEnd(result);
        return result.toString();
        
    }

    /** True if ctx is inside a function declared with a throws clause. */
    private boolean enclosingFunctionThrows(org.antlr.v4.runtime.ParserRuleContext ctx) {
        for (org.antlr.v4.runtime.ParserRuleContext p = ctx.getParent(); p != null; p = p.getParent()) {
            if (p instanceof CodegenParser.SharedFunctionDefContext)
                return hasFunctionDefThrows && ((CodegenParser.SharedFunctionDefContext) p).exceptionTypes != null;
        }
        return false;
    }

    // 'BeginCatch:' ((SCALAR ID)|'...') NL stat+ ;
    @Override public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        setCurrentContext(ctx);
        TypeData type = new TypeData("basic_exception", this);
        String id = ctx.newID() == null ? "ex" : ctx.newID().getText();
        StringBuilder result = new StringBuilder();
        if (ctx.scalarType() != null) {
            ctx.scalarType().accept(this);
            type = getNodeType(ctx.scalarType());
        } else if (ctx.userType() != null) {
            ctx.userType().accept(this);
            type = getNodeType(ctx.userType());
        }
        newScope("Catch", type.getGenericTypeName());
        SymbolInfo info = addLocalSymbol(type, id, false, null, SymbolStyle.LocalVariable);
        result.append(indent + blockClose + " catch ");
        if (ctx.catchAll == null) {
            result.append("let ").append(info.getStyledName()).append(" as ").append(type.getActualTypeName()).append(" ");
        } else if (ctx.newID() != null) {
            result.append("let ").append(info.getStyledName()).append(" ");
        }
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        deleteScope();
        return result.toString();
    }

    @Override public String visitFinallyClause(CodegenParser.FinallyClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "defer ");
        appendBlockBegin(result);
        newScope("Finally", "");
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override public String visitCanThrow(CodegenParser.CanThrowContext ctx) {
        setCurrentContext(ctx);
        return simpleStatement("try " + visitChildren(ctx));
    }

    @Override public String visitThrow(CodegenParser.ThrowContext ctx) {
        requires.add(UTILS_IMPORT);
        return super.visitThrow(ctx);
    }

    @Override public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("assert(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override public String visitInvariant(CodegenParser.InvariantContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("assert(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override public String visitPrecondition(CodegenParser.PreconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("assert(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override public String visitPostcondition(CodegenParser.PostconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("assert(" + expr + ", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitVariable(CodegenParser.VariableContext ctx) {
        String result = super.visitVariable(ctx);
        if (ctx.forceUnwrap != null)
            result += "!";
        return result;
    }

    @Override
    public String visitObjectMemberAccess(CodegenParser.ObjectMemberAccessContext ctx) {
        String result = super.visitObjectMemberAccess(ctx);
        if (ctx.forceUnwrap != null)
            return (result + "!");
        return result;
    }

    @Override
    public String visitMemberAccess(CodegenParser.MemberAccessContext ctx) {
        String result = super.visitMemberAccess(ctx);
        if (ctx.forceUnwrap != null)
            return (result + "!");
        return result;
    }

    @Override
    public String visitObjectMethodAccess(CodegenParser.ObjectMethodAccessContext ctx) {
        String result = super.visitObjectMethodAccess(ctx);
        if (ctx.isTry != null)
            return ("try " + result);
        return result;
    }

    @Override
    public String visitStaticMethodAccess(CodegenParser.StaticMethodAccessContext ctx) {
        String result = super.visitStaticMethodAccess(ctx);
        if (result.startsWith("."))
            result = result.substring(1, result.length());
        if (ctx.isTry != null)
            return ("try " + result);
        return result;
    }

    /** Byte buffer parameters of the function being generated that the function modifies, so they are passed inout. */
    private java.util.Set<String> implicitInoutParams = new java.util.HashSet<>();
    /** Global function name to positions of byte buffer parameters that are implicitly inout. */
    private final Map<String, List<Integer>> implicitInoutPositions = new HashMap<>();

    private java.util.Set<String> findMutatedBufferParams(CodegenParser.SharedFunctionDefContext ctx) {
        java.util.Set<String> result = new java.util.HashSet<>();
        if (ctx.argDeclList() == null) return result;
        for (CodegenParser.ArgDeclClauseContext c : ctx.argDeclList().argDeclClause()) {
            if (c.isInOut != null || !c.anyType().getText().contains("byte_buffer")) continue;
            String name = c.newID().getText();
            for (CodegenParser.StatContext st : ctx.stat()) {
                if (mutatesBuffer(st, name)) { result.add(name); break; }
            }
        }
        return result;
    }

    private boolean mutatesBuffer(org.antlr.v4.runtime.tree.ParseTree node, String name) {
        if (node instanceof CodegenParser.FunctionCallContext) {
            CodegenParser.FunctionCallContext fc = (CodegenParser.FunctionCallContext) node;
            String id = fc.existingID().getText();
            List<CodegenParser.ExprContext> args = fc.expr0List().expr();
            if (id.equals("buffer_set") && !args.isEmpty() && args.get(0).getText().equals(name)) return true;
            List<Integer> positions = implicitInoutPositions.get(id);
            if (positions != null)
                for (int pos : positions)
                    if (pos < args.size() && args.get(pos).getText().equals(name)) return true;
        }
        for (int i = 0; i < node.getChildCount(); ++i)
            if (mutatesBuffer(node.getChild(i), name)) return true;
        return false;
    }

    @Override
    protected void adjustFunctionArgs(CodegenParser.FunctionCallContext ctx, List<CodegenParser.ExprContext> exprs, List<String> allArgs) {
        List<Integer> positions = implicitInoutPositions.get(ctx.existingID().getText());
        if (positions == null) return;
        for (int pos : positions)
            if (pos < allArgs.size() && !allArgs.get(pos).startsWith("&"))
                allArgs.set(pos, "&" + allArgs.get(pos));
    }

    /** Names of global functions declared with a throws clause. */
    private final java.util.Set<String> throwingFunctions = new java.util.HashSet<>();

    @Override public String visitFunctionCall(CodegenParser.FunctionCallContext ctx) {
        String result = super.visitFunctionCall(ctx);
        if (ctx.isTry != null)
            return("try " + result);
        // Swift requires 'try' on every call to a throwing function, even if the program omitted CanThrow
        if (throwingFunctions.contains(ctx.existingID().getText()) && !hasTryAncestor(ctx))
            return("try " + result);
        return result;
    }

    private boolean hasTryAncestor(org.antlr.v4.runtime.ParserRuleContext ctx) {
        for (org.antlr.v4.runtime.RuleContext p = ctx.getParent(); p != null; p = p.getParent()) {
            if (p instanceof CodegenParser.CanThrowContext) return true;
            if (p instanceof CodegenParser.StatContext) return false;
        }
        return false;
    }

    @Override public String visitListSubscript(CodegenParser.ListSubscriptContext ctx) {
        String result = super.visitListSubscript(ctx);
        if (ctx.forceUnwrap != null)
            result += "!";
        return result; 
    }

    @Override public String visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx) {
        String result = super.visitListSubscriptRValue(ctx);
        return result + (ctx.forceUnwrap != null ? "!" : "");
    }

    @Override public String visitListSubscriptLValue(CodegenParser.ListSubscriptLValueContext ctx) {
        String result = super.visitListSubscriptLValue(ctx);
        if (ctx.forceUnwrap != null)
            result += "!";
        return result;
    }

    @Override public String visitMapLookup(CodegenParser.MapLookupContext ctx) {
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
        // Swift dictionary subscripts are optional; unwrap when the program didn't.
        result.append("!");
        return result.toString();
    }

    @Override public String visitMapLookupLValue(CodegenParser.MapLookupLValueContext ctx) {
        setCurrentContext(ctx);
        String map = ctx.lvalue().accept(this);
        TypeData maptype = getNodeType(ctx.lvalue());
        if (maptype != null) {
            setNodeType(ctx, maptype.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(map);
        result.append('[');
        result.append(ctx.expr().accept(this));
        result.append(']');
        if (ctx.forceUnwrap != null)
            result.append("!");
        return result.toString();
    }

    @Override public String visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx) {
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
        result.append('[');
        result.append(ctx.expr(1).accept(this));
        result.append(']');
        // Swift dictionary subscripts are optional; unwrap when the program didn't.
        result.append("!");
        return result.toString();
    }

    @Override public String visitTupleSubscript(CodegenParser.TupleSubscriptContext ctx) {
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
        result.append(decorateMember(name));
        result.append(".");
        result.append(which - 1);
        if (ctx.forceUnwrap != null)
            result.append("!");
        return result.toString();
    }

    @Override public String visitTupleSubscriptRValue(CodegenParser.TupleSubscriptRValueContext ctx) {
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
        result.append(tuple);
        result.append(".");
        result.append(which - 1);
        if (ctx.forceUnwrap != null)
            result.append("!");
        return result.toString();
    }

    @Override public String visitMapItem(CodegenParser.MapItemContext ctx) {
        setCurrentContext(ctx);
        return ctx.expr(0).accept(this) + ": " + ctx.expr(1).accept(this);
    }

//////////////////////////////////////////////////////////////////////////////
// Assignment Expression Rules
//////////////////////////////////////////////////////////////////////////////
    @Override
    public String visitStringCast(CodegenParser.StringCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, stringType);
        String expr = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        if (type.isStringType()) {
            return expr;
        } else {
            return super.visitStringCast(ctx);
        }
    }

    @Override public String visitAssignExpr(CodegenParser.AssignExprContext ctx) {
        setCurrentContext(ctx);
        String op = ctx.getChild(1).getText();
        String op1 = "";
        if (ctx.lvalue() != null) op1 = ctx.lvalue().accept(this);
        // Compound assignment reads the existing dictionary entry, which Swift returns as an optional
        if (!op.equals("=") && ctx.lvalue() instanceof CodegenParser.MapLookupLValueContext
                && ((CodegenParser.MapLookupLValueContext) ctx.lvalue()).forceUnwrap == null)
            op1 += "!";
        setNodeType(ctx, getNodeType(ctx.lvalue()));
        String op2 = ctx.expr().accept(this);
        if (!op.equals("&&&=") && !op.startsWith(">>") && !op.startsWith("<<"))
            op2 = byteConv(op2, getNodeType(ctx.expr()), getNodeType(ctx.lvalue()));
/*        if (getNodeType(ctx).isCharType() && getNodeType(ctx.expr()).isCharType() &&
            op2.charAt(0) != '\"') {
            op2 = "String(" + op2 + ")";
        }
*/
        StringBuilder result = new StringBuilder();
        if (op.equals("&&&=")) {    // String append
            fatal(!getNodeType(ctx.lvalue()).isStringType(), "String append not on string type");
            if (getNodeType(ctx.expr()).isCharType()) op2 = "String(" + op2 + ")";
            result.append(op1);
            result.append(' ');
            result.append("+=");
            result.append(' ');
            result.append(op2);
        } else if (op.charAt(0) == '>') {
            if (op.equals(">>>=")) {
                op = ">>";
                result.append(op1);
                result.append(" = " + getNodeType(ctx).getActualTypeName() + "(UInt32(bitPattern: Int32(");
                result.append(op1);
                result.append(")) ");
                result.append(op);
                result.append(' ');
                result.append(op2);
                result.append(')');
            } else if (op.equals(">>=")) {
                op = ">>=";
                result.append(op1);
                result.append(' ');
                result.append(op);
                result.append(' ');
                result.append(op2);
            }
        } else {
            result.append(op1);
            result.append(' ');
            result.append(op);
            result.append(' ');
            result.append(op2);
        }
        return result.toString();
    }

//////////////////////////////////////////////////////////////////////////////
// Expression Rules
//////////////////////////////////////////////////////////////////////////////
    
    @Override public String visitFormat(CodegenParser.FormatContext ctx) {
        requires.add(UTILS_IMPORT);
        setNodeType(ctx, "<string>");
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

    @Override public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        TypeData type = getNodeType(ctx);
        return type.getActualTypeName() + "(truncatingIfNeeded: " + ctx.expr().accept(this) + ")";
    }

    @Override public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        TypeData type = getNodeType(ctx);
        return type.getActualTypeName() + "(truncatingIfNeeded: " + ctx.expr().accept(this) + ")";
    }

    @Override public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String type = getNodeType(ctx).getActualTypeName();
        String expr = ctx.expr().accept(this);
        if (getNodeType(ctx.expr()).isDoubleType())
            return type + "(" + expr + ")";
        else
            return type + "(truncatingIfNeeded: " + expr + ")";
    }

    @Override public String visitListSize(CodegenParser.ListSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return decorateMember(ctx.variable().accept(this)) + ".count";
    }

    @Override public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return decorateMember(ctx.variable().accept(this)) + ".count";
    }
    
    // Mapkeys as loop iterator
    @Override public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        setCurrentContext(ctx);
        String map = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return map + ".keys";
    }
    
    @Override public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String map = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return "Array(" + map + ".keys)";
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
            if (!opType1.isDoubleType()) op1 = "Double(" + op1 + ")";
            if (!opType2.isDoubleType()) op2 = "Double(" + op2 + ")";
            setNodeType(ctx, "<double>");
        } else if (opType1.isInt64Type() || opType2.isInt64Type()) {
            if (!opType2.isInt32Type()) op2 = "Int32(" + op2 + ")";
            setNodeType(ctx, "<long>");
            operator = "Utils.lpow";
            requires.add(UTILS_IMPORT);
        } else {
            if (!opType2.isInt32Type()) op2 = "Int32(" + op2 + ")";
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

    //////////////////////////////////////////////////////////////////////////
    // Swift won't mix UInt8 (byte) with other integer types, so convert explicitly
    //////////////////////////////////////////////////////////////////////////
    private static boolean isNumericLiteral(String s) {
        return s.matches("-?(0x[0-9A-Fa-f_]+|[0-9_]+)");
    }

    private static int intRank(TypeData t) {
        if (t == null || !t.isIntegerType()) return 0;
        switch (t.getActualTypeName().replaceAll("[?!]+$", "")) {
            case "UInt8": return 1;
            case "Int16": return 2;
            case "Int32": return 3;
            case "Int": return 4;
            case "Int64": return 5;
            default: return 0;
        }
    }

    /** Unwrap an optional number that the program used without a force unwrap (e.g. after a loop test against EOF). */
    private String unwrapOptionalNumber(String expr, TypeData t) {
        if (t != null && (t.isOptionalType() || t.getActualTypeName().endsWith("?")) && t.isNumberType() && !expr.endsWith("!") && !expr.equals("nil") && !isNumericLiteral(expr))
            return expr + "!";
        return expr;
    }

    /** Convert an integer expression to the Swift type of the destination (used for assignment). */
    private String byteConv(String expr, TypeData from, TypeData to) {
        expr = unwrapOptionalNumber(expr, from);
        if (intRank(from) == 0 || intRank(to) == 0) return expr;
        if (from.getActualTypeName().replaceAll("[?!]+$", "").equals(to.getActualTypeName().replaceAll("[?!]+$", ""))) return expr;
        if (isNumericLiteral(expr)) return expr;
        if (expr.startsWith(to.getActualTypeName() + "(") && expr.endsWith(")")) return expr;   // already converted
        if (to.isInt8Type())
            return to.getActualTypeName() + "(truncatingIfNeeded: " + expr + ")";
        return to.getActualTypeName() + "(" + expr + ")";
    }

    /** Swift (unlike C) does not promote small integers, so mixed operands are converted explicitly. */
    private String binaryIntegerOp(CodegenParser.ExprContext l, CodegenParser.ExprContext r, org.antlr.v4.runtime.ParserRuleContext ctx, String op, String what) {
        setCurrentContext(ctx);
        String op1 = l.accept(this);
        String op2 = r.accept(this);
        TypeData t1 = getNodeType(l);
        TypeData t2 = getNodeType(r);
        precondition(t1.isNumberType() && t2.isNumberType(), what + " operands must be numbers not " + t1 + " and " + t2);
        op1 = unwrapOptionalNumber(op1, t1);
        op2 = unwrapOptionalNumber(op2, t2);
        int r1 = intRank(t1), r2 = intRank(t2);
        boolean lit1 = isNumericLiteral(op1), lit2 = isNumericLiteral(op2);
        TypeData resultType = null;
        if (r1 > 0 && r2 > 0 && r1 != r2 && !lit1 && !lit2
                && (r1 <= 2 || r2 <= 2)) {
            TypeData target = r1 >= r2 ? t1 : t2;
            if (intRank(target) <= 2) target = new TypeData("<int32>", this);
            if (r1 != intRank(target)) op1 = target.getActualTypeName() + "(" + op1 + ")";
            if (r2 != intRank(target)) op2 = target.getActualTypeName() + "(" + op2 + ")";
            resultType = target;
        } else if (r1 > 0 && r1 == r2) {
            resultType = t1;
        } else if (r1 > 0 && lit2 && !lit1) {
            resultType = t1;
        } else if (r2 > 0 && lit1 && !lit2) {
            resultType = t2;
        }
        if (resultType != null) {
            // The operands were unwrapped, so the result is never optional
            String[] names = { "", "<byte>", "<int16>", "<int32>", "<int>", "<int64>" };
            setNodeType(ctx, new TypeData(names[intRank(resultType)], this));
        }
        else setNodeType(ctx, t1, t2);
        // Java, C++ and the other languages wrap on 64-bit overflow (hashes, random number generators); Swift would trap
        if (getNodeType(ctx).isInt64Type() && (op.equals("+") || op.equals("-") || op.equals("*"))) op = "&" + op;
        return op1 + " " + op + " " + op2;
    }

    @Override public String visitAddOps(CodegenParser.AddOpsContext ctx) {
        return binaryIntegerOp(ctx.expr(0), ctx.expr(1), ctx, ctx.getChild(1).getText(), "Addition/Subtraction");
    }

    @Override public String visitBitwiseAnd(CodegenParser.BitwiseAndContext ctx) {
        return binaryIntegerOp(ctx.expr(0), ctx.expr(1), ctx, "&", "Bitwise AND");
    }

    @Override public String visitBitwiseOr(CodegenParser.BitwiseOrContext ctx) {
        return binaryIntegerOp(ctx.expr(0), ctx.expr(1), ctx, "|", "Bitwise OR");
    }

    @Override public String visitBitwiseXor(CodegenParser.BitwiseXorContext ctx) {
        return binaryIntegerOp(ctx.expr(0), ctx.expr(1), ctx, "^", "Bitwise XOR");
    }

    @Override public String visitComparisonOps(CodegenParser.ComparisonOpsContext ctx) {
        String result = binaryIntegerOp(ctx.expr(0), ctx.expr(1), ctx, ctx.getChild(1).getText(), "Comparison");
        setNodeType(ctx, "<bool>");
        return result;
    }

    @Override public String visitMultOps(CodegenParser.MultOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        String op = ctx.getChild(1).getText();
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Multiplication/Division/Mod operands must be numbers not " + opType1 + " and " + opType2);

        StringBuilder result = new StringBuilder();
        if (op.equals("//")) {
            result.append("Int(");
            result.append(op1);
            result.append(" / ");
            result.append(op2);
            result.append(")");
            setNodeType(ctx, "<int>");
        } else if (op.equals("/")) {
            if (!opType1.isDoubleType()) op1 = "Double(" + op1 + ")";
            if (!opType2.isDoubleType()) op2 = "Double(" + op2 + ")";
            result.append(op1);
            result.append(" / ");
            result.append(op2);
            setNodeType(ctx, "<double>");
        } else {
            setNodeType(ctx, opType1, opType2);
            result.append(op1);
            result.append(' ');
            result.append(op.equals("*") && getNodeType(ctx).isInt64Type() ? "&*" : op);
            result.append(' ');
            result.append(op2);
        }
        return result.toString();
    }

    @Override
    public String concatExprArrayAsString(List<ExprContext> expr) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < expr.size(); ++i) {
        	String s = expr.get(i).accept(this);
            TypeData type = getNodeType(expr.get(i));
            if (type.isNumberType() || type.isBooleanType() || type.isCharType())
                s = "String(" + s + ")";
            if (i != 0)
            	result.append(" + ");
            result.append(s);
        }
        return result.toString();
    }

    @Override public String visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        String op = ctx.getChild(1).getText();
        op1 = unwrapOptionalNumber(op1, opType1);
        if (intRank(opType1) > 0 && intRank(opType1) <= 2) {
            // Shifting a UInt8 or Int16 in Swift discards the bits shifted out; promote like C does
            op1 = "Int32(" + op1 + ")";
            opType1 = new TypeData("<int32>", this);
        }

        StringBuilder result = new StringBuilder();
        // Native swift right shift is unsigned (logical) for unsigned, arithmetic for signed
        if (op.equals(">>>")) {
            op = ">>";
            result.append(opType1.getActualTypeName() + "(UInt32(bitPattern: Int32(truncatingIfNeeded: ");
            result.append(op1);
            result.append(")) ");
            result.append(op);
            result.append(' ');
            result.append(op2);
            result.append(')');
        } else {
            result.append(op1);
            result.append(' ');
            result.append(op);
            result.append(' ');
            result.append(op2);
        }
        
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1);

        return result.toString();
    }

//////////////////////////////////////////////////////////////////////////////
//Lexer Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitFloat(CodegenParser.FloatContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        String result = ctx.FLOAT().getText();
        if (result.endsWith(".")) result += "0";
        result = result.replaceAll(",", "");
        return result;
    }

    @Override
    public String visitInteger(CodegenParser.IntegerContext ctx) {
        String result = super.visitInteger(ctx);
        if (result.endsWith("L"))
            result = result.substring(0, result.length() - 1);
        return result;
    }

    @Override
    public String processEscapes(String s) {
        // Replace printf() newline \N with regular newline
        return s.replaceAll("\\\\N", "\\\\n");
    }
    
    @Override public String visitChar(CodegenParser.CharContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String s = processEscapes(ctx.CHAR().getText());
        int len = s.length();
        String result = s.substring(1, len - 1);
        result = result.toString().replaceAll("\\\\'", "'");
        result = result.replaceAll("\"", "\\\\\"");
        return '"' + result + '"';
    }

    @Override public String visitRegex(CodegenParser.RegexContext ctx) {
        setCurrentContext(ctx);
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
        regex = "##\"" + regex + "\"##";
        StringBuilder result = new StringBuilder("NSRegularExpression(");
        if (isCaseInsensitive) {
//            result.append("pattern: ");
            result.append(regex);
            result.append(", options: [.caseInsensitive]");
        } else {
            result.append(regex);
        }
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitScalarType(CodegenParser.ScalarTypeContext ctx) {
        String actualType = super.visitScalarType(ctx);
        String genericType = getNodeType(ctx).getGenericTypeName();
        if (ctx.isOptional != null) actualType += '?';
        if (ctx.isImplicit != null) actualType += '!';
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitListType(CodegenParser.ListTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("[");
        result.append(convertToWrappers(actualType));
        result.append("]");
        actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        if (ctx.isOptional != null) result.append('?');
        if (ctx.isImplicit != null) result.append('!');
        return result.toString();
    }

    @Override
    public String visitMapType(CodegenParser.MapTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType1 = ctx.scalarType().accept(this);
        String actualType2 = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("[");
        result.append(convertToWrappers(actualType1));
        result.append(": ");
        result.append(convertToWrappers(actualType2));
        result.append("]");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        if (ctx.isOptional != null) result.append('?');
        if (ctx.isImplicit != null) result.append('!');
        return result.toString();
    }

    @Override
    public String visitTupleType(CodegenParser.TupleTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        StringBuilder result = new StringBuilder();
        result.append("(");
        boolean first = true;
        for (CodegenParser.AnyTypeContext x : ctx.anyType()) {
            if (!first) result.append(", ");
            result.append(convertToWrappers(x.accept(this)));
            first = false;
        }
        result.append(")");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        if (ctx.isOptional != null) result.append('?');
        if (ctx.isImplicit != null) result.append('!');
        return result.toString();
    }

    @Override
    public String visitUserType(CodegenParser.UserTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = "≤" + ctx.existingID().getText() + "≥";
        String actualType = getLanguageSpecificTypeName(genericType);
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        if (ctx.isOptional != null) actualType += '?';
        if (ctx.isImplicit != null) actualType += '!';
        return actualType;
    }

    public static void main(String[] args) throws Exception {
        CodegenSwiftVisitor visitor = new CodegenSwiftVisitor();
        genericMain(args, visitor);
    }
}
