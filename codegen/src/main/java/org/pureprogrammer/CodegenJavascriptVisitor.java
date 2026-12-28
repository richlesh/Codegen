package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenJavascriptVisitor extends CodegenGenericLanguageVisitor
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

    private static final String ASSERT_IMPORT = "const assert = require('assert');";

    public CodegenJavascriptVisitor() {
        language = "js";
        hasAuto = false;
        hasSwitchOnStrings = true;
        hasFunctionDefThrows = false;
        supportsInoutScalars = false;
        hasFunctionDefNoExcept = false;
        hasClassAccessPrefix = false;
        useFullyQualifiedMemberAccess = true;
        alwaysPrefixThis = true;
        alwaysPrefixStaticClass = true;
        hasClassAccessDecoration = true;   // JavaScript uses # prefix for private members.
        privateMemberDecoration = "#";     // JavaScript uses # prefix for private members.
        classMemberAccessOp = ".";
        instanceMemberAccessOp = ".";
        setPragma("language", language);
        info(true, "Language: " + language);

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
            { "basic_exception", "Error" },
            { "runtime_exception", "Utils.RuntimeError" },
            { "number_format_exception", "Utils.NumberFormatError" },
            { "invalid_argument_exception", "Utils.InvalidArgumentError" },
            { "io_exception", "Utils.IOError" },
            { "regex", "" },
            { "filehandle", "" },
            { "ifilehandle", "" },
            { "ofilehandle", "" },
            { "ifilehandleBinary", "" },
            { "ofilehandleBinary", "" },
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));
        
        literals = Stream.of(new Object[][] {
            { "NULL", "null" },
            { "STDIN", "process.stdin" },
            { "STDOUT", "process.stdout" },
            { "STDERR", "process.stderr" },
            { "EOF", "undefined" },
            { "ARGC", "(process.argv.length - 2) -> <int>" },
            { "PROGRAM_NAME", "Utils.filename(process.argv[1]) -> <string>" },
            { "TRUE", "true" },
            { "FALSE", "false" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        operandConversions = Stream.of(new Object[][] {
            { "eq", "==="}, 
            { "ne", "!=="}, 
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
            { "&", ""}
       }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        UTILS_IMPORT = "const Utils = require('./Utils');";
        stdRequires = Stream.of(new Object[][] { 
            { "Utils.", UTILS_IMPORT}, 
            { "childprocess.", "const child_process = require('child_process');"}, 
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        varReplacements = Stream.of(new Object[][] { 
            {"this", "this"},
            {"this_", "this"}            // Optional this
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        // Can be UpperCamelCase, lowerCamelCase, SCREAMING_SNAKE_CASE, snake_case
        codeStyles = Utils.map(new Object[][] {
                {"_P", "UpperCamelCase"},               // Package, Module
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
    }
    
    @Override
    public String visitImplementsClause(CodegenParser.ImplementsClauseContext ctx) {
        // JavaScript has no interfaces
        return "";
    }

    @Override
    protected String preamble() {
        StringBuilder result = new StringBuilder();
        result.append("#!/usr/bin/env node;\n");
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
        final String GLOBAL = "var ";
        final String LOCAL = "let ";
        SymbolInfo info = addLocalSymbol(type, name, isStatic, accessLevel, style);
        if (type.isScalarType() || type.isUserType()) {
            if (isClassDefScope()) {
                if (isStatic) {
                    result.append("static ");
                }
                if (hasClassAccessDecoration && accessLevel.equals(privateAccess)) {
                    result.append(privateMemberDecoration + info.getStyledName());
                } else result.append(info.getStyledName());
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
                    result.append("static ");
                }
                if (hasClassAccessDecoration && accessLevel.equals(privateAccess)) {
                    result.append(privateMemberDecoration + info.getStyledName());
                } else result.append(info.getStyledName());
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
                    result.append("static ");
                }
                if (hasClassAccessDecoration && accessLevel.equals(privateAccess)) {
                    result.append(privateMemberDecoration + info.getStyledName());
                } else result.append(info.getStyledName());
            } else if (isConst) result.append(CONST + info.getStyledName());
            else if (isStatic) result.append(GLOBAL + info.getStyledName());
            else result.append(LOCAL + info.getStyledName());
            if (initializerList != null) {
               // TODO fix so init list is list of 2 element list { {a,b}, {c,d},...
               result.append(" = new Map([\n");
               result.append(initializerList);
               result.append("\n" + indent);
               result.append("])");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
        } else if (type.isTupleType()) {
            if (isClassDefScope()) {
                if (isStatic) {
                    result.append("static ");
                }
                if (hasClassAccessDecoration && accessLevel.equals(privateAccess)) {
                    result.append(privateMemberDecoration + info.getStyledName());
                } else result.append(info.getStyledName());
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
        } else if (type.isVoid()) {
            result.append(info.getStyledName());
        }
        return result.toString();
    }

    @Override public String visitListDecl(CodegenParser.ListDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String initList = null;
        String init = null;
        if (ctx.exprList() != null) {
            initList = ctx.exprList().accept(this);
            debug(true, "ListDeclStat: " + ctx.newID().accept(this) + "{" + init + "}");
        } else {
            init = "[]";
            debug(true, "ListDeclStat: " + ctx.newID().accept(this) + init);
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.listType().accept(this);
        result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.listType()),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override public String visitListDecl3Stat(CodegenParser.ListDecl3StatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder(indent);
        String defaultValue = getLiteral("NULL");
        boolean isStatic = isGlobalScope() ? true : ctx.listDecl3().isStatic != null;
        String init = "Array(" + ctx.listDecl3().expr().accept(this)+ ").fill(" + defaultValue + ")";
        ctx.listDecl3().listType().accept(this);
        result.append(composeVarDecl(ctx.listDecl3().newID().accept(this), getNodeType(ctx.listDecl3().listType()),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.listDecl3().isFinal != null, isStatic, false, null, init));
        appendStatementEnd(result);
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
            init = "new Map()";
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.mapType().accept(this);
        result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.mapType()),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String tuple = ctx.tupleExpr.accept(this);
        result.append(indent);
        result.append("[");
        for (int i = 1; i < ctx.expr().size(); ++i) {
            if (i != 1) result.append(", ");
            result.append(ctx.expr(i).accept(this));
        }
        result.append("] = ");
        result.append(tuple);
        appendStatementEnd(result);
        return result.toString();
    }

    @Override public String visitClassFunctionDef(CodegenParser.ClassFunctionDefContext ctx) {
//        if (hasClassAccessPrefix)
//            return visitChildren(ctx).replaceFirst("^(\\w+\\()", accessLevel + "$1");
//        else
            return visitChildren(ctx);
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

    @Override public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = ctx.newID().getText();
        setNodeType(ctx, type);
        fatal(ctx.isInOut != null && type.isScalarType() && !type.isByteBufferType() && !supportsInoutScalars,
            "'inout' parameter " + name + " is a scalar. " + language + " can't pass numbers, strings or booleans by reference. Return the new value instead.");
        return applyCodeStyle(tempName(name), SymbolStyle.FunctionArgument);
    }

    // 'BeginFunction:' returnType ID '(' argDeclClause? (',' (argDeclClause | '...'))* ')' NL stat+ 'EndFunction' # FunctionDef
    @Override public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String returnType = ctx.returnType().getText();
        String name = ctx.newID().accept(this);
        boolean isStatic = ctx.isStatic != null;
        SymbolInfo info = addLocalSymbol(returnType, name, isStatic, accessLevel, SymbolStyle.Function);
        result.append(indent);
        if (ctx.isAsync != null) result.append("async ");
        if (!isClassDefScope()) result.append("function ");
        else if (ctx.isStatic != null) result.append(STATIC);
        boolean isConstructor = isClassDefScope() && CONSTRUCTOR_NAME.equals(name);
        result.append(isConstructor ? "constructor" : info.getStyledName());

        newScope(FUNCTION_DEF_SCOPE_TYPE, name);
        result.append("(");
        if (ctx.argDeclList() != null) {
            result.append(ctx.argDeclList().argDeclClause().stream().map(e -> e.accept(this)).collect(Collectors.joining(", ")));
        }
        if (ctx.argDeclList().vararg != null)
            result.append(", ...");
        result.append(") ");
        
        appendBlockBegin(result);
        if (ctx.argDeclList() != null) {
            for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                addLocalSymbol(getNodeType(decl), decl.newID().accept(this), false, null, SymbolStyle.FunctionArgument);
            }
        }
        incrIndentLevel();
        // A derived class constructor must call the base class constructor before using 'this'
        if (isConstructor && getScope(1).superclass != null && !ctx.getText().contains("super(")) {
            result.append(simpleStatement("super()"));
        }
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope("Main");
        StringBuilder result = new StringBuilder();

        // On macOS stdout to a pipe is asynchronous: a program that prints a lot buffers the
        // output in memory and loses the rest when it calls process.exit(). Blocking writes
        // keep the output complete.
        result.append(indent + "// Write output synchronously so none is lost when the program exits\n");
        result.append(simpleStatement("process.stdout._handle?.setBlocking?.(true)"));
        result.append(indent + "const main = async () => ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(visitChildren(ctx));
        result.append(simpleStatement("process.exit(0)"));
        decrIndentLevel();
        appendBlockEnd(result);
        result.append(simpleStatement("main().catch( e => { console.error(e) } )"));
        return result.toString();
    }

    @Override
    public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        setCurrentContext(ctx);
        String result = "";
        if (ctx.existingID().getText().equals("byte_buffer")) {
            result = "new Uint8Array(" + ctx.expr0List().accept(this) + ")";
            setNodeType(ctx, "<" + ctx.existingID().getText() + ">");
        } else {
            result = "new " + ctx.existingID().accept(this) +
                    "(" + ctx.expr0List().accept(this) + ")";
            setNodeType(ctx, "≤" + ctx.existingID().getText() + "≥");
        }
        return result;
    }

    // const DaysEnum = Object.freeze({"monday":1, "tuesday":2, "wednesday":3, ...})
    @Override public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        setCurrentContext(ctx);
        boolean isClassDefScope = isClassDefScope();
        boolean isGlobalScope = isGlobalScope();
        String enumName = ctx.newID().accept(this);
        SymbolInfo info = newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        StringBuilder result = new StringBuilder();
        // Output Enumeration
        result.append(indent);
        if (ctx.isStatic != null && !isGlobalScope)
            result.append("static ");
        if (!isClassDefScope)
            result.append("const ");
        result.append(info.getStyledName());
        result.append(" = Object.freeze({\n");
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        boolean isFirst = true;
        int value = 0;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) result.append(",\n");
            result.append(indent);
            String name = ctx.scalarInit(i).newID().accept(this);
            info = addLocalSymbol(scalarInitType, name, isEnumDefScope(), null, SymbolStyle.EnumConstant);
            result.append(info.getStyledName());
            result.append(": ");
            if (ctx.scalarInit(i).expr() != null) {
                String expr = ctx.scalarInit(i).expr().accept(this);
                result.append(expr);
                value = Integer.parseInt(expr) + 1;
            } else {
                result.append(value);
                ++value;
            }
            isFirst = false;
        }
        result.append("\n");

        // Output Enumartion Names
  /*      result.append(indent);
        result.append("_names: Object.freeze({\n");
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        isFirst = true;
        value = 0;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) result.append(",\n");
            result.append(indent);
            String name = ctx.scalarInit(i).id().accept(this);
            addLocalSymbol(scalarInitType, name, isEnumDefScope(), null);
            if (ctx.scalarInit(i).expr() != null) {
                String expr = ctx.scalarInit(i).expr().accept(this);
                result.append(expr);
                value = Integer.parseInt(expr) + 1;
            } else {
                result.append(value);
                ++value;
            }
            result.append(": ");
            result.append('"');
            result.append(name);
            result.append('"');
            isFirst = false;
        }
        result.append("\n");
        decrIndentLevel();
        result.append(indent + "}),\n");
        result.append(indent);
        result.append("to_string: function(x) {return ");
        result.append(enumName);
        result.append("._names[x]}\n");
*/
        decrIndentLevel();
        result.append(indent + "});\n");
        scalarInitType = null;
        deleteScope();
        return result.toString();
}

    @Override public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("process.stdout.write(");
        result.append(concatExprArrayAsString(ctx.expr()));
        result.append(')');
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("process.stdout.write(");
        if (ctx.expr().isEmpty()) {
            result.append("'\\n')");
        } else {
            result.append(concatExprArrayAsString(ctx.expr()));
            result.append(" + '\\n')");
        }
        appendStatementEnd(result);
        return indent + result.toString();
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
        String rangeType = ctx.range().getChild(0).getText();
        boolean countDown = ctx.range().expr(2) != null && ctx.range().expr(2).getText().startsWith("-");
        result.append(indent + "for (");
        if (loopVarType != null) {
            result.append("let ");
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
        result.append(indent + "for (");
        if (loopVarType != null) {
            result.append("let ");
        }
        String forParams = ctx.forexpr().accept(this);
        result.append(forParams);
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

        result.append(indent + "for (let ");
        result.append(baseName(loopVar));
        result.append(" of ");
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
    public String visitCaseClause(CodegenParser.CaseClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        for (CodegenParser.ExprContext e : ctx.expr()) {
            String label = e.accept(this);
            result.append(indent + "case " + label + ":\n");
        }
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        result.append(simpleStatement("break"));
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
        if (ctx.catchClause().size() > 0) {
            result.append(indent + blockClose + " catch (ex) ");
            appendBlockBegin(result);
            incrIndentLevel();
            boolean first = true;
            for (CodegenParser.CatchClauseContext s : ctx.catchClause()) {
                if (first) result.append(indent + "if ");
                else result.append(indent + blockClose + " else if ");
                result.append(s.accept(this));
                first = false;
            }
            appendBlockEnd(result);
            decrIndentLevel();
        }
        if (ctx.finallyClause() != null) result.append(ctx.finallyClause().accept(this));
        appendBlockEnd(result);
        return result.toString();        
    }

    @Override public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        setCurrentContext(ctx);
        TypeData type = new TypeData("basic_exception", this);
        String id = "ex";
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
        result.append("(" + info.getStyledName() + " instanceof ");
        result.append(type.getActualTypeName());
        result.append(") "); 
        appendBlockBegin(result);
        incrIndentLevel();
        if (ctx.newID() != null && !ctx.newID().getText().equals(id)) {
            SymbolInfo info2 = addLocalSymbol(type, ctx.newID().getText(), false, null, SymbolStyle.LocalVariable);
            result.append(simpleStatement("let " + info2.getStyledName() + " = " + info.getStyledName()));
        }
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
        result.append("throw new ");
        result.append(type);
        result.append("(" + (ctx.expr() != null ? ctx.expr().accept(this) : "") + ")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(ASSERT_IMPORT);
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

    @Override public String visitInvariant(CodegenParser.InvariantContext ctx){
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(ASSERT_IMPORT);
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

    @Override public String visitPrecondition (CodegenParser.PreconditionContext ctx){
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(ASSERT_IMPORT);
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
            requires.add(ASSERT_IMPORT);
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

    @Override
    public String processFunctionCall(CodegenParser.FunctionCallContext ctx) {
        String result = super.processFunctionCall(ctx);
        if (ctx.isAwait != null) result = "await " + result;
        return result;
    }

    @Override
    public String visitStaticMethodAccess(CodegenParser.StaticMethodAccessContext ctx) {
        String result = super.visitStaticMethodAccess(ctx);
        if (ctx.isAwait != null) result = "await " + result;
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
        result.append(".get(");
        result.append(ctx.expr().accept(this));
        result.append(')');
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
        result.append(".get(");
        result.append(ctx.expr(1).accept(this));
        result.append(')');
        return result.toString();
    }

    @Override public String visitMapLookupLValue(CodegenParser.MapLookupLValueContext ctx) {
        setCurrentContext(ctx);
        String map = ctx.lvalue().accept(this);
        String key = ctx.expr().accept(this);
        TypeData mapType = getNodeType(ctx.lvalue());
        setNodeType(ctx, mapType != null ? mapType.getSubtype(2) : undefinedType);
        return map + ".get(" + key + ")";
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
        return "[" + ctx.expr(0).accept(this) + ", " + ctx.expr(1).accept(this) + "]";
    }

//////////////////////////////////////////////////////////////////////////////
// Assignment Expression Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitAssignExpr(CodegenParser.AssignExprContext ctx) {
        setCurrentContext(ctx);
        String op = ctx.getChild(1).getText();
        String op1 = ctx.lvalue().accept(this);
        String op2 = ctx.expr().accept(this);
        TypeData opType1 = getNodeType(ctx.lvalue());
        TypeData opType2 = getNodeType(ctx.expr());
        setNodeType(ctx, opType1);
        if (!(ctx.lvalue() instanceof CodegenParser.MapLookupLValueContext)) return super.visitAssignExpr(ctx);
        CodegenParser.MapLookupLValueContext map = (CodegenParser.MapLookupLValueContext) ctx.lvalue();
        String setFunc = "set";  // key, value
        String collectionName = map.lvalue().accept(this);
        String indexOrKey = map.expr().accept(this);
        setNodeType(ctx, getNodeType(ctx.getChild(0)));
        StringBuilder result = new StringBuilder();
        if (op.equals("&&&=")) {    // String append
            fatal(!"<string>".equals(getNodeType(ctx.getChild(0))), "String append not on string type");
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

    @Override public String visitStringCast(CodegenParser.StringCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, stringType);
        String expr = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        if (type.isStringType()) {
            return expr;
        } else {
            return "String(" + expr + ")";
        }
    }

    @Override public String visitCharCast(CodegenParser.CharCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        return ctx.expr().accept(this);
    }

    @Override public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        return "Math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        return "Math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return "Math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitLongCast(CodegenParser.LongCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<long>");
        return "Math.trunc(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        return ctx.expr().accept(this);
    }

    @Override public String visitListSize(CodegenParser.ListSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return baseName(decorateMember(ctx.variable().accept(this))) + ".length";
    }
    
    @Override public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return decorateMember(ctx.variable().accept(this)) + ".size";
    }
    
    @Override public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return "Array.from(" + mapname + ".keys())";
    }
    
//////////////////////////////////////////////////////////////////////////////
// Operator Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitExponentiation(CodegenParser.ExponentiationContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        StringBuilder result = new StringBuilder();
        result.append("Math.pow(");
        result.append(ctx.expr(0).accept(this));
        result.append(", ");
        result.append(ctx.expr(1).accept(this));
        result.append(')');
        
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Exponentiation operands must be numbers not " + opType1 + " and " + opType2);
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
            result.append("Math.trunc(");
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
        if (expr.size() == 0) {
            return "";
        } else if (expr.size() == 1) {
            return expr.get(0).accept(this);
        }
        result.append("[");
        for (int i = 0; i < expr.size(); ++i) {
            String s = expr.get(i).accept(this);
            TypeData type = getNodeType(expr.get(i));
            if (i != 0)
                result.append(", ");
            result.append(s);
        }
        result.append("].join('')");
        return result.toString();
    }

    @Override public String visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        String op = ctx.getChild(1).getText();

        StringBuilder result = new StringBuilder();
        result.append("(");
        result.append(op1);
        result.append(' ');
        result.append(op);
        result.append(' ');
        result.append(op2);
        result.append(")|0");       // Force to 32-bit

        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1);

        return result.toString();
    }

    @Override public String visitEquivalenceOps(CodegenParser.EquivalenceOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(' ');
        result.append(ctx.getChild(1).getText() + "=");  // use === or !== instead
        result.append(' ');
        result.append(ctx.expr(1).accept(this));
        
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        debug(true, "EquivalenceOps: 1:" + opType1 + " 2:" + opType2);
        precondition(opType1 == null || opType2 == null
                || !opType1.isDefined() || !opType2.isDefined()
                || opType1.isNumberType() && opType2.isNumberType() 
                || opType1.isBooleanType() && opType2.isBooleanType()
                || opType1.isCharType() && opType2.isCharType()
                || opType1.isEnumType() && opType2.isEnumType(), "Equivalence operands must be numbers, booleans, char or enums not " + opType1 + " and " + opType2);
        setNodeType(ctx, "<bool>");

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
        fatal(text.length() > 8 + 2, "Hex constants can only be 32-bit signed quantities in Javascript");
        if (text.length() == 8 + 2 && "89ABCDEFabcdef".indexOf(text.charAt(2)) > -1) {
            text = "(" + text + "|0)";
        }
        return text;
    }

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
        regex = '/' + regex + '/';
        if (isGlobal) regex += "g";
        if (isCaseInsensitive) regex += "i";
        return regex;
    }

    public static void main(String[] args) throws Exception {
        CodegenJavascriptVisitor visitor = new CodegenJavascriptVisitor();
        genericMain(args, visitor);
    }
}
