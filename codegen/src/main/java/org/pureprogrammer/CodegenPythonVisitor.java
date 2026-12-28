package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.Vector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenPythonVisitor extends CodegenGenericLanguageVisitor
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

    public CodegenPythonVisitor() {
        language = "py";
        hasAuto = false;
        hasSwitchOnStrings = true;
        hasFunctionDefThrows = false;
        supportsInoutScalars = false;
        hasFunctionDefNoExcept = false;
        hasNoAccess = true;
        useFullyQualifiedMemberAccess = true;
        alwaysPrefixThis = true;
        alwaysPrefixStaticClass = true;
        setPragma("language", language);
        info(true, "Language: " + language);

        singleLineComment = "#";
        blockCommentPrefix = "#";
        blockCommentLine = "#";
        blockCommentSuffix = "#";
        blockCommentFill = "#";
        blockBegin = ":\n";
        blockEnd = "";
        blockClose = "";
        statementEnd = "\n";

        actualTypes = Stream.of(new Object[][] { 
            { "void", ""}, 
            { "bool", "" }, 
            { "byte", "" },
            { "byte_buffer", "" },
            { "char", "" },
            { "short", "" }, 
            { "int16", "" }, 
            { "int", "" }, 
            { "uint", "" }, 
            { "int32", "" }, 
            { "long", "" }, 
            { "int64", "" }, 
            { "double", "" }, 
            { "char*", "" }, 
            { "string", "" }, 
            { "getbyte_t", "" }, 
            { "codepoint_t", "" }, 
            { "basic_exception", "Exception" },
            { "runtime_exception", "RuntimeError" },
            { "number_format_exception", "ValueError" },
            { "invalid_argument_exception", "InvalidArgumentError" },
            { "io_exception", "OSError" },
            { "regex", "" },
            { "filehandle", "" },
            { "ifilehandle", "" },
            { "ofilehandle", "" },
            { "ifilehandleBinary", "" },
            { "ofilehandleBinary", "" },
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));
        
        literals = Stream.of(new Object[][] {
            { "NULL", "None" },
            { "STDIN", "sys.stdin" },
            { "STDOUT", "sys.stdout" },
            { "STDERR", "sys.stderr" },
            { "EOF", "None" },
            { "ARGC", "(len(sys.argv) - 1) -> <int>" },
            { "PROGRAM_NAME", "sys.argv[0] -> <string>" },
            { "TRUE", "True" },
            { "FALSE", "False" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        operandConversions = Stream.of(new Object[][] {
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
            { "!", "not "},
            { "||", "or"},
            { "&&", "and"},
            { "~", "~"},
            { "&", ""}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        UTILS_IMPORT = "import Utils";
        stdRequires = Stream.of(new Object[][] { 
            { "Utils.", UTILS_IMPORT}, 
            { "math.", "import math"},
            { "subprocess.", "import subprocess"},
            { "sys.", "import sys"}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        varReplacements = Stream.of(new Object[][] { 
            {"this", "self"},
            {"this_", "self"}            // Optional this
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        // Can be UpperCamelCase, lowerCamelCase, SCREAMING_SNAKE_CASE, snake_case
        codeStyles = Utils.map(new Object[][] {
                {"_P", "snake_case"},                   // Package, Module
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
                {"_T", "UpperCamelCase"},               // Type Parameters
        });

        backtickStringFormat = new MessageFormat("subprocess.run(\"{0}\".split(), stdout=subprocess.PIPE).stdout.decode(''utf-8'')");
    }        
    
    @Override
    protected String preamble() {
        StringBuilder result = new StringBuilder();
        result.append("#!/usr/bin/env python3;\n");
        return result.toString();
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
        final String CONST = "";
        final String GLOBAL = "";
        final String LOCAL = "";
        debug(true, "isClassDefScope() " + isClassDefScope());
        SymbolInfo info = addLocalSymbol(type, name, isStatic, accessLevel, style);
        if (type.isScalarType() || type.isUserType()) {
            if (isClassDefScope()) {
                if (isStatic) {
                    result.append(info.getStyledName());
                } else {
                    return "";
                }
            } else if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            if (initializerList != null)
                precondition(true, "Scalars/UserTypes can't be initialized with a list");
            else if (singleInitializer != null)
                result.append(" = " + singleInitializer);
        } else if (type.isListType()) {
            if (isClassDefScope()) {
                if (isStatic) {
                    result.append(info.getStyledName());
                } else {
                    return "";
                }
            } else if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            if (initializerList != null) {
               result.append(" = [");
               result.append(initializerList);
               result.append("]");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer);
            }
        } else if (type.isMapType()) {
            if (isClassDefScope()) {
                if (isStatic) {
                    result.append(info.getStyledName());
                } else {
                    return "";
                }
            } else if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            if (initializerList != null) {
               // TODO fix so init list is list of 2 element list { {a,b}, {c,d},...
               result.append(" = {");
               result.append(initializerList);
               result.append("\n" + indent);
               result.append("}");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
        } else if (type.isTupleType()) {
            if (isClassDefScope()) {
                if (isStatic) {
                    result.append(info.getStyledName());
                } else {
                    return "";
                }
            } else if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            if (initializerList != null) {
               result.append(" = (");
               result.append(initializerList);
               result.append(")");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
        } else if (type.isVoid()) {
            result.append(info.getStyledName());
        }
        if (type.isCharType()) type = stringType;
        return result.toString();
    }

    @Override public String visitScalarDecl(CodegenParser.ScalarDeclContext ctx) {
        setCurrentContext(ctx);
        scalarInitType = new TypeData(ctx.scalarType(), this);
        scalarInitIsStatic = isGlobalScope() || ctx.isStatic != null;
        scalarInitIsConst = ctx.isFinal != null;
        scalarInitIsMember = isClassDefScope();
        Vector<String> vars = new Vector<String>();
        Vector<String> values = new Vector<String>();
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            String name = ctx.scalarInit(i).newID().getText();
            SymbolInfo info = addLocalSymbol(scalarInitType, name, scalarInitIsStatic, null,
                    ctx.isFinal != null ? SymbolStyle.Constant : scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
            if (ctx.scalarInit(i).expr() != null) {
                vars.add(info.getStyledName());
                values.add(ctx.scalarInit(i).expr().accept(this));
            }
        }
        if (vars.size() == 0) return "";
        StringBuilder result = new StringBuilder();
        result.append(String.join(", ", vars));
        result.append(" = ");
        result.append(String.join(", ", values));
        scalarInitType = null;
        if (isClassDefScope() && ctx.isStatic == null) return "";
        return result.toString();
    }

   @Override public String visitListDecl(CodegenParser.ListDeclContext ctx) {
        if (ctx.exprList() == null) {
            StringBuilder result = new StringBuilder();
            boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
            ctx.listType().accept(this);
            result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.listType()),
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                    false, false, ctx.isFinal != null, isStatic, false, null, "[]"));
            return result.toString();
        } else return super.visitListDecl(ctx);
    }

    @Override public String visitListDecl3(CodegenParser.ListDecl3Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        String size = ctx.expr().accept(this);
        String init = size.equals("0") ? "[]" : "[None] * " + size;
        ctx.listType().accept(this);
        result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.listType()),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, null, init));
        return result.toString();
    }

    @Override public String visitMapDecl(CodegenParser.MapDeclContext ctx) {
        if (ctx.mapExprList() == null) {
            StringBuilder result = new StringBuilder();
            boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
            ctx.mapType().accept(this);
            result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.mapType()),
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                    false, false, ctx.isFinal != null, isStatic, false, null, "{}"));
            return result.toString();
        } else return super.visitMapDecl(ctx);
    }

    @Override public String visitTupleDecl(CodegenParser.TupleDeclContext ctx) {
        if (ctx.exprList() == null) {
            boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
            ctx.tupleType().accept(this);
            String ignore = composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.tupleType()),
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                    false, false, ctx.isFinal != null, isStatic, false, null, null);
            return "";
        } else return super.visitTupleDecl(ctx);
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

    @Override public String visitUserTypeDecl(CodegenParser.UserTypeDeclContext ctx) {
        setCurrentContext(ctx);
        scalarInitType = new TypeData(ctx.userType(), this);
        Vector<String> vars = new Vector<String>();
        Vector<String> values = new Vector<String>();
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            String name = ctx.scalarInit(i).newID().getText();
            SymbolInfo info = addLocalSymbol(scalarInitType, name, ctx.isStatic != null, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
            if (ctx.scalarInit(i).expr() != null) {
                vars.add(info.getStyledName());
                values.add(ctx.scalarInit(i).expr().accept(this));
            }
        }
        if (vars.size() == 0) return "";
        StringBuilder result = new StringBuilder();
        result.append(String.join(", ", vars));
        result.append(" = ");
        result.append(String.join(", ", values));
        scalarInitType = null;
        if (isClassDefScope() && ctx.isStatic == null) return "";
        return result.toString();
    }

    @Override public String visitProgram(CodegenParser.ProgramContext ctx) {
        if (pragmaDefined(USE_UTILS_PRAGMA))
            requires.add(UTILS_IMPORT);
        info(true, "Creating program: " + ctx.ID().getText());
        setCurrentContext(ctx);
        newScope(GLOBAL_SCOPE_NAME);
        String namespacesHere = "<<<<NAMESPACES_HERE>>>>";      // TODO Use for package statement
        String requiresHere = "<<<<REQUIRES_HERE>>>>";
        StringBuilder result = new StringBuilder();
        result.append(requiresHere + "\n\n");
        result.append(namespacesHere + "\n\n");
        result.append(visitChildren(ctx));

        String program = result.toString();
        checkForStdRequires(program);
        String[] uniqueRequires = new TreeSet<String>(requires).toArray(new String[0]);
        String[] uniqueNamespaces = new TreeSet<String>(namespaces).toArray(new String[0]);
        return program.replaceFirst(requiresHere, String.join("\n", uniqueRequires))
                .replaceFirst(namespacesHere, String.join("\n", uniqueNamespaces));
    }

    // True if a block body has only blank lines and comments, which Python does not accept as a block
    private static boolean hasNoCode(String body) {
        for (String line : body.split("\n")) {
            String t = line.trim();
            if (!t.isEmpty() && !t.startsWith("#")) return false;
        }
        return true;
    }

    // Python builtins and modules used by generated code; a variable with one of these names would shadow it
    private static final java.util.Set<String> PYTHON_SHADOWED = new java.util.HashSet<>(java.util.Arrays.asList(
        "len", "str", "int", "float", "bool", "ord", "chr", "range", "print", "min", "max", "abs", "sum",
        "list", "dict", "set", "tuple", "map", "sorted", "reversed", "round", "open", "type", "input",
        "format", "iter", "next", "any", "all", "pow", "divmod", "bytes", "bytearray", "isinstance",
        "enumerate", "zip", "filter", "id", "math", "sys", "os", "re", "random", "time", "Utils", "numpy"));

    @Override public String applyCodeStyle(String id, SymbolStyle style) {
        String styled = super.applyCodeStyle(id, style);
        if ((style == SymbolStyle.LocalVariable || style == SymbolStyle.FunctionArgument) && PYTHON_SHADOWED.contains(styled)) {
            return styled + "_";
        }
        return styled;
    }

    @Override public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = applyCodeStyle(ctx.newID().getText(), SymbolStyle.FunctionArgument);
        setNodeType(ctx, type);
        fatal(ctx.isInOut != null && type.isScalarType() && !type.isByteBufferType() && !supportsInoutScalars,
            "'inout' parameter " + name + " is a scalar. " + language + " can't pass numbers, strings or booleans by reference. Return the new value instead.");
        return name;
    }

    // 'BeginFunction:' returnType ID '(' argDeclClause? (',' (argDeclClause | '...'))* ')' NL stat+ 'EndFunction' # FunctionDef
    @Override public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String returnType = ctx.returnType().getText();
        String name = ctx.newID().accept(this);
        boolean isStatic = ctx.isStatic != null;
        SymbolInfo info = addLocalSymbol(returnType, name, isStatic, accessLevel, SymbolStyle.Function);
        String actualName = info.getStyledName();
        result.append(indent);
        result.append("def ");
        boolean isConstructor = isClassDefScope() && CONSTRUCTOR_NAME.equals(name);
        result.append(isConstructor ? "__init__" : actualName);
        result.append("(");
        if (isClassDefScope() && !isStatic) {
            result.append("self");
            if (ctx.argDeclList().argDeclClause().size() > 0) result.append(", ");
        }
        if (ctx.argDeclList() != null) {
            result.append(String.join(", ", ctx.argDeclList().argDeclClause().stream().map(e -> e.accept(this)).collect(Collectors.toList())));
        }
        if (ctx.argDeclList().vararg != null)
            result.append(", ...");
        result.append(") ");

        newScope(FUNCTION_DEF_SCOPE_TYPE, name);
        appendBlockBegin(result);
        if (ctx.argDeclList() != null) {
            for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                addLocalSymbol(getNodeType(decl), decl.newID().getText(), false, null, SymbolStyle.FunctionArgument);
            }
        }
        incrIndentLevel();
        // A derived class constructor calls the base class constructor first
        if (isConstructor && getScope(1).superclass != null && !ctx.getText().contains("super(")) {
            result.append(simpleStatement("super().__init__()"));
        }
        int bodyStart = result.length();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        // Python needs at least one statement in every block
        if (hasNoCode(result.substring(bodyStart))) {
            result.append(simpleStatement("pass"));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope(MAIN_SCOPE_TYPE, "");
        StringBuilder result = new StringBuilder();

        result.append("\n# Begin Main\n");
        result.append(visitChildren(ctx));
        return result.toString();
    }
    
    @Override public String visitExtendsClause(CodegenParser.ExtendsClauseContext ctx) {
        List<String> bases = new ArrayList<>();
        bases.add(registerSuperclass(ctx));
        CodegenParser.ImplementsClauseContext impl = ((CodegenParser.SharedClassDefContext) ctx.getParent()).implementsClause();
        if (impl != null) bases.addAll(implementsNames(impl));
        return "(" + String.join(", ", bases) + ")";
    }

    @Override public String visitImplementsClause(CodegenParser.ImplementsClauseContext ctx) {
        // Interfaces become additional base classes
        if (classHasExtends(ctx)) return "";
        return "(" + String.join(", ", implementsNames(ctx)) + ")";
    }

    @Override public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
        setCurrentContext(ctx);
        String className = ctx.newID().accept(this);
        SymbolInfo scope = newScope(CLASS_DEF_SCOPE_TYPE, className);
        addLocalSymbol("≤"+className+"≥", "this", false, "", SymbolStyle.LocalVariable);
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
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        if (ctx.existingID().getText().equals("byte_buffer")) {
            result.append("bytearray(" + ctx.expr0List().accept(this) + ")");
            setNodeType(ctx, "<" + ctx.existingID().getText() + ">");
        } else {
            result.append(ctx.existingID().accept(this));
            result.append("(");
            result.append(ctx.expr0List().accept(this));
            result.append(")");
            setNodeType(ctx, "≤" + ctx.existingID().getText() + "≥");
        }
        return result.toString();
    }

    public String visitNewList(CodegenParser.NewListContext ctx) {
        setCurrentContext(ctx);
        String result = "[" + ctx.expr0List().accept(this) + "]";
        setNodeType(ctx, ctx.listType().accept(this));
        return result;
    }

    @Override
    public String visitNewMap(CodegenParser.NewMapContext ctx) {
        setCurrentContext(ctx);
        String result;
        if (ctx.mapExprList() != null) {
            String args = ctx.mapExprList().accept(this);
            result = "{\n" + args + "}";
        } else {
            result = "{}";
        }
        setNodeType(ctx, ctx.mapType().accept(this));
        return result;
    }

//    class Color(Enum):
//        ...     RED = 1
//        ...     GREEN = 2
//        ...     BLUE = 3
    @Override public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        setCurrentContext(ctx);
        requires.add("from enum import Enum, auto");
        String enumName = ctx.newID().accept(this);
        SymbolInfo info = newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        String actualName = info.getStyledName();
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("class ");
        result.append(actualName);
        result.append("(Enum):\n");
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        boolean isFirst = true;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) result.append("\n");
            result.append(indent);
            String name = ctx.scalarInit(i).newID().accept(this);
            info = addLocalSymbol(scalarInitType, name, isEnumDefScope(), null, SymbolStyle.EnumConstant);
            result.append(info.getStyledName());
            result.append(" = ");
            if (ctx.scalarInit(i).expr() == null)
                result.append(i == 0 ? "0" : "auto()");
            else
                result.append(ctx.scalarInit(i).expr().accept(this));
            isFirst = false;
        }
        result.append("\n");
        decrIndentLevel();
        scalarInitType = null;
        deleteScope();
        return result.toString();
    }

    @Override public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("print(");
        result.append(concatExprArrayAsString(ctx.expr()));
        result.append(", end=\"\")");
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
        result.append(indent + "if (" + expr + ") ");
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
        result.append(indent + blockClose + "elif (" + expr + ") ");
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
        result.append(indent + blockClose + "else ");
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
        result.append(indent + "while (" + expr + ") ");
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
        result.append(indent + "while True ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("DoWhile", expr);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        result.append(simpleStatement(blockClose + "if not(" + expr + ") : break"));
        deleteScope();
        decrIndentLevel();
        return result.toString();
    }

    @Override public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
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
        result.append(indent + "for ");
        result.append(info.getStyledName());
        result.append(" in ");
        result.append(range);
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

    @Override public String visitRange(CodegenParser.RangeContext ctx) {
        setCurrentContext(ctx);
        char rangeType = ctx.getChild(0).getText().charAt(0);
        StringBuilder result = new StringBuilder();
        result.append(rangeType == 'F' ? "Utils.frange" : "range");
        result.append("(");
        if (rangeType == 'I') {
            String start = ctx.expr(0).accept(this);
            String stop = ctx.expr(1).accept(this);
            String incr = "1";
            if (ctx.expr().size() > 2) incr = ctx.expr(2).accept(this);
            stop += " + " + incr;
            if (ctx.expr().size() > 2)
                result.append(String.join(", ", start, stop, incr));
            else
                result.append(String.join(", ", start, stop));
        } else {
            result.append(String.join(", ", ctx.expr().stream().map(e -> e.accept(this)).collect(Collectors.toList())));
        }
        result.append(")");
        if (rangeType == 'F') {
            setNodeType(ctx, "<double>");
        } else {
            setNodeType(ctx, "<int>");
        }
        return result.toString();
    }

    @Override public String visitDoFor(CodegenParser.DoForContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.forexpr().initExpr != null ? ctx.forexpr().initExpr.getChild(0).getText() : null;
        TypeData loopVarType = null;
        TypeData autoVarType = null;

        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            loopVarType = getNodeType(ctx.foreachType());
            ctx.forexpr().initExpr.expr().accept(this);
            autoVarType = getNodeType(ctx.forexpr().initExpr.expr());
            if (!hasAuto && loopVarType.isAuto()) {
                loopVarType = autoVarType;
            }
        }

        newScope("For", ctx.forexpr().getText());
        if (loopVarType != null && loopVar != null) {
            addLocalSymbol(loopVarType.isAuto() ? 
                autoVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        }

        if (ctx.forexpr().initExpr != null) {
            result.append(indent + ctx.forexpr().initExpr.accept(this));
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
        if (loopVarType != null && loopVar != null) {
            addLocalSymbol(loopVarType.isAuto() ? 
                listVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
        }

        result.append(indent + "for ");
        result.append(baseName(loopVar));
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

    @Override public String visitSwitch(CodegenParser.SwitchContext ctx) {
        setCurrentContext(ctx);
        requires.add(UTILS_IMPORT);
        StringBuilder result = new StringBuilder();
        newScope("Switch", ctx.expr().getText());
        String switchExpr = ctx.expr().accept(this);
        if (!hasSwitchOnStrings && getNodeType(ctx.expr()).isStringType()) {
            return convertSwitchToIfElse(ctx, "==");
        }
        result.append(indent + "match " + switchExpr + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.CaseClauseContext s : ctx.caseClause()) {
            result.append(s.accept(this));
        }
        if (ctx.defaultClause() != null) result.append(ctx.defaultClause().accept(this));
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    // 'Case:' expr (',' expr)* NL stat+ ;
    @Override public String visitCaseClause(CodegenParser.CaseClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int numCases = ctx.expr().size();
        StringBuffer labels = new StringBuffer();
        for (int i = 0; i < numCases; ++i) {
            String labelValue = ctx.expr(i).accept(this);
            if (i != 0) labels.append("|");
            labels.append(labelValue);
        }
        result.append(indent + "case " + labels.toString() + " :\n");
        incrIndentLevel();
        int bodyStart = result.length();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        if (hasNoCode(result.substring(bodyStart))) {
            result.append(simpleStatement("pass"));
        }
        decrIndentLevel();
        return result.toString();
    }

    @Override public String visitDefaultClause(CodegenParser.DefaultClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "case _ :\n");
        incrIndentLevel();
        int bodyStart = result.length();
        result.append(visitChildren(ctx));
        if (hasNoCode(result.substring(bodyStart))) {
            result.append(simpleStatement("pass"));
        }
        decrIndentLevel();
        return result.toString();
    }

    // 'BeginTry:' NL finallyClause? stat+ catchClause+ 'EndTry' NL
    @Override public String visitTryCatch(CodegenParser.TryCatchContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "try ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        for (CodegenParser.CatchClauseContext s : ctx.catchClause()) {
            result.append(s.accept(this));
        }
        if (ctx.finallyClause() != null) result.append(ctx.finallyClause().accept(this));
        appendBlockEnd(result);
        return result.toString();
        
    }

    @Override public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        setCurrentContext(ctx);
        TypeData type = new TypeData("basic_exception", this);
        String id = ctx.newID() == null ? "ex" : ctx.newID().accept(this);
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
        result.append(indent + blockClose + "except ");
        result.append(type.getActualTypeName());
        result.append(" as ");
        result.append(info.getStyledName());
        result.append(" "); 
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
        result.append(indent + blockClose + "finally ");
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

    @Override public String visitThrow(CodegenParser.ThrowContext ctx) {
        String type = ctx.getChild(1).accept(this);
        StringBuilder result = new StringBuilder(indent);
        result.append("raise ");
        result.append(type);
        result.append("(" + (ctx.expr() != null ? ctx.expr().accept(this) : "") + ")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + ", " + msg);
            } else {
                return simpleStatement("assert " + expr + ", \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override public String visitInvariant(CodegenParser.InvariantContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + ", " + msg);
            } else {
                return simpleStatement("assert " + expr + ", \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override public String visitPrecondition(CodegenParser.PreconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + ", " + msg);
            } else {
                return simpleStatement("assert " + expr + ", \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override public String visitPostcondition(CodegenParser.PostconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert " + expr + ", " + msg);
            } else {
                return simpleStatement("assert " + expr + ", \"" + escapeQuotes(expr) + "\"");
            }
        }
        return "";
    }

    @Override
    public String visitDebug(CodegenParser.DebugContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String condExpr = "True, ";
            List<ExprContext> list = ctx.expr();
            if (ctx.condExpr != null) {
            	condExpr = ctx.condExpr.accept(this) + ", ";
            	list = new ArrayList<>(list);
            	list.remove(0);
            }
            return simpleStatement("Utils.debug(" + condExpr + concatExprArrayAsString(list) + ")");
        }
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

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
        result.append("[");
        result.append(which - 1);
        result.append("]");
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
        result.append("[");
        result.append(which - 1);
        result.append("]");
        return result.toString();
    }

    @Override public String visitMapItem(CodegenParser.MapItemContext ctx) {
        setCurrentContext(ctx);
        return ctx.expr(0).accept(this) + ": " + ctx.expr(1).accept(this);
    }

//////////////////////////////////////////////////////////////////////////////
// Assignment Expression Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitAssignExpr(CodegenParser.AssignExprContext ctx) {
        setCurrentContext(ctx);
        String op = ctx.getChild(1).getText();
        String op1 = ctx.getChild(0).accept(this);
        String op2 = ctx.expr().accept(this);
        TypeData opType1 = getNodeType(ctx.getChild(0));
        TypeData opType2 = getNodeType(ctx.expr());
        setNodeType(ctx, opType1);
        StringBuilder result = new StringBuilder();
        if (op.equals("&&&=")) {    // String append
            fatal(!getNodeType(ctx.lvalue()).isStringType(),  "String append not on string type");
            result.append(op1);
            result.append(' ');
            result.append("+=");
            result.append(' ');
            result.append(op2);
        } else if (op.charAt(0) == '<' || op.charAt(0) == '>' || op.equals("&=") || op.equals("|=") || op.equals("^=")) {
            if (op.equals(">>=")) {
                op = "arshift32";
            } else if (op.equals(">>>=")) {
                op = "rshift32";
            } else if (op.equals("<<=")) {
                op = "lshift32";
            } else if (op.equals("&=")) {
                op = "bitwiseAnd32";
            } else if (op.equals("|=")) {
                op = "bitwiseOr32";
            } else if (op.equals("^=")) {
                op = "bitwiseXOr32";
            }
            requires.add(UTILS_IMPORT);
            result.append(op1);
            result.append(" = Utils.");
            result.append(op);
            result.append("(");
            result.append(op1);
            result.append(", ");
            result.append(op2);
            result.append(')');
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
        boolean first = true;
        boolean second = true;
        for (CodegenParser.ExprContext s : ctx.expr()) {
            if (first) {
                result.append(s.accept(this));
                result.append(".format(");
                first = false;
            } else {
                if (!second) result.append(", ");
                result.append(s.accept(this));
                second = false;
            }
        }
        result.append(")");
        return result.toString();
    }

    @Override public String visitString(CodegenParser.StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String s = processEscapes(ctx.STRING().getText());
        if (s.charAt(0) == '"' || s.charAt(0) == 'f') {
            return s;
        }
        return s.substring(1);
    }

    @Override public String visitStringCast(CodegenParser.StringCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, stringType);
        String expr = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        if (type.isStringType()) {
            return expr;
        } else {
            return "str(" + expr + ")";
        }
    }

    @Override public String visitCharCast(CodegenParser.CharCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        return "str(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        return "math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        return "math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return "math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitLongCast(CodegenParser.LongCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<long>");
        return "math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        return ctx.expr().accept(this);
    }

    @Override public String visitListSize(CodegenParser.ListSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return "len(" + decorateMember(ctx.variable().accept(this)) + ")";
    }

    @Override public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return "len(" + decorateMember(ctx.variable().accept(this)) + ")";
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
        String operator = "math.pow";
        if (opType1.isDoubleType() || opType2.isDoubleType()) {
            setNodeType(ctx, "<double>");
        } else if (opType1.isInt64Type() || opType2.isInt64Type()) {
            setNodeType(ctx, "<long>");
            operator = "Utils.ipow";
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

    // '-'|'!'|'~'
    @Override public String visitUnaryOps(CodegenParser.UnaryOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String op = ctx.getChild(0).getText();
        String expr = ctx.expr().accept(this);
        if (op.equals("!") || op.equals("&")) op = operandConversions.get(op);
        Boolean addParens = op.equals("-") && expr.charAt(0) == '-';
        result.append(op);
        if (addParens) result.append("(");
        result.append(expr);
        if (addParens) result.append(")");

        TypeData opType = getNodeType(ctx.expr());
        switch (ctx.getChild(0).getText()) {
            case "-":
                precondition(opType.isNumberType(), "Unary - operand not number.  Type is " + opType);
                setNodeType(ctx, opType);
                break;
            case "!":
                precondition(opType.isBooleanType(), "Unary ! operand not boolean.  Type is " + opType);
                setNodeType(ctx, opType);
                break;
            case "~":
                precondition(opType.isIntegerType(), "Unary ~ operand not integer.  Type is " + opType);
                requires.add(UTILS_IMPORT);
                setNodeType(ctx, opType);
                result.setLength(0);
                result.append("Utils.complement32(");
                result.append(expr);
                result.append(")");
                break;
            case "&":
                setNodeType(ctx, opType + "*");
                break;
            default:
                assertion(false, "Unary operator type unknown.");
        }
        return result.toString();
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
            result.append("int(");
            result.append(op1);
            result.append(" / ");
            result.append(op2);
            result.append(')');
            setNodeType(ctx, "<int>");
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
            if (type.isBooleanType())
            	s = "(\"true\" if " + s + " else \"false\")";
            else if (!type.isStringType())
            	s = "str(" + s + ")";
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

        requires.add(UTILS_IMPORT);
        StringBuilder result = new StringBuilder();
        // Native python right shift is signed (arithmetic)
        if (op.equals(">>")) {
            op = "arshift32";
        } else if (op.equals(">>>")) {
            op = "rshift32";
        } else if (op.equals("<<")) {
            op = "lshift32";
        }
        
        result.append("Utils.");
        result.append(op);
        result.append("(");
        result.append(op1);
        result.append(", ");
        result.append(op2);
        result.append(')');

        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1);

        return result.toString();
    }

    @Override public String visitBitwiseAnd(CodegenParser.BitwiseAndContext ctx) {
        setCurrentContext(ctx);
        requires.add(UTILS_IMPORT);
        StringBuilder result = new StringBuilder();
        result.append("Utils.bitwiseAnd32(");
        result.append(ctx.expr(0).accept(this));
        result.append(", ");
        result.append(ctx.expr(1).accept(this));
        result.append(")");

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bitwise AND operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);

        return result.toString();
    }

    @Override public String visitBitwiseOr(CodegenParser.BitwiseOrContext ctx) {
        setCurrentContext(ctx);
        requires.add(UTILS_IMPORT);
        StringBuilder result = new StringBuilder();
        result.append("Utils.bitwiseOr32(");
        result.append(ctx.expr(0).accept(this));
        result.append(", ");
        result.append(ctx.expr(1).accept(this));
        result.append(")");

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bitwise OR operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);

        return result.toString();
    }

    @Override public String visitBitwiseXor(CodegenParser.BitwiseXorContext ctx) {
        setCurrentContext(ctx);
        requires.add(UTILS_IMPORT);
        StringBuilder result = new StringBuilder();
        result.append("Utils.bitwiseXOr32(");
        result.append(ctx.expr(0).accept(this));
        result.append(", ");
        result.append(ctx.expr(1).accept(this));
        result.append(")");

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bitwise XOR operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);

        return result.toString();
    }

    @Override public String visitTernary(CodegenParser.TernaryContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(1).accept(this));
        result.append(" if ");
        result.append(ctx.expr(0).accept(this));
        result.append(" else ");
        result.append(ctx.expr(2).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        TypeData opType3 = getNodeType(ctx.expr(2));
        precondition(opType1.isBooleanType(), "Ternary first operand must be boolean not " + opType1 );
        precondition(opType2.equals(opType3) || (opType2.isStringType() && opType3.isStringType()), "Ternary second and third operands must be the same not " + opType2 + " and " + opType3);
        setNodeType(ctx, opType2);

        return result.toString();
    }

//////////////////////////////////////////////////////////////////////////////
//Lexer Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitInteger(CodegenParser.IntegerContext ctx) {
        String result = super.visitInteger(ctx);
        if (result.endsWith("L"))
            result = result.substring(0, result.length() - 1);
        return result;
    }

    @Override public String visitHexInteger(CodegenParser.HexIntegerContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String text = ctx.HEXINT().getText();
        fatal(text.length() > 8 + 2, "Can't use hex constants larger than 32-bits.");
        if (text.length() == 8 + 2 && "89ABCDEFabcdef".indexOf(text.charAt(2)) > -1) {
            requires.add(UTILS_IMPORT);
            text = "Utils.convertToSigned32(" + text + ")";
        }
        return text;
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
        requires.add("import re");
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
        regex = "r'" + regex + "'";
        StringBuilder result = new StringBuilder("re.compile(");
        result.append(regex);
        if (isCaseInsensitive) {
            result.append(", re.IGNORECASE");
        }
        result.append(")");
        return result.toString();
    }

    public static void main(String[] args) throws Exception {
        CodegenPythonVisitor visitor = new CodegenPythonVisitor();
        genericMain(args, visitor);
    }
}
