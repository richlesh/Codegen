package org.pureprogrammer;

import java.text.MessageFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.pureprogrammer.CodegenParser.ExprContext;

public class CodegenRustVisitor extends CodegenGenericLanguageVisitor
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

    public CodegenRustVisitor() {
        language = "rs";
        alwaysPrefixThis = true;
        alwaysPrefixStaticClass = true;
        hasAuto = false;
        hasFunctionDefThrows = true;		// Not actually throws but Result<> error return
        hasFunctionDefNoExcept = true;
        hasDelete = false;
		hasNoAccess = true;
        shouldPassRefStrings = true;
        charTypeIsNumber = true;
        hasIncrementOp = false;
        passStringsAsRefs = true;
        classMemberAccessOp = "::";
        instanceMemberAccessOp = ".";
        STATIC = "static ";
        CONST = "const ";

        setPragma("language", language);
        info(true, "Language: " + language);

        actualTypes = Stream.of(new Object[][] { 
            { "void", "()"}, 
            { "bool", "bool" }, 
            { "byte", "u8" },
            { "byte_buffer", "[u8; %s]" },
            { "char", "char" },
            { "short", "i16" }, 
            { "int16", "i16" }, 
            { "int", "isize" }, 
            { "uint", "usize" }, 
            { "int32", "i32" }, 
            { "long", "i64" }, 
            { "int64", "i64" }, 
            { "double", "f64" }, 
            { "char*", "&'static str" },
            { "string", "String" }, 
            { "getbyte_t", "u8" }, 
            { "codepoint_t", "u32" },
            { "basic_exception", "utils::CustomError::GenericError" },
            { "runtime_exception", "utils::CustomError::RuntimeError" },
            { "number_format_exception", "utils::CustomError::NumberFormatError" },
            { "invalid_argument_exception", "utils::CustomError::InvalidArgumentError" },
            { "io_exception", "utils::CustomError::IOError" },
            { "regex", "Regex" },
            { "filehandle", "BufReader<File>" },
            { "ifilehandle", "BufReader<File>" },
            { "ofilehandle", "BufWriter<File>" },
            { "ifilehandleBinary", "BufReader<File>" },
            { "ofilehandleBinary", "BufWriter<File>" },
       }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));
        
        literals = Stream.of(new Object[][] {
            { "NULL", "None" },
            { "STDIN", "std::io::stdin()" },
            { "STDOUT", "std::io::stdout()" },
            { "STDERR", "std::io::stderr()" },
            { "EOF", "None" },
            { "ARGC", "(args.len() as isize - 1) -> <int>" },
            { "PROGRAM_NAME", "utils::program_name().expect(\"program name should not be empty!\") -> <string>" },
            { "TRUE", "true" },
            { "FALSE", "false" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));
        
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
            { "~", "!"},
            { "&", "&mut "}
        });

        UTILS_IMPORT = "#[macro_use]\nmod utils;";
        stdRequires = Stream.of(new Object[][] { 
            { "utils::", UTILS_IMPORT},
            { "RegexBuilder::", "use regex::{RegexBuilder};"},
            { "error::", "use std::{error};"},
            // File handle types can appear in signatures without a call that opens a file
            { "<File>", "use std::fs::{File};"},
            { "list_to_string!", UTILS_IMPORT},
            { "map_to_string!", UTILS_IMPORT},
            { "tuple_to_string", UTILS_IMPORT},
            { "BufReader<", "use std::io::{BufReader};"},
            { "BufWriter<", "use std::io::{BufWriter};"}
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        varReplacements = Stream.of(new Object[][] {
                {"this", "self"},
                {"this_", "self"},           // Optional this
                {"_this", "self"}            // Optional this, needed because of Rust tempname()
        }).collect(Collectors.toMap(data -> (String) data[0], data -> (String) data[1]));

        // Can be UpperCamelCase, lowerCamelCase, SCREAMING_SNAKE_CASE, snake_case
        codeStyles = Utils.map(new Object[][] {
                {"_P", "snake_case"},                   // Module
                {"_C", "UpperCamelCase"},               // Types
                {"_I", "UpperCamelCase"},               // Interfaces
                {"_E", "UpperCamelCase"},               // Enum Constants
                {"_F", "snake_case"},                   // Functions
                {"_M", "snake_case"},                   // Methods
                {"_V", "snake_case"},                   // Function Arguments
                {"_v", "snake_case"},                   // Local Variables
                {"_m", "snake_case"},                   // Members
                {"_K", "SCREAMING_SNAKE_CASE"},         // Constants
                {"_S", "SCREAMING_SNAKE_CASE"},         // Statics
                {"_T", "UpperCamelCase"},               // Type Parameters
        });

        backtickStringFormat = new MessageFormat("String::from_utf8(Command::new(\"sh\").arg(\"-c\").arg(\"{0}\").arg(\"{1}\").output().expect(\"failed to execute process\").stdout).unwrap()");
        enumInitializerFormat = " = {0}";
        enumInitializerMethod = EnumInitializerMethod.ALWAYS;
    }

    public void initialize() {
        super.initialize();
        lazyStatics.clear();
        globalAtomics.clear();
        mutexGlobals.clear();
        atomicGlobals.clear();
        lazyStringConstants.clear();
        lazyScalarConstants.clear();
        regexStatics.clear();
        boxedClasses.clear();
    }

    public String tempName(String s) {
        if (s != null && !"_".equals(s)) {
            if (s.endsWith("_"))
                s = "_" + s.substring(0, s.length() - 1);
        }
        return s == null ? "" : s;
    }

    /**
     * Returns the language specific type for a value type.
     * Only works for scalars and user types
     * @param s type to convert
     * @return Language specific type
     */
    @Override
    public String getLanguageSpecificTypeName(String s) {
        String type = "";
        type = super.getLanguageSpecificTypeName(s);
        type = type.replaceAll("\\*", "");
        return type;
    }

    // takes the reference of an expression
    public String composeReference(String expr) {
        // &a + b would borrow only a, so parenthesize an expression
        if (expr.matches("[\\w.:]+(\\[[^\\]]*\\])?(\\([^()]*\\))?|\"([^\"\\\\]|\\\\.)*\""))
            return "&" + expr;
        return "&(" + expr + ")";
    }

    public String decorateMember(String name, String prefix) {
        SymbolInfo type = getSymbolInfo(name);
        SymbolInfo scope = getSymbolScope(name);
        String result = type == null ? name : type.getStyledName();
        if (alwaysPrefixThis || alwaysPrefixStaticClass) {
            if (scope != null && scope.isClassDef()) {
                if (hasClassAccessDecoration && type.isPrivate()) {
                    result = privateMemberDecoration + result;
                }
                if (type.isStatic && alwaysPrefixStaticClass) {
                    result = type.getCompositeWithScopeStyledName();
                } else if (!type.isStatic && alwaysPrefixThis && !name.equals("this") && !name.equals("this_")) {
                    if (inConstructor) {
                        // In constructor, class members are shadowed by local variables
                        result = ("$".equals(prefix) ? "{" : "") + result + ("$".equals(prefix) ? "}" : "");
                    } else {
                        result = varReplacements.get("this") + instanceMemberAccessOp +
                                ("$".equals(prefix) ? "{" : "") + result + ("$".equals(prefix) ? "}" : "");
                    }
                }
            }
        }
        if (!isBlank(prefix))
            result = prefix + result;
        debug(true, "decorateMember(" + name + ") = " + result);
        return result;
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
//        if (ctx.name.getText().equals(UNICODE_PRAGMA))
//            literals.put("PROGRAM_NAME", "utils::UTF8_to_wstring(argv[0])");
        return "";
    }

    @Override
    public String composeVarDecl(String name, TypeData type, SymbolStyle style, boolean isFunctionReturnType, boolean isConstructor, boolean isConst, boolean isStatic, boolean useInterface, String initializerList, String singleInitializer) {
        debug(true, "composeVarDecl(" + String.join(", ", name, type.toString()) + ")");
        StringBuilder result = new StringBuilder();
        final String GLOBAL_CONST = "static ref ";
        final String CONST = "let ";
        final String GLOBAL = "static ref mut ";
        final String LOCAL = "let mut ";
        final boolean isOptional = type.isOptionalType();
        if (isClassDefScope() && hasClassAccessPrefix) {
            if (accessLevel.length() > 0) 
                result.append(accessLevel + " ");
        }
//        if (isStatic && isClassDefScope()) result.append("static ");
        SymbolInfo info = addLocalSymbol(type, name, isStatic, accessLevel, style);
        if (isStatic && !isConst && !type.isScalarType() && !type.isVoid() && isGlobalModified(name))
            mutexGlobals.add(info.getCompositeWithScopeStyledName());
        if (type.isScalarType() || type.isUserType()) {
            if (isConst && isStatic) result.append(GLOBAL_CONST);
            else if (isStatic) result.append(GLOBAL);
            // Methods take &mut self, so even a constant object needs a mutable binding
            else if (isConst && !(type.isUserType() && !type.isEnumType())) result.append(CONST);
            else if (isConst) result.append(LOCAL);
            else if (!isClassDefScope()) result.append(LOCAL);
            result.append(isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName());
            if (type.isDefined())
                result.append(":" + type.getActualTypeName());
            if (initializerList != null)
                precondition(true, "Scalars/UserTypes can't be initialized with a list");
            else if (singleInitializer != null && !isClassDefScope())
                result.append(" = " + singleInitializer);
        } else if (type.isListType()) {
            if (isConst && isStatic) result.append(GLOBAL_CONST);
            else if (isStatic) result.append(GLOBAL);
            else if (isConst) result.append(CONST);
            else if (!isClassDefScope()) result.append(LOCAL);
            result.append(isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName());
            result.append(":" + type.getActualTypeName());
            if (initializerList != null) {
               result.append(" = vec![");
               result.append(initializerList);
               result.append("]");
            } else if (singleInitializer != null) {
                result.append(" = ");
                result.append(singleInitializer);
            }
        } else if (type.isMapType()) {
            if (isConst && isStatic) result.append(GLOBAL_CONST);
            else if (isStatic) result.append(GLOBAL);
            else if (isConst) result.append(CONST);
            else if (!isClassDefScope()) result.append(LOCAL);
            result.append(isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName());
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
            if (isConst && isStatic) result.append(GLOBAL_CONST);
            else if (isStatic) result.append(GLOBAL);
            else if (isConst) result.append(CONST);
            else if (!isClassDefScope()) result.append(LOCAL);
            result.append(isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName());
            if (initializerList != null) {
                if (isStatic)
                    result.append(":" + type.getActualTypeName());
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
            result.append(info.getStyledName());
        }
        return result.toString();
    }

    /** True if the named variable is assigned again in the enclosing function or main. */
    private boolean isReassigned(org.antlr.v4.runtime.ParserRuleContext decl, String name) {
        org.antlr.v4.runtime.tree.ParseTree scope = decl;
        while (scope.getParent() != null && !(scope instanceof CodegenParser.FunctionDefContext)
                && !(scope instanceof CodegenParser.MainBlockContext)) {
            scope = scope.getParent();
        }
        return isModifiedIn(scope, name, new HashMap<>());
    }

    /** True if the named variable is the target of a '&&&=' assignment in the enclosing function or main. */
    private boolean isStringAppendTarget(org.antlr.v4.runtime.ParserRuleContext decl, String name) {
        org.antlr.v4.runtime.tree.ParseTree scope = decl;
        while (scope.getParent() != null && !(scope instanceof CodegenParser.FunctionDefContext)
                && !(scope instanceof CodegenParser.MainBlockContext)) {
            scope = scope.getParent();
        }
        return findStringAppend(scope, name);
    }

    private boolean findStringAppend(org.antlr.v4.runtime.tree.ParseTree node, String name) {
        if (node instanceof CodegenParser.AssignExprContext) {
            CodegenParser.AssignExprContext a = (CodegenParser.AssignExprContext) node;
            if (a.getChild(1).getText().equals("&&&=") && a.lvalue().getText().equals(name)) {
                return true;
            }
        }
        // getline(line, ...) reads into the string so it must own its storage
        if (node instanceof CodegenParser.FunctionCallContext) {
            CodegenParser.FunctionCallContext f = (CodegenParser.FunctionCallContext) node;
            if (f.existingID().getText().equals("getline") && !f.expr0List().expr().isEmpty()
                    && f.expr0List().expr(0).getText().equals(name)) {
                return true;
            }
        }
        for (int i = 0; i < node.getChildCount(); ++i) {
            if (findStringAppend(node.getChild(i), name)) return true;
        }
        return false;
    }

    @Override public String visitScalarInit(CodegenParser.ScalarInitContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        TypeData initType = scalarInitType;
        SymbolInfo info = addLocalSymbol(initType, ctx.newID().getText(), isEnumDefScope() || scalarInitIsStatic, null,
                scalarInitIsConst ? SymbolStyle.Constant : scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        String name = info.getStyledName();
        result.append(name);
        String expr = "";
        if (scalarInitType.isDefined()) {
            if (ctx.expr() != null) {
                expr = wrapSome(ctx.expr(), coerceInteger(ctx.expr(), ctx.expr().accept(this), scalarInitType, true), scalarInitType);
                TypeData exprType = getNodeType(ctx.expr());
                if (scalarInitType.isOwnedStringType() && !exprType.isOwnedStringType() && !expr.equals("None")) {
                    // Only a literal can be kept as a &'static str; anything else becomes a String
                    if (!(ctx.expr() instanceof CodegenParser.StringContext)
                            || isStringAppendTarget(ctx, ctx.newID().getText()) || isReassigned(ctx, ctx.newID().getText())) {
                        // The variable is later extended with &&&= so it must own its string
                        expr = "String::from(" + expr + ")";
                    } else {
                        initType = new TypeData("<char*>", this);
                    }
                }
/*            } else if (!isClassDefScope()) {
                if (scalarInitType.isBooleanType())
                    expr = "false";
                else if (scalarInitType.isDoubleType())
                    expr = "0.0";
                else if (scalarInitType.isCharType())
                    expr = "'\\0'";
                else if (scalarInitType.isStringType()) {
                    expr = "\"\"";
                    initType = new TypeData("<char*>", this);
                }else if (scalarInitType.isNumberType())
                    expr = "0";
*/            }
            result.append(":" + initType.getActualTypeName());
        } else {
            if (ctx.expr() != null) {
                expr = ctx.expr().accept(this);
            }
        }
        if (expr.isEmpty() && ctx.expr() == null && !isClassDefScope() && !scalarInitIsStatic
                && initType.isDefined() && !initType.isOptionalType()) {
            // Rust won't use a variable before it is set, even when every path sets it
            if (initType.isDoubleType()) expr = "0.0";
            else if (initType.isIntegerType()) expr = "0";
            else if (initType.isBooleanType()) expr = "false";
            else if (initType.isCharType()) expr = "'\\0'";
            else if (initType.isOwnedStringType()) expr = "String::new()";
        }
        if (ctx.expr() != null) expr = cloneIfBorrowed(ctx.expr(), expr);
        if (isClassDefScope() && !scalarInitIsStatic && !expr.isEmpty()) {
            // Rust struct fields can't have default values; the constructor sets them instead
            fieldInitializers.put(currentStructName + "." + name, expr);
            expr = "";
        }
        if (!expr.isEmpty()) {
            result.append(" = ");
            result.append(expr);
        }
        if (initType.isDefined()) {
            addLocalSymbol(initType, ctx.newID().getText(), isEnumDefScope() || scalarInitIsStatic, null,
                    scalarInitIsConst ? SymbolStyle.Constant : scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        return result.toString();
    }

    @Override
    public String visitScalarDecl(CodegenParser.ScalarDeclContext ctx) {
        setCurrentContext(ctx);
//        scalarInitType = new TypeData(ctx.scalarType(), this);
        boolean isConst = ctx.isFinal != null || ctx.isFinalOpt != null;
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        boolean isClass = isClassDefScope();
        StringBuilder result = new StringBuilder();
        if (isStatic) {
            if (isConst) {
                // static const GLOBAL_CONST: type = value;
                String type = ctx.scalarType().accept(this);
                scalarInitType = getNodeType(ctx.scalarType());
                for (int i = 0; i < ctx.scalarInit().size(); ++i) {
                    if (i != 0) result.append("\n");
                    SymbolInfo info = addLocalSymbol(scalarInitType, ctx.scalarInit(i).newID().accept(this),
                            true, null, scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
                    if (scalarInitType.isOwnedStringType()) {
                        result.append("static ref ");
                    } else {
                        result.append("const ");
                    }
                    if (isClass && isStatic) {
                        result.append(info.getCompositeWithScopeStyledName());
                    } else {
                        result.append(info.getStyledName());
                    }
                    result.append(':');
                    result.append(scalarInitType.getActualTypeName());
                    if (ctx.scalarInit(i).expr() != null) {
                        String init = ctx.scalarInit(i).expr().accept(this);
                        String declName = isClass && isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName();
                        if (scalarInitType.isOwnedStringType()) {
                            lazyStringConstants.add(declName);
                        } else if (Pattern.compile("[\\w)]\\(").matcher(init).find()) {
                            // A const can't call functions or methods, so compute it once in lazy_static
                            int start = result.lastIndexOf("const ");
                            result.replace(start, start + "const ".length(), "static ref ");
                            lazyScalarConstants.add(declName);
                        }
                        result.append(" = ");
                        result.append(ownedString(ctx.scalarInit(i).expr(),
                                coerceInteger(ctx.scalarInit(i).expr(), init, scalarInitType, true), scalarInitType));
                    } else {
                        result.append(" = ");
                        result.append(scalarInitType.isBooleanType() ? "false" : "0");
                    }
                    result.append(";");
                    if (scalarInitType.isOwnedStringType() || result.indexOf("static ref ") >= 0) {
                        // Remove trailing semicolon since lazy_static loop adds one
                        result.setLength(result.length() - 1);
                        lazyStatics.add(result.toString());
                    } else {
                        globalAtomics.add(result.toString());
                    }
                }
            } else if (ctx.scalarType().accept(this) != null && getNodeType(ctx.scalarType()) != null
                    && getNodeType(ctx.scalarType()).isOwnedStringType()) {
                // A global String: a lazy_static constant when the program never changes it,
                // otherwise a Mutex<String>
                scalarInitType = getNodeType(ctx.scalarType());
                for (int i = 0; i < ctx.scalarInit().size(); ++i) {
                    SymbolInfo info = addLocalSymbol(scalarInitType, ctx.scalarInit(i).newID().accept(this),
                            true, null, scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
                    String declName = isClass && isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName();
                    String init = ctx.scalarInit(i).expr() == null ? "String::new()"
                            : ownedString(ctx.scalarInit(i).expr(), ctx.scalarInit(i).expr().accept(this), scalarInitType);
                    if (isGlobalModified(ctx.scalarInit(i).newID().getText())) {
                        mutexGlobals.add(declName);
                        lazyStatics.add("static ref mut " + declName + ":String = " + init);
                    } else {
                        lazyStringConstants.add(declName);
                        lazyStatics.add("static ref " + declName + ":String = " + init);
                    }
                }
            } else {
                // static GLOBAL_DATA: AtomicUsize = AtomicUsize::new(0);
                // An f64 is kept as its bit pattern in an AtomicU64, since Rust has no AtomicF64.
                String type = ctx.scalarType().accept(this);
                scalarInitType = getNodeType(ctx.scalarType());
                boolean isDouble = scalarInitType.isDoubleType();
                String atomicType = isDouble ? "AtomicU64" : "Atomic" + type.substring(0, 1).toUpperCase() + type.substring(1);
                for (int i = 0; i < ctx.scalarInit().size(); ++i) {
                    SymbolInfo info = addLocalSymbol(scalarInitType, ctx.scalarInit(i).newID().accept(this),
                        true, null, scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
                    StringBuilder decl = new StringBuilder();
                    String declName = isClass && isStatic ? info.getCompositeWithScopeStyledName() : info.getStyledName();
                    atomicGlobals.put(declName, isDouble ? "f64" : "int");
                    decl.append("static ").append(declName).append(':').append(atomicType)
                            .append(" = ").append(atomicType).append("::new(");
                    String init;
                    if (ctx.scalarInit(i).expr() != null) {
                        init = ctx.scalarInit(i).expr().accept(this);
                        TypeData initType = getNodeType(ctx.scalarInit(i).expr());
                        if (isDouble && initType != null && initType.isIntegerType())
                            init = "(" + init + ") as f64";
                    } else {
                        init = scalarInitType.isBooleanType() ? "false" : isDouble ? "0.0" : "0";
                    }
                    decl.append(isDouble ? "f64::to_bits(" + init + ")" : init);
                    decl.append(");");
                    globalAtomics.add(decl.toString());
                }
                requires.add("use std::sync::atomic::Ordering;");
                requires.add("use std::sync::atomic::" + atomicType + ";");
            }
            return "";
        }
        if (isClass && hasClassAccessPrefix) {
            if (accessLevel.length() > 0) 
                result.append(accessLevel + " ");
        }
        if (!isClass) {
            // Reading or writing a file changes its handle, so a constant handle is mut too
            boolean fileHandle = isFileHandleType(new TypeData(ctx.scalarType(), this).getGenericTypeName());
            result.append((ctx.isFinal != null || ctx.isFinalOpt != null) && !fileHandle ? "let " : "let mut ");
        } else {
            if (isConst) {
                result.append("const ");
            }
        }
        String prefix = result.toString();
        result.setLength(0);
        ctx.scalarType().accept(this);
        scalarInitType = getNodeType(ctx.scalarType());
        scalarInitIsStatic = ctx.isStatic != null;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (i != 0) result.append(indent);
            result.append(prefix);
            String init_expr = ctx.scalarInit(i).accept(this);
            result.append(init_expr);
            result.append(isClass ? ",\n" : statementEnd);
            String name = ctx.scalarInit(i).newID().accept(this);
//            if (scalarInitType.isDefined()) {
//                addLocalSymbol(scalarInitType, name, true, null);
//                if (isClass && isStatic)
//                    getLocalSymbol(name).setAKA(getScope(0).getName() + "_" + name);
//            }
        }
        result.setLength(result.length() - (isClass ? 2 : statementEnd.length()));      // remove last statementEnd
        scalarInitType = null;
        String r = result.toString();
        // See if we have [u8; %d] = [0; 240] expansion of byte_buffer type
        if (r.contains("[u8; %s]")) {
            Pattern p = Pattern.compile("(\\w+)\\]$");
            Matcher m = p.matcher(r);
            if (r.contains("= [0; ") && m.find()) {
                r = String.format(r, m.group(1));
            } else {
                // Not initialized with new byte_buffer(n), e.g. returned from a function, so the size is unknown
                r = r.replace("[u8; %s]", "Vec<u8>");
            }
        }
        return r;
    }

    @Override
    public String visitListDecl(CodegenParser.ListDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String type = ctx.listType().accept(this);
        scalarInitType = getNodeType(ctx.listType());
        String initList = null;
        String init = null;
        if (ctx.exprList() != null) {
            initList = ctx.exprList().accept(this);
            if (scalarInitType.isListType() && (scalarInitType.getSubtype(1).isDoubleType()
                    || scalarInitType.getSubtype(1).isOwnedStringType())) {
                // Rust won't put integer values in a Vec<f64> or string slices in a Vec<String>
                TypeData element = scalarInitType.getSubtype(1);
                initList = ctx.exprList().expr().stream()
                        .map(e -> ownedString(e, coerceInteger(e, e.accept(this), element, true), element))
                        .collect(Collectors.joining(", "));
            }
            TypeData initType = getNodeType(ctx.exprList().expr(0));
//            if (listType.getSubtype(1).isStringType() && !initType.isOwnedStringType())
//            	listType = new TypeData(null, this, "Vec<&str>", "[<char*>]");
            debug(true, "ListDecl: " + ctx.newID().accept(this) + " = {" + initList + "}");
        } else if (!isClassDefScope()) {
            init = "Vec::new()";
            debug(true, "ListDecl: " + ctx.newID().accept(this) + " = " + init);
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, initList, init));
        if (isStatic) {
            lazyStatics.add(result.toString());
            result.setLength(0);
        }
        return result.toString();
    }

    @Override
    public String visitListDecl2(CodegenParser.ListDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String type = ctx.listType().accept(this);
        scalarInitType = getNodeType(ctx.listType());
        int lastChild = ctx.getChildCount() - 1;
        debug(true, "ListDecl2: " + ctx.newID().accept(this) + "=" + ctx.getChild(lastChild).getText());
        String init = ctx.getChild(lastChild).accept(this);
        if (ctx.getChild(lastChild) instanceof CodegenParser.ExprContext)
            init = cloneIfBorrowed((CodegenParser.ExprContext) ctx.getChild(lastChild), init);
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, true, null, init));
        if (isStatic) {
            lazyStatics.add(result.toString());
            return "";
        } else {
            return result.toString();
        }
    }

    @Override
    public String visitListDecl3(CodegenParser.ListDecl3Context ctx) {
        setCurrentContext(ctx);
        debug(true, "ListDecl3: " + ctx.newID().accept(this) + "[" + ctx.expr().getText() + "]");
        StringBuilder result = new StringBuilder();
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        String type = ctx.listType().accept(this);
        scalarInitType = getNodeType(ctx.listType());
        // Each element starts as the element type's empty value
        TypeData element = scalarInitType.getSubtype(1);
        String size = listIndex(ctx.expr());
        String value = element.getActualTypeName().startsWith("Option<") ? "None"
                : element.isListType() ? "Vec::new()"
                : element.isDoubleType() ? "0f64"
                : element.isBooleanType() ? "false"
                : element.isCharType() ? "'\\0'"
                : element.isOwnedStringType() ? "String::new()"
                : element.isListType() ? "Vec::new()"
                : element.isMapType() ? "HashMap::new()"
                : "0";
        String init = "vec![" + value + "; " + size + "]";
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, null, init));
        if (isStatic) {
            lazyStatics.add(result.toString());
            result.setLength(0);
        }
        return result.toString();
    }

    @Override
    public String visitMapDecl(CodegenParser.MapDeclContext ctx) {
        requires.add("use std::collections::HashMap;");
        setCurrentContext(ctx);
        String type = ctx.mapType().accept(this);
        scalarInitType = getNodeType(ctx.mapType());
        StringBuilder result = new StringBuilder();
        String initList = null;
        String init = null;
        if (ctx.mapExprList() != null) {
            initList = ctx.mapExprList().accept(this);
        } else {
            init = "HashMap::new()";
        }
        if (isClassDefScope()) init = null;
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, initList, init));
        if (ctx.mapExprList() != null) {
            result.append(".into()");
        }
        if (isStatic) {
            lazyStatics.add(result.toString());
            result.setLength(0);
        }
        return result.toString();
    }

    @Override
    public String visitMapDecl2(CodegenParser.MapDecl2Context ctx) {
        requires.add("use std::collections::HashMap;");
        setCurrentContext(ctx);
        String type = ctx.mapType().accept(this);
        scalarInitType = getNodeType(ctx.mapType());
        StringBuilder result = new StringBuilder();
        String init = null;
        if (ctx.expr() != null) {
            init = ctx.expr().accept(this);
        } else {
            init = "HashMap::new()";
        }
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, null, init));
        if (isStatic) {
            lazyStatics.add(result.toString());
            result.setLength(0);
        }
        return result.toString();
    }

    @Override
    public String visitTupleDecl(CodegenParser.TupleDeclContext ctx) {
        setCurrentContext(ctx);
        String type = ctx.tupleType().accept(this);
        scalarInitType = getNodeType(ctx.tupleType());
        StringBuilder result = new StringBuilder();
        String init = null;
        if (ctx.exprList() != null) {
            init = ctx.exprList().accept(this);
        }
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, init, null));
        if (isStatic) {
            lazyStatics.add(result.toString());
            result.setLength(0);
        }
        return result.toString();
    }

    @Override
    public String visitTupleDecl2(CodegenParser.TupleDecl2Context ctx) {
        setCurrentContext(ctx);
        String type = ctx.tupleType().accept(this);
        scalarInitType = getNodeType(ctx.tupleType());
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        String name = ctx.newID().accept(this);
        if (scalarInitType.isDefined()) {
            addLocalSymbol(scalarInitType, name, true, null,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
        }
        result.append(composeVarDecl(name, scalarInitType,
                scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, null, init));
        if (isStatic) {
            lazyStatics.add(result.toString());
            result.setLength(0);
        }
        return result.toString();
    }

    @Override
    public String visitUserTypeDecl(CodegenParser.UserTypeDeclContext ctx) {
        setCurrentContext(ctx);
        String type = ctx.userType().accept(this);
        scalarInitType = getNodeType(ctx.userType());
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (i != 0) result.append(indent);
            String init = null;
            if (!isClassDefScope() && ctx.scalarInit(i).expr() != null) {
                CodegenParser.ExprContext e = ctx.scalarInit(i).expr();
                init = e.accept(this);
                // An object of a Clone class read out of a list is copied, since Rust won't move it out
                String cls = scalarInitType.getGenericTypeName().replaceAll("^≤(.*)≥.*$", "$1");
                if (boxedClasses.contains(applyCodeStyle(cls, SymbolStyle.Type)) && init.matches(".*\\[[^\\]]*\\]")
                        && !init.endsWith(".clone()"))
                    init = init + ".clone()";
            }
            boolean isStatic = isGlobalScope() || ctx.isStatic != null;
            String name = ctx.scalarInit(i).newID().accept(this);
            if (scalarInitType.isDefined()) {
                addLocalSymbol(scalarInitType, name, true, null,
                        scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable);
            }
            result.append(composeVarDecl(name, scalarInitType,
                    scalarInitIsMember ? SymbolStyle.Member : SymbolStyle.LocalVariable,
                    false, false, ctx.isFinal != null || ctx.isFinalOpt != null, isStatic, false, null, init));
            if (isStatic) {
                lazyStatics.add(result.toString());
                result.setLength(0);
            }
            result.append(isClassDefScope() ? ",\n" : statementEnd);
        }
        result.setLength(result.length() - (isClassDefScope() ? 2 : statementEnd.length()));      // remove last statementEnd
        return result.toString();
    }

    @Override
    public String visitClassScalarDeclStat(CodegenParser.ClassScalarDeclStatContext ctx) {
        return simpleListElement(ctx.scalarDecl());
    }

    @Override
    public String visitClassListDeclStat(CodegenParser.ClassListDeclStatContext ctx) {
        return simpleListElement(ctx.listDecl());
    }

    @Override
    public String visitClassListDecl2Stat(CodegenParser.ClassListDecl2StatContext ctx) {
        return simpleListElement(ctx.listDecl2());
    }

    @Override
    public String visitClassListDecl3Stat(CodegenParser.ClassListDecl3StatContext ctx) {
        return simpleListElement(ctx.listDecl3());
    }

    @Override
    public String visitClassMapDeclStat(CodegenParser.ClassMapDeclStatContext ctx) {
        return simpleListElement(ctx.mapDecl());
    }

    @Override
    public String visitClassMapDecl2Stat(CodegenParser.ClassMapDecl2StatContext ctx) {
        return simpleListElement(ctx.mapDecl2());
    }

    @Override
    public String visitClassTupleDeclStat(CodegenParser.ClassTupleDeclStatContext ctx) {
        return simpleListElement(ctx.tupleDecl());
    }

    @Override
    public String visitClassUserTypeDeclStat(CodegenParser.ClassUserTypeDeclStatContext ctx) {
        return simpleListElement(ctx.userTypeDecl());
    }

    // tie({-1}) = {1}
    @Override
    public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder(indent);
        result.append("(");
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

    public String[] combineRequires(String[] list) {
        ArrayList<String> newList = new ArrayList<String>();
        String lib = null;
        ArrayList<String> exports = new ArrayList<String>();
        // use std::f64::consts::{PI}
        Pattern p = Pattern.compile("use ([:\\w]+)\\{(.*)\\}");
        for (int i = 0; i < list.length; ++i) {
            Matcher m = p.matcher(list[i]);
            if (m.find()) {
                if (lib != null && !lib.equals(m.group(1))) {
                    newList.add("use " + lib + "{" + String.join(", ", exports.stream().distinct().collect(Collectors.toList())) + "};");
                    exports.clear();
                }
                lib = m.group(1);
                Arrays.asList(m.group(2).split("[,\\s]+")).stream().forEach(e -> exports.add(e));
            } else {
                if (lib != null) {
                    newList.add("use " + lib + "{" + String.join(", ", exports.stream().distinct().collect(Collectors.toList())) + "};");
                    exports.clear();
                    lib = null;
                }
                newList.add(list[i]);
            }
        }
        if (lib != null) {
            newList.add("use " + lib + "{" + String.join(", ", exports.stream().distinct().collect(Collectors.toList())) + "};");
        }
        return newList.toArray(new String[newList.size()]);
    }

    @Override
    public String visitProgram(CodegenParser.ProgramContext ctx) {
        requires.add("#![allow(unused_assignments)]");
//        requires.add("#![allow(unused_variables)]");
//        requires.add("#![allow(unused_mut)]");
        requires.add("#![allow(non_snake_case)]");
//        requires.add("#![allow(non_camel_case_types)]");
        requires.add("#![allow(non_upper_case_globals)]");
        requires.add("#![allow(dead_code)]");
        if (pragmaDefined(MAIN_RETURNS_RESULT_PRAGMA))
            requires.add("#![allow(unused)]");

        if (pragmaDefined(USE_UTILS_PRAGMA))
            requires.add(UTILS_IMPORT);
        visitChildren(ctx);  // Needed to gather lazy statics and class members as global atomics
        StringBuilder result = new StringBuilder();
        if (lazyStatics.size() != 0) {
            requires.add("#[macro_use]\nextern crate lazy_static;");
            result.append(indent);
            result.append("lazy_static! ");
            appendBlockBegin(result);
            incrIndentLevel();
            for (String s : lazyStatics) {
                result.append(indent);
                result.append(lazyStaticDecl(s));
                result.append(";\n");
            }
            decrIndentLevel();
            appendBlockEnd(result);
        }
        if (globalAtomics.size() != 0) {
            for (String s : globalAtomics) {
                result.append(indent);
                result.append(s);
                result.append("\n");
            }
        }
        namespaces.add(result.toString());
        info(true, "Creating program: " + ctx.ID().getText());
        literals.put("PROGRAM_NAME", '"' + ctx.ID().getText() + "\" -> <string>");
        setCurrentContext(ctx);
        newScope(GLOBAL_SCOPE_NAME);
        String namespacesHere = "<<<<NAMESPACES_HERE>>>>";      // TODO Use for package statement
        String requiresHere = "<<<<REQUIRES_HERE>>>>";
        result.setLength(0);
        result.append(requiresHere + "\n\n");
        result.append(namespacesHere + "\n\n");
        result.append(visitChildren(ctx));

        String program = lockMutexGlobals(result.toString());
        checkForStdRequires(program);
        String[] uniqueRequires = combineRequires(new TreeSet<String>(requires).toArray(new String[0]));
        String[] uniqueNamespaces = new TreeSet<String>(namespaces).toArray(new String[0]);
        return program.replace(requiresHere, String.join("\n", uniqueRequires))
                .replace(namespacesHere, String.join("\n", uniqueNamespaces));
    }

    @Override
    public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = ctx.newID().getText();
        boolean isInOut = ctx.isInOut != null;
        setNodeType(ctx, type);
        String argType = type.getActualTypeName();
        if (type.isOwnedStringType()) {
        	argType = "&str";
        	setNodeType(ctx, "<char*>");
            type = getNodeType(ctx);
        }
        SymbolInfo info = addLocalSymbol(type, name, false, null, SymbolStyle.FunctionArgument);
        if (argType.contains("%s")) {
            // A byte_buffer of any size is passed as a mutable slice: as in the other languages,
            // the function can fill the caller's buffer
            byteBufferArgs.add(info);
            return info.getStyledName() + ":&mut " + argType.replaceAll("\\[(\\w+); %s\\]", "[$1]");
        }
        if (isInOut && !type.isCompoundType()) inoutScalarArgs.add(info);
        if (isInOut) inoutArgs.add(info);
        // A function reads or writes through a file handle it is given, so borrow it mutably
        if (!isInOut && isFileHandleType(type.getGenericTypeName()))
            return info.getStyledName() + ":&mut " + argType;
        return info.getStyledName() + ":" + (isInOut ? "&mut " : (type.isCompoundType() & !type.isEnumType()) ? "&" : "") + argType;
    }

    private boolean functionThrows = false;
    private boolean inConstructor = false;
    // 'BeginFunction:' returnType ID '(' argDeclClause? (',' (argDeclClause | '...'))* ')' NL stat+ 'EndFunction' # FunctionDef
    @Override public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        boolean addVoidReturn = false;
	    setCurrentContext(ctx);
        functionThrows = false;
        String classname = getScope().name;
        String actualClassname = getScope().getStyledName();
	    StringBuilder result = new StringBuilder();
	    ctx.returnType().accept(this);
	    TypeData returnType;
	    if (ctx.returnType().VOID() == null) {
	        returnType = new TypeData(getAnyType(ctx.returnType().anyType()), this);
	    } else {
	        returnType = new TypeData(ctx.returnType().getText(), this);
            addVoidReturn = true;
	    }
	    String name = ctx.newID().getText();
	    boolean isStatic = ctx.isStatic != null && !isGlobalScope();
	    SymbolInfo info = addLocalSymbol(returnType, name, isStatic, accessLevel,
                isClassDefScope() ? SymbolStyle.Method : SymbolStyle.Function);
	    result.append(indent);
	    if (isClassDefScope() && hasClassAccessPrefix) {
	        result.append(accessLevel + " ");
	    }
	    boolean isConstructor = isClassDefScope() && CONSTRUCTOR_NAME.equals(name);
	    debug(true, "isConstructor: " + isConstructor);
        if (isStatic && isClassDefScope()) result.append("pub ");
	    result.append(isConstructor ? "fn new" : "fn " + info.getStyledName());
	    result.append("(");
        if (!isStatic && !isConstructor && isClassDefScope()) {
            if (ctx.isFinal != null || !methodChangesObject(ctx, getScope()))
                result.append("&self");
            else
                result.append("&mut self");
            if (ctx.argDeclList().children != null && ctx.argDeclList().children.size() != 0)
                result.append(", ");
        }
        newScope(FUNCTION_DEF_SCOPE_TYPE, name);
	    if (ctx.argDeclList() != null) {
	        result.append(String.join(", ", ctx.argDeclList().argDeclClause().stream().map(e -> e.accept(this)).collect(Collectors.toList())));
	    }
	    if (ctx.argDeclList().vararg != null)
	        result.append(", ...");
	    result.append(") ");
        result.append("-> ");
	    if (!isConstructor) {
		    if (hasFunctionDefThrows && ctx.exceptionTypes != null) {
                functionThrows = true;
		        result.append("Result<");
		    	result.append(returnTypeName(returnType));
                result.append(", utils::CustomError>");
//                result.append(", Arc<dyn error::Error>>");
//		        requires.add("use std::sync::Arc;");
		    } else {
		    	result.append(returnTypeName(returnType));
		    }
	    } else if (hasFunctionDefThrows && ctx.exceptionTypes != null) {
            // A constructor that can throw returns the new object or the error
            functionThrows = true;
            result.append("Result<" + actualClassname + ", utils::CustomError>");
        } else {
            result.append(actualClassname);
        }
        result.append(' ');
	    appendBlockBegin(result);
	    incrIndentLevel();
        if (isConstructor) {
            inConstructor = true;
            // Collect function parameter names
            Set<String> paramNames = new HashSet<>();
            if (ctx.argDeclList() != null) {
                for (CodegenParser.ArgDeclClauseContext arg : ctx.argDeclList().argDeclClause()) {
                    paramNames.add(baseName(arg.newID().getText()));
                }
            }
            // Get class scope to access member type info
            SymbolInfo classScope = getScope(1);
            // First pass: collect all struct field names that need local shadow variables.
            // Use classFields tracked during struct generation.
            List<String> memberNames = new ArrayList<>();
            List<String> fields = classFields.get(classname);
            if (fields != null) {
                for (String fieldName : fields) {
                    if (!paramNames.contains(fieldName)) {
                        memberNames.add(fieldName);
                    }
                }
            }
            // Also add members assigned via parameters (for the struct return only)
            List<String> allMemberNames = new ArrayList<>(memberNames);
            for (CodegenParser.StatContext s : ctx.stat()) {
                if (s instanceof CodegenParser.AssignStatContext) {
                    CodegenParser.AssignStatContext asc = (CodegenParser.AssignStatContext)s;
                    String lvalueText = asc.assignExpr().getChild(0).getText();
                    String memberName = null;
                    if (lvalueText.startsWith("this.")) {
                        memberName = lvalueText.substring(5);
                    } else {
                        String styledLvalue = applyCodeStyle(tempName(lvalueText), SymbolStyle.Member);
                        if (classScope.getMember(styledLvalue) != null || classScope.getMember(lvalueText) != null) {
                            memberName = lvalueText;
                        }
                    }
                    if (memberName != null) {
                        String styledMemberName = applyCodeStyle(tempName(memberName), SymbolStyle.Member);
                        if (paramNames.contains(styledMemberName) && !allMemberNames.contains(styledMemberName)) {
                            allMemberNames.add(styledMemberName);
                        }
                    }
                }
            }
            // Second pass: process all statements in order
            // Member assignments become let mut declarations on first occurrence
            // First, pre-declare any members that aren't directly assigned at the top level
            // (e.g., assigned inside eval blocks, loops, etc.)
            Set<String> declaredMembers = new HashSet<>();
            // Pre-scan to find which members are directly assigned at top level
            Set<String> directlyAssigned = new HashSet<>();
            for (CodegenParser.StatContext s : ctx.stat()) {
                if (s instanceof CodegenParser.AssignStatContext) {
                    CodegenParser.AssignStatContext asc = (CodegenParser.AssignStatContext)s;
                    String lvalueText = asc.assignExpr().getChild(0).getText();
                    String memberName = null;
                    if (lvalueText.startsWith("this.")) {
                        memberName = lvalueText.substring(5);
                    } else {
                        String styledLvalue = applyCodeStyle(tempName(lvalueText), SymbolStyle.Member);
                        if (classScope.getMember(styledLvalue) != null || classScope.getMember(lvalueText) != null) {
                            memberName = lvalueText;
                        }
                    }
                    if (memberName != null) {
                        directlyAssigned.add(applyCodeStyle(tempName(memberName), SymbolStyle.Member));
                    }
                }
            }
            // Generate default declarations for members NOT directly assigned at top level
            for (String memberName : memberNames) {
                if (!directlyAssigned.contains(memberName)) {
                    SymbolInfo memberInfo = classScope.getMember(memberName);
                    if (memberInfo == null && classScope.members != null) {
                        for (Map.Entry<String, SymbolInfo> entry : classScope.members.entrySet()) {
                            if (applyCodeStyle(tempName(entry.getKey()), SymbolStyle.Member).equals(memberName)) {
                                memberInfo = entry.getValue();
                                break;
                            }
                        }
                    }
                    if (memberInfo != null) {
                        String typeStr = memberInfo.getActualTypeName();
                        // Generate appropriate default for the type
                        String defaultValue;
                        if (typeStr.startsWith("Vec<")) {
                            defaultValue = "Vec::new()";
                        } else if (typeStr.startsWith("HashMap<")) {
                            defaultValue = "HashMap::new()";
                        } else if (typeStr.equals("String")) {
                            defaultValue = "String::new()";
                        } else if (typeStr.equals("bool")) {
                            defaultValue = "false";
                        } else if (typeStr.equals("f64")) {
                            defaultValue = "0.0f64";
                        } else if (typeStr.contains("size") || typeStr.startsWith("i") || typeStr.startsWith("u")) {
                            defaultValue = "0";
                        } else {
                            defaultValue = null; // Can't generate default, skip
                        }
                        // A value given where the field is declared
                        String declared = fieldInitializers.get(classname + "." + memberName);
                        if (declared != null) defaultValue = declared;
                        if (defaultValue != null) {
                            result.append(indent + "let mut " + memberName + ":" + typeStr + " = " + defaultValue + ";\n");
                            declaredMembers.add(memberName);
                        }
                    }
                }
            }
            // Now process statements in order
            for (CodegenParser.StatContext s : ctx.stat()) {
                if (s instanceof CodegenParser.AssignStatContext) {
                    CodegenParser.AssignStatContext asc = (CodegenParser.AssignStatContext)s;
                    String lvalueText = asc.assignExpr().getChild(0).getText();
                    String memberName = null;
                    if (lvalueText.startsWith("this.")) {
                        memberName = lvalueText.substring(5);
                    } else {
                        String styledLvalue = applyCodeStyle(tempName(lvalueText), SymbolStyle.Member);
                        if (classScope.getMember(styledLvalue) != null || classScope.getMember(lvalueText) != null) {
                            memberName = lvalueText;
                        }
                    }
                    if (memberName != null) {
                        String styledMemberName = applyCodeStyle(tempName(memberName), SymbolStyle.Member);
                        String assigned = asc.assignExpr().expr().getText();
                        if (paramNames.contains(styledMemberName) && !assigned.equals(memberName)
                                && !assigned.equals(styledMemberName) && asc.assignExpr().getChild(1).getText().equals("=")) {
                            // The field is set from an expression, not just the parameter of the
                            // same name: shadow the parameter with the computed value
                            SymbolInfo fieldInfo = classScope.getMember(styledMemberName);
                            if (fieldInfo == null) fieldInfo = classScope.getMember(memberName);
                            CodegenParser.ExprContext valueExpr = asc.assignExpr().expr();
                            String value = valueExpr.accept(this);
                            if (fieldInfo != null)
                                value = ownedString(valueExpr, coerceInteger(valueExpr, value, fieldInfo.getTypeData(), true), fieldInfo.getTypeData());
                            result.append(indent + "let " + styledMemberName
                                    + (fieldInfo != null ? ":" + fieldInfo.getActualTypeName() : "") + " = " + value + ";\n");
                            declaredMembers.add(styledMemberName);
                            continue;
                        }
                        if (paramNames.contains(styledMemberName)) {
                            // Parameter already provides the value.  A string parameter is a &str
                            // so the field needs its own copy.
                            SymbolInfo paramMember = classScope.getMember(styledMemberName);
                            if (paramMember == null) paramMember = classScope.getMember(lvalueText);
                            if (paramMember != null && paramMember.getTypeData().isOwnedStringType()
                                    && !declaredMembers.contains(styledMemberName)) {
                                declaredMembers.add(styledMemberName);
                                result.append(indent + "let " + styledMemberName + ":String = " + styledMemberName + ".to_string();\n");
                            }
                            continue;
                        }
                        String value = asc.assignExpr().getChild(2).accept(this);
                        if (!declaredMembers.contains(styledMemberName)) {
                            // First assignment — emit let mut declaration
                            declaredMembers.add(styledMemberName);
                            SymbolInfo memberInfo = classScope.getMember(styledMemberName);
                            if (memberInfo == null) {
                                // Try finding by unstyled name
                                if (classScope.members != null) {
                                    for (Map.Entry<String, SymbolInfo> entry : classScope.members.entrySet()) {
                                        if (applyCodeStyle(tempName(entry.getKey()), SymbolStyle.Member).equals(styledMemberName)) {
                                            memberInfo = entry.getValue();
                                            break;
                                        }
                                    }
                                }
                            }
                            if (memberInfo != null) {
                                String typeStr = memberInfo.getActualTypeName();
                                // Convert the value to the field's type (e.g. 0 into an f64 field)
                                CodegenParser.ExprContext valueExpr = asc.assignExpr().expr();
                                value = ownedString(valueExpr, coerceInteger(valueExpr, value, memberInfo.getTypeData(), true), memberInfo.getTypeData());
                                result.append(indent + "let mut " + styledMemberName + ":" + typeStr + " = " + value + ";\n");
                            } else {
                                result.append(indent + "let mut " + styledMemberName + " = " + value + ";\n");
                            }
                        } else {
                            // Subsequent assignment — just assign
                            result.append(indent + styledMemberName + " = " + value + ";\n");
                        }
                        continue;
                    }
                }
                // In constructor, replace self.member references with bare member names
                // and suppress redundant assignments to pre-declared members
                String stmtOutput = s.accept(this);
                for (String mn : allMemberNames) {
                    stmtOutput = stmtOutput.replace("self." + mn, mn);
                }
                // Remove lines that are just redundant re-assignments to pre-declared members
                // e.g., "seeds = Vec::new();" when seeds was already declared with Vec::new()
                String[] lines = stmtOutput.split("\n", -1);
                StringBuilder filteredOutput = new StringBuilder();
                for (int li = 0; li < lines.length; li++) {
                    String trimmedLine = lines[li].trim();
                    boolean isRedundantAssign = false;
                    for (String mn : memberNames) {
                        if (declaredMembers.contains(mn) && !directlyAssigned.contains(mn)) {
                            if (trimmedLine.startsWith(mn + " = ") && trimmedLine.endsWith(";")) {
                                isRedundantAssign = true;
                                break;
                            }
                        }
                    }
                    if (!isRedundantAssign) {
                        if (filteredOutput.length() > 0 || !lines[li].isEmpty()) {
                            filteredOutput.append(lines[li]);
                            if (li < lines.length - 1) {
                                filteredOutput.append("\n");
                            }
                        }
                    }
                }
                result.append(filteredOutput);
            }
            // Generate struct return at the end
            StringBuilder objectDef = new StringBuilder();
            boolean constructorThrows = hasFunctionDefThrows && ctx.exceptionTypes != null;
            objectDef.append(indent + (constructorThrows ? "Ok(" : "") + actualClassname + " {\n");
            incrIndentLevel();
            boolean isFirst = true;
            for (String memberName : allMemberNames) {
                if (!isFirst) {
                    objectDef.append(",\n");
                } else {
                    isFirst = false;
                }
                objectDef.append(indent + memberName + ": " + memberName);
            }
            if (!isFirst) objectDef.append(",\n");
            decrIndentLevel();
            objectDef.append(indent + "}" + (constructorThrows ? ")" : "") + "\n");
            result.append(objectDef);
            inConstructor = false;
        } else {
            for (CodegenParser.StatContext s : ctx.stat()) {
                result.append(s.accept(this));
            }
        }
        if (addVoidReturn && !isConstructor && hasFunctionDefThrows && ctx.exceptionTypes != null) {
            result.append(indent + "return Ok(());\n");
        }
	    decrIndentLevel();
	    appendBlockEnd(result);
	    deleteScope();
        if (isClassDefScope()) {
            String def  = classImpls.get(getScope().name);
            def += result.toString();
            classImpls.put(getScope().name, def);
            return "";
        } else {
            return result.toString();
        }
    }

    /** A returned byte_buffer has no known size, so it is returned as a Vec<u8>. */
    private String returnTypeName(TypeData returnType) {
        return returnType.getActualTypeName().replace("[u8; %s]", "Vec<u8>");
    }

    @Override
    public String visitReturn(CodegenParser.ReturnContext ctx) {
        if (ctx.expr() == null) {
            if (functionThrows) {
                return simpleStatement("return Ok(())");
            } else {
                return simpleStatement("return");
            }
        }
        String result = ctx.expr().accept(this);
        // Rust won't return a different integer type than the function declares
        for (org.antlr.v4.runtime.ParserRuleContext p = ctx.getParent(); p != null; p = p.getParent()) {
            if (p instanceof CodegenParser.SharedFunctionDefContext) {
                CodegenParser.ReturnTypeContext rt = ((CodegenParser.SharedFunctionDefContext) p).returnType();
                if (rt.VOID() == null) {
                    TypeData rtType = new TypeData(getAnyType(rt.anyType()), this);
                    result = coerceInteger(ctx.expr(), result, rtType, true);
                    // A byte_buffer variable (array or slice) is returned as an owned Vec<u8>
                    if (rtType.getActualTypeName().contains("[u8; %s]") && ctx.expr() instanceof CodegenParser.VariableRValueContext)
                        result = result + ".to_vec()";
                }
                break;
            }
        }
        result = cloneIfBorrowed(ctx.expr(), result);
        // Returning a String field would move it out of the object, so return a copy
        if (getNodeType(ctx.expr()).isOwnedStringType() && result.matches("self\\.\\w+")) {
            result = result + ".clone()";
        }
        if (functionThrows) {
            if (getNodeType(ctx.expr()).isStringType() && !getNodeType(ctx.expr()).isOwnedStringType())
                return simpleStatement("return Ok(" + result + ".to_string())");
            else
                return simpleStatement("return Ok(" + result + ")");
        } else {
            if (getNodeType(ctx.expr()).isStringType() && !getNodeType(ctx.expr()).isOwnedStringType())
                return simpleStatement("return " + result + ".to_string()");
            else
                return simpleStatement("return " + result);
        }
    }

    @Override
    public String visitScalarDeclStat(CodegenParser.ScalarDeclStatContext ctx) {
        return stripAssignedParens(super.visitScalarDeclStat(ctx));
    }

    @Override
    public String visitAssignStat(CodegenParser.AssignStatContext ctx) {
        return stripAssignedParens(super.visitAssignStat(ctx));
    }

    @Override
    public String visitExpressionStat(CodegenParser.ExpressionStatContext ctx) {
        String result = super.visitExpressionStat(ctx);
        // close_reader/close_writer return a Result; as a plain statement it would be an unused Result
        if (result.trim().matches("utils::close_(reader|writer)\\(.*\\);"))
            result = result.replaceFirst("utils::close_", "let _ = utils::close_");
        return result;
    }

    private static final Pattern ASSIGN_OP = Pattern.compile(" (=|\\+=|-=|\\*=|/=|%=|\\^=|&=|\\|=|<<=|>>=) ");

    /**
     * Removes parentheses around a whole assigned value, e.g. "let n:isize = (s.len() as isize);",
     * which rustc reports as unused_parens. A parenthesized tuple such as "(1, 2)" is left alone.
     */
    static String stripAssignedParens(String stmts) {
        String[] lines = stmts.split("\n", -1);
        for (int k = 0; k < lines.length; k++) {
            String line = lines[k];
            if (!line.endsWith(";")) continue;
            int eq = topLevelAssign(line);
            if (eq < 0) continue;
            Matcher m = ASSIGN_OP.matcher(line);
            if (!m.find(eq) || m.start() != eq) continue;
            String rhs = line.substring(m.end(), line.length() - 1);
            if (rhs.length() > 2 && isWholeParenGroup(rhs)) {
                String inner = rhs.substring(1, rhs.length() - 1);
                if (!hasTopLevelComma(inner))
                    lines[k] = line.substring(0, m.end()) + inner + ";";
            }
        }
        return String.join("\n", lines);
    }

    /** Index of the first assignment operator outside brackets and string/char literals, or -1. */
    private static int topLevelAssign(String s) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote != 0) {
                if (c == '\\') i++;
                else if (c == quote) quote = 0;
                continue;
            }
            if (c == '"') quote = c;
            else if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (c == ' ' && depth == 0) {
                Matcher m = ASSIGN_OP.matcher(s);
                if (m.find(i) && m.start() == i) return i;
            }
        }
        return -1;
    }

    /** True if s is "(...)" where the opening '(' is closed by the final ')'. */
    private static boolean isWholeParenGroup(String s) {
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
            if (c == '"') quote = c;
            else if (c == '(' || c == '[' || c == '{') depth++;
            else if ((c == ')' || c == ']' || c == '}') && --depth == 0 && i < s.length() - 1) return false;
        }
        return depth == 0;
    }

    private static boolean hasTopLevelComma(String s) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote != 0) {
                if (c == '\\') i++;
                else if (c == quote) quote = 0;
                continue;
            }
            if (c == '"') quote = c;
            else if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (c == ',' && depth == 0) return true;
        }
        return false;
    }

    @Override
    public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        newScope(MAIN_SCOPE_TYPE, "");
        boolean mainReturnsResult = pragmaDefined(MAIN_RETURNS_RESULT_PRAGMA);
        StringBuilder result = new StringBuilder();
        if (mainReturnsResult) {
            result.append("fn main() -> Result<(), Box<dyn std::error::Error>> ");
        } else {
            result.append("fn main() ");
        }
        appendBlockBegin(result);
        incrIndentLevel();
        String body = visitChildren(ctx);
        // The command line macros (program_arg, program_args_*, ARGC) read args, so declare it
        // whenever main uses it, not only with Pragma: UseCmdArgs
        if (pragmaDefined(USE_CMD_ARGS_PRAGMA) || Pattern.compile("(?<![\\w.])args(\\.len\\(\\)|\\[)").matcher(body).find()) {
        	result.append(simpleStatement("let args: Vec<String> = env::args().collect()"));
        	requires.add("use std::env;");
        }
        result.append(body);
        if (mainReturnsResult) {
            result.append(indent + "Ok(())\n");
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    protected Map<String, String> classImpls = new HashMap<String, String>();
    protected Map<String, List<String>> classFields = new HashMap<String, List<String>>();
    /** Values given where class fields are declared, by "Class.field"; the constructor sets them. */
    protected Map<String, String> fieldInitializers = new HashMap<>();
    private String currentStructName = null;
// Lazy Statics are used to implement class variables since they are not supported in Rust
    protected static List<String> lazyStatics = new ArrayList<>();
    protected static List<String> globalAtomics = new ArrayList();
    /**
     * Global and class-static scalars, declared as atomics so threads can share them, by
     * generated name: "int" for integers and bool, "f64" for doubles kept as AtomicU64 bits.
     */
    protected static Map<String, String> atomicGlobals = new HashMap<>();
    private static final String SEQ_CST = "Ordering::SeqCst";

    /** Returns the atomic kind ("int" or "f64") of a static scalar, or null for other symbols. */
    private String atomicKind(SymbolInfo info) {
        if (info == null || info.isStatic == null || !info.isStatic || !info.getTypeData().isScalarType()) return null;
        String kind = atomicGlobals.get(info.getCompositeWithScopeStyledName());
        return kind != null ? kind : atomicGlobals.get(info.getStyledName());
    }

    /** Code that reads an atomic global. */
    private static String atomicLoad(String name, String kind) {
        String load = name + ".load(" + SEQ_CST + ")";
        return "f64".equals(kind) ? "f64::from_bits(" + load + ")" : load;
    }

    /** Code that assigns to an atomic global: a store, an atomic fetch_* update, or a load then store. */
    private String atomicAssign(String name, String kind, String op, String rhs, CodegenParser.ExprContext rhsExpr) {
        boolean isDouble = "f64".equals(kind);
        TypeData rhsType = getNodeType(rhsExpr);
        if (isDouble && rhsType != null && rhsType.isIntegerType())
            rhs = "(" + rhs + ") as f64";
        if (op.equals("="))
            return name + ".store(" + (isDouble ? "f64::to_bits(" + rhs + ")" : rhs) + ", " + SEQ_CST + ")";
        Map<String, String> fetchOps = Map.of("+=", "fetch_add", "-=", "fetch_sub",
                "&=", "fetch_and", "|=", "fetch_or", "^=", "fetch_xor");
        if (!isDouble && fetchOps.containsKey(op))
            return name + "." + fetchOps.get(op) + "(" + rhs + ", " + SEQ_CST + ")";
        String binOp = op.substring(0, op.length() - 1);
        String value = atomicLoad(name, kind) + " " + binOp + " " + rhs;
        return name + ".store(" + (isDouble ? "f64::to_bits(" + value + ")" : value) + ", " + SEQ_CST + ")";
    }

    /**
     * True if an error at ctx can be returned with ? or return Err(): inside the body of a
     * BeginTry (a closure returning Result), in a function declared throws, or in a main that
     * returns a Result.
     */
    private boolean canReturnError(org.antlr.v4.runtime.ParserRuleContext ctx) {
        org.antlr.v4.runtime.tree.ParseTree child = ctx;
        for (org.antlr.v4.runtime.ParserRuleContext p = ctx.getParent(); p != null; child = p, p = p.getParent()) {
            if (p instanceof CodegenParser.TryCatchContext && child instanceof CodegenParser.StatContext
                    && ((CodegenParser.TryCatchContext) p).stat().contains(child))
                return true;
            if (p instanceof CodegenParser.SharedFunctionDefContext)
                return ((CodegenParser.SharedFunctionDefContext) p).exceptionTypes != null;
            if (p instanceof CodegenParser.MainBlockContext)
                return pragmaDefined(MAIN_RETURNS_RESULT_PRAGMA);
        }
        return false;
    }

    /**
     * True if a method changes its object: it assigns to or changes one of the object's fields,
     * or calls another method of the object that does. Other methods take &self, so they can be
     * called on an object that is borrowed read-only.
     */
    private boolean methodChangesObject(CodegenParser.SharedFunctionDefContext method, SymbolInfo classScope) {
        org.antlr.v4.runtime.ParserRuleContext cls = method;
        while (cls != null && !(cls instanceof CodegenParser.SharedClassDefContext)) cls = cls.getParent();
        if (cls == null || classScope.members == null) return true;
        List<String> fields = new ArrayList<>();
        for (Map.Entry<String, SymbolInfo> m : classScope.members.entrySet()) {
            SymbolStyle st = m.getValue().style;
            if (st != SymbolStyle.Method && st != SymbolStyle.Function && st != SymbolStyle.Type
                    && st != SymbolStyle.EnumConstant && !m.getValue().isFunctionDef())
                fields.add(m.getKey());
        }
        Map<String, CodegenParser.SharedFunctionDefContext> methods = new HashMap<>();
        collectFunctions(cls, methods);
        Set<String> changing = new HashSet<>();
        boolean grew = true;
        while (grew) {
            grew = false;
            for (Map.Entry<String, CodegenParser.SharedFunctionDefContext> m : methods.entrySet()) {
                if (changing.contains(m.getKey())) continue;
                CodegenParser.SharedFunctionDefContext def = m.getValue();
                boolean changes = fields.stream().anyMatch(f -> isModifiedIn(def, f, methods))
                        || callsMethodIn(def, changing);
                if (changes) { changing.add(m.getKey()); grew = true; }
            }
        }
        return changing.contains(method.newID().getText());
    }

    /** True if node calls one of the named methods on the same object (a plain call or this.name()). */
    private boolean callsMethodIn(org.antlr.v4.runtime.tree.ParseTree node, Set<String> names) {
        if (node instanceof CodegenParser.FunctionCallContext) {
            CodegenParser.FunctionCallContext call = (CodegenParser.FunctionCallContext) node;
            boolean onOther = call.getParent() instanceof CodegenParser.ObjectMethodAccessContext
                    && !((CodegenParser.ObjectMethodAccessContext) call.getParent()).object().getText().matches("this_?");
            if (!onOther && names.contains(call.existingID().getText())) return true;
        }
        for (int i = 0; i < node.getChildCount(); ++i) {
            if (callsMethodIn(node.getChild(i), names)) return true;
        }
        return false;
    }

    /** ForEach loop variables that are references to the list elements (for x in list.iter()). */
    protected Set<SymbolInfo> borrowedLoopVars = Collections.newSetFromMap(new IdentityHashMap<>());

    /** A map key as HashMap::get and [] take it: a &str or a reference as it is, anything else borrowed. */
    private String mapKey(CodegenParser.ExprContext keyExpr, String key) {
        return mapKey(keyExpr, key, null);
    }

    /** As mapKey(keyExpr, key), first converting an integer key to the map's key type. */
    private String mapKey(CodegenParser.ExprContext keyExpr, String key, TypeData keyType) {
        if (keyType != null && keyType.isIntegerType()) key = coerceInteger(keyExpr, key, keyType, false);
        TypeData t = getNodeType(keyExpr);
        if (key.startsWith("&") || (t != null && t.isStringType() && !t.isOwnedStringType())) return key;
        if (keyExpr instanceof CodegenParser.VariableRValueContext && borrowedLoopVars.contains(
                getSymbolInfo(((CodegenParser.VariableRValueContext) keyExpr).variable().existingID().getText())))
            return key;
        return "&" + (key.matches("[\\w.:]+(\\[[^\\]]*\\])?(\\([^()]*\\))?") ? key : "(" + key + ")");
    }

    /** Reads a map value as a value, like map{key} in the other languages (map{key}! for an optional lookup). */
    private String mapRead(String map, CodegenParser.ExprContext keyExpr, String key, boolean unwrap) {
        return mapRead(map, keyExpr, key, unwrap, null);
    }

    private String mapRead(String map, CodegenParser.ExprContext keyExpr, String key, boolean unwrap, TypeData mapType) {
        String k = mapKey(keyExpr, key, mapType != null && mapType.isMapType() ? mapType.getSubtype(1) : null);
        return unwrap ? map + ".get(" + k + ").cloned().unwrap()" : map + "[" + k + "].clone()";
    }

    /** Names of inout (&mut) parameters, passed on to another inout parameter without another &mut. */
    protected Set<SymbolInfo> inoutArgs = Collections.newSetFromMap(new IdentityHashMap<>());
    /** Classes with fields that refer to an object of the same class, held as Option<Box<T>>. */
    protected static Set<String> boxedClasses = new HashSet<>();
    /** byte_buffer parameters, which are &mut [u8] slices. */
    protected Set<SymbolInfo> byteBufferArgs = Collections.newSetFromMap(new IdentityHashMap<>());

    /** True if code names an inout (&mut) parameter of the current function. */
    private boolean isInoutArg(String code) {
        SymbolInfo info = code.matches("[A-Za-z_]\\w*") ? getSymbolInfo(code) : null;
        if (info == null) {
            // the code is the styled name; look the parameter up by it
            for (SymbolInfo a : inoutArgs) if (a.getStyledName().equals(code) && getSymbolInfo(a.name) == a) return true;
            return false;
        }
        return inoutArgs.contains(info);
    }

    /** Constant Strings, kept in lazy_static and read as NAME.as_str(). */
    protected static Set<String> lazyStringConstants = new HashSet<>();
    /** Other constants computed by a function call, kept in lazy_static and read as (*NAME). */
    protected static Set<String> lazyScalarConstants = new HashSet<>();

    /** Styled names of global lists, maps, tuples and objects the program changes; declared Mutex<T>. */
    protected static Set<String> mutexGlobals = new TreeSet<>();

    /** Builtins that change the list or map passed to them. */
    private static final Set<String> MUTATING_BUILTINS = new HashSet<>(Arrays.asList(
            "clearList", "clearMap", "fread", "mapRemove", "pop", "push", "shift",
            "sort", "sortNumeric", "unshift"));

    /** True if text names the variable, either plainly or qualified with its class (Class::name). */
    private static boolean namesVariable(String text, String name) {
        return text.equals(name) || text.endsWith("::" + name) || text.equals("this." + name);
    }

    /** The variable at the root of an lvalue or object expression, e.g. tree for tree[i].left. */
    private static String baseVariable(String text) {
        Matcher m = Pattern.compile("^(?:this\\.)?([A-Za-z_]\\w*(?:::[A-Za-z_]\\w*)*)").matcher(text);
        if (!m.find()) return "";
        String[] parts = m.group(1).split("::");
        return parts[parts.length - 1];
    }

    /**
     * True if the program can change the global variable name: it is assigned to (or an element
     * or member of it is), passed to a builtin that changes it or to an inout argument, or one of
     * its elements has a method called on it.
     */
    private boolean isGlobalModified(String name) {
        org.antlr.v4.runtime.ParserRuleContext root = getCurrentContext();
        while (root != null && !(root instanceof CodegenParser.ProgramContext)) root = root.getParent();
        if (root == null) return true;
        Map<String, CodegenParser.SharedFunctionDefContext> functions = new HashMap<>();
        collectFunctions(root, functions);
        return isModifiedIn(root, name, functions);
    }

    private void collectFunctions(org.antlr.v4.runtime.tree.ParseTree node, Map<String, CodegenParser.SharedFunctionDefContext> functions) {
        if (node instanceof CodegenParser.SharedFunctionDefContext) {
            CodegenParser.SharedFunctionDefContext f = (CodegenParser.SharedFunctionDefContext) node;
            functions.put(f.newID().getText(), f);
        }
        for (int i = 0; i < node.getChildCount(); ++i) collectFunctions(node.getChild(i), functions);
    }

    private boolean isModifiedIn(org.antlr.v4.runtime.tree.ParseTree node, String name, Map<String, CodegenParser.SharedFunctionDefContext> functions) {
        if (node instanceof CodegenParser.AssignExprContext) {
            if (baseVariable(((CodegenParser.AssignExprContext) node).lvalue().getText()).equals(name)) return true;
        } else if (node instanceof CodegenParser.FunctionCallContext) {
            CodegenParser.FunctionCallContext call = (CodegenParser.FunctionCallContext) node;
            String fname = call.existingID().getText();
            List<CodegenParser.ExprContext> args = call.expr0List().expr();
            CodegenParser.SharedFunctionDefContext def = functions.get(fname);
            for (int i = 0; i < args.size(); ++i) {
                if (!namesVariable(args.get(i).getText(), name)) continue;
                if (MUTATING_BUILTINS.contains(fname)) return true;
                if (def != null && def.argDeclList() != null && i < def.argDeclList().argDeclClause().size()
                        && def.argDeclList().argDeclClause(i).isInOut != null) return true;
            }
        } else if (node instanceof CodegenParser.ObjectMethodAccessContext) {
            CodegenParser.ObjectMethodAccessContext m = (CodegenParser.ObjectMethodAccessContext) node;
            if (baseVariable(m.object().getText()).equals(name)) return true;
        }
        for (int i = 0; i < node.getChildCount(); ++i) {
            if (isModifiedIn(node.getChild(i), name, functions)) return true;
        }
        return false;
    }

    /**
     * Turns a lazy_static entry for a changeable global ("static ref mut NAME:T = init") into
     * valid Rust: a Mutex<T> when the program changes it, otherwise a plain static ref.
     */
    private String lazyStaticDecl(String decl) {
        Matcher m = Pattern.compile("(?s)^static ref mut (\\w+):(.+?)(?: = (.*))?$").matcher(decl);
        if (!m.matches()) return decl;
        String name = m.group(1), type = m.group(2), init = m.group(3) == null ? "Default::default()" : m.group(3);
        if (mutexGlobals.contains(name) || m.group(3) == null) {
            mutexGlobals.add(name);
            requires.add("use std::sync::Mutex;");
            return "static ref " + name + ":Mutex<" + type + "> = Mutex::new(" + init + ")";
        }
        return "static ref " + name + ":" + type + " = " + init;
    }

    /** Locks each Mutex global where it is used, giving access to the value inside. */
    private String lockMutexGlobals(String program) {
        for (String name : mutexGlobals) {
            // Passed by reference to a function, which might lock it again: lend a copy, with
            // the lock released before the call, rather than hold the lock during the call
            program = program.replaceAll("(?<=[(,] ?)&" + Pattern.quote(name) + "(?=\\s*[,)])",
                    // (a let, since a block's last expression keeps its temporaries, the lock, alive)
                    Matcher.quoteReplacement("&{ let copy = " + name + ".lock().unwrap().clone(); copy }"));
            program = program.replaceAll("(?<![\\w.:])" + Pattern.quote(name) + "\\b(?!\\s*:[^:]|\\.lock\\(\\))",
                    Matcher.quoteReplacement(name + ".lock().unwrap()"));
        }
        return program;
    }
    @Override
    protected void adjustMacroArgs(String name, List<CodegenParser.ExprContext> exprs, List<String> allArgs) {
        // Pushing a borrowed string into a list of Strings needs an owned copy
        if ((name.equals("push") || name.equals("unshift")) && exprs.size() == 2) {
            TypeData listType = getNodeType(exprs.get(0));
            TypeData valueType = getNodeType(exprs.get(1));
            if (listType != null && listType.isListType() && valueType != null
                    && listType.getSubtype(1).isOwnedStringType()
                    && valueType.isStringType() && !valueType.isOwnedStringType()) {
                allArgs.set(1, allArgs.get(1) + ".to_string()");
            }
        }
        // The sprintf crate formats %c only from a char or u32
        if ((name.equals("sprintf") || name.equals("printf")) && !exprs.isEmpty()
                && exprs.get(0) instanceof CodegenParser.StringContext) {
            Matcher conv = Pattern.compile("%[-+ #0]*(\\d+|\\*)?(\\.\\d+)?(hh|h|ll|l|L|q|j|z|t)?([diouxXeEfFgGaAcspn%])")
                    .matcher(exprs.get(0).getText());
            int arg = 1;
            while (conv.find() && arg < exprs.size()) {
                if (conv.group(4).equals("%")) continue;
                TypeData t = getNodeType(exprs.get(arg));
                if (conv.group(4).equals("c") && t != null && t.isIntegerType() && !"u32".equals(t.getActualTypeName()))
                    allArgs.set(arg, coerceInteger(exprs.get(arg), allArgs.get(arg), new TypeData("<codepoint_t>", this), true));
                ++arg;
            }
        }
        // The regex builtins take the Regex by value; pass a variable's copy so it can be used again
        for (int i = 0; i < exprs.size() && i < allArgs.size(); ++i) {
            TypeData t = getNodeType(exprs.get(i));
            if (t != null && "<regex>".equals(t.getGenericTypeName().replaceAll("[!?]", ""))
                    && exprs.get(i) instanceof CodegenParser.VariableRValueContext && !allArgs.get(i).endsWith(".clone()"))
                allArgs.set(i, allArgs.get(i) + ".clone()");
        }
        // A file handle parameter is already &mut; reborrow it for the builtin's &mut {n}
        List<String> handleArgTypes = new ArrayList<>();
        for (CodegenParser.ExprContext e : exprs) {
            TypeData t = getNodeType(e);
            handleArgTypes.add(t == null ? UNDEFINED : t.getGenericTypeName());
        }
        MacrodefFileVisitor.MacroDef handleDef = findMacroDef(name, handleArgTypes);
        String handleText = handleDef == null ? null : handleDef.macros.get("rs");
        for (int i = 0; i < exprs.size() && i < allArgs.size(); ++i) {
            if (handleText == null || !handleText.contains("&mut {" + (i + 1) + "}")) continue;
            if (!(exprs.get(i) instanceof CodegenParser.VariableRValueContext)) continue;
            SymbolInfo a = getSymbolInfo(((CodegenParser.VariableRValueContext) exprs.get(i)).variable().existingID().getText());
            if (a != null && a.style == SymbolStyle.FunctionArgument && isFileHandleType(a.getTypeData().getGenericTypeName()))
                allArgs.set(i, "*" + allArgs.get(i));
        }
        // contains_key takes the key by reference, like a map lookup
        if (name.equals("mapContains") && exprs.size() == 2)
            allArgs.set(1, mapKey(exprs.get(1), allArgs.get(1)));
        // utils::c_format takes the values to format as references: &[&a, &(b + 1)]
        if (name.equals("sprintf") || name.equals("printf")) {
            for (int i = 1; i < allArgs.size(); ++i) {
                String a = allArgs.get(i);
                allArgs.set(i, a.matches("[\\w.:]+(\\[[^\\]]*\\]|\\(.*\\))?") ? "&" + a : "&(" + a + ")");
            }
        }
        // Rust won't pass one integer type where a builtin expects another, e.g. an isize to chr()
        List<String> argTypes = new ArrayList<>();
        for (CodegenParser.ExprContext e : exprs) {
            TypeData t = getNodeType(e);
            argTypes.add(t == null ? UNDEFINED : t.getGenericTypeName());
        }
        MacrodefFileVisitor.MacroDef def = findMacroDef(name, argTypes);
        if (def == null || def.formalArgTypes == null) return;
        for (int i = 0; i < exprs.size() && i < def.formalArgTypes.length; ++i) {
            String formal = def.formalArgTypes[i];
            if (formal == null || "...".equals(formal) || !formal.startsWith("<")) break;
            TypeData formalType = new TypeData(formal, this);
            TypeData argType = getNodeType(exprs.get(i));
            String arg = allArgs.get(i);
            // A usize argument is left alone: the Rust macros use <int> arguments as indexes
            if ((formalType.isIntegerType() || formalType.isDoubleType()) && argType != null
                    && !"usize".equals(argType.getActualTypeName()))
                allArgs.set(i, coerceInteger(exprs.get(i), arg, formalType, true));
            // The Rust string builtins take &str: borrow a String, convert a char
            else if (formalType.isOwnedStringType() && argType != null && !arg.startsWith("&")
                    && !rustMacroCallsMethodOn(def, i + 1)) {
                if (argType.isOwnedStringType() && !argType.isOptionalType())
                    allArgs.set(i, "&" + (arg.matches("[\\w.:]+(\\[[^\\]]*\\])?(\\([^()]*\\))?") ? arg : "(" + arg + ")"));
                else if (argType.isCharType())
                    allArgs.set(i, "&" + arg + ".to_string()");
                else if (argType.isIntegerType())
                    allArgs.set(i, "&char::from_u32((" + arg + ") as u32).unwrap_or('\\u{FFFD}').to_string()");
            }
        }
    }

    /**
     * A call to a function or method declared throws returns a Result in Rust, so take the value
     * out with ? where the error can be passed on, and with .unwrap() (stopping the program, as
     * an uncaught exception would) where it can't.
     */
    @Override
    public String processFunctionCall(CodegenParser.FunctionCallContext ctx) {
        String result = super.processFunctionCall(ctx);
        org.antlr.v4.runtime.ParserRuleContext root = ctx;
        while (root != null && !(root instanceof CodegenParser.ProgramContext)) root = root.getParent();
        if (root == null) return result;
        Map<String, CodegenParser.SharedFunctionDefContext> functions = new HashMap<>();
        collectFunctions(root, functions);
        CodegenParser.SharedFunctionDefContext def = functions.get(ctx.existingID().getText());
        boolean throwsError = def != null ? def.exceptionTypes != null : ctx.isTry != null;
        if (throwsError && hasFunctionDefThrows && !result.endsWith("?")
                && !(ctx.getParent() instanceof CodegenParser.ObjectMethodAccessContext
                        && ((CodegenParser.ObjectMethodAccessContext) ctx.getParent()).isTry != null))
        {
            result += canReturnError(ctx) ? "?" : ".unwrap()";
            throwingCallMarked = true;
        }
        return result;
    }

    /** Finds the constructor (__INIT) of the named class in the program, or null. */
    private CodegenParser.SharedFunctionDefContext findConstructor(org.antlr.v4.runtime.ParserRuleContext ctx, String className) {
        org.antlr.v4.runtime.ParserRuleContext root = ctx;
        while (root != null && !(root instanceof CodegenParser.ProgramContext)) root = root.getParent();
        return root == null ? null : findConstructorIn(root, className);
    }

    private CodegenParser.SharedFunctionDefContext findConstructorIn(org.antlr.v4.runtime.tree.ParseTree node, String className) {
        if (node instanceof CodegenParser.SharedClassDefContext
                && ((CodegenParser.SharedClassDefContext) node).newID().getText().equals(className)) {
            Map<String, CodegenParser.SharedFunctionDefContext> methods = new HashMap<>();
            collectFunctions(node, methods);
            return methods.get(CONSTRUCTOR_NAME);
        }
        for (int i = 0; i < node.getChildCount(); ++i) {
            CodegenParser.SharedFunctionDefContext found = findConstructorIn(node.getChild(i), className);
            if (found != null) return found;
        }
        return null;
    }

    /** Rust won't pass one integer type for a parameter declared as another, so cast integer arguments. */
    @Override
    protected void adjustFunctionArgs(CodegenParser.FunctionCallContext ctx, List<CodegenParser.ExprContext> exprs, List<String> allArgs) {
        org.antlr.v4.runtime.ParserRuleContext root = ctx;
        while (root != null && !(root instanceof CodegenParser.ProgramContext)) root = root.getParent();
        if (root == null) return;
        Map<String, CodegenParser.SharedFunctionDefContext> functions = new HashMap<>();
        collectFunctions(root, functions);
        CodegenParser.SharedFunctionDefContext def = functions.get(ctx.existingID().getText());
        if (def == null || def.argDeclList() == null) return;
        List<CodegenParser.ArgDeclClauseContext> params = def.argDeclList().argDeclClause();
        for (int i = 0; i < exprs.size() && i < params.size() && i < allArgs.size(); ++i) {
            if (params.get(i).anyType().getText().contains("byte_buffer")) {
                // byte_buffer parameters are &mut slices; a buffer parameter is passed on as it is
                String arg = allArgs.get(i);
                if (arg.startsWith("&mut ")) arg = arg.substring(5);
                else if (arg.startsWith("&")) arg = arg.substring(1);
                SymbolInfo argInfo = exprs.get(i) instanceof CodegenParser.VariableRValueContext
                        ? getSymbolInfo(((CodegenParser.VariableRValueContext) exprs.get(i)).variable().existingID().getText()) : null;
                allArgs.set(i, argInfo != null && byteBufferArgs.contains(argInfo) ? arg : "&mut " + arg);
                continue;
            }
            if (params.get(i).isInOut != null) {
                String arg = allArgs.get(i);
                if (arg.startsWith("&mut ") && isInoutArg(arg.substring(5)))
                    allArgs.set(i, arg.substring(5));
                else if (!arg.startsWith("&") && !isInoutArg(arg))
                    allArgs.set(i, "&mut " + arg);   // a list passed to an inout parameter is lent mutably
                continue;
            }
            TypeData paramType = new TypeData(params.get(i).anyType(), this);
            TypeData argType = getNodeType(exprs.get(i));
            String arg = allArgs.get(i);
            if (paramType.isIntegerType() || paramType.isDoubleType())
                allArgs.set(i, coerceInteger(exprs.get(i), arg, paramType, true));
            // File handles are borrowed mutably, unless the argument already is a borrowed handle
            else if (isFileHandleType(paramType.getGenericTypeName()) && !arg.startsWith("&")) {
                SymbolInfo argInfo = exprs.get(i) instanceof CodegenParser.VariableRValueContext
                        ? getSymbolInfo(((CodegenParser.VariableRValueContext) exprs.get(i)).variable().existingID().getText()) : null;
                if (argInfo == null || argInfo.style != SymbolStyle.FunctionArgument)
                    allArgs.set(i, "&mut " + arg);
            }
            // Lists, maps, objects and strings are passed by reference (&Vec<T>, &str)
            else if (argType != null && !arg.startsWith("&") && !arg.equals("None")
                    && ((paramType.isCompoundType() && !paramType.isEnumType() && argType.isCompoundType())
                        || (paramType.isOwnedStringType() && argType.isOwnedStringType())))
                allArgs.set(i, "&" + (arg.matches("[\\w.:]+(\\[[^\\]]*\\]|\\(.*\\))?") ? arg : "(" + arg + ")"));
            // An inout parameter passed on is already &mut
            else if (params.get(i).isInOut != null) {}
        }
    }

    /** True if the Rust text of a builtin calls a method on argument n ({n}.chars()), where & isn't needed. */
    private static boolean rustMacroCallsMethodOn(MacrodefFileVisitor.MacroDef def, int n) {
        String text = def.macros.get("rs");
        return text == null || Pattern.compile("\\(?\\{" + n + "\\}\\)?\\.").matcher(text).find();
    }

    /** Drops parentheses the Rust macros put around a simple argument before a cast: (i) as usize -> i as usize. */
    @Override
    public Tuple.T2<String, String> substituteMacro(String name, List<CodegenParser.ExprContext> exprs, org.antlr.v4.runtime.ParserRuleContext ctx) {
        if (name.equals("defined") && exprs.size() == 1) {
            TypeData t = getNodeType(exprs.get(0));
            if (t == null) { exprs.get(0).accept(this); t = getNodeType(exprs.get(0)); }
            if (t != null && t.isDefined() && !t.getActualTypeName().startsWith("Option<")) {
                // Only an Option can be undefined in Rust
                setNodeType(ctx, "<bool>");
                return new Tuple.T2<>("true", "<bool>");
            }
        }
        Tuple.T2<String, String> result = super.substituteMacro(name, exprs, ctx);
        if (result == null || result.first() == null) return result;
        if (result.first().endsWith("?") && !canReturnError(ctx))
            // The builtin's error has nowhere to go, so stop the program as an uncaught exception would
            result = new Tuple.T2<>(result.first().substring(0, result.first().length() - 1) + ".unwrap()", result.second());
        String text = result.first().replaceAll("\\(([A-Za-z_][\\w.]*|\\d+)\\) as ", "$1 as ")
                // and before a method call: (x).floor() -> x.floor(), but keep (a / b).floor()
                .replaceAll("(?<![\\w!?])\\(([A-Za-z_][\\w.:]*(?:\\(\\))?|\\d+(?:\\.\\d+)?(?:f64)?|\"(?:[^\"\\\\]|\\\\.)*\")\\)\\.", "$1.");
        return new Tuple.T2<>(text, result.second());
    }

    @Override
    public String visitExtendsClause(CodegenParser.ExtendsClauseContext ctx) {
        fatal(true, "Rust does not support class inheritance ('extends').");
        return "";
    }

    @Override
    public String visitImplementsClause(CodegenParser.ImplementsClauseContext ctx) {
        fatal(true, "Rust does not support class inheritance ('implements').");
        return "";
    }

    @Override
    public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
 //       lazyStatics.clear();
        setCurrentContext(ctx);
        String className = ctx.newID().getText();
        SymbolInfo scope = newScope(CLASS_DEF_SCOPE_TYPE, className);
        addLocalSymbol("≤"+className+"≥", "this", false, "", SymbolStyle.LocalVariable);
        addLocalSymbol("≤"+className+"≥", "this_", false, "", SymbolStyle.LocalVariable);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("struct ");
        result.append(scope.getStyledName());
        classImpls.put(className, "");
        classFields.put(className, new ArrayList<String>());
        currentStructName = className;
        if (ctx.extendsClause() != null) result.append(" " + ctx.extendsClause().accept(this));
        if (ctx.implementsClause() != null) result.append(" " + ctx.implementsClause().accept(this));
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        StringBuilder hoisted = new StringBuilder();
        for (CodegenParser.ClassMemberContext s : ctx.classMember()) {
            String memberOutput = s.accept(this);
            // A Rust struct can't contain an enum, so declare it before the struct
            if (memberOutput.trim().startsWith("enum_str!") || memberOutput.trim().startsWith("#[derive")
                    || memberOutput.trim().startsWith("enum ")) {
                hoisted.append(memberOutput.replaceAll("(?m)^\\t", "")).append("\n");
                continue;
            }
            // Track non-empty, non-comment struct field names
            if (!memberOutput.isEmpty() && !memberOutput.trim().startsWith("//") && !memberOutput.trim().startsWith("/*")) {
                // Extract field name from output like "fieldname:type," or "fieldname:type"
                String trimmed = memberOutput.trim();
                int colonIdx = trimmed.indexOf(':');
                if (colonIdx > 0) {
                    String fieldName = trimmed.substring(0, colonIdx).trim();
                    if (!fieldName.isEmpty() && !fieldName.contains(" ")) {
                        classFields.get(className).add(fieldName);
                    }
                }
            }
            result.append(memberOutput);
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        if (classImpls.get(className) != null) {
            result.append(indent);
            result.append("impl ");
            result.append(scope.getStyledName());
            result.append(' ');
            appendBlockBegin(result);
            result.append(classImpls.get(className));
            appendBlockEnd(result);
        }
        String struct = result.toString();
        String self = scope.getStyledName();
        String recursive = "Option<" + self + ">";
        int bodyEnd = struct.indexOf("\nimpl ");
        String body = bodyEnd < 0 ? struct : struct.substring(0, bodyEnd);
        if (body.contains(":" + recursive + ",")) {
            // A struct can't contain itself (it would have infinite size); a field that refers
            // to another object of the same class holds it in an Arc (shared, thread safe). Copying an object (Clone)
            // then copies only that object and shares the ones it refers to.
            boxedClasses.add(self);
            requires.add("use std::sync::Arc;");
            body = body.replaceFirst("struct " + Pattern.quote(self) + " ", "#[derive(Clone)]\nstruct " + self + " ");
            struct = (body + (bodyEnd < 0 ? "" : struct.substring(bodyEnd)))
                    .replace(recursive, "Option<Arc<" + self + ">>");
        }
        return hoisted + struct;
    }

   @Override
    public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        if (ctx.existingID().getText().equals("byte_buffer")) {
            result.append("[0; " + ctx.expr0List().accept(this) + "]");
            setNodeType(ctx, "<" + ctx.existingID().getText() + ">");
        } else {
            result.append(ctx.existingID().accept(this));
            result.append("::new(");
            result.append(ctx.expr0List().accept(this));
            result.append(")");
            setNodeType(ctx, "≤" + ctx.existingID().getText() + "≥");
            // A constructor that can throw returns a Result
            CodegenParser.SharedFunctionDefContext init = findConstructor(ctx, ctx.existingID().getText());
            if (init != null && init.exceptionTypes != null && hasFunctionDefThrows) {
                result.append(canReturnError(ctx) ? "?" : ".unwrap()");
                throwingCallMarked = true;
            }
        }
        return result.toString();
    }

    @Override
    public String visitNewList(CodegenParser.NewListContext ctx) {
        setCurrentContext(ctx);
        String result = "vec!" +
                "[" + ctx.expr0List().accept(this) + "]";
        setNodeType(ctx, ctx.listType().accept(this));
        return result;
    }

    @Override
    public String visitNewMap(CodegenParser.NewMapContext ctx) {
        setCurrentContext(ctx);
        String result;
        if (ctx.mapExprList() != null) {
            String args = ctx.mapExprList().accept(this);
            result = "[\n" + args + "].into()";
        } else {
            result = "HashMap::new()";
        }
        setNodeType(ctx, ctx.mapType().accept(this));
        return result;
    }

    @Override
    public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) {
        requires.add(UTILS_IMPORT);
        requires.add("use num_enum::TryFromPrimitive;");
        requires.add("use num_enum::IntoPrimitive;");
        String result = super.visitSharedEnumDef(ctx);
//        result = result.replaceAll(":"+ctx.id().accept(this), "");
        result = result.replaceAll("(\\s*)\\}", ",$1}");
        // Pass the names used in the Codegen source so enumToString() returns them unchanged
        for (CodegenParser.ScalarInitContext init : ctx.scalarInit()) {
            String original = init.newID().getText();
            String styled = applyCodeStyle(original, SymbolStyle.EnumConstant);
            result = result.replaceAll("(?m)^(\\s*" + Pattern.quote(styled) + " = [^,\\n}]+)", "$1" + Matcher.quoteReplacement(" => \"" + original + "\""));
        }
        return "enum_str! {\n" + result + "}\n";
    }

    @Override
    public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        StringBuilder format = new StringBuilder();
        StringBuilder args = new StringBuilder();
        result.append("print!(");
        if (ctx.expr().size() > 0) {
            for (int i = 0; i < ctx.expr().size(); ++i) {
                String text = ctx.expr(i).accept(this);
                TypeData type = getNodeType(ctx.expr(i));
                if (text.matches("\"([^\"\\\\]|\\\\.)*\"")) {
                    text = text.substring(1, text.length() - 1);
                    text = text.replace("{", "{{");
                    text = text.replace("}", "}}");
                    text = text.replaceAll("\\\\u\\{\\{([0-9A-Fa-f]+)\\}\\}", "\\\\u{$1}");
                    format.append(text);
                } else {
                    format.append("{}");
                    args.append(", ");
                    args.append(printableValue(type, text));
                }
            }
            if ("{}".contentEquals(format) && args.toString().matches(", \"([^\"\\\\]|\\\\.)*\"")) {
                result.append(args.substring(2));
            } else {
                result.append("\"");
                result.append(format);
                result.append("\"");
                result.append(args);
            }
        }
        result.append(')');
        appendStatementEnd(result);
        return indent + result.toString().replaceAll("print!\\(format!(.*)\\);", "print!$1;");
    }

    @Override
    public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        StringBuilder format = new StringBuilder();
        StringBuilder args = new StringBuilder();
        result.append("println!(");
        if (ctx.expr().size() > 0) {
            for (int i = 0; i < ctx.expr().size(); ++i) {
                String text = ctx.expr(i).accept(this);
                TypeData type = getNodeType(ctx.expr(i));
                if (text.length() == 0) continue;
                if (text.matches("\"([^\"\\\\]|\\\\.)*\"")) {
                	text = text.substring(1, text.length() - 1);
                	text = text.replace("{", "{{");
                	text = text.replace("}", "}}");
                	text = text.replaceAll("\\\\u\\{\\{([0-9A-Fa-f]+)\\}\\}", "\\\\u{$1}");
	            	format.append(text);
                } else {
	            	format.append("{}");
	                args.append(", ");
	               	args.append(printableValue(type, text));
                }
            }
            if ("{}".contentEquals(format) && args.toString().matches(", \"([^\"\\\\]|\\\\.)*\"")) {
                result.append(args.substring(2));
            } else {
                result.append("\"");
                result.append(format);
                result.append("\"");
                result.append(args);
            }
        }
        result.append(')');
        appendStatementEnd(result);
        return indent + result.toString().replaceAll("println!\\(format!(.*)\\);", "println!$1;");
    }

    @Override
    public String visitIfClause(CodegenParser.IfClauseContext ctx) {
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

    @Override
    public String visitElseIfClause(CodegenParser.ElseIfClauseContext ctx) {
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

    @Override
    public String visitWhile(CodegenParser.WhileContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        // getbyte(c) and the like assign in the condition, which Rust doesn't allow; loop while
        // the function returns Some(value), with the variable holding that value in the body
        Matcher assign = Pattern.compile("(?s)^([A-Za-z_]\\w*) = (.+)$").matcher(expr);
        SymbolInfo loopVar = null;
        if ("true".equals(expr)) {
            result.append(indent + "loop ");
        } else if (assign.matches() && (loopVar = getSymbolInfo(assign.group(1))) != null
                && loopVar.getTypeData().isOptionalType()) {
            // mut when the loop body changes the value, e.g. line = trim(line)
            boolean changed = ctx.stat().stream().anyMatch(st -> isModifiedIn(st, assign.group(1), new HashMap<>()));
            result.append(indent + "while let Some(" + (changed ? "mut " : "") + assign.group(1) + ") = " + assign.group(2) + " ");
        } else {
            loopVar = null;
            result.append(indent + "while " + expr + " ");
        }
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("While", expr);
        if (loopVar != null) {
            TypeData unwrapped = new TypeData(loopVar.getTypeData().getGenericTypeName().replaceAll("\\?$", ""), this);
            addLocalSymbol(unwrapped, loopVar.name, false, null, SymbolStyle.LocalVariable);
        }
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitDoWhile(CodegenParser.DoWhileContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + "loop ");
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("DoWhile", expr);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        result.append(simpleStatementWithBlock("if !(" + expr + ") { break; }"));
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitDoFor(CodegenParser.DoForContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.forexpr().initExpr != null ? ctx.forexpr().initExpr.getChild(0).getText() : null;
        TypeData loopVarType = null;
        TypeData autoVarType = null;
        String initOp = ctx.forexpr().initExpr.getChild(1).getText();
        String initExpr = ctx.forexpr().initExpr.expr().accept(this);
 
        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            loopVarType = getNodeType(ctx.foreachType());
            autoVarType = getNodeType(ctx.forexpr().initExpr.expr());
            if (!hasAuto && loopVarType.isAuto()) {
                loopVarType = autoVarType;
            }
        }

        newScope("For", ctx.forexpr().getText());
        String styledLoopVar = loopVar;
        if (loopVarType != null && loopVar != null) {
            styledLoopVar = addLocalSymbol(loopVarType.isAuto() ? 
                autoVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable).getStyledName();
            result.append(indent);
            appendBlockBegin(result);
            incrIndentLevel();
        }
        result.append(indent);
        if (loopVarType != null) {
        	result.append("let mut ");
        	result.append(styledLoopVar);
        	result.append(":");
            result.append(loopVarType.getActualTypeName());
        } else {
        	result.append(loopVar);
        }
        result.append(" ");
        result.append(initOp);
        result.append(" ");
        result.append(initExpr);
        appendStatementEnd(result);
        result.append(indent + "while ");
        result.append(ctx.forexpr().condExpr.accept(this));
        result.append(' ');
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        result.append(simpleStatement(ctx.forexpr().incrExpr.accept(this)));
        decrIndentLevel();
        appendBlockEnd(result);
        if (loopVarType != null && loopVar != null) {
	        decrIndentLevel();
	        appendBlockEnd(result);
        }
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitDoFor2(CodegenParser.DoFor2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        newScope("For", ctx.forexpr2().getText());
        result.append(indent + "for (");
        String forParams = ctx.forexpr2().accept(this);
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

    //(1..10).step_by(2)
    @Override
    public String visitRange(CodegenParser.RangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append("..");
        if ("IRANGE".equals(ctx.getChild(0).getText())) {
        	result.append("=");
        }
        result.append(ctx.expr(1).accept(this));
        if (ctx.expr(2) != null) {
        	result.insert(0, '(');
        	result.append(").step_by(");
            result.append(ctx.expr(2).accept(this));
            result.append(")");
        }
        if ("FRANGE".equals(ctx.getChild(0).getText())) {
            setNodeType(ctx, "<double>");
        } else {
            setNodeType(ctx, "<int>");
        }
        return result.toString();
    }

    @Override
    public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.newID().getText();
        TypeData loopVarType = null;
        TypeData autoVarType = null;
        String initOp = "=";
        String initExpr = ctx.range().expr(0).accept(this);
        String rangeType = ctx.range().getChild(0).getText();

        if (ctx.foreachType() != null) {
            ctx.foreachType().accept(this);
            loopVarType = getNodeType(ctx.foreachType());
            autoVarType = getNodeType(ctx.range().expr(0));
            if (!hasAuto && loopVarType.isAuto()) {
                loopVarType = autoVarType;
            }
        }

        newScope("For", ctx.range().getText());
        SymbolInfo info;
        if (loopVarType != null && loopVar != null) {
            info = addLocalSymbol(loopVarType.isAuto() ?
                autoVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
            result.append(indent);
            appendBlockBegin(result);
            incrIndentLevel();
        } else {
            info = getSymbolInfo(loopVar);
        }
        TypeData counterType = info == null ? null : info.getTypeData();
        initExpr = coerceInteger(ctx.range().expr(0), initExpr, counterType, true);
        result.append(indent);
        if (loopVarType != null) {
        	result.append("let mut ");
        	result.append(info.getStyledName());
        	result.append(":");
            result.append(loopVarType.getActualTypeName());
        } else {
        	result.append(info.getStyledName());
        }
        result.append(" ");
        result.append(initOp);
        result.append(" ");
        result.append(initExpr);
        appendStatementEnd(result);
        result.append(indent + "while ");
        result.append(info.getStyledName());
        String step = ctx.range().expr(2) == null ? 
        	("FRANGE".equals(rangeType) ? "1.0" : "1") : 
        	coerceInteger(ctx.range().expr(2), ctx.range().expr(2).accept(this), counterType, true);
        if (step.charAt(0) == '-') {
            if ("IRANGE".equals(rangeType)) {
            	result.append(" >= ");
            } else {
            	result.append(" > ");
            }
        } else {
            if ("IRANGE".equals(rangeType)) {
            	result.append(" <= ");
            } else {
            	result.append(" < ");
            }
        }
        result.append(coerceInteger(ctx.range().expr(1), ctx.range().expr(1).accept(this), counterType, false));
        result.append(" ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        result.append(simpleStatement(info.getStyledName() + " += " + step));
        decrIndentLevel();
        appendBlockEnd(result);
        if (loopVarType != null && loopVar != null) {
	        decrIndentLevel();
	        appendBlockEnd(result);
        }
        deleteScope();
        return result.toString();
    }

    // TODO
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
            if (!list.endsWith(".keys()") && !list.endsWith(".cloned()")) {
                // Copy numbers, chars and bools out of the list so the loop variable isn't a reference
                TypeData element = listType.getSubtype(1);
                boolean copy = element.isScalarType() && !element.isStringType() && !element.isOptionalType();
                list = list + (copy ? ".iter().copied()" : ".iter()");
            }
        } else if (listType.isStringType()){
            listVarType = listType.getSubtype(1);
            list += ".chars()";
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
            SymbolInfo loopInfo = addLocalSymbol(loopVarType.isAuto() ? 
                listVarType : loopVarType, loopVar, false, null, SymbolStyle.LocalVariable);
            if (list.endsWith(".iter()")) borrowedLoopVars.add(loopInfo);   // the loop variable is a reference
        }
        // The loop header would hold a Mutex global's lock for the whole loop, and a use in the
        // body would wait for it forever; loop over a copy taken with the lock released
        for (String g : mutexGlobals) {
            if (list.startsWith(g + ".") || list.equals(g))
                list = "{ let copy = " + g + ".clone(); copy }" + list.substring(g.length());
        }
        result.append(indent + "for ");
        result.append(baseName(loopVar));
//        if (loopVarType != null) 
//            result.append(":" + loopVarType.getActualTypeName());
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
        } else if (parent instanceof CodegenParser.DoForRangeContext) {
            // Range loops are generated as 'while' loops, so Continue must step the loop variable
            CodegenParser.DoForRangeContext loop_ctx = (CodegenParser.DoForRangeContext) parent;
            SymbolInfo loopInfo = getSymbolInfo(loop_ctx.newID().getText());
            String rangeType = loop_ctx.range().getChild(0).getText();
            String step = loop_ctx.range().expr(2) == null ?
                ("FRANGE".equals(rangeType) ? "1.0" : "1") :
                loop_ctx.range().expr(2).accept(this);
            return simpleStatement(loopInfo.getStyledName() + " += " + step) + simpleStatement("continue");
        }
        return simpleStatement("continue");
    }

    // 'Switch:' expr NL caseClause+ defaultClause? 'EndSwitch' NL     # Switch
    @Override
    public String visitSwitch(CodegenParser.SwitchContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        newScope("Switch", ctx.expr().getText());
        String switchExpr = ctx.expr().accept(this);
        TypeData exprType = getNodeType(ctx.expr());
        if (!hasSwitchOnStrings && exprType.isStringType()) {
            return convertSwitchToIfElse(ctx, "==");
        }
        if (exprType.isOwnedStringType())
        	switchExpr = switchExpr + ".as_str()";
        result.append(indent + "match " + switchExpr + " ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.CaseClauseContext s : ctx.caseClause()) {
            result.append(s.accept(this));
        }
        if (ctx.defaultClause() != null)
            result.append(ctx.defaultClause().accept(this));
        else
            result.append(indent + "_ => {},\n");   // Rust's match must cover every value
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    // 'Case:' expr (',' expr)* NL stat+ ;
    @Override
    public String visitCaseClause(CodegenParser.CaseClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder(indent);
        boolean first = true;
        for (CodegenParser.ExprContext e : ctx.expr()) {
            String label = e.accept(this);
            if (useBareEnumConsts) {
                Matcher m = Pattern.compile("\\.([^\\.]+)$").matcher(label);
                label = m.find() ? m.group(1) : label;
            }
            if (!first) {
            	result.append("|");
            } else {
            	first = false;
            }
            result.append(label);
        }
        result.append(" => ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitDefaultClause(CodegenParser.DefaultClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "_ => ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(visitChildren(ctx));
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    // https://fettblog.eu/rust-error-handling/
    // 'BeginTry:' NL finallyClause? stat+ catchClause+ 'EndTry' NL
    @Override
    public String visitTryCatch(CodegenParser.TryCatchContext ctx) {
        setCurrentContext(ctx);
//        requires.add("use std::sync::Arc;");
        StringBuilder result = new StringBuilder();
//        result.append(indent + "match (|| -> Result<(), Arc<dyn error::Error>>");
        result.append(indent + "match (|| -> Result<(), utils::CustomError>");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        result.append(simpleStatement("return Ok(())"));
        decrIndentLevel();
        result.append(indent + "})() ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(indent + "Ok(()) => {},\n");
        result.append(indent + "Err(ex) => ");
        appendBlockBegin(result);
        incrIndentLevel();
        result.append(indent + "match ex ");
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.CatchClauseContext s : ctx.catchClause()) {
            result.append(s.accept(this));
        }
        if (ctx.catchClause().stream().noneMatch(c -> c.catchAll != null)) {
            // Rust's match must handle every error: pass others on, or stop the program as an
            // uncaught exception would
            if (canReturnError(ctx))
                result.append(indent + "other => return Err(other),\n");
            else
                result.append(indent + "other => panic!(\"Unhandled error: {}\", other),\n");
        }
        decrIndentLevel();
        appendBlockEnd(result);
        decrIndentLevel();
        appendBlockEnd(result);
        decrIndentLevel();
        result.append(indent + "};\n");
        if (ctx.finallyClause() != null) result.append(ctx.finallyClause().accept(this));
        return result.toString();
        
    }

    @Override
    public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        setCurrentContext(ctx);
        TypeData type = new TypeData("<basic_exception>", this);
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
        result.append(indent);
        if (ctx.catchAll == null) {
            result.append(type.getActualTypeName());
            result.append("(" + info.getStyledName() + ") => ");
        } else {
            result.append("_ => ");
        }
        appendBlockBegin(result);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        appendBlockEnd(result);
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitFinallyClause(CodegenParser.FinallyClauseContext ctx) {
        warning(true, "Rust doesn't support finally/defer blocks!");
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "// Rust doesn't support true finally blocks\n");
        result.append(indent);
        appendBlockBegin(result);
        newScope("Finally", "");
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        deleteScope();
        appendBlockEnd(result);
        return result.toString();
    }

    /** Set when a call to a throwing function gets its own ? or .unwrap(). */
    private boolean throwingCallMarked = false;

    @Override public String visitCanThrow(CodegenParser.CanThrowContext ctx) {
        setCurrentContext(ctx);
        throwingCallMarked = false;
        String result = visitChildren(ctx);
        if (throwingCallMarked && result.trim().length() != 0)
            return simpleStatement(result);   // the call that can fail already has its ? (or .unwrap())
        if (result.trim().length() == 0) {
            return "";
        }
        // Calls to throwing functions already end in ? (or .unwrap()), see adjustFunctionArgs()
        if (result.endsWith("?") || (result.endsWith(".unwrap()") && !canReturnError(ctx)))
            return simpleStatement(result);
        if (!canReturnError(ctx)) {
            // Nowhere to pass the error to, so stop the program as an uncaught exception would
            Matcher cast0 = Pattern.compile("(?s)^(.*= )?(\\(.+\\)|[\\w.:]+\\(.*\\)) as (\\w+)$").matcher(result);
            if (cast0.matches())
                return simpleStatement((cast0.group(1) == null ? "" : cast0.group(1)) + cast0.group(2) + ".unwrap() as " + cast0.group(3));
            return simpleStatement(result + ".unwrap()");
        }
        // The ? goes on the call that can fail, before any integer cast: x = (s.parse())? as isize
        Matcher cast = Pattern.compile("(?s)^(.*= )?(\\(.+\\)|[\\w.:]+\\(.*\\)) as (\\w+)$").matcher(result);
        if (cast.matches())
            return simpleStatement((cast.group(1) == null ? "" : cast.group(1)) + cast.group(2) + "? as " + cast.group(3));
        return simpleStatement(result + "?");
    }

    @Override
    public String visitThrow(CodegenParser.ThrowContext ctx) {
//        requires.add("use std::sync::Arc;");
        String type = ctx.getChild(1).accept(this);
        StringBuilder result = new StringBuilder(indent);
//        result.append("return Err(Arc::new(");
        result.append("return Err(");
        result.append(type);
        String msg = ctx.expr() != null ? ctx.expr().accept(this) : "";
        result.append("(" + msg);
        if (ctx.expr() == null || !getNodeType(ctx.expr()).isOwnedStringType()) {
        	result.append(".to_string())");
        } else {
        	result.append(")");
        }
//        result.append("))");
        result.append(")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override
    public String visitAssertion(CodegenParser.AssertionContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String expr = ctx.expr(0).accept(this);
            if (ctx.expr().size() == 2) {
                String msg = ctx.expr(1).accept(this);
                return simpleStatement("assert!(" + expr + ", \"{}\", " + msg + ")");
            } else {
                return simpleStatement("assert!(" + expr + ", \"{}\", \"" + escapeQuotes(expr) + "\")");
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
                return simpleStatement("assert!(" + expr + ", \"{}\", " + msg + ")");
            } else {
                return simpleStatement("assert!(" + expr + ", \"{}\", \"" + escapeQuotes(expr) + "\")");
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
                return simpleStatement("assert!(" + expr + ", \"{}\", " + msg + ")");
            } else {
                return simpleStatement("assert!(" + expr + ", \"{}\", \"" + escapeQuotes(expr) + "\")");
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
                return simpleStatement("assert!(" + expr + ", \"{}\", " + msg + ")");
            } else {
                return simpleStatement("assert!(" + expr + ", \"{}\", \"" + escapeQuotes(expr) + "\")");
            }
        }
        return "";
    }

    @Override
    public String visitDebug(CodegenParser.DebugContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            String condExpr = "true, ";
            List<ExprContext> list = ctx.expr();
            if (ctx.condExpr != null) {
            	condExpr = ctx.condExpr.accept(this) + ", ";
            	list = new ArrayList<>(list);
            	list.remove(0);
            }
            return simpleStatement("utils::debug(" + condExpr + concatExprArrayAsString(list) + ", file!(), line!())");
        }
        return "";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

    /** Scalar 'inout' arguments are &mut references and must be dereferenced when used. */
    private final java.util.Set<SymbolInfo> inoutScalarArgs = new java.util.HashSet<>();

    @Override
    public String visitVariable(CodegenParser.VariableContext ctx) {
        String result = super.visitVariable(ctx);
        SymbolInfo varInfo = getSymbolInfo(ctx.existingID().getText());
        if (varInfo != null && inoutScalarArgs.contains(varInfo))
            result = "*" + result;
        String kind = atomicKind(varInfo);
        if (kind != null && !(ctx.getParent() instanceof CodegenParser.VariableLValueContext))
            result = atomicLoad(result, kind);
        if (varInfo != null && Boolean.TRUE.equals(varInfo.isStatic) && varInfo.getTypeData().isScalarType()) {
            if (lazyStringConstants.contains(result)) {
                // A lazy_static String can't be printed or compared directly; use it as a &str
                result = result + ".as_str()";
                setNodeType(ctx, "<char*>");
            } else if (lazyScalarConstants.contains(result)) {
                result = "(*" + result + ")";
            }
        }
        // x! unwraps an Option; a variable that isn't optional in Rust (a file handle, or the
        // value in a while let loop) is used as it is
        if (ctx.forceUnwrap != null && (varInfo == null || varInfo.getTypeData().isOptionalType()))
            result += ".unwrap()";
        return result;
    }

    @Override
    public String visitObjectMemberAccess(CodegenParser.ObjectMemberAccessContext ctx) {
        String result = super.visitObjectMemberAccess(ctx);
        if (ctx.forceUnwrap != null)
            return unwrapMember(ctx, result);
        return result;
    }

    /** x.field! : a boxed object (see boxedClasses) is copied out of its Box, others unwrapped. */
    private String unwrapMember(org.antlr.v4.runtime.ParserRuleContext ctx, String result) {
        TypeData t = getNodeType(ctx);
        String cls = t == null ? null : t.getGenericTypeName().replaceAll("^≤(.*)≥.*$", "$1");
        if (cls != null && boxedClasses.contains(applyCodeStyle(cls, SymbolStyle.Type)))
            return "(*" + result + ".clone().unwrap()).clone()";
        return result + ".unwrap()";
    }

    @Override
    public String visitMemberAccess(CodegenParser.MemberAccessContext ctx) {
        String result = super.visitMemberAccess(ctx);
        if (ctx.forceUnwrap != null)
            return unwrapMember(ctx, result);
        return result;
    }

    @Override
    public String visitObjectMethodAccess(CodegenParser.ObjectMethodAccessContext ctx) {
        setCurrentContext(ctx);
        String result = super.visitObjectMethodAccess(ctx);
        if (ctx.isTry != null) {
            result = result + "?";
        }
        return result;
    }

    @Override
    public String visitStaticMemberAccess(CodegenParser.StaticMemberAccessContext ctx) {
        String result = super.visitStaticMemberAccess(ctx);
        TypeData nodetype = getNodeType(ctx);
        List<String> names = ctx.existingID().stream().map(e -> e.getText()).collect(Collectors.toList());
        SymbolInfo info = names.size() == 2 ? getSymbolInfo(names.get(1), names.get(0)) : null;
        if (info == null)
            info = getSymbolInfoByFullyQualifiedName(names.toArray(new String[0]));
        if (info != null && info.getParent() != null && info.getParent().isEnumDef()) {
            // Class::Enum::constant: the enum is declared at the top level in Rust (see the class
            // definition), so it is just Enum::Constant
            setNodeType(ctx, info.getParent());
            return info.getParent().getStyledName() + "::" + info.getStyledName();
        }
        if (info != null && info.isStatic() && !nodetype.isEnumType()) {
            String kind = atomicKind(info);
            // A lazy_static is read through *; a Mutex global through its lock instead
            if (!nodetype.isNumberType() && kind == null && !mutexGlobals.contains(result.replaceAll("::", "_"))) {
                result = "*" + result;
            }
            result = result.replaceAll("::", "_");
            if (kind != null && !(ctx.getParent() instanceof CodegenParser.StaticMemberAccessLValueContext))
                result = atomicLoad(result, kind);
        }
        return result;
    }

    /**
     * Returns a list index as Rust needs it. Rust indexes Vecs and slices only with usize,
     * while Codegen integers are isize (or other integer types), so cast unless the index is
     * already a usize or an integer literal.
     */
    private String listIndex(CodegenParser.ExprContext expr) {
        String text = expr.accept(this);
        TypeData type = getNodeType(expr);
        if (text.matches("\\d+") || text.endsWith(" as usize")
                || (type != null && "usize".equals(type.getActualTypeName())))
            return text;
        if (text.matches("[A-Za-z_][\\w.]*"))
            return text + " as usize";
        return "(" + text + ") as usize";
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
        String result = decorateMember(name) + '[' + listIndex(ctx.expr()) + ']';
        if (ctx.forceUnwrap != null && lvalueType != null && lvalueType.getSubtype(1).getActualTypeName().startsWith("Option<"))
            result += ".clone().unwrap()";   // unwrap a copy; Rust won't move out of a list
        return result;
    }

    @Override
    public String visitListSubscriptLValue(CodegenParser.ListSubscriptLValueContext ctx) {
        setCurrentContext(ctx);
        String expr0 = ctx.lvalue().accept(this);
        TypeData expr0type = getNodeType(ctx.lvalue());
        String index = listIndex(ctx.expr());
        TypeData expr1type = getNodeType(ctx.expr());
        precondition(expr1type.isIntegerType(), "List subscript must be integer not " + expr1type);
        if (expr0type != null) {
            setNodeType(ctx, expr0type.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        return expr0 + '[' + index + ']';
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
        return mapRead(decorateMember(name), ctx.expr(), ctx.expr().accept(this), ctx.forceUnwrap != null, lvalueType);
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
        result.append(decorateMember(name));
        result.append(".");
        result.append(which - 1);
        if (ctx.forceUnwrap != null)
            result.append(".unwrap()");
        return result.toString();
    }

    @Override
    public String visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx) {
        setCurrentContext(ctx);
        String expr0 = ctx.expr(0).accept(this);
        String expr1 = listIndex(ctx.expr(1));
        TypeData expr0type = getNodeType(ctx.expr(0));
        TypeData expr1type = getNodeType(ctx.expr(1));
        precondition(expr1type.isIntegerType(), "List subscript must be integer not " + expr1type);
        if (expr0type != null) {
            setNodeType(ctx, expr0type.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        if (ctx.forceUnwrap != null && expr0type != null && expr0type.getSubtype(1).getActualTypeName().startsWith("Option<"))
            return expr0 + '[' + expr1 + "].clone().unwrap()";   // unwrap a copy; Rust won't move out of a list
        else
            return expr0 + '[' + expr1 + ']';
    }

    @Override
    public String visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx) {
        setCurrentContext(ctx);
        String expr0 = ctx.expr(0).accept(this);
        String expr1 = ctx.expr(1).accept(this);
        TypeData expr0type = getNodeType(ctx.expr(0));
        if (expr0type != null) {
            setNodeType(ctx, expr0type.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        return mapRead(expr0, ctx.expr(1), expr1, ctx.forceUnwrap != null, expr0type);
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
        result.append(tuple);
        result.append(".");
        result.append(which - 1);
        if (ctx.forceUnwrap != null)
            result.append(".unwrap()");
        return result.toString();
    }

    @Override
    public String visitMapItem(CodegenParser.MapItemContext ctx) {
        setCurrentContext(ctx);
        String key = ctx.expr(0).accept(this), value = ctx.expr(1).accept(this);
        // Rust won't put string slices or integers in a HashMap<String, f64> and the like
        if (scalarInitType != null && scalarInitType.isMapType()) {
            TypeData keyType = scalarInitType.getSubtype(1), valueType = scalarInitType.getSubtype(2);
            key = ownedString(ctx.expr(0), coerceInteger(ctx.expr(0), key, keyType, true), keyType);
            value = ownedString(ctx.expr(1), coerceInteger(ctx.expr(1), value, valueType, true), valueType);
        }
        return "(" + key + ", " + value + ")";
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
        SymbolInfo target = null;
        if (ctx.lvalue() instanceof CodegenParser.VariableLValueContext) {
            target = getSymbolInfo(((CodegenParser.VariableLValueContext) ctx.lvalue()).variable().existingID().getText());
        } else if (ctx.lvalue() instanceof CodegenParser.StaticMemberAccessLValueContext) {
            List<String> names = ((CodegenParser.StaticMemberAccessLValueContext) ctx.lvalue()).staticMemberAccess()
                    .existingID().stream().map(e -> e.getText()).collect(Collectors.toList());
            target = names.size() == 2 ? getSymbolInfo(names.get(1), names.get(0)) : null;
        }
        String atomic = atomicKind(target);
        if (atomic != null) {
            String name = ctx.lvalue().accept(this);
            String rhs = coerceInteger(ctx.expr(), ctx.expr().accept(this), target.getTypeData(), true);
            setNodeType(ctx, target.getTypeData());
            return atomicAssign(name, atomic, op, rhs, ctx.expr());
        }
        String op1 = ctx.getChild(0).accept(this);
        String op2 = ctx.expr().accept(this);
        TypeData opType1 = getNodeType(ctx.getChild(0));
        TypeData opType2 = getNodeType(ctx.expr());
        setNodeType(ctx, opType1);
        if (!(ctx.lvalue() instanceof CodegenParser.MapLookupLValueContext)) {
            if (op.equals(">>>=")) {    // logical right shift
                precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);
                StringBuilder result = new StringBuilder();
                String op1Cast = "(" + op1 + ") as " + unsignedType(opType1.getActualTypeName());
                result.append(op1);
                result.append(" = (");
                result.append(op1Cast);
                result.append(" >> ");
                result.append(op2);
                result.append(") as ");
                result.append(opType1.getActualTypeName());
                return result.toString();
            } else if (op.equals("=") && opType1.isStringType() && !opType1.isOwnedStringType() && opType2.isOwnedStringType()) {
                StringBuilder result = new StringBuilder();
                result.append(op1);
                result.append(" = &(");
                result.append(op2);
                result.append(")");
                return result.toString();
            } else if (op.equals("=") && opType1.isOwnedStringType() && !opType1.isOptionalType() && !opType2.isOwnedStringType()) {
                StringBuilder result = new StringBuilder();
                result.append(op1);
                result.append(" = String::from(");
                result.append(op2);
                result.append(")");
                return result.toString();
            } else if ((op.equals("+=") || op.equals("&&&=")) && opType1 != null && opType1.isOwnedStringType()
                    && opType2 != null && opType2.isCharType()) {
                return op1 + ".push(" + op2 + ")";
            } else if ((op.equals("+=") || op.equals("&&&=")) && opType1 != null && opType1.isOwnedStringType()
                    && opType2 != null && opType2.isOwnedStringType() && !opType2.isOptionalType() && !op2.startsWith("&")) {
                // String += needs a &str
                return op1 + " += &" + (op2.matches("[\\w.]+(\\[[^\\]]*\\])?|[\\w.:]+\\(.*\\)") ? op2 : "(" + op2 + ")");
            } else if (mutexGlobals.contains(op1)) {
                // A Mutex global is assigned through its lock: *NAME.lock().unwrap() = value
                return "*" + op1 + " " + op + " " + cloneIfBorrowed(ctx.expr(), op2);
            } else if (op.equals("=") && !cloneIfBorrowed(ctx.expr(), op2).equals(op2)) {
                return op1 + " = " + cloneIfBorrowed(ctx.expr(), op2);
            } else if (op.equals("=") && opType1 != null && opType1.isOptionalType()
                    && !wrapSome(ctx.expr(), op2, opType1).equals(op2)) {
                return op1 + " = " + wrapSome(ctx.expr(), op2, opType1);
            } else if (!op.startsWith("<<") && !op.startsWith(">>") && opType1 != null
                    && (opType1.isIntegerType() || opType1.isDoubleType())) {
                // Rust won't assign or combine different integer types; cast the right side
                String coerced = coerceInteger(ctx.expr(), op2, opType1, true);
                if (!coerced.equals(op2))
                    return op1 + " " + op + " " + coerced;
            }
            return super.visitAssignExpr(ctx);
        }
        CodegenParser.MapLookupLValueContext map = (CodegenParser.MapLookupLValueContext) ctx.lvalue();
        String setFunc = "insert";  // key, value
        String collectionName = map.lvalue().accept(this);
        String indexOrKey = map.expr().accept(this);
        TypeData keyType = getNodeType(map.expr());
        // insert() takes the key; keep the variable usable by inserting a copy
        if (map.expr() instanceof CodegenParser.VariableRValueContext && keyType != null && keyType.isOwnedStringType())
            indexOrKey = indexOrKey + ".clone()";
        TypeData mapType = getNodeType(map.lvalue());
        if (mapType != null && mapType.isMapType() && mapType.getSubtype(1).isIntegerType())
            indexOrKey = coerceInteger(map.expr(), indexOrKey, mapType.getSubtype(1), true);   // the map's key type
        // The map keeps the value: insert a copy of a variable's String, list, map or tuple
        TypeData valueType = getNodeType(ctx.expr());
        if (ctx.expr() instanceof CodegenParser.VariableRValueContext && valueType != null
                && (valueType.isOwnedStringType() || valueType.isListType() || valueType.isMapType() || valueType.isTupleType())
                && !op2.endsWith(".clone()"))
            op2 = op2 + ".clone()";
        setNodeType(ctx, getNodeType(ctx.getChild(0)));
        StringBuilder result = new StringBuilder();
        if (op.equals("=")) {
            result.append(collectionName);
            result.append(".");
            result.append(setFunc);
            result.append("(");
            result.append(indexOrKey);
            result.append(", ");
            result.append(op2);
            result.append(")");
        } else {
            if (op.equals("&&&=")) {    // String append
                fatal(!getNodeType(ctx.getChild(0)).isStringType(), "String append not on string type");
                op = "+";
            }
            // convert x += y to x = x + y
            op = op.substring(0, op.length() - 1);
            result.append(collectionName);
            result.append(".");
            result.append(setFunc);
            result.append("(");
            result.append(indexOrKey);
            result.append(", ");
            result.append(mapRead(collectionName, map.expr(), indexOrKey, false));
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
        setNodeType(ctx, "<string>");
        CodegenParser.ExprContext fmt = ctx.expr(0);
        // format! needs a string literal, so use the literal a constant was initialized with
        CodegenParser.StringContext literal = fmt instanceof CodegenParser.StringContext
                ? (CodegenParser.StringContext) fmt : constantStringLiteral(fmt);
        StringBuilder result = new StringBuilder();
        // Rust's {:e} prints 1.5e2 rather than 1.5e+02 and it has no general (g) format, so
        // those formats, like formats known only at run time, use utils::format_runtime
        String literalText = literal == null ? null : literal.accept(this);
        if (literalText != null && Pattern.compile("\\{\\d*:[^}]*[eEgGc]}").matcher(literalText).find()) {
            result.append("utils::format_runtime(").append(literalText).append(", &[");
            appendFormatRuntimeArgs(ctx, result);
            return result.toString();
        }
        if (literal == null) {
            // Format string known only at run time
            result.append("utils::format_runtime(&").append(fmt.accept(this)).append(", &[");
            appendFormatRuntimeArgs(ctx, result);
            return result.toString();
        }
        result.append("format!(");
        // {0:f} without a precision means 6 decimal places, as in C and Python
        result.append(literalText.replaceAll("(\\{\\d*:[^}.]*)[fF]}", "$1.6}").replaceAll(":?[cdDfFgGs]}", "}"));
        for (int i = 1; i < ctx.expr().size(); ++i) {
            result.append(", ");
            result.append(ctx.expr(i).accept(this));
        }
        result.append(")");
        return result.toString();
    }

    /** Appends the arguments of format() as a utils::format_runtime argument list: &a, &(b + 1)]) */
    private void appendFormatRuntimeArgs(CodegenParser.FormatContext ctx, StringBuilder result) {
        for (int i = 1; i < ctx.expr().size(); ++i) {
            String arg = ctx.expr(i).accept(this);
            if (i != 1) result.append(", ");
            result.append(arg.matches("[\\w.]+(\\[[^\\]]*\\])?") ? "&" + arg : "&(" + arg + ")");
        }
        result.append("])");
    }

    /** If expr names a constant initialized with a string literal, returns that literal. */
    private CodegenParser.StringContext constantStringLiteral(CodegenParser.ExprContext expr) {
        if (!(expr instanceof CodegenParser.VariableRValueContext)) return null;
        String name = ((CodegenParser.VariableRValueContext) expr).variable().existingID().getText();
        org.antlr.v4.runtime.ParserRuleContext root = expr;
        while (root != null && !(root instanceof CodegenParser.ProgramContext)) root = root.getParent();
        return root == null ? null : findConstantString(root, name);
    }

    private CodegenParser.StringContext findConstantString(org.antlr.v4.runtime.tree.ParseTree node, String name) {
        if (node instanceof CodegenParser.ScalarDeclContext) {
            CodegenParser.ScalarDeclContext decl = (CodegenParser.ScalarDeclContext) node;
            if (decl.isFinal != null || decl.isFinalOpt != null) {
                for (CodegenParser.ScalarInitContext init : decl.scalarInit()) {
                    if (init.newID().getText().equals(name) && init.expr() instanceof CodegenParser.StringContext)
                        return (CodegenParser.StringContext) init.expr();
                }
            }
        }
        for (int i = 0; i < node.getChildCount(); ++i) {
            CodegenParser.StringContext found = findConstantString(node.getChild(i), name);
            if (found != null) return found;
        }
        return null;
    }

    @Override
    public String visitStringCast(CodegenParser.StringCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String expr = ctx.expr().accept(this);
        TypeData type = getNodeType(ctx.expr());
        if (type.isCharType() || (type.isStringType() && type.isReferenceType())) {
            return "String::from(" + expr + ")";
        } else if (type.isStringType()) {
            return expr;
        } else if (type.isDoubleType()) {
            return printableValue(type, expr);
        } else {
            // Parenthesize so that a method call applies to the whole expression
            return (expr.matches("[\\w.]+") ? expr : "(" + expr + ")") + ".to_string()";
        }
    }

    @Override
    public String visitCharCast(CodegenParser.CharCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitLongCast(CodegenParser.LongCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<long>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitInt16Cast(CodegenParser.Int16CastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int16>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitInt32Cast(CodegenParser.Int32CastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int32>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitInt64Cast(CodegenParser.Int64CastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int64>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        String type = getNodeType(ctx).getActualTypeName();
        return "(" + ctx.expr().accept(this) + ") as " + type;
    }

    @Override
    public String visitListSize(CodegenParser.ListSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<uint>");
        return baseName(ctx.variable().accept(this)) + ".len()";
    }

    @Override
    public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<uint>");
        return baseName(ctx.variable().accept(this)) + ".len()";
    }

    @Override
    public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return mapname + ".keys().cloned()";
    }

    @Override
    public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return mapname + ".keys().cloned().collect()";
    }

//////////////////////////////////////////////////////////////////////////////
// Operator Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitExponentiation(CodegenParser.ExponentiationContext ctx) {
//        requires.add("#include <cmath>");
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        StringBuilder result = new StringBuilder();
        String base = ctx.expr(0).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        // A bare literal has no type yet, so Rust can't call a method on it
        if (base.matches("\\d+")) {
            base += "_" + opType1.getActualTypeName();
        } else if (base.matches("\\d+\\.\\d*")) {
            base += "_f64";
        }
        result.append(base);
        result.append(opType1.isDoubleType() ? ".powf(" : ".pow(");
        String exponent = removeParens(ctx.expr(1).accept(this));
        TypeData expType = getNodeType(ctx.expr(1));
        // powf takes an f64 exponent and pow a u32 one
        if (opType1.isDoubleType() && expType != null && expType.isIntegerType())
            exponent = toDouble(ctx.expr(1), exponent);
        else if (!opType1.isDoubleType() && expType != null && expType.isIntegerType() && !isIntegerLiteral(ctx.expr(1)))
            exponent = castTo(exponent, "u32");
        result.append(exponent);
        result.append(')');
        if (!opType1.isDoubleType()) setNodeType(ctx, opType1);

        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Exponentiation operands must be numbers not " + opType1 + " and " + opType2);
        return result.toString();
    }

    /** Rust keywords that a Codegen name can collide with; they are written as raw identifiers (r#move). */
    private static final Set<String> RUST_KEYWORDS = new HashSet<>(Arrays.asList(
            "as", "break", "const", "continue", "else", "enum", "extern", "fn", "for", "if", "impl",
            "in", "let", "loop", "match", "mod", "move", "mut", "pub", "ref", "return", "static",
            "struct", "trait", "type", "unsafe", "use", "where", "while", "async", "await", "dyn",
            "abstract", "become", "box", "do", "final", "macro", "override", "priv", "typeof",
            "unsized", "virtual", "yield", "try", "gen"));

    @Override
    public String applyCodeStyle(String id, SymbolStyle style) {
        String result = super.applyCodeStyle(id, style);
        return RUST_KEYWORDS.contains(result) ? "r#" + result : result;
    }

    private static final Set<String> FILE_HANDLE_TYPES = new HashSet<>(Arrays.asList(
            "<filehandle>", "<ifilehandle>", "<ofilehandle>", "<ifilehandleBinary>", "<ofilehandleBinary>"));

    /** True for the file handle types, which are BufReader<File> or BufWriter<File> in Rust. */
    private static boolean isFileHandleType(String genericType) {
        return FILE_HANDLE_TYPES.contains(genericType.replaceAll("[!?]+$", ""));
    }

    /** A double is printed with utils::double_to_string so it looks the same as in the other languages. */
    private static String printableValue(TypeData type, String code) {
        if (type != null && type.isDoubleType() && !type.isOptionalType())
            return "utils::double_to_string(" + code + ")";
        return code;
    }

    /** Copies a String or compound value read out of a list or map, which Rust won't move out. */
    private String cloneIfBorrowed(CodegenParser.ExprContext e, String code) {
        TypeData t = getNodeType(e);
        boolean fromCollection = e instanceof CodegenParser.ListSubscriptRValueContext
                || e instanceof CodegenParser.VariableRValueContext && code.matches(".*\\[[^\\]]*\\]");
        if (t != null && fromCollection && (t.isOwnedStringType() || (t.isCompoundType() && !t.isEnumType()))
                && !code.endsWith(".clone()"))
            return code + ".clone()";
        // Copying a list or map from another variable (often a borrowed parameter or a global)
        if (t != null && e instanceof CodegenParser.VariableRValueContext && (t.isListType() || t.isMapType())
                && !code.endsWith(".clone()"))
            return code + ".clone()";
        return code;
    }

    /** Makes a String from a string slice (such as a literal) when it is stored as a String. */
    private String ownedString(CodegenParser.ExprContext e, String code, TypeData target) {
        TypeData t = getNodeType(e);
        if (target != null && target.isOwnedStringType() && t != null && t.isStringType() && !t.isOwnedStringType()
                && !code.equals("None") && !code.endsWith(".to_string()"))
            return code + ".to_string()";
        return code;
    }

    /** Wraps a value in Some() when it is stored in an optional (Option<T>) variable. */
    private String wrapSome(CodegenParser.ExprContext e, String code, TypeData target) {
        TypeData t = getNodeType(e);
        if (target == null || t == null || !target.isOptionalType() || t.isOptionalType() || !t.isDefined()
                || code.equals("None") || code.startsWith("Some(") || e.getText().equals("NULL"))
            return code;
        // Storing a variable's String or list in the Option would move it; store a copy
        if (e instanceof CodegenParser.VariableRValueContext && (t.isOwnedStringType() || (t.isCompoundType() && !t.isEnumType())))
            code = code + ".clone()";
        String cls = target.getGenericTypeName().replaceAll("^≤(.*)≥.*$", "$1");
        if (target.isUserType() && boxedClasses.contains(applyCodeStyle(cls, SymbolStyle.Type)))
            return "Some(Arc::new(" + code + "))";
        return "Some(" + ownedString(e, code, new TypeData(target.getGenericTypeName().replaceAll("\\?$", ""), this)) + ")";
    }

    /** Rust integer widths used to pick the common type of two integer operands. */
    private static final Map<String, Integer> INTEGER_RANK = Map.of(
            "i8", 1, "u8", 1, "i16", 2, "u16", 2, "i32", 3, "u32", 3,
            "isize", 4, "usize", 4, "i64", 5, "u64", 5);

    /** True for an integer literal (optionally negated or in parentheses), which Rust types from context. */
    private static boolean isIntegerLiteral(CodegenParser.ExprContext e) {
        if (e instanceof CodegenParser.IntegerContext || e instanceof CodegenParser.HexIntegerContext) return true;
        if (e instanceof CodegenParser.ParenthesisContext)
            return isIntegerLiteral(((CodegenParser.ParenthesisContext) e).expr());
        if (e instanceof CodegenParser.UnaryOpsContext && e.getChild(0).getText().equals("-"))
            return isIntegerLiteral(((CodegenParser.UnaryOpsContext) e).expr());
        return false;
    }

    /** Casts generated code to a Rust type, adding parentheses so the cast and any following operator parse. */
    private static String castTo(String code, String rustType) {
        if (code.matches("[A-Za-z_][\\w.]*(\\(\\))?"))
            return "(" + code + " as " + rustType + ")";
        return "((" + code + ") as " + rustType + ")";
    }

    /**
     * Rust doesn't mix integer types in arithmetic, comparisons or bitwise operators. When both
     * operands are integers of different Rust types, casts one so they match: a usize (list and
     * map sizes) takes the other operand's type, otherwise the narrower operand is widened.
     * Integer literals take their type from the other operand, so they're never cast.
     * Returns the two operands and the common type, or null when nothing needs to change.
     */
    private Tuple.T3<String, String, TypeData> unifyIntegerOperands(CodegenParser.ExprContext e1, String s1,
            CodegenParser.ExprContext e2, String s2) {
        TypeData t1 = getNodeType(e1), t2 = getNodeType(e2);
        if (t1 == null || t2 == null || !t1.isIntegerType() || !t2.isIntegerType()) return null;
        String a1 = t1.getActualTypeName(), a2 = t2.getActualTypeName();
        boolean lit1 = isIntegerLiteral(e1), lit2 = isIntegerLiteral(e2);
        if (lit1 && lit2) return null;
        if (lit1) return new Tuple.T3<>(s1, s2, t2);
        if (lit2) return new Tuple.T3<>(s1, s2, t1);
        if (a1.equals(a2) || !INTEGER_RANK.containsKey(a1) || !INTEGER_RANK.containsKey(a2)) return null;
        boolean castFirst;
        if (a1.equals("usize")) castFirst = true;
        else if (a2.equals("usize")) castFirst = false;
        else castFirst = INTEGER_RANK.get(a1) < INTEGER_RANK.get(a2);
        return castFirst ? new Tuple.T3<>(castTo(s1, a2), s2, t2) : new Tuple.T3<>(s1, castTo(s2, a1), t1);
    }

    /**
     * Casts an integer expression to the target integer type when their Rust types differ, e.g.
     * a usize list size stored in an isize variable. Integer literals are left alone.
     * @param bare true when the result stands alone (an initializer or right side of an
     *             assignment), so the cast needs no outer parentheses
     */
    private String coerceInteger(CodegenParser.ExprContext e, String code, TypeData target, boolean bare) {
        TypeData t = getNodeType(e);
        // A hex bit pattern such as 0xD800 doesn't fit a signed i16; write it unsigned and reinterpret
        if (target != null && e instanceof CodegenParser.HexIntegerContext) {
            String to = target.getActualTypeName();
            Map<String, Long> max = Map.of("i8", 127L, "i16", 32767L, "i32", 2147483647L);
            if (max.containsKey(to) && Long.parseLong(code.replaceAll("^0[xX]|_.*$", ""), 16) > max.get(to))
                return "(" + code.replaceAll("_.*$", "") + "u" + to.substring(1) + " as " + to + ")";
        }
        if (target != null && t != null && target.isDoubleType() && t.isIntegerType())
            return toDouble(e, code);
        if (target == null || t == null || !target.isIntegerType() || !t.isIntegerType() || isIntegerLiteral(e))
            return code;
        String to = target.getActualTypeName(), from = t.getActualTypeName();
        if (to.equals(from) || !INTEGER_RANK.containsKey(to) || !INTEGER_RANK.containsKey(from))
            return code;
        if (!bare) return castTo(code, to);
        if (code.matches("[A-Za-z_][\\w.]*(\\(\\))?")) return code + " as " + to;
        return "(" + code + ") as " + to;
    }

    /**
     * Converts an integer expression to f64, which Rust requires when it is combined with or
     * stored in a double: a decimal literal gets an f64 suffix (2 -> 2f64), anything else a cast.
     */
    private String toDouble(CodegenParser.ExprContext e, String code) {
        if (code.matches("-?\\d+")) return code + "f64";
        return castTo(code, "f64");
    }

    /** Builds "op1 op op2" for a binary operator, unifying integer operand types for Rust. */
    private String integerBinaryOp(org.antlr.v4.runtime.ParserRuleContext ctx, CodegenParser.ExprContext e1,
            String op, CodegenParser.ExprContext e2, boolean resultIsBool) {
        String s1 = e1.accept(this), s2 = e2.accept(this);
        TypeData t1 = getNodeType(e1), t2 = getNodeType(e2);
        // Rust won't combine f64 with an integer
        if (t1 != null && t2 != null && t1.isDoubleType() && t2.isIntegerType()) s2 = toDouble(e2, s2);
        else if (t1 != null && t2 != null && t2.isDoubleType() && t1.isIntegerType()) s1 = toDouble(e1, s1);
        Tuple.T3<String, String, TypeData> unified = unifyIntegerOperands(e1, s1, e2, s2);
        if (unified != null) {
            s1 = unified.first();
            s2 = unified.second();
        }
        if (resultIsBool)
            setNodeType(ctx, "<bool>");
        else if (unified != null)
            setNodeType(ctx, unified.third());
        else if (t1 != null && t2 != null && t1.isIntegerType()
                && (t2.isCharType() || (t2.isIntegerType() && t1.getActualTypeName().equals(t2.getActualTypeName()))))
            setNodeType(ctx, t1);   // keep e.g. u32 rather than widening to isize
        else if (t1 != null && t2 != null && t2.isIntegerType() && t1.isCharType())
            setNodeType(ctx, t2);
        else if (t1 != null && t2 != null)
            setNodeType(ctx, t1, t2);
        else
            setNodeType(ctx, undefinedType);
        return s1 + ' ' + op + ' ' + s2;
    }

    @Override
    public String visitAddOps(CodegenParser.AddOpsContext ctx) {
        setCurrentContext(ctx);
        String result = integerBinaryOp(ctx, ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1), false);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Addition/Subtraction operands must be numbers not " + opType1 + " and " + opType2);
        return result;
    }

    @Override
    public String visitComparisonOps(CodegenParser.ComparisonOpsContext ctx) {
        setCurrentContext(ctx);
        String result = integerBinaryOp(ctx, ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1), true);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Comparison operands must be numbers not " + opType1 + " and " + opType2);
        return result;
    }

    @Override
    public String visitEquivalenceOps(CodegenParser.EquivalenceOpsContext ctx) {
        setCurrentContext(ctx);
        return integerBinaryOp(ctx, ctx.expr(0), ctx.getChild(1).getText(), ctx.expr(1), true);
    }

    @Override
    public String visitBitwiseAnd(CodegenParser.BitwiseAndContext ctx) {
        setCurrentContext(ctx);
        return integerBinaryOp(ctx, ctx.expr(0), "&", ctx.expr(1), false);
    }

    @Override
    public String visitBitwiseOr(CodegenParser.BitwiseOrContext ctx) {
        setCurrentContext(ctx);
        return integerBinaryOp(ctx, ctx.expr(0), "|", ctx.expr(1), false);
    }

    @Override
    public String visitBitwiseXor(CodegenParser.BitwiseXorContext ctx) {
        setCurrentContext(ctx);
        return integerBinaryOp(ctx, ctx.expr(0), "^", ctx.expr(1), false);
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

        // Rust won't combine f64 with an integer
        if (!op.equals("/") && opType1.isDoubleType() && opType2.isIntegerType()) op2 = toDouble(ctx.expr(1), op2);
        else if (!op.equals("/") && opType2.isDoubleType() && opType1.isIntegerType()) op1 = toDouble(ctx.expr(0), op1);
        StringBuilder result = new StringBuilder();
        if (op.equals("//")) {
            if (!opType1.isIntegerType() || !opType2.isIntegerType()) {
                result.append("(");
                result.append(op1);
                result.append(" / ");
                result.append(op2);
                result.append(") as isize");
                setNodeType(ctx, "<int>");
            } else {
                Tuple.T3<String, String, TypeData> unified = unifyIntegerOperands(ctx.expr(0), op1, ctx.expr(1), op2);
                result.append(unified == null ? op1 : unified.first());
                result.append(" / ");
                result.append(unified == null ? op2 : unified.second());
                if (unified != null) setNodeType(ctx, unified.third());
                else setNodeType(ctx, opType1, opType2);
            }
        } else if (op.equals("/")) {
        	if (!opType1.isDoubleType())
        		op1 = toDouble(ctx.expr(0), op1);
        	if (!opType2.isDoubleType())
        		op2 = toDouble(ctx.expr(1), op2);
            result.append(op1);
            result.append(" / ");
            result.append(op2);
            setNodeType(ctx, "<double>");
        } else {
            Tuple.T3<String, String, TypeData> unified = unifyIntegerOperands(ctx.expr(0), op1, ctx.expr(1), op2);
            result.append(unified == null ? op1 : unified.first());
            result.append(' ');
            result.append(op);
            result.append(' ');
            result.append(unified == null ? op2 : unified.second());
            if (unified != null) setNodeType(ctx, unified.third());
            else setNodeType(ctx, opType1, opType2);
        }
        return result.toString();
    }

    @Override
    public String concatExprArrayAsString(List<ExprContext> expr) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < expr.size(); ++i) {
        	String s = expr.get(i).accept(this);
            TypeData type = getNodeType(expr.get(i));
            if (i == 0) {
                if (type.isCharType() || (type.isStringType() && type.isReferenceType())) {
	                s = "String::from(" + s + ")";
	            } else if (type.isDoubleType()) {
	                s = printableValue(type, s);
	            } else if (!type.isStringType()) {
	                s = s + ".to_string()";
	            } else if (type.isOwnedStringType() && s.matches("[\\w.]+(\\[[^\\]]*\\])?")) {
	                // '+' consumes its left operand, so don't move a variable or field
	                s = s + ".clone()";
	            }
            } else {
            	result.append(" + ");
	            if (type.isCharType()) {
	                // String + char isn't defined, so add the char as a string
	                s = "&" + s + ".to_string()";
	            } else if (type.isStringType() && type.isReferenceType()) {
	                // noop
	            } else if (type.isDoubleType()) {
	                s = "&" + printableValue(type, s);
	            } else if (!type.isStringType()) {
	                s = "&" + s + ".to_string()";
	            } else {
	                s = "&" + s;
	            }
            }
            result.append(s);
        }
        return result.toString();
    }

    private String unsignedType(String type) {
    	return type.startsWith("i") ? "u" + type.substring(1) : type;
    }

    @Override
    public String visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        String op = ctx.getChild(1).getText();
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bit shift operands must be integers not " + opType1 + " and " + opType2);

        if (op.equals(">>>")) {
            op1 = "(" + op1 + ") as " + unsignedType(opType1.getActualTypeName());
            op = ">>";
            StringBuilder result = new StringBuilder();
            result.append("(");
            result.append(op1);
            result.append(' ');
            result.append(op);
            result.append(' ');
            result.append(op2);
            result.append(") as ");
            result.append(opType1.getActualTypeName());
            setNodeType(ctx, opType1);
            return result.toString();
        }
        
        // Like C and Java, shift a byte or short as an int so bits shifted left aren't lost
        if (op.equals("<<") && Arrays.asList("u8", "i8", "u16", "i16").contains(opType1.getActualTypeName())
                && !isIntegerLiteral(ctx.expr(0))) {
            op1 = castTo(op1, "isize");
            opType1 = new TypeData("<int>", this);
        }
        StringBuilder result = new StringBuilder();
        result.append(op1);
        result.append(' ');
        result.append(op);
        result.append(' ');
        result.append(op2);

        setNodeType(ctx, opType1);
        return result.toString();
    }

    // 'lt'|'gt'|'le'|'ge'
    @Override
    public String visitStringCompOps(CodegenParser.StringCompOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isStringType() && opType2.isStringType()
                || opType1.isCharType() && opType2.isCharType(), "String comparison operands must be char or strings not " + opType1 + " and " + opType2);
        if (!opType1.isOwnedStringType() && !opType1.isCharType())
        	op1 = op1 + ".to_string()";
        if (!opType2.isOwnedStringType() && !opType1.isCharType())
        	op2 = op2 + ".to_string()";
        String operator = charTypeIsNumber && opType1.isCharType() && opType2.isCharType() ?
        		operandConversions.get("c" + ctx.getChild(1).getText()) :
        		operandConversions.get(ctx.getChild(1).getText()) ;
        
        result.append(op1);
        result.append(' ');
        result.append(operator);
        result.append(' ');
        result.append(op2);
        
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    // 'eq'|'ne'
    @Override
    public String visitStringEquivOps(CodegenParser.StringEquivOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isStringType() && opType2.isStringType()
            || opType1.isCharType() && opType2.isCharType(), "String equivalence operands must be char or strings not " + opType1 + " and " + opType2);
        if (!opType1.isOwnedStringType() && !opType1.isCharType())
        	op1 = op1 + ".to_string()";
        if (!opType2.isOwnedStringType() && !opType1.isCharType())
        	op2 = op2 + ".to_string()";
        String operator = charTypeIsNumber && opType1.isCharType() && opType2.isCharType() ?
        		operandConversions.get("c" + ctx.getChild(1).getText()) :
        		operandConversions.get(ctx.getChild(1).getText()) ;

        result.append(op1);
        result.append(' ');
        result.append(operator);
        result.append(' ');
        result.append(op2);
        
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    // if x { y } else { z }
    @Override
    public String visitTernary(CodegenParser.TernaryContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("if ");
        result.append(ctx.expr(0).accept(this));
        String then = ctx.expr(1).accept(this), otherwise = ctx.expr(2).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        TypeData opType3 = getNodeType(ctx.expr(2));
        // Both branches of a Rust if must have the same type: make a String of a &str branch,
        // and an f64 of an integer branch
        if (opType2 != null && opType3 != null) {
            if (opType2.isOwnedStringType() && opType3.isStringType() && !opType3.isOwnedStringType()) {
                otherwise = ownedString(ctx.expr(2), otherwise, opType2);
            } else if (opType3.isOwnedStringType() && opType2.isStringType() && !opType2.isOwnedStringType()) {
                then = ownedString(ctx.expr(1), then, opType3);
                opType2 = opType3;
            } else if (opType2.isDoubleType() && opType3.isIntegerType()) {
                otherwise = toDouble(ctx.expr(2), otherwise);
            } else if (opType3.isDoubleType() && opType2.isIntegerType()) {
                then = toDouble(ctx.expr(1), then);
                opType2 = opType3;
            }
        }
        result.append(" { ").append(then).append(" } else { ").append(otherwise).append(" }");
        precondition(opType1.isBooleanType(), "Ternary first operand must be boolean not " + opType1 );
        precondition(opType2.getGenericTypeName().equals(opType3.getGenericTypeName()) || (opType2.isStringType() && opType3.isStringType()), "Ternary second and third operands must be the same not " + opType2 + " and " + opType3);
        setNodeType(ctx, opType2);

        return result.toString();
    }

////////////////////////////////////////////////////////////////////////////
//Lexer Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitFloat(CodegenParser.FloatContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        String text = ctx.FLOAT().getText();
        text = text.replaceAll(",", "");
        // 1. is a valid Codegen literal, but Rust reads 1.f64 as a method call on 1
        text = text.replaceAll("\\.(?!\\d)", ".0");
        return text + "f64";
    }

    @Override
    public String visitInteger(CodegenParser.IntegerContext ctx) {
    	String text = super.visitInteger(ctx);
    	if (text.endsWith("L"))
    		text = text.substring(0, text.length() - 1);
    	if (getNodeType(ctx).isInt64Type())
    		text += "_i64";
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
            h = "\\x{" + h + '}';
            matcher.appendReplacement(result, matcher.quoteReplacement(h));
        }
        matcher.appendTail(result);
        // Replace printf() newline \N with regular newline
        return result.toString().replaceAll("\\\\N", "\\\\n");
    }
    
  @Override
    public String visitChar(CodegenParser.CharContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String s = processEscapes(ctx.CHAR().getText());
        return s;
    }

    @Override
    public String visitString(CodegenParser.StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char*>");
        String s = processEscapes(ctx.STRING().getText());
        if (s.charAt(0) == 'f') {
            s = "f!(" + s.substring(1) + ")";
            setNodeType(ctx, "<string>");
        } else if (s.charAt(0) == 'o') {
            s = "String::from(" + s.substring(1) + ")";
            setNodeType(ctx, "<string>");
        }
        return s;
    }

    @Override
    public String visitRegex(CodegenParser.RegexContext ctx) {
        requires.add("use regex::Regex;");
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
//        regex = escapeRegex(regex);
        regex = "r\"" + regex + '"';
        StringBuilder result = new StringBuilder();
        if (isCaseInsensitive) {
            result.append("RegexBuilder::new(");
            result.append(regex);
            result.append(").case_insensitive(true).build()");
        } else {
            result.append(getLanguageSpecificTypeName("<regex>"));
            result.append("::new(");
            result.append(regex);
            result.append(")");
        }
        result.append(".unwrap()");
        // Compiling a regex is slow, so compile each one once (lazy_static) instead of every time
        // the expression runs, e.g. once per input line; a clone shares the compiled regex
        String compiled = result.toString();
        String staticName = regexStatics.get(compiled);
        if (staticName == null) {
            staticName = "REGEX" + (regexStatics.size() + 1);
            regexStatics.put(compiled, staticName);
            lazyStatics.add("static ref " + staticName + ":Regex = " + compiled);
        }
        requires.add("use regex::Regex;");
        return staticName + ".clone()";
    }

    /** Regex expressions to the lazy_static each is compiled into once. */
    protected static Map<String, String> regexStatics = new HashMap<>();

    @Override
    public String visitBacktick_String(CodegenParser.Backtick_StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String s = processEscapes(ctx.BACKTICK_STRING().getText());
        int len = s.length();
        s = s.substring(1, len - 1);
        Object[] args = s.split(" ", 2);
        s = backtickStringFormat.format(args);
        requires.add("use std::process::Command;");
        return s;
    }

    @Override
    public String visitScalarType(CodegenParser.ScalarTypeContext ctx) {
        String actualType = super.visitScalarType(ctx);
        String genericType = getNodeType(ctx).getGenericTypeName();
        // Opening a file in Rust returns the handle or an error (with ?), never a null handle
        if (ctx.isOptional != null && !isFileHandleType(genericType)) {
            actualType = "Option<" + actualType + ">";
            genericType = genericType + "?";
        }
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitUserType(CodegenParser.UserTypeContext ctx) {
        String actualType = super.visitUserType(ctx);
        String genericType = getNodeType(ctx).getGenericTypeName();
        if (ctx.isOptional != null) {
            actualType = "Option<" + actualType + ">";
            genericType = genericType + "?";
        }
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitListType(CodegenParser.ListTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("Vec<");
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
        result.append("HashMap<");
        result.append(convertToWrappers(actualType1));
        result.append(", ");
        result.append(convertToWrappers(actualType2));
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
        result.append("(");
        boolean first = true;
        for (CodegenParser.AnyTypeContext x : ctx.anyType()) {
            if (!first) result.append(", ");
            result.append(x.accept(this));
            first = false;
        }
        result.append(")");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, this, actualType, genericType));
        return actualType;
    }

    public static void main(String[] args) throws Exception {
        CodegenRustVisitor visitor = new CodegenRustVisitor();
        genericMain(args, visitor);
    }
}
