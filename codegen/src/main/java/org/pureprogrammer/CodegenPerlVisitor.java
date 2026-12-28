package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenPerlVisitor extends CodegenGenericLanguageVisitor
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
     *
     * Perl uses explicit references for all types except scalars and enums.
     *****************************************************************************/

    private static final String ASSERT_IMPORT = "use Carp::Assert;";
    private static final String CARP_IMPORT = "use Carp;";

    public CodegenPerlVisitor() {
        language = "pl";
        hasAuto = false;
        hasSwitchOnStrings = false;
        hasFunctionDefThrows = false;
        hasFunctionDefNoExcept = false;
        hasNoAccess = true;
        alwaysPrefixThis = true;
        alwaysPrefixStaticClass = true;
        classMemberAccessOp = "::";
        instanceMemberAccessOp = "->";
//        shouldPassRef = true;                 // should add refs to function arguments (outdated)
        singleLineComment = "#";
        blockCommentPrefix = "#";
        blockCommentLine = "#";
        blockCommentSuffix = "#";
        blockCommentFill = "#";

        setPragma("language", language);
        info(true, "Language: " + language);

       actualTypes = Utils.map(new Object[][] { 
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
            { "basic_exception", "Error::Simple" },
            { "runtime_exception", "Error::RuntimeException" },
            { "number_format_exception", "Error::NumberFormatException" },
            { "invalid_argument_exception", "Error::InvalidArgumentException" },
            { "io_exception", "Error::IOException" },
            { "regex", "" },
            { "filehandle", "" },
            { "ifilehandle", "" },
            { "ofilehandle", "" },
            { "ifilehandleBinary", "" },
            { "ofilehandleBinary", "" },
        });
        
        literals = Utils.map(new Object[][] {
            { "NULL", "undef" },
            { "STDIN", "STDIN" },
            { "STDOUT", "STDOUT" },
            { "STDERR", "STDERR" },
            { "EOF", "undef" },
            { "ARGC", "scalar(@ARGV) -> <int>" },
            { "PROGRAM_NAME", "TBD" },
            { "TRUE", "1" },
            { "FALSE", "0" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        });

        operandConversions = Utils.map(new Object[][] {
            { "eq", "eq"}, 
            { "ne", "ne"}, 
            { "lt", "lt"}, 
            { "le", "le"}, 
            { "gt", "gt"}, 
            { "ge", "ge"}, 
            { "ceq", "eq"}, 	// Character comparison ops
            { "cne", "ne"}, 
            { "clt", "lt"}, 
            { "cle", "le"}, 
            { "cgt", "gt"}, 
            { "cge", "ge"},
            { "!", "!"},
            { "||", "||"},
            { "&&", "&&"},
            { "~", "~"},
            { "&", ""}
        });

        UTILS_IMPORT = "use Utils;";
        stdRequires = Utils.map(new Object[][] { 
            { "Utils::", UTILS_IMPORT}, 
        });

        varReplacements = Utils.map(new Object[][] { 
            {"this", "self"},
            {"this_", "self"},          // Optional this
            {"_1", "1"},                // Group 1
            {"_2", "2"},                // Group 2
            {"_3", "3"},                // Group 3
            {"_4", "4"},                // Group 4
            {"_5", "5"},                // Group 5
            {"_6", "6"},                // Group 6
            {"_7", "7"},                // Group 7
            {"_8", "8"},                // Group 8
            {"_9", "9"},                // Group 9
        });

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
                {"_T", "UpperCamelCase"},               // Type Parameters
        });

        backtickStringFormat = new MessageFormat("`{0}`");
    }        
    
    @Override
    public String getLanguageSpecificTypeName(String s) {
        String result = super.getLanguageSpecificTypeName(s);
        if (result.equals("Error::Simple")) {
            requires.add("use Error::Simple;");
        }
        if (result.equals("Error::NumberFormatException")) {
            requires.add(UTILS_IMPORT);
        }
        return result;
    }

    // takes the reference of an expression
    @Override
    public String composeReference(String expr) {
        if (expr.charAt(0) == '(' && expr.charAt(expr.length() - 1) == ')') {
            return "[" + expr.substring(1, expr.length() - 1) + "]";
        }
        String result = "\\" + expr;
        result = result.replaceAll("\\\\[@%]\\$", "\\$");
        return result;
    }

    // dereferences an expression
    @Override
    public String composeDereference(String expr, TypeData type) {
        String result = expr;
        // Anything more complicated than a variable, such as a function call, needs a block: @{ ... }
        String operand = expr.matches("\\$\\w+") ? expr : "{" + expr + "}";
        if (type.isReferenceType()) {
            if (type.isListType()) {
               result = "@" + operand + "";
            } else if (type.isMapType()) {
                result = "%" + operand + "";
            } else if (type.isTupleType()) {
                result = "@" + operand + "";
            }
        }
        return result;
    }

    @Override
    public String decorateMember(String name) {
        String result = super.decorateMember(name, "$");
        debug(true, "perl decorateMember(" + name + ") = " + result);
        return result;
    }

    @Override
    protected String preamble() {
        StringBuilder result = new StringBuilder();
        result.append("#!/usr/bin/env perl\n");
        result.append("use utf8" + statementEnd);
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
        final String GLOBAL = "our ";
        final String LOCAL = "my ";
        SymbolInfo info = addLocalSymbol(type, name, isStatic, accessLevel, style);
        if (type.isScalarType() || type.isUserType()) {
            if (isStatic) result.append(GLOBAL + "$" + info.getStyledName());
            else result.append(LOCAL + "$" + info.getStyledName());
            if (initializerList != null)
                precondition(true, "Scalars/UserTypes can't be initialized with a list");
            else if (singleInitializer != null)
                result.append(" = " + singleInitializer);
            if (type.isClassType()) type = type.makeReference(true);
        } else if (type.isListType()) {
            if (isStatic) result.append(GLOBAL + "$" + info.getStyledName());
            else result.append(LOCAL + "$" + info.getStyledName());
            if (initializerList != null) {
               result.append(" = [");
               result.append(initializerList);
               result.append("]");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer);
            }
            type = type.makeReference(true);
        } else if (type.isMapType()) {
            if (isStatic) result.append(GLOBAL + "$" + info.getStyledName());
            else result.append(LOCAL + "$" + info.getStyledName());
            if (initializerList != null) {
               // TODO fix so init list is list of 2 element list { {a,b}, {c,d},...
               result.append(" = {\n");
               result.append(initializerList);
               result.append("\n" + indent);
               result.append("}");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
            type = type.makeReference(true);
        } else if (type.isTupleType()) {
            if (isStatic) result.append(GLOBAL + "$" + info.getStyledName());
            else result.append(LOCAL + "$" + info.getStyledName());
            if (initializerList != null) {
               result.append(" = [");
               result.append(initializerList);
               result.append("]");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer); 
            }
            type = type.makeReference(true);
        } else if (type.isVoid()) {
            result.append(name);
        }
        addLocalSymbol(type, name, isStatic, accessLevel, style);
        return result.toString();
    }

    @Override public String visitScalarDecl(CodegenParser.ScalarDeclContext ctx) {
        setCurrentContext(ctx);
        ctx.scalarType().accept(this);
        scalarInitType = getNodeType(ctx.scalarType());
        scalarInitIsStatic = isGlobalScope() || ctx.isStatic != null;
        scalarInitIsConst = ctx.isFinal != null;
        scalarInitIsMember = isClassDefScope();
        Vector<String> vars = new Vector<String>();
        Vector<String> values = new Vector<String>();
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            String name = ctx.scalarInit(i).newID().accept(this);
            SymbolInfo info = addLocalSymbol(scalarInitType, name, ctx.isStatic != null, null,
                    ctx.isFinal != null ? SymbolStyle.Constant : scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
            vars.add("$" + info.getStyledName());
            values.add(ctx.scalarInit(i).expr() != null ? ctx.scalarInit(i).expr().accept(this) : "undef");
        }
        if (isClassDefScope() && ctx.isStatic == null) return "";
        StringBuilder result = new StringBuilder();
        result.append(scalarInitIsStatic ? "our " : "my ");
        if (vars.size() == 1) {
            result.append(vars.get(0));
            if (!values.get(0).equals("undef")) {
                result.append(" = ");
                result.append(values.get(0));
            }
        } else {
            result.append("(");
            result.append(String.join(", ", vars));
            result.append(") = (");
            result.append(String.join(", ", values));
            result.append(")");
        }
        scalarInitType = null;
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
        if (isClassDefScope() && ctx.isStatic == null) return "";
        return result.toString();
    }

    @Override public String visitListDecl3(CodegenParser.ListDecl3Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        String init = "[(undef) x " + ctx.expr().accept(this) + "]";
        ctx.listType().accept(this);
        result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.listType()),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, null, init));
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
            init = "{}";
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        ctx.mapType().accept(this);
        result.append(composeVarDecl(ctx.newID().accept(this), getNodeType(ctx.mapType()),
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null, isStatic, false, initList, init));
        if (isClassDefScope() && ctx.isStatic == null) return "";
        return result.toString();
    }

    @Override public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder(indent + "(");
        boolean first = true;
        for (int i = 1; i < ctx.expr().size(); ++i) {
            if (!first) result.append(", ");
            result.append(ctx.expr(i).accept(this));
            first = false;
        }
        String tuple = ctx.tupleExpr.accept(this);
        TypeData tupleType = getNodeType(ctx.tupleExpr);
        String rvalue = tupleType.isReferenceType() ? composeDereference(tuple, tupleType) : tuple;
        rvalue = rvalue.replaceFirst("^@\\[(.*)\\]$", "($1)");
        result.append(") = " + rvalue);
        appendStatementEnd(result);
        return result.toString();
    }

    public String[] combineRequires(String[] list) {
        ArrayList<String> newList = new ArrayList<String>();
        String lib = null;
        ArrayList<String> exports = new ArrayList<String>();
        Pattern p = Pattern.compile("use ([:\\w]+) qw\\((.*)\\)");
        for (int i = 0; i < list.length; ++i) {
            Matcher m = p.matcher(list[i]);
            if (m.find()) {
                if (lib != null && !lib.equals(m.group(1))) {
                    newList.add("use " + lib + " qw(" + String.join(" ", exports.stream().distinct().collect(Collectors.toList())) + ");");
                    exports.clear();
                }
                lib = m.group(1);
                Arrays.asList(m.group(2).split("\\s+")).stream().forEach(e -> exports.add(e));
            } else {
                if (lib != null) {
                    newList.add("use " + lib + " qw(" + String.join(" ", exports.stream().distinct().collect(Collectors.toList())) + ");");
                    exports.clear();
                    lib = null;
                }
                newList.add(list[i]);
            }
        }
        if (lib != null) {
            newList.add("use " + lib + " qw(" + String.join(" ", exports.stream().distinct().collect(Collectors.toList())) + ");");
        }
        return newList.toArray(new String[newList.size()]);
    }

    @Override public String visitProgram(CodegenParser.ProgramContext ctx) {
        requires.add("use strict;");
        requires.add("use warnings;");
        if (pragmaDefined(USE_UTILS_PRAGMA))
            requires.add(UTILS_IMPORT);
        info(true, "Creating program: " + ctx.ID().getText());
        literals.put("PROGRAM_NAME", '"' + ctx.ID().getText() + "\" -> <string>");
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
        String[] uniqueRequires = combineRequires(new TreeSet<String>(requires).toArray(new String[0]));
        String[] uniqueNamespaces = new TreeSet<String>(namespaces).toArray(new String[0]);
        return program.replaceFirst(requiresHere, String.join("\n", uniqueRequires))
                .replaceFirst(namespacesHere, String.join("\n", uniqueNamespaces));
    }

    @Override public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = ctx.newID().accept(this);
        setNodeType(ctx, type);
        return name;
    }

    // 'BeginFunction:' returnType ID '(' argDeclClause? (',' (argDeclClause | '...'))* ')' NL stat+ 'EndFunction' # FunctionDef
    @Override public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        TypeData returnType;
        if (ctx.returnType().VOID() == null) {
            returnType = new TypeData(getAnyType(ctx.returnType().anyType()), this);
        } else {
            returnType = new TypeData(ctx.returnType().getText(), this);
        }
        String name = ctx.newID().accept(this);
        debug(true, "sharedFunctionDef(" + returnType + ", " + name + ")");
        if (returnType.isListType() || returnType.isMapType() || returnType.isTupleType()) {
            returnType = returnType.makeReference(true);
        }
        boolean isStatic = ctx.isStatic != null;
        SymbolInfo info = addLocalSymbol(returnType, name, isStatic, accessLevel, SymbolStyle.Function);
        result.append(indent);
        result.append("sub ");
        boolean isClassDefScope = isClassDefScope();
        boolean isConstructor = isClassDefScope() && CONSTRUCTOR_NAME.equals(name);
        result.append(isConstructor ? "new" : info.getStyledName());
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope(FUNCTION_DEF_SCOPE_TYPE, name);
        if (isConstructor) {
            result.append(simpleStatement("my $class = shift @_"));
            // A derived class starts with the object built by the base class constructor
            result.append(simpleStatement(getScope(1).superclass != null ? "my $self = $class->SUPER::new()" : "my $self = {}"));
            for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                decl.anyType().accept(this);
                TypeData argType = getNodeType(decl.anyType());
                if (argType.isListType() || argType.isMapType() || argType.isTupleType()) {
                   argType = argType.makeReference(true);      // Perl passes references
                }
                info = addLocalSymbol(argType, decl.newID().accept(this), false, null, SymbolStyle.Method);
                result.append(simpleStatement("my $" + info.getStyledName() + " = shift @_"));
            }
            if (ctx.argDeclList().vararg != null) {
                addLocalSymbol("[any]", "varargs", false, null, SymbolStyle.FunctionArgument);
                result.append("my @varargs = @_" + statementEnd);
            }
            if (ctx.argDeclList().argDeclClause().size() > 0) result.append("\n");
        } else if (ctx.argDeclList() != null) {
            if (ctx.argDeclList().vararg != null) {
                if (isClassDefScope && ctx.isStatic == null) {
                    result.append(simpleStatement("my $self = shift @_"));
                }
                for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                    decl.anyType().accept(this);
                    TypeData argType = getNodeType(decl.anyType());
                    if (argType.isListType() || argType.isMapType() || argType.isTupleType()) {
                        argType = argType.makeReference(true);      // Perl passes references
                    }
                    info = addLocalSymbol(argType, decl.newID().accept(this), false, null, SymbolStyle.FunctionArgument);
                    result.append(simpleStatement("my $" + info.getStyledName() + " = shift @_"));
                }
                addLocalSymbol("[any]", "varargs", false, null, SymbolStyle.FunctionArgument);
                result.append("my @varargs = @_" + statementEnd);
            } else {
                if (isClassDefScope && ctx.isStatic == null || ctx.argDeclList().argDeclClause().size() > 0) {
                    result.append(indent + "my (");
                    boolean isFirst = true;
                    if (isClassDefScope && ctx.isStatic == null) {
                        result.append("$self");
                        isFirst = false;
                    }
                    for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                        decl.anyType().accept(this);
                        TypeData argType = getNodeType(decl.anyType());
                        if (argType.isListType() || argType.isMapType() || argType.isTupleType()) {
                            argType = argType.makeReference(true);      // Perl passes references
                        }
                        info = addLocalSymbol(argType, decl.newID().accept(this), false, null, SymbolStyle.FunctionArgument);
                        if (!isFirst) result.append(", ");
                        result.append("$" + info.getStyledName());
                        isFirst = false;
                    }
                    result.append(") = @_" + statementEnd);
                }
            }
        }

        // Scalar 'inout' arguments alias the caller's variable through $_[n]
        int aliasCount = 0;
        if (!isConstructor && ctx.argDeclList() != null && ctx.argDeclList().vararg == null) {
            int offset = (isClassDefScope && ctx.isStatic == null) ? 1 : 0;
            List<CodegenParser.ArgDeclClauseContext> decls = ctx.argDeclList().argDeclClause();
            for (int i = 0; i < decls.size(); ++i) {
                CodegenParser.ArgDeclClauseContext decl = decls.get(i);
                TypeData argType = getNodeType(decl.anyType());
                if (decl.isInOut != null && argType.isScalarType()) {
                    String argName = getSymbolInfo(decl.newID().getText()).getStyledName();
                    result.append(indent + "for my $" + argName + " ($_[" + (i + offset) + "]) {\n");
                    incrIndentLevel();
                    ++aliasCount;
                }
            }
        }
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        for (int i = 0; i < aliasCount; ++i) {
            decrIndentLevel();
            result.append(indent + "}\n");
        }
        if (isConstructor) {
            result.append(simpleStatement("bless $self, $class"));
            result.append(simpleStatement("return $self"));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override public String visitReturn(CodegenParser.ReturnContext ctx) {
        if (ctx.expr() != null) {
            String returnVal = ctx.expr().accept(this);
            TypeData returnType = getNodeType(ctx.expr());
            if (!returnType.isReferenceType() && (returnType.isListType() || returnType.isMapType() || returnType.isTupleType())) {
                returnVal = composeReference(returnVal);
            }
            return simpleStatement("return " + returnVal);
        } else {
            return simpleStatement("return");
        }
    }

    @Override public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope(MAIN_SCOPE_TYPE, "");
        StringBuilder result = new StringBuilder();
        result.append(indent + "MAIN:\n");
        appendBlockBegin(result);
        incrIndentLevel();
        if (pragmaDefined(UNICODE_PRAGMA)) {
            result.append(simpleStatement("binmode(STDOUT, \":utf8\")"));
            result.append(simpleStatement("binmode(STDERR, \":utf8\")"));
            result.append(simpleStatement("binmode(STDIN, \":utf8\")"));
        }

        if (pragmaDefined(USE_CMD_ARGS_PRAGMA) && pragmaDefined(UNICODE_PRAGMA)) {
            result.append(indent + "foreach my $arg (@ARGV) ");
            appendBlockBegin(result);
            incrIndentLevel();
            result.append(simpleStatement("utf8::decode($arg)"));
            decrIndentLevel();
            appendBlockEnd(result);
        }

        result.append(visitChildren(ctx));
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

/*
sub new {
   my $class = shift;
   my $self = {
      _firstName => shift,
      _lastName  => shift,
      _ssn       => shift,
   };
   # Print all the values just for clarification.
   print "First Name is $self->{_firstName}\n";
   print "Last Name is $self->{_lastName}\n";
   print "SSN is $self->{_ssn}\n";
   bless $self, $class;
   return $self;
}

sub setFirstName {
   my ( $self, $firstName ) = @_;
   $self->{_firstName} = $firstName if defined($firstName);
   return $self->{_firstName};
}
*/
    
    @Override public String visitExtendsClause(CodegenParser.ExtendsClauseContext ctx) {
        return "\n" + indent + "\tour @ISA = ('" + registerSuperclass(ctx) + "');\n";
    }

    @Override public String visitImplementsClause(CodegenParser.ImplementsClauseContext ctx) {
        // Perl has no interfaces
        return "";
    }

    @Override public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
        setCurrentContext(ctx);
        String className = ctx.newID().accept(this);
        SymbolInfo scope = newScope(CLASS_DEF_SCOPE_TYPE, className);
        addLocalSymbol("≤" + className + "≥", "this", false, "", SymbolStyle.LocalVariable);
        StringBuilder result = new StringBuilder();
        result.append("package ");
        result.append(scope.getStyledName());
        result.append(" ");
        appendBlockBegin(result);
        if (ctx.extendsClause() != null) result.append(" " + ctx.extendsClause().accept(this));
        if (ctx.implementsClause() != null) result.append(" " + ctx.implementsClause().accept(this));
        incrIndentLevel();
        for (CodegenParser.ClassMemberContext s : ctx.classMember()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        result.append("\n");
//        result.append(simpleStatement("package main"));
        return result.toString();
    }

    /******************************************************************************
     * The TryCatch module and strict mode don't accept non-ASCII identifiers
     * (such as the function name π or the enum constant μs), so replace each such
     * character with an ASCII name: Greek letters by their letter name (π -> pi,
     * μ -> mu) and anything else by u<hex code point>.
     *****************************************************************************/
    static String asciiIdentifier(String id) {
        boolean ascii = true;
        for (int i = 0; i < id.length(); ++i) {
            if (id.charAt(i) > 127) { ascii = false; break; }
        }
        if (ascii) return id;
        StringBuilder sb = new StringBuilder();
        id.codePoints().forEach(cp -> {
            if (cp < 128) {
                sb.append((char) cp);
            } else {
                String name = Character.getName(cp);
                if (name != null && name.startsWith("GREEK SMALL LETTER ")) {
                    sb.append(name.substring("GREEK SMALL LETTER ".length()).toLowerCase().replace(' ', '_'));
                } else if (name != null && name.startsWith("GREEK CAPITAL LETTER ")) {
                    String n = name.substring("GREEK CAPITAL LETTER ".length()).toLowerCase().replace(' ', '_');
                    sb.append(Character.toUpperCase(n.charAt(0))).append(n.substring(1));
                } else {
                    sb.append("u").append(Integer.toHexString(cp));
                }
            }
        });
        return sb.toString();
    }

    @Override
    public String applyCodeStyle(String id, SymbolStyle style) {
        return asciiIdentifier(super.applyCodeStyle(id, style));
    }

    @Override
    public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        setCurrentContext(ctx);
        String result = "";
        if (ctx.existingID().getText().equals("byte_buffer")) {
            result = "[(0) x (" + ctx.expr0List().accept(this) + ")]";
            setNodeType(ctx, "<" + ctx.existingID().getText() + ">");
        } else {
            result = "new " + ctx.existingID().accept(this) +
                    "(" + ctx.expr0List().accept(this) + ")";
            setNodeType(ctx, "≤" + ctx.existingID().getText() + "≥");
        }
        return result;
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

//    # Direction.pm
//    package Direction;
//    use Class::Enum qw(Left Right);
    @Override public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        setCurrentContext(ctx);
        String enumName = ctx.newID().getText();
        SymbolInfo parentScope = getTopUserTypeDefScope();
        SymbolInfo info = newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        String qualifiedEnumName = info.getStyledName();
        if (!parentScope.isGlobal())
            qualifiedEnumName = getFullyQualifiedName(parentScope) + classMemberAccessOp + info.getStyledName();
        result.append("package " + qualifiedEnumName + " {\n");
        result.append(indent);
        boolean hasInitializers = false;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (ctx.scalarInit(i).expr() != null) {
                hasInitializers = true;
                break;
            }
        }
        if (hasInitializers)
            result.append("use Class::Enum (\n");
        else
            result.append("use Class::Enum qw(\n");
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥", this);
        boolean isFirst = true;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (hasInitializers) {
                if (!isFirst)
                    result.append(",\n");
                result.append(indent);
            } else {
                if (!isFirst)
                    result.append(" ");
                else
                    result.append(indent);
            }
            info = addLocalSymbol(scalarInitType, ctx.scalarInit(i).newID().getText(), isEnumDefScope(), null, SymbolStyle.EnumConstant);
            String name = hasInitializers ?
                '"' + info.getStyledName() + '"':
                info.getStyledName();
            result.append(name);
            if (ctx.scalarInit(i).expr() != null) {
                result.append(" => { ordinal => ");
                result.append(ctx.scalarInit(i).expr().accept(this));
                result.append(" }");
            }
            isFirst = false;
        }
        result.append("\n");
        decrIndentLevel();
        result.append(indent + ");\n");
        result.append(indent + "}\n");
        scalarInitType = null;
        deleteScope();
        result.append("\n");
        return result.toString();
}

    @Override public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("print ");
        if (ctx.expr().size() > 0) {
            boolean first = true;
            for (int i = 0; i < ctx.expr().size(); ++i) {
                String text = ctx.expr(i).accept(this);
                if (getNodeType(ctx.expr(i)).isBooleanType())
                    text = "(" + text + " ? \"true\" : \"false\")";
                if (first) {
                    result.append(text);  
                    first = false;
                } else {
                    result.append(", ");
                    result.append(text);  
                }
            }
        }
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        if (ctx.expr().size() > 0) {
            boolean first = true;
            for (int i = 0; i < ctx.expr().size(); ++i) {
                String text = ctx.expr(i).accept(this);
                if (getNodeType(ctx.expr(i)).isBooleanType())
                    text = "(" + text + " ? \"true\" : \"false\")";
                if (first) {
                    result.append(text);  
                    first = false;
                } else {
                    result.append(", ");
                    result.append(text);  
                }
            }
        }
        int lastCharPos = result.length() - 1;
        if (lastCharPos > 0 && result.charAt(lastCharPos) == '"') {
            result.deleteCharAt(lastCharPos);
            result.append("\\n\"");
        } else {
            if (ctx.expr().size() > 0) result.append(", ");
            result.append("\"\\n\"");
        }
        if (result.charAt(0) == '('){
            result.append(')');
            appendStatementEnd(result);
            return indent + "print(" + result.toString();
        } else {
            appendStatementEnd(result);
            return indent + "print " + result.toString();
        }
    }

    @Override public String visitElseIfClause(CodegenParser.ElseIfClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + blockClose + " elsif (" + expr + ") ");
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

    @Override
    public String convertSwitchToIfElse(CodegenParser.SwitchContext ctx, String equalsOp) {
        StringBuilder result = new StringBuilder();
        boolean firstCase = true;
        String switchExpr = ctx.expr().accept(this);
        for (CodegenParser.CaseClauseContext s : ctx.caseClause()) {
            if (firstCase) result.append(indent + "if " + stringCaseClause(s, switchExpr, equalsOp));
            else result.append(indent + blockClose + " elsif " + stringCaseClause(s, switchExpr, equalsOp));
            firstCase = false;
        }        
        if (ctx.defaultClause() != null) result.append(indent + blockClose + " else " + stringDefaultClause(ctx.defaultClause()));
        appendBlockEnd(result);
        return result.toString();
    }

    @Override public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.newID().getText();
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
            result.append("my ");
        }
        String actualLoopVar = decorateMember(info.getStyledName(), "$");
        result.append(actualLoopVar);
        result.append(" = ");
        result.append(ctx.range().expr(0).accept(this));
        result.append("; ");
        if (rangeType.equalsIgnoreCase("FRANGE")) {
            result.append(actualLoopVar);
            result.append(countDown ? " > " : " < ");
            result.append(ctx.range().expr(1).accept(this));
        } else if (rangeType.equalsIgnoreCase("IRANGE")) {
            result.append(actualLoopVar);
            result.append(countDown ? " >= " : " <= ");
            result.append(ctx.range().expr(1).accept(this));
        } else {
            result.append(actualLoopVar);
            result.append(countDown ? " > " : " < ");
            result.append(ctx.range().expr(1).accept(this));
        }
        result.append("; ");
        String expr2 = ctx.range().expr(2) == null ? "1" : ctx.range().expr(2).accept(this);
        if (expr2.equals("1")) {
            result.append("++");
            result.append(actualLoopVar);
        } else if (expr2.equals("-1")) {
            result.append("--");
            result.append(actualLoopVar);
        } else if (countDown) {
            result.append(actualLoopVar);
            result.append(" -= ");
            result.append(expr2.substring(1));
        } else {
            result.append(actualLoopVar);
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

        result.append(indent + "foreach my ");
        result.append("$" + info.getStyledName());
        result.append(" (");
        result.append(listType.isStringType()? "split('', " + list + ")" : listType.isReferenceType() ? composeDereference(list, listType) : list);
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
            result.append("my ");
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

    @Override public String visitBreak(CodegenParser.BreakContext ctx) {
        return simpleStatement("last");
    }

    @Override public String visitContinue(CodegenParser.ContinueContext ctx) {
        return simpleStatement("next");
    }

    @Override public String visitSwitch(CodegenParser.SwitchContext ctx) {
        String node = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        String equalsOp = type.isStringType() || type.isCharType() ? "eq" : "==";
        return convertSwitchToIfElse(ctx, equalsOp);
    }

    @Override public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        requires.add("use Nice::Try;");
        setCurrentContext(ctx);
        TypeData type = new TypeData("<basic_exception>", this);
        String id = ctx.newID() == null ? "ex" : ctx.newID().getText();
        if (ctx.scalarType() != null) {
            ctx.scalarType().accept(this);
            type = getNodeType(ctx.scalarType());
        } else if (ctx.userType() != null) {
            ctx.userType().accept(this);
            type = getNodeType(ctx.userType());
        }
        StringBuilder result = new StringBuilder();
        newScope("Catch", type.getGenericTypeName());
        SymbolInfo info = addLocalSymbol(type, id, false, null, SymbolStyle.LocalVariable);
        result.append(indent).append(blockClose).append(" catch (");
        result.append(type.getActualTypeName());
        result.append(" $").append(info.getStyledName()).append(") ");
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
        warning(true, "Perl doesn't support finally/defer blocks!");
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        appendBlockEnd(result);
        result.append(indent + "# Perl doesn't support true finally blocks\n");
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

    @Override public String visitThrow(CodegenParser.ThrowContext ctx) {
        String type = ctx.getChild(1).accept(this);
        StringBuilder result = new StringBuilder(indent);
        result.append("die ");
        result.append(type);
        result.append("->new(" + (ctx.expr() != null ? ctx.expr().accept(this) : "") + ")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(ASSERT_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("::assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("::assert(" + expr + ")");
            }
        }
        return "";
    }

    @Override public String visitInvariant(CodegenParser.InvariantContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(ASSERT_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("::assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("::assert(" + expr + ")");
            }
        }
        return "";
    }

    @Override public String visitPrecondition(CodegenParser.PreconditionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(ASSERT_IMPORT);
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("::assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("::assert(" + expr + ")");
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
                return simpleStatement("::assert(" + expr + ", " + msg + ")");
            } else {
                return simpleStatement("::assert(" + expr + ")");
            }
        }
        return "";
    }

    @Override
    public String visitDebug(CodegenParser.DebugContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            requires.add(UTILS_IMPORT);
            String condExpr = "1, ";
            List<ExprContext> list = ctx.expr();
            if (ctx.condExpr != null) {
            	condExpr = ctx.condExpr.accept(this) + ", ";
            	list = new ArrayList<>(list);
            	list.remove(0);
            }
            return simpleStatement("Utils::debug(" + condExpr + concatExprArrayAsString(list) + ")");
        }
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitVariable(CodegenParser.VariableContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.existingID().getText();
        debug(true, "visitVariable existingID: " + name);
        String literal = getLiteral(name);
        if (literal != null) {
            setNodeType(ctx, getLiteralType(name));
            return literal;
        }
        StringBuilder result = new StringBuilder();
        SymbolInfo symbolInfo = getSymbolInfo(name);
        debug(true, "visitVariable SymbolInfo: " + symbolInfo);
        SymbolInfo scope = getSymbolScope(name);
        debug(true, "visitVariable Scope: " + scope);
        if (symbolInfo == null)         // What to do with other special Perl variables like $MATCH, etc.
            setNodeType(ctx, undefinedType);
        else
            setNodeType(ctx, symbolInfo);
        TypeData type = getNodeType(ctx);
        boolean isReference = type.isReferenceType();
        String decoration = "";
        if (isReference || type.isScalarType() || type.isUserType() || type.isTupleType()) {
            decoration = "$";
        }
        if (!isReference) {
            if (type.isListType())
                decoration = "@";
            else if (type.isMapType())
                decoration = "%";
        }
        result.append(decorateMember(name, decoration));
        return result.toString();
    }

    @Override
    public String visitObjectMemberAccess(CodegenParser.ObjectMemberAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String object = "";
        TypeData objectType = null;
        if (ctx.object().variable() != null) {
            object = ctx.object().variable().accept(this);
            objectType = getNodeType(ctx.object().variable());
        } else if (ctx.object().listSubscript() != null) {
            object = ctx.object().listSubscript().accept(this);
            objectType = getNodeType(ctx.object().listSubscript());
        } else if (ctx.object().mapLookup() != null) {
            object = ctx.object().mapLookup().accept(this);
            objectType = getNodeType(ctx.object().mapLookup());
        } else if (ctx.object().tupleSubscript() != null) {
            object = ctx.object().tupleSubscript().accept(this);
            objectType = getNodeType(ctx.object().tupleSubscript());
        }
        if (!isBlank(object)) {
            result.append(object);
            result.append(instanceMemberAccessOp);
        }
        String member = ctx.existingID().getText();
        SymbolInfo type = getSymbolInfo(member, objectType != null ? objectType.getGenericTypeName() : null);
        if (type != null) {
            String decoration = hasClassAccessDecoration && type.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        result.append("{'").append(type.getStyledName()).append("'}");
        setNodeType(ctx, type);
        return result.toString();
    }

   @Override public String visitMemberAccess(CodegenParser.MemberAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String object = ctx.objectRef().accept(this);
        TypeData objectType = getNodeType(ctx.objectRef());
        if (!isBlank(object)) {
            result.append(object);
            result.append(instanceMemberAccessOp);
        }
        String member = ctx.existingID().accept(this);
        SymbolInfo type = getSymbolInfo(member, objectType.getGenericTypeName());
        if (type != null) {
            String decoration = hasClassAccessDecoration && type.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        result.append("{'").append(type.getStyledName()).append("'}");
        setNodeType(ctx, type);
        return result.toString();
    }

    @Override public String visitMethodAccess(CodegenParser.MethodAccessContext ctx) {
        String result = super.visitMethodAccess(ctx);
        return result.startsWith("$") ? result : "$" + result;
    }

    @Override public String visitStaticMemberAccess(CodegenParser.StaticMemberAccessContext ctx) {
        String result = super.visitStaticMemberAccess(ctx);
        debug(true, "visitStaticMemberAccess nodetype: " + getNodeType(ctx));
        // Look the member up by its source names; the generated result holds styled names (SEC for sec)
        String[] names = ctx.existingID().stream().map(e -> e.getText()).toArray(String[]::new);
        SymbolInfo info = names.length == 2 ? getSymbolInfo(names[1], names[0]) : null;
        if (info == null) info = getSymbolInfoByFullyQualifiedName(names);
        if (info != null && info.getParent() != null && info.getParent().isEnumDef())
            return getFullyQualifiedName(info);
        if (getNodeType(ctx).isEnumType())
            return getFullyQualifiedName(result);
        else return decorateMember(result);
    }

    @Override public String visitStaticMethodAccess(CodegenParser.StaticMethodAccessContext ctx) {
        return super.visitStaticMethodAccess(ctx);
    }

    @Override public String visitFunctionCall(CodegenParser.FunctionCallContext ctx) {
        setCurrentContext(ctx);
        if (!(ctx.getParent() instanceof CodegenParser.ObjectMethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.MethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.StaticMethodAccessContext))  {
            Tuple.T2<String, String> macro = substituteMacro(ctx);
            if (macro != null) {
                // Fix malformed substitute with qr//
                // Bad macro looks like s/qr/b.d/gi/???/
                // Should be s/b.d/???/gi
                String fixedMacro = Pattern.compile("s/qr/(.*?)(?<!\\\\)/g?(i?)/(.*?)(?<!\\\\)/").matcher(macro.first()).replaceFirst("s/$1/$3/$2");
                // Fix malformed match with qr//
                // Bad macro looks like m/qr/\w+/gi/
                fixedMacro = Pattern.compile("m/qr/(.*?)(?<!\\\\)/g?(i?)/").matcher(fixedMacro).replaceFirst("m/$1/$2");
                setNodeType(ctx, macro.second());
                return fixedMacro;
            }
        }
        String result = processFunctionCall(ctx);
        if (!(ctx.getParent() instanceof CodegenParser.ObjectMethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.MethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.StaticMethodAccessContext) &&
                isInsideClassDef()) {
            // Inside "package Class { }" a plain call looks for Class::name, so name main explicitly
            SymbolInfo scope = getSymbolScope(ctx.existingID().getText());
            SymbolInfo info = getSymbolInfo(ctx.existingID().getText());
            if (scope != null && scope.isGlobal() && info != null && info.style == SymbolStyle.Function) {
                return "main::" + result;
            }
        }
        if ((alwaysPrefixThis || alwaysPrefixStaticClass) && 
                !(ctx.getParent() instanceof CodegenParser.ObjectMethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.MethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.StaticMethodAccessContext))  {
            SymbolInfo type = getSymbolInfo(ctx.existingID().getText());
            SymbolInfo scope = getSymbolScope(ctx.existingID().getText());
            if (type != null && !type.isStatic && scope != null && scope.isClassDef()) {
                result = "$" + result;
            }
        }
        return result;
    }

    @Override public String visitListSubscript(CodegenParser.ListSubscriptContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.variable().accept(this);
        TypeData lvalueType = getNodeType(ctx.variable());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(name);
        if (lvalueType.isReferenceType()) {
            result.append(instanceMemberAccessOp);
        }
        result.append('[');
        result.append(ctx.expr().accept(this));
        result.append(']');
        return result.toString(); 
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
        debug(true, "visitMapLookup: " + name + " ");
        result.append(name);
        if (lvalueType.isReferenceType()) {
            result.append(instanceMemberAccessOp);
        }
        result.append('{');
        result.append(ctx.expr().accept(this));
        result.append('}');
        return result.toString(); 
}
    @Override
    public String visitListSubscriptLValue(CodegenParser.ListSubscriptLValueContext ctx) {
        setCurrentContext(ctx);
        String expr0 = ctx.lvalue().accept(this);
        String expr1 = ctx.expr().accept(this);
        TypeData expr0type = getNodeType(ctx.lvalue());
        TypeData expr1type = getNodeType(ctx.expr());
        precondition(expr1type.isIntegerType(), "List subscript must be integer not " + expr1type);
        if (expr0type != null) {
            setNodeType(ctx, expr0type.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        return expr0 + (expr0type.isReferenceType() ? instanceMemberAccessOp : "") + '[' + expr1 + ']';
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
        debug(true, "visitMapLookup: " + map + " ");
        result.append(map);
        if (maptype.isReferenceType()) {
            result.append(instanceMemberAccessOp);
        }
        result.append('{');
        result.append(ctx.expr().accept(this));
        result.append('}');
        return result.toString();
    }

    @Override
    public String visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx) {
        setCurrentContext(ctx);
        String expr0 = ctx.expr(0).accept(this);
        String expr1 = ctx.expr(1).accept(this);
        TypeData expr0type = getNodeType(ctx.expr(0));
        TypeData expr1type = getNodeType(ctx.expr(1));
        precondition(expr1type.isIntegerType(), "List subscript must be integer not " + expr1type);
        if (expr0type != null) {
            setNodeType(ctx, expr0type.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        return expr0 + (expr0type.isReferenceType() ? instanceMemberAccessOp : "") + '[' + expr1 + ']';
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
        debug(true, "visitMapLookup: " + map + " ");
        result.append(map);
        if (maptype.isReferenceType()) {
            result.append(instanceMemberAccessOp);
        }
        result.append('{');
        result.append(ctx.expr(1).accept(this));
        result.append('}');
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
        result.append(name);
        result.append(instanceMemberAccessOp);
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
        result.append(instanceMemberAccessOp);
        result.append("[");
        result.append(which - 1);
        result.append("]");
        return result.toString();
    }

    @Override public String visitMapItem(CodegenParser.MapItemContext ctx) {
        setCurrentContext(ctx);
        return ctx.expr(0).accept(this) + " => " + ctx.expr(1).accept(this);
    }

//////////////////////////////////////////////////////////////////////////////
//Assignment Expression Rules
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
            fatal(!getNodeType(ctx.lvalue()).isStringType(), "String append not on string type");
            result.append(op1);
            result.append(' ');
            result.append(".=");
            result.append(' ');
            result.append(op2);
        } else if ((op.equals("+=") || op.equals("-=")) && op2.equals("1")) {
            if (op.equals("+=")) {
                result.append("++");
                result.append(op1);
            } else {
                result.append("--");
                result.append(op1);
            }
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
            result.append(" = Utils::");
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
        result.append("Utils::messageFormat(");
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
        setNodeType(ctx, "<string>");
        return ctx.expr().accept(this);
    }

    @Override public String visitCharCast(CodegenParser.CharCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        return ctx.expr().accept(this);
    }

    @Override public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        return "int(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        return "int(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return "int(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitLongCast(CodegenParser.LongCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<long>");
        return "int(" + ctx.expr().accept(this) + ")";
    }

    @Override public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        return ctx.expr().accept(this);
    }

    @Override public String visitListSize(CodegenParser.ListSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String list = ctx.variable().accept(this);
        if (getNodeType(ctx.variable()).isReferenceType())
            list = "@{" + list + "}";
        return "scalar(" + list + ")";
    }
    
    @Override public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String map = ctx.variable().accept(this);
        if (getNodeType(ctx.variable()).isReferenceType())
            map = "%" + map;
        return "scalar(keys(" + map + "))";
    }
    
    // Mapkeys as loop iterator
    @Override public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        if (getNodeType(ctx.variable()).isReferenceType())
            mapname = "%" + mapname;
        return "keys(" + mapname + ")";
    }
    
    @Override public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        keysType = keysType.makeReference(true);
        debug(true, "visitMapKeysAsList hash type = " + getNodeType(ctx.variable()));
        debug(true, "visitMapKeysAsList keys type = " + keysType);
        setNodeType(ctx, keysType);
        if (getNodeType(ctx.variable()).isReferenceType())
            mapname = "%" + mapname;
        return "[keys(" + mapname + ")]";
    }
    
//////////////////////////////////////////////////////////////////////////////
// Operator Rules
//////////////////////////////////////////////////////////////////////////////

    @Override public String visitExponentiation(CodegenParser.ExponentiationContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(" ** ");
        result.append(ctx.expr(1).accept(this));
        
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Exponentiation operands must be numbers not " + opType1 + " and " + opType2);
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
                result.append("Utils::complement32(");
                result.append(expr);
                result.append(")");
                break;
            case "&":
                setNodeType(ctx, opType);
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
            if (i != 0)
            	result.append(" . ");
            result.append(s);
        }
        return result.toString();
    }

    @Override public String visitEquivalenceOps(CodegenParser.EquivalenceOpsContext ctx) {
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
                || opType1.isCharType() && opType2.isCharType()
                || opType1.isEnumType() && opType2.isEnumType(), "Equivalence operands must be numbers, booleans, char or enums not " + opType1 + " and " + opType2);
        setNodeType(ctx, "<bool>");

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
        // Native Perl right shift is unsigned (logical)
        if (op.equals(">>")) {
            op = "arshift32";
        } else if (op.equals(">>>")) {
            op = "rshift32";
        } else if (op.equals("<<")) {
            op = "lshift32";
        }
        
        result.append("Utils::");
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
        result.append("Utils::bitwiseAnd32(");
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
        result.append("Utils::bitwiseOr32(");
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
        result.append("Utils::bitwiseXOr32(");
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
            text = "Utils::convertToSigned32(" + text + ")";
        }
        return text;
    }

    @Override
    public String processEscapes(String s) {
        String patternString = "\\\\u\\\\\\{([0-9a-fA-F]+)\\\\\\}";
        Pattern pattern = Pattern.compile(patternString);
        Matcher matcher = pattern.matcher(s);
        StringBuilder result = new StringBuilder();
        while(matcher.find()){
            String h = matcher.group(1);
            int codepoint = Integer.parseInt(h, 16);
            if (codepoint < 0x80) {
                h = "0" + h;
                h = h.substring(h.length() - 2);
                h = "\\x" + h;
            } else {
                h = "\\x{" + h + '}';
            }
            matcher.appendReplacement(result, matcher.quoteReplacement(h));
        }
        matcher.appendTail(result);
        // Replace printf() newline \N with regular newline
        return result.toString().replaceAll("\\\\N", "\\\\n");
    }
    
    @Override public String visitChar(CodegenParser.CharContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String s = ctx.CHAR().getText();
        int len = s.length();
        String result = s.substring(1, len - 1);
        result = result.toString().replaceAll("\\\\'", "'");
        result = result.replaceAll("\"", "\\\\\"");
        result = result.replaceAll("\\$", "\\\\\\$");
        result = result.replaceAll("@", "\\\\@");
        result = result.replaceAll("%", "\\\\%");
        result = result.replaceAll("\\[", "\\\\\\[");
        result = result.replaceAll("\\]", "\\\\\\]");
        result = result.replaceAll("\\{", "\\\\\\{");
        result = result.replaceAll("\\}", "\\\\\\}");
        result = processEscapes(result);
        return '"' + result + '"';
    }

    @Override public String visitString(CodegenParser.StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String s = ctx.STRING().getText();
        s = s.charAt(0) == '"' ? s : s.substring(1);
        int len = s.length();
        String result = s.substring(1, len - 1);
        result = result.replaceAll("\\$(?![0-9]\\b)", "\\\\\\$");
        result = result.replaceAll("@", "\\\\@");
        result = result.replaceAll("%", "\\\\%");
        result = result.replaceAll("\\[", "\\\\\\[");
        result = result.replaceAll("\\]", "\\\\\\]");
        result = result.replaceAll("\\{", "\\\\\\{");
        result = result.replaceAll("\\}", "\\\\\\}");
        result = processEscapes(result);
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
        regex = "qr/" + regex + "/";
        if (isCaseInsensitive) regex += "i";
        return regex;
    }

    public static void main(String[] args) throws Exception {
        CodegenPerlVisitor visitor = new CodegenPerlVisitor();
        genericMain(args, visitor);
    }

    /** Perl: global functions live in package main, and a plain call inside a class looks in the class package. */
    @Override
    protected String globalFunctionCall(CodegenParser.StaticMethodAccessContext ctx, String styledName, String call) {
        return "main::" + call;
    }
}
