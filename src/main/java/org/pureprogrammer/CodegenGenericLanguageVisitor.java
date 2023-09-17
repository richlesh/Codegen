package org.pureprogrammer;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.text.MessageFormat;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Stack;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.antlr.v4.runtime.ANTLRErrorListener;
import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.atn.ATNConfigSet;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.ParseTreeProperty;
import org.pureprogrammer.CodegenParser.ExprContext;
import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class CodegenGenericLanguageVisitor extends CodegenBaseVisitor<String>
{
    // Fatal = 0, Error = 1, Warning = 2, Info = 3, Debug = 4, Trace = 5
    private static int verbose = 2;
    // True if language has auto type
    protected static boolean hasAuto = false;
    // True if language has a switch that works on strings
    protected static boolean hasSwitchOnStrings = true;
    // True if language has throws clause on function definition
    protected static boolean hasFunctionDefThrows = false;
    // True if language has noexcept clause when function doesn't throw
    protected static boolean hasFunctionDefNoExcept = true;
    // True if language allows
    protected static boolean hasStaticGlobalFunctions = true;
    protected static boolean hasDelete = false;
    protected static boolean hasClassAccessPrefix = false;
    protected static boolean hasClassAccessDecoration = false;   // JavaScript uses # prefix for private members.
    protected static boolean hasNoAccess = false;                // Perl and Python have no access levels
    protected static boolean useBareEnumConsts = false;          // bare enums in switch
    protected static boolean useQualifiedEnumConsts = false;     // fully qualified enums in switch
    protected static boolean alwaysPrefixThis = false;
    protected static boolean alwaysPrefixStaticClass = false;
    protected static boolean shouldPassRef = false;               // should add refs to function arguments (outdated)
    protected static boolean shouldPassRefStrings = false;      // Always pass strings as refs (i.e. borrowed in rust)
    protected static boolean charTypeIsNumber = false;			// False if chars should be treated like strings
    protected static boolean hasIncrementOp = true;				// Language has ++ and --
    protected String language = "undefined";
    protected String staticMemberAccessOp = ".";
    protected String instanceMemberAccessOp = ".";
    protected String publicAccess = "public";
    protected String protectedAccess = "protected";
    protected String privateAccess = "private";
    protected String accessLevel = "";
    protected String privateMemberDecoration = "";               // JavaScript uses # prefix for private members.
    protected String STATIC = "static ";
    protected String CONST = "const ";
    protected String AUTO = "auto";
    protected String VOID = "void";
    private static ParserRuleContext currentCtx;

    private static CodegenGenericLanguageVisitor visitor = null;
    public static void setVisitor(CodegenGenericLanguageVisitor visitor) {
        CodegenGenericLanguageVisitor.visitor = visitor;
    }

    protected Map<String, String> actualTypes = null;
    protected Map<String, String> literals = null;
    protected Map<String, String> stringOpConvert = null;
    protected Map<String, String> stdRequires = null;
    protected Map<String, String> wrappers = new HashMap<String, String>();
    protected Map<String, String> interfaces = new HashMap<String, String>();
    protected Map<String, String> varReplacements = new HashMap<String, String>();
    protected Map<String, String> codeStyles = new HashMap<String, String>();
    private MacrodefFileVisitor macros = null;
    private Map<String, String> pragmas = new HashMap<>();
    protected TreeSet<String> defines = new TreeSet<>();
    protected TreeSet<String> requires = new TreeSet<>();
    protected TreeSet<String> namespaces = new TreeSet<>();

    public static String defaultToString(Object o) {
        if (o == null) return "null";
        String className = o.getClass().getName();
        className = className.replaceFirst("^.*\\$", "");
        return className + "@" + 
               Integer.toHexString(System.identityHashCode(o));
   }

    private ParseTreeProperty<TypeData> nodeTypes = new ParseTreeProperty<>();
    public static final String UNDEFINED = "undefined";
    public final TypeData undefinedType;
    public final TypeData stringType;
   
    protected String UTILS_IMPORT = "#include \"Utils.hpp\"";
    protected int blockCommentLength = 79;
    protected String singleLineComment = "//";
    protected String blockCommentPrefix = "/*";
    protected String blockCommentLine = " *";
    protected String blockCommentSuffix = "*/";
    protected String blockCommentFill = "*";
    protected String blockBegin = "{\n";
    protected String blockEnd = "}\n";
    protected String blockClose = "}";
    protected String statementEnd = ";\n";

    protected static final String GLOBAL_SCOPE_NAME = "__GLOBAL__";
    protected static final String SCOPE_TYPE = "__SCOPE__";
    protected static final String BLOCK_SCOPE_TYPE = "__BLOCK__";
    protected static final String MAIN_SCOPE_TYPE = "__MAIN__";
    protected static final String CLASS_DEF_SCOPE_TYPE = "__CLASS__";
    protected static final String ENUM_DEF_SCOPE_TYPE = "__ENUM__";
    protected static final String FUNCTION_DEF_SCOPE_TYPE = "__FUNCTION__";
    protected static final String CONSTRUCTOR_NAME = "__INIT";
    protected static final String DEBUG_PRAGMA = "DEBUG";
    protected static final String UNICODE_PRAGMA = "UseUnicode";
    protected static final String USE_CMD_ARGS_PRAGMA = "UseCmdArgs";
    protected static final String USE_UTILS_PRAGMA = "UseUtils";
    
    /******************************************************************************
     * Scalar value types used in the meta language are:
     * <void>, <bool>, <byte>, <char>, <short>/<int16>, <int>/<int32>, <long>/<int64>,
     * <double>, <string>, <getbyte_t>, <codepoint_t>, <number_format_exception>
     *
     * CodePoint <codepoint_t> is a signed 32-bit int for C++, Java, JavaScript, 
     * Perl, Python, Rust and a UInt32 for Swift
     *
     * Character <char> is a char/wchar_t for C++, codepoint (Unicode Scalar
     * Value) for Rust, Character (grapheme cluster) for Swift, and a String for
     * all others
     *
     * ORD(c) and CHR(x) convert between <codepoint_t> and <char>
     *
     * <getbyte_t> is unsigned char for C++, UInt8 for Swift and int for others
     *
     * looping on a <string> produces <char> for C++ and Rust, Character for Swift
     * and <string> for others.
     *****************************************************************************/

    public CodegenGenericLanguageVisitor() {
        actualTypes = Utils.map(new Object[][] { 
            { "void", "VOID"}, 
            { "bool", "BOOLEAN" }, 
            { "byte", "BYTE" }, 
            { "char", "CHAR" }, 
            { "short", "SHORT" }, 
            { "int16", "INT16" }, 
            { "int", "INT" }, 
            { "uint", "UINT" }, 
            { "int32", "INT32" }, 
            { "long", "LONG" }, 
            { "int64", "INT64" }, 
            { "double", "DOUBLE" }, 
            { "char*", "CHAR*" }, 
            { "string", "STRING" }, 
            { "getbyte_t", "BYTE" }, 
            { "codepoint_t", "INT" },
            { "basic_exception", "Exception" },
            { "runtime_exception", "RuntimeException" },
            { "number_format_exception", "NumberFormatException" },
            { "io_exception", "IOException" },
            { "regex", "Regex" },
            { "filehandle", "FileHandle" },
            { "ifilehandle", "IFileHandle" },
            { "ofilehandle", "OFileHandle" },
            { "ifilehandleBinary", "IFileHandleBinary" },
            { "ofilehandleBinary", "OFileHandleBinary" },
        });
        
        literals = Utils.map(new Object[][] {
            { "NULL", "null" },
            { "STDIN", "stdin" },
            { "STDOUT", "stdout" },
            { "STDERR", "stderr" },
            { "EOF", "eof -> <int>" },
            { "ARGC", "argc - 1 -> <int>" },
            { "PROGRAM_NAME", "program_name"},
            { "TRUE", "true" },
            { "FALSE", "false" },
            { "STRING_NOT_FOUND", "-1 -> <int>"}
        });

        stringOpConvert = Utils.map(new Object[][] { 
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
            { "&", ""}
        });

        stdRequires = Utils.map(new Object[][] { 
            { "Utils.", UTILS_IMPORT}, 
        });

        varReplacements = Utils.map(new Object[][] {
                {"this", "this"},
                {"this_", ""}            // Optional this
        });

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

        setVisitor(this);
        undefinedType = new TypeData(UNDEFINED);
        stringType = new TypeData("<string>");
    }

    public String applyCamelCase(String name, boolean firstUpper) {
        String[] parts = name.split("_");
        for (int i = 0; i < parts.length; ++i) {
            if (firstUpper || i > 0) {
                parts[i] = Character.toUpperCase(parts[i].charAt(0)) + parts[i].substring(1);
            }
        }
        return String.join("", parts);
    }

    public String applyCodeStyle(String id) {
        int len = id.length();
        if (len >= 3) {
            String type = id.substring(len - 2, len);
            String name = id.substring(0, len - 2);
            String codeStyle = codeStyles.get(type);
            if (codeStyle != null) {
                switch (codeStyle) {
                    case "UpperCamelCase":
                        id = applyCamelCase(name, true);
                        break;
                    case "lowerCamelCase":
                        id = applyCamelCase(name, false);
                        break;
                    case "SCREAMING_SNAKE_CASE":
                        id = name.toUpperCase();
                        break;
                    case "snake_case":
                        id = name.toLowerCase();
                        break;
                    default:
                        break;
                }
            }
        }
        return id;
    }

    @Override
    public String visitId(CodegenParser.IdContext ctx) {
        return applyCodeStyle(ctx.getText());
    }

    /**
     * Returns the language specific type for a value type.
     * Only works for scalars and user types
     * @param Value type to convert
     * @return Language specific type
     */
    public String getLanguageSpecificTypeName(String s) {
        precondition(s != null, "getActual() argument can not be null");
        if (isBlank(s)) return "";
        String type = "";
        if (AUTO.equals(s)) {
            type = AUTO;
        } else {
            type = actualTypes.get(baseName(s));
            debug(true, "actualType: " + type);
            if (type == null)
                type = baseName(s);
        }
        if (s.endsWith("*"))
            type += "*";
        debug(true, "getLanguageSpecificTypeName(" + s + ") = " + type);
        return type;
    }

    public String getLiteral(String name) {
        String literal = literals.get(name.toUpperCase());
        if (literal == null) return null;
        String[] parts = literal.split(" *-> *");
        return parts[0];
       
    }

    public TypeData getLiteralType(String name) {
        String literal = literals.get(name.toUpperCase());
        if (literal != null) {
            String[] parts = literal.split(" *-> *");
            if (parts.length > 1)
                return new TypeData(parts[1]);
        }
        return undefinedType;
    }

    public String getReplacement(String name) {
        if (varReplacements.containsKey(name))
            return varReplacements.get(name);
        else return tempName(name);
    }

    public String convertToWrappers(String realtype) {
        String[] realtypeList = realtype.split(", ");
        realtype = "";
        for (String s : realtypeList) {
            if (realtype.length() != 0) realtype += ", ";
            if (wrappers.containsKey(s))
                realtype += wrappers.get(s);
            else realtype += s;
        }
        return realtype;
    }

    // TODO needs to work with complex types
    public String convertToInterface(String realtype) {
        String[] realtypeList = realtype.split(", ");
        realtype = "";
        for (String s : realtypeList) {
            if (realtype.length() != 0) realtype += ", ";
            if (interfaces.containsKey(s))
                realtype += interfaces.get(s);
            else realtype += s;
        }
        return realtype;
    }

    public String tempName(String s) {
        if (s != null && !"_".equals(s)) {
            if (s.endsWith("_"))
                s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    // takes the reference of an expression
    public String composeReference(String expr) {
        return expr;
    }

    // dereferences an expression
    public String composeDereference(String expr, TypeData type) {
        return expr;
    }

    public void readMacros(String name) throws Exception {
    	macros = null;
        try {
        	macros = MacrodefFileVisitor.readFile(name);
            // macros.printFile();
        } catch (Exception e) {
        	System.out.println("Couldn't read external macros file: " + name);
        	throw e;
        }
    }

    public static void setCurrentContext(ParserRuleContext ctx) { 
        currentCtx = ctx;
        debug(true, "setCurrentContext(" + ctx.getClass().getSimpleName() + ", " + ctx.getText() + ")");
    }

    public static ParserRuleContext getCurrentContext() { return currentCtx; }

    public static int getLineNumber() { return currentCtx == null ? 0 : currentCtx.getStart().getLine(); }

    /**
     * Function to set verbosity of error reporting.
     * Fatal = 0, Error = 1, Warning = 2, Info = 3, Debug = 4, Trace = 5
     * @param level Reporting level - at or below to display
     */
    public static void setVerbose(String level) {
        int x = 0;
        try {
            x = level == null ? 0 : Integer.parseInt(level);
        } catch (NumberFormatException ex) {
            // nop
        }
        verbose = x;
    }
    
    public static void fatal(Boolean cond, String msg) {
        if (verbose >= 0 && cond) {
            System.err.println("Fatal on line " + getLineNumber() + ": " + msg);
            System.exit(1);
        }
    }

    public static void error(Boolean cond, String msg) {
        if (verbose >= 1 && cond) {
            System.err.println("Error on line " + getLineNumber() + ": " + msg);
        }
    }

    public static void warning(Boolean cond, String msg) {
        if (verbose >= 2 && cond) {
            System.err.println("Warning on line " + getLineNumber() + ": " + msg);
        }
    }

    public static void info(Boolean cond, String msg) {
        if (verbose >= 3 && cond) {
            System.err.println("Info on line " + getLineNumber() + ": " + msg);
        }
    }

    public static void debug(Boolean cond, String msg) {
        if (verbose >= 4 && cond) {
            System.err.println("Debug on line " + getLineNumber() + ": " + msg);
        }
    }

    public static void trace(Boolean cond, String msg) {
        if (verbose >= 4 && cond) {
            System.err.println("Trace on line " + getLineNumber() + ": " + msg);
        }
    }

    public static void precondition(Boolean cond, String msg) {
        if (!cond) {
            System.err.println("Precondition failed on line " + getLineNumber() + ": " + msg);
            new Exception().printStackTrace();
            System.exit(1);
        }
    }

    public static void postcondition(Boolean cond, String msg) {
        if (!cond) {
            System.err.println("Postcondition failed on line " + getLineNumber() + ": " + msg);
            new Exception().printStackTrace();
            System.exit(1);
        }
    }

    public static void invariant(Boolean cond, String msg) {
        if (!cond) {
            System.err.println("Invariant failed on line " + getLineNumber() + ": " + msg);
            new Exception().printStackTrace();
            System.exit(1);
        }
    }
    
    public static void assertion(Boolean cond, String msg) {
        if (!cond) {
            System.err.println("Assertion failed on line " + getLineNumber() + ": " + msg);
            new Exception().printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Returns the specific type of an anyType rule.
     * @return Specific rule.  Returns null if not an anytype.
     */
    public ParserRuleContext getAnyType(ParserRuleContext type) {
        if (type instanceof CodegenParser.AnyTypeContext) {
            return (ParserRuleContext)type.children.get(0);
        } else return null;
    }

    /**
     * Sets the type of the node for nodes with a value type.
     * @param node Node to set value on
     * @param type ParserRuleContex type of the node, can be null
     * @param typeName String form of generic type
     */
    public void setNodeType(ParseTree node, ParserRuleContext type, String typeName) {
//System.out.println(getLineNumber() + ": setNodeType("+node+","+type);
        if (isBlank(typeName)) typeName = UNDEFINED;
        ParserRuleContext anytype = getAnyType(type);
        if (anytype != null) type = anytype;
        int len = typeName.length();
        if (typeName.endsWith("?") || typeName.endsWith("!"))
            typeName = typeName.substring(0, len - 1);
        TypeData typeData = type == null ? new TypeData(typeName) : new TypeData(type, this);
        debug(true, "setNodeType("+node.getText()+","+typeData+")");
        nodeTypes.put(node, typeData);
    }

    public void setNodeType(ParseTree node, TypeData data) {
        debug(true, "setNodeType("+node.getText()+","+data+")");
        nodeTypes.put(node, data);
    }

    public void setNodeType(ParseTree node, ParserRuleContext type) {
        precondition(type != null, "Node type can not be null!");
        setNodeType(node, type, type.accept(this));
    }

    public void setNodeType(ParseTree node, String typeName) {
        setNodeType(node, (ParserRuleContext)null, isBlank(typeName) ? UNDEFINED : typeName);
    }

    public void setNodeType(ParseTree node, SymbolInfo info) {
        precondition(info != null, "SymbolInfo can not be null!");
        setNodeType(node, info.getTypeData());
    }

    /**
     * Sets the type of the node for nodes with a value type of two operands.
     * @param node Node to set value on
     * @param ltype Value type of the left node
     * @param rtype Value type of the right node
     */
    public void setNodeType(ParseTree node, TypeData ltype, TypeData rtype) {
        debug(true, "setNodeType("+node.getText()+","+ltype+","+rtype+")");
//System.out.println(getLineNumber() + ": setNodeType("+node+","+ltype+","+rtype);
        if (ltype.isDoubleType() || rtype.isDoubleType())
            setNodeType(node, "<double>");
        else if (ltype.isInt64Type() || rtype.isInt64Type())
            setNodeType(node, "<long>");
        else if (ltype.isIntegerType() || rtype.isIntegerType())
            setNodeType(node, "<int>");
        else if (ltype.isBooleanType() && rtype.isBooleanType())
            setNodeType(node, "<bool>");
        else if (ltype.isStringType() && rtype.isStringType())
            setNodeType(node, "<string>");
        else
            setNodeType(node, UNDEFINED);
    }
    
    /**
     * Returns the value type of a given node.
     * @param node Node to check
     * @return Value type of the node or null
     */
    public TypeData getNodeType(ParseTree node) {
        debug(true, "getNodeType("+node.getText()+")="+nodeTypes.get(node));
//System.out.println(currentCtx.getText());
        return nodeTypes.get(node);
    }

    /**
     * Method to define a pragma specified in the source.
     * @param name Name of the pragma to set to 1
     */
    public void setPragma(String name) {
        name = name.toUpperCase();
        pragmas.put(name, "1");
        debug(true, "setPragma(" + name + ")");
    }

    /**
     * Method to define a pragma specified in the source with a value.
     * @param name Name of the pragma to set
     * @param value Value of the pragma
     */
    public void setPragma(String name, String value) {
        debug(true, "setPragma(" + name.toUpperCase() + ", " + value + ")");
        pragmas.put(name.toUpperCase(), value);
    }
    
    /**
     * Method to undefine a pragma.
     * @param name Name of pragma to undefine
     */
    public void unsetPragma(String name) { pragmas.remove(name.toUpperCase()); }
    
    /**
     * Method to return the value of a pragma.
     * @param name Name of pragma to get
     * @return Value of pragma or null
     */
    public String getPragma(String name) {
        debug(true, "getPragma(" + name.toUpperCase() + ") = " + pragmas.get(name.toUpperCase()));
        String value = pragmas.get(name.toUpperCase());
        if ("0".equals(value)) value = null;
        return value;
    }
    
    /**
     * Determine if a pragma is currently defined.
     * @param Name of pragma to test
     * @return True if defined otherwise false
     */
    public boolean pragmaDefined(String name) {
        return getPragma(name) != null;
    }
    
    /**
     * Method to remove a prefix from a string.
     * @param s String with possible prefix
     * @param prefix Prefix to check
     * @return String with prefix removed if it exists
     */
    public static String removePrefix(String s, String prefix)
    {
        if (s != null && prefix != null && s.startsWith(prefix)) {
            return s.substring(prefix.length());
        }
        return s;
    }
    
    /**
     * Method to return the base type name of a variable name, i.e.
     * it removes all the decoration characters on a type.
     * Value Types are: <scalar>, [list], {map}, «tuple», user_type
     * If name ends with "_" it is a unused temp variable that
     * is returned without the underscore at the end.  Swift
     * just returns the underscore.
     * @param s Value type
     * @return Base name of the value type
     */
    public String baseName(String s) {
        if (s != null) {
            String[] parts = s.split("[\\$@%\\{\\}\\[\\]<>«»≤≥]+");
            if (parts.length > 1) s = parts[1];
            s = tempName(s);
            if (s.endsWith("?") || s.endsWith("!"))
                s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    private static Pattern matchMult = Pattern.compile("(?:^|(?<=[ \\(\\[]))(-?\\d+) +([\\*/]) +(-?\\d+)(?:$|(?=[ \\)\\]]))");
    private static Pattern matchAdd = Pattern.compile("(?:^|(?<=[ \\(\\[]))(-?\\d+) +([-\\+]) +(-?\\d+)(?:$|(?=[ \\)\\]]))");
    
    public static String simplifyConstantArithmetic(String s) { 
        boolean done = false;
        int i;
        StringBuilder result = new StringBuilder();
        while (!done) {
//System.out.println("simplifyConstantArithmetic: " + s);
            Matcher m = matchMult.matcher(s);
            if (m.find()) {
                if (m.group(2).equals("*"))
                    i = Integer.parseInt(m.group(1)) * Integer.parseInt(m.group(3));
                else
                    i = Integer.parseInt(m.group(1)) / Integer.parseInt(m.group(3));
                m.appendReplacement(result, String.valueOf(i));
                m.appendTail(result);
                s = result.toString();
                continue;
            }
            m = matchAdd.matcher(s);
            if (m.find()) {
                if (m.group(2).equals("+"))
                    i = Integer.parseInt(m.group(1)) + Integer.parseInt(m.group(3));
                else
                    i = Integer.parseInt(m.group(1)) - Integer.parseInt(m.group(3));
                m.appendReplacement(result, String.valueOf(i));
                m.appendTail(result);
                s = result.toString();
                continue;
            }
            done = true;
        }
        return s;
    }

//////////////////////////////////////////////////////////////////////////////
// Scope Functions
//////////////////////////////////////////////////////////////////////////////

    protected class SymbolInfo {
        public TypeData type = null;
        public String name = "";
        public Boolean isStatic = false;
        public String access = "";
        public Map<String, SymbolInfo> members = null;
        public SymbolInfo parent = null;
        public SymbolInfo(TypeData type, String name, Boolean isStatic, String access) {
            precondition(type != null, "SymbolInfo type can not be null!");
            this.type = type;
            this.name = name;
            this.isStatic = isStatic;
            this.access = access;
            members = null;
        }
        public SymbolInfo(ParserRuleContext type, CodegenGenericLanguageVisitor visitor, String name, Boolean isStatic, String access) {
            this(new TypeData(type, visitor), name, isStatic, access);
        }
        public SymbolInfo(ParserRuleContext type, CodegenGenericLanguageVisitor visitor, String name) {
            this(new TypeData(type, visitor), name, false, "");
        }
        public SymbolInfo(TypeData type, String name) {
            this(type, name, false, "");
        }
        public SymbolInfo(String typeName, String name) {
            this(new TypeData(typeName), name, false, "");
        }
        @Override
        public String toString() {
            return "SymbolInfo(" + type + "," + name + "," + isStatic + "," + access + ")";
        }
        public String getName() { return name; }
        public String getAccess() { return access; }
        public TypeData getTypeData() { return type; }
        public ParserRuleContext getType() { return type.getType(); }
        public String getActualTypeName() { return type.getActualTypeName(); }
        public String getGenericTypeName() { return type.getGenericTypeName(); }
        public void addMember(String name, SymbolInfo info) {
            if (members == null)
                members = new HashMap<String, SymbolInfo>();
            members.put(baseName(name), info);
            info.parent = this;
        }
        public SymbolInfo getMember(String name) {
            if (members != null)
                return members.get(baseName(name));
            else return null;
        }
        public SymbolInfo getParent() {
            return parent;
        }
        public TypeData getSubtype(int which) {
            return getTypeData().getSubtype(which);
        }
        public boolean isStatic() { return isStatic; }
        public boolean isUserTypeDef() {
            return CLASS_DEF_SCOPE_TYPE.equals(getGenericTypeName()) ||
                ENUM_DEF_SCOPE_TYPE.equals(getGenericTypeName());
        }
        public boolean isClassDef() {
            return CLASS_DEF_SCOPE_TYPE.equals(getGenericTypeName());
        }
        public boolean isEnumDef() {
            return ENUM_DEF_SCOPE_TYPE.equals(getGenericTypeName());
        }
        public boolean isGlobal() {
            return GLOBAL_SCOPE_NAME.equals(name);
        }
        public boolean isPublic() {
            return publicAccess.equals(access);
        }
        public boolean isProtected() {
            return protectedAccess.equals(access);
        }
        public boolean isPrivate() {
            return privateAccess.equals(access);
        }
    }
    
    // Element 0 on the stack is global scope which is the starting point of a tree of user defined scopes.
    private Stack<SymbolInfo> scopes = new Stack<>();

    /**
     * Creates a new scope on the scope stack for local variable storage.
     * @param type Type of the scope, typically SCOPE_TYPE, CLASS_TYPE or ENUM_TYPE
     * @param name Name of the scope, typically the name of the user-defined type.
     * @param isStatic
     * @param access
     */
    public void newScope(String type, String name, boolean isStatic, String access) {
        SymbolInfo scope = new SymbolInfo(new TypeData(null, type, type), name, isStatic, access);
        scopes.push(scope);
        debug(true, "newScope(" + type + "," + name + "," + isStatic + "," + access + ")");
    }

    public void newScope(String type, String name) {
        newScope(type, name, false, "");
    }

    public void newScope(String name) {
        newScope(SCOPE_TYPE, name, false, "");
    }

    /** 
     * Deletes the top scope on the scope stack.
     * @return
     */
    public SymbolInfo deleteScope() {
        precondition(scopes.size() > 1, "Can't remove global scope");
        SymbolInfo scope = scopes.pop();
        if (scope.isUserTypeDef()) {
            SymbolInfo parentScope = getTopUserTypeDefScope();
            parentScope.addMember(scope.name, scope);
            debug(true, "adding scope to " + parentScope);
        }
        debug(true, "deleteScope() = " + scope);
        return scope;
    }

    /**
     * Returns a specific scope on the scope stack.
     * @param which The scope index where 0 is the top of the stack (current scope)
     *              and indexes increase to the maximum size of the stack for the global scope.
     *              Note: This is the opposite order normally associates with stack indexes.
     * @return The scope requested
     */
    public SymbolInfo getScope(int which) {
        int len = scopes.size();
        precondition(which >= 0 && which < len, "Can't access scope: " + which);
        return scopes.get(len - 1 - which);
    }

    public SymbolInfo getScope() {
        return getScope(0);
    }

    /** 
     * Returns the global scope.
     * 
     * @return Global scope object which is never null.
     */
    public SymbolInfo getGlobalScope() {
        return scopes.get(0);
    }

    /**
     * Finds the topmost scope that is either a class, enum or global scope
     * @return Found scope or null.
     */
    public SymbolInfo getTopUserTypeDefScope() {
        SymbolInfo found = getGlobalScope();
        for (int i = 0; i < scopes.size() - 1; ++i) {
            SymbolInfo scope = getScope(i);
            if (scope.isUserTypeDef()) {
                found = scope;
                break;
            }
        }
        debug(true, "getTopUserTypeDefScope() = " + found);
        return found;
    }

    public boolean isGlobalScope() {
        return getScope(0).isGlobal();
    }

    public boolean isClassDefScope() {
        return getScope(0).isClassDef();
    }

    public boolean isEnumDefScope() {
        return getScope(0).isEnumDef();
    }

    /**
     * Adds a symbol to the local (current) scope.
     * @param type Value type of the symbol such as <scalar>, [array], {key|value}, «tuple|...»
     * @param name Name of the symbol.  Type decorations will be removed.
     *             so you can't have a scalar and an array with the same name, for example.
     * @param isStatic Static class member/method if true
     * @param access The class access level public, private, protected
     */
    public void addLocalSymbol(ParserRuleContext type, String name, boolean isStatic, String access) {
        SymbolInfo localScope = getScope(0);
        name = baseName(name);
        if (type instanceof CodegenParser.AnyTypeContext)
            type = (ParserRuleContext)type.children.get(0);
        SymbolInfo info = new SymbolInfo(type, this, name, isStatic, access);
        debug(true, "addLocalSymbol: " + name + " " + info);
        localScope.addMember(name, info);
    }

    public void addLocalSymbol(TypeData type, String name, boolean isStatic, String access) {
        SymbolInfo localScope = getScope(0);
        name = baseName(name);
        SymbolInfo info = new SymbolInfo(type, name, isStatic, access);
        debug(true, "addLocalSymbol2: " + name + " " + info);
        localScope.addMember(name, info);
    }

    public void addLocalSymbol(String type, String name, boolean isStatic, String access) {
        SymbolInfo localScope = getScope(0);
        name = baseName(name);
        SymbolInfo info = new SymbolInfo(new TypeData(type), name, isStatic, access);
        debug(true, "addLocalSymbol3: " + name + " " + info);
        localScope.addMember(name, info);
    }

    /**
     * Returns the value type of a symbol only searching in the current scope.
     * @param name Name of the symbol.  Type decorations will be removed.
     * @return Symbol value type or null
     */
    public SymbolInfo getLocalSymbol(String name) {
        SymbolInfo localScope = getScope(0);
        SymbolInfo found = localScope.getMember(name);
        debug(true, "getLocalSymbol(" + name + ") = " + found);
        return found;
    }

    /**
     * Returns the value type of a symbol searching first in the current scope then 
     * working its way up the scope stack.
     * @param name Name of the symbol.  Type decorations will be removed.
     * @return Symbol value type or null
     */
    public SymbolInfo getSymbolInfo(String name) {
        SymbolInfo found = null;
        for (int i = 0; i < scopes.size(); ++i) {
            SymbolInfo scope = getScope(i);
            found = scope.getMember(name);
            if (found != null) break;
        }
        debug(true, "getSymbolInfo(" + name + ") = " + found);
        return found;
    }

    /**
     * Returns the value type of a symbol searching first in the current scope then 
     * working its way up the scope stack.  Only looks at class scopes with className.
     * @param name Name of the symbol.  Type decorations will be removed.
     * @param className Name of the class scope to search.
     * @return Symbol value type or null
     */
    public SymbolInfo getSymbolInfo(String name, String className) {
        precondition(!isBlank(className), "getSymbolInfo() className argument can not be blank!");
        className = baseName(className);
        SymbolInfo found = null;
        for (int i = 0; i < scopes.size(); ++i) {
            SymbolInfo scope = getScope(i);
            debug(true, "scope: " + scope);
            found = scope.getMember(name);
            debug(true, "found member " + name + ": " + found);
            if (found != null && scope.isUserTypeDef() && scope.name.equals(className)) {
                break;
            }
            found = scope.getMember(className);
            debug(true, "found class " + className + ": " + found);
            if (found != null && found.isUserTypeDef()) {
                found = found.getMember(name);
                debug(true, "found class member " + name + ": " + found);
                if (found != null)
                    break;
            }
            found = null;
        }
        if (found == null)
            found = getSymbolInfoByFullyQualifiedName(className, name);
        debug(true, "getSymbolInfo(" + name + "," + className + ") = " + found);
        return found;
    }

    /**
     * Returns the scope of a symbol searching first in the current scope then 
     * working its way up the scope stack.
     * @param name Name of the symbol.  Type decorations will be removed.
     * @return Symbol scope or null
     */
    public SymbolInfo getSymbolScope(String name) {
        SymbolInfo scope = null;
        SymbolInfo found = null;
        for (int i = 0; i < scopes.size(); ++i) {
            scope = getScope(i);
            found = scope.getMember(name);
            if (found != null) break;
            scope = null;
        }
        debug(true, "getSymbolScope(" + name + ") = " + scope);
        return scope;
    }

    // Resolves a fully qualified name:  scope::scope::name
    // or null
    public SymbolInfo getSymbolInfoByFullyQualifiedName(String... names) {
        SymbolInfo scope = getGlobalScope();
        for (String s : names) {
            scope = scope.getMember(s);
            debug(true, "searchScopeMembers(" + s + ") = " + scope);
            if (scope == null) break;
        }
        debug(true, "getSymbolInfoByFullyQualifiedName(" + Arrays.toString(names) + ") = " + scope);
        return scope;
    }

    public String getFullyQualifiedName(String partialName) {
        debug(true, "getFullyQualifiedName(" + partialName + ")");
        String[] parts = partialName.split("[:\\.]+");
        SymbolInfo info = null;
        if (parts.length == 1)
            info = getSymbolInfo(partialName);
        else if (parts.length == 2)
            info = getSymbolInfo(parts[1], parts[0]);
        if (info != null)
            return getFullyQualifiedName(info);
        else
            return partialName;
    }

    public String getFullyQualifiedName(SymbolInfo info) {
//System.out.println("getFullyQualifiedName(" + info + ")");
        ArrayList<String> parts = new ArrayList<>();
        parts.add(info.getName());
        SymbolInfo parent = info.getParent();
//System.out.println("parent:" + parent + " " + parent.isGlobal());
        while (parent != null && !parent.isGlobal()) {
            parts.add(0, parent.getName());
            parent = parent.getParent();
//System.out.println("parent:" + parent);
        }
        String fqn = String.join(staticMemberAccessOp, parts);
//System.out.println("getFullyQualifiedName:" + fqn);
        return fqn;
    }

    // Resolves a fully qualified user type:  scope::scope::userType
    // or null
    public SymbolInfo getTypeDefinition(String typename) {
        debug(true, "getTypeDefinition(" + typename + ")");
        String[] namespaces = typename.split("[<>\\[\\]\\{\\}«»≤≥:]+");
        debug(true, "split: " + Utils.listToString(List.of(namespaces)));
        return getSymbolInfoByFullyQualifiedName(Arrays.copyOfRange(namespaces, 1, namespaces.length - 1));
    }

    protected String preamble() {
        return "";
    }

    /** 
     * Perform setup actions based on debug pragma setting.
     */
    public void setDebugModePreambleInfo() {
        if (pragmaDefined(DEBUG_PRAGMA)) {
        } else {
        }
    }

//////////////////////////////////////////////////////////////////////////////
// Code Generation Helper Functions
//////////////////////////////////////////////////////////////////////////////

    /**
     * Used by aggregateResult()
     */
    @Override protected String defaultResult() { return ""; }
    
    /**
     * Causes a concatenation of all children as a result of visitChildren.
     */
    @Override protected String aggregateResult(String aggregate, String nextResult) {
        return aggregate + nextResult;
    }

    public static boolean isBlank(String s) {
        return (s == null || s.trim().length() == 0);
    }
    private int indentLevel = 0;
    protected String indent = "";
    /**
     * Method to increase/decrease indent level.
     * @param x Amount to adjust indent level
     */
    public void adjustIndentLevel(int x) {
        indentLevel += x;
        StringBuilder buffer = new StringBuilder();
        for (int i = 0; i < indentLevel; ++i)
            buffer.append('\t');
        indent = buffer.toString();
    }
    
    public void incrIndentLevel() { adjustIndentLevel(1); }
    
    public void decrIndentLevel() { adjustIndentLevel(-1); }

    public String simpleStatement(String stmt) {
        if (stmt.length() != 0) {
            StringBuilder result = new StringBuilder(indent);
            result.append(stmt);
            appendStatementEnd(result);
            return result.toString();
        } else { 
            return "";
        }
    }

    public String simpleStatement(ParserRuleContext ctx) {
        setCurrentContext(ctx);
        String children = ctx.accept(this);
        if (children.length() != 0) {
            StringBuilder result = new StringBuilder(indent);
            result.append(children);
            appendStatementEnd(result);
            return result.toString();
        } else { 
            return "";
        }
    }

    public String simpleListElement(ParserRuleContext ctx) {
        setCurrentContext(ctx);
        String children = ctx.accept(this);
        if (children.length() != 0) {
            StringBuilder result = new StringBuilder(indent);
            result.append(children);
            result.append(",\n");
            return result.toString();
        } else { 
            return "";
        }
    }

    public String simpleStatementWithBlock(String stmt) {
        if (stmt.length() != 0) {
            StringBuilder result = new StringBuilder(indent);
            result.append(stmt);
            result.append('\n');
            return result.toString();
        } else { 
            return "";
        }
    }

   public String simpleBlock(String prefix, List<CodegenParser.StatContext> statements, String scopeType, String scopeName) {
        StringBuilder result = new StringBuilder(indent);
        result.append(prefix);
        appendBlockBegin(result);
        incrIndentLevel();
        newScope(scopeType, scopeName);
        for (CodegenParser.StatContext s : statements) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        appendBlockEnd(result);
        return result.toString();
    }

    public void appendBlockBegin(StringBuilder result) {
        result.append(blockBegin);
    }

    public void appendBlockEnd(StringBuilder result) {
        if (blockEnd.length() > 0) result.append(indent + blockEnd);
    }

    public void appendStatementEnd(StringBuilder result) {
        result.append(statementEnd);
    }

    public void appendBlockStatementEnd(StringBuilder result) {
        if (blockEnd.length() > 0) result.append(simpleStatement(blockClose));
    }

    public void checkForStdRequires(String s) {
        for (Map.Entry<String, String> entry : stdRequires.entrySet())
            if (s.contains(entry.getKey()))
                requires.add(entry.getValue());
    }

    public String decorateMember(String name) {
        return decorateMember(name, "");
    }

    public String decorateMember(String name, String prefix) {
        String result = baseName(name);
        if ("this".equals(result) || "super".equals(result)) {
            if (isBlank(prefix))
                return getReplacement(result);
            else
                return prefix + getReplacement(result);
        }
        SymbolInfo type = getSymbolInfo(name);
        SymbolInfo scope = getSymbolScope(name);
        result = getReplacement(result);
        if (alwaysPrefixThis || alwaysPrefixStaticClass) {
            if (scope != null && scope.isClassDef()) {
                if (hasClassAccessDecoration && type.isPrivate()) {
                    result = privateMemberDecoration + result;
                }
                if (type.isStatic && alwaysPrefixStaticClass) {
                    result = scope.name + staticMemberAccessOp + result;
                } else if (!type.isStatic && alwaysPrefixThis) {
                    result = getReplacement("this") + instanceMemberAccessOp + 
                        ("$".equals(prefix) ? "{" : "") + result + ("$".equals(prefix) ? "}" : "");
                    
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
    public String visitFile(CodegenParser.FileContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(preamble());
        result.append(visitChildren(ctx).replaceAll("\\n\\n\\n+", "\n\n").replaceFirst("^\n+", ""));
        return result.toString();
    }

    @Override
    public String visitSharedCommentBlock(CodegenParser.SharedCommentBlockContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String[] lines = ctx.BLOCKCOMMENT().getText().split("\\r?\n");
        result.append(blockCommentPrefix);
        result.append(String.join("", Collections.nCopies(blockCommentLength - blockCommentPrefix.length(), blockCommentFill)));
        result.append("\n");
        for (int i = 1; i < lines.length - 1; ++i) {
            result.append(blockCommentLine);
            result.append(" ");
            result.append(lines[i]);
            result.append("\n");
        }
        result.append(blockCommentLine);
        result.append(String.join("", Collections.nCopies(blockCommentLength - blockCommentLine.length() - blockCommentSuffix.length(), blockCommentFill)));
        result.append(blockCommentSuffix);
        result.append("\n");
        return result.toString();
    }

    @Override
    public String visitSharedCommentStat(CodegenParser.SharedCommentStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(singleLineComment);
        result.append(" ");
        result.append(removePrefix(ctx.COMMENT().getText(), "Comment: "));
        // Newline is part of the parser result in getText()
        return result.toString();
    }

    @Override
    public String visitPragma(CodegenParser.PragmaContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.name.getText();
        String value = ctx.value != null ? ctx.value.getText() : "1";
        setPragma(name, value);
        return "";
    }

    public String composeVarDecl(String name, TypeData type, boolean isFunctionReturnType, boolean isConstructor, boolean isConst, boolean isStatic, boolean useInterface, String initializerList, String singleInitializer) {
        StringBuilder result = new StringBuilder();
        if (isStatic) result.append(STATIC);
        if (isConst) result.append(CONST);
        if (!isConstructor) {
            String actualType = type.actualTypeName;
            if (useInterface)
                actualType = convertToInterface(actualType);
            result.append(actualType);
            result.append(" ");
        }
        result.append(tempName(name));
        if (initializerList != null)
            result.append(" = " + initializerList);
        else if (singleInitializer != null)
            result.append(" = " + singleInitializer);
        addLocalSymbol(type, name, isStatic, accessLevel);
        return result.toString();
    }

    @Override
    public String visitScalarDeclStat(CodegenParser.ScalarDeclStatContext ctx) {
        return simpleStatement(ctx.scalarDecl());
    }

    @Override
    public String visitClassScalarDeclStat(CodegenParser.ClassScalarDeclStatContext ctx) {
        return simpleStatement(ctx.scalarDecl());
    }

    @Override
    public String visitListDeclStat(CodegenParser.ListDeclStatContext ctx) {
        return simpleStatement(ctx.listDecl());
    }

    @Override
    public String visitClassListDeclStat(CodegenParser.ClassListDeclStatContext ctx) {
        return simpleStatement(ctx.listDecl());
    }

    @Override
    public String visitListDecl2Stat(CodegenParser.ListDecl2StatContext ctx) {
        return simpleStatement(ctx.listDecl2());
    }

    @Override
    public String visitClassListDecl2Stat(CodegenParser.ClassListDecl2StatContext ctx) {
        return simpleStatement(ctx.listDecl2());
    }

    @Override
    public String visitListDecl3Stat(CodegenParser.ListDecl3StatContext ctx) {
        return simpleStatement(ctx.listDecl3());
    }

    @Override
    public String visitMapDeclStat(CodegenParser.MapDeclStatContext ctx) {
        return simpleStatement(ctx.mapDecl());
    }

    @Override
    public String visitClassMapDeclStat(CodegenParser.ClassMapDeclStatContext ctx) {
        return simpleStatement(ctx.mapDecl());
    }

    @Override
    public String visitMapDecl2Stat(CodegenParser.MapDecl2StatContext ctx) {
        return simpleStatement(ctx.mapDecl2());
    }

    @Override
    public String visitTupleDeclStat(CodegenParser.TupleDeclStatContext ctx) {
        return simpleStatement(ctx.tupleDecl());
    }

    @Override
    public String visitClassTupleDeclStat(CodegenParser.ClassTupleDeclStatContext ctx) {
        return simpleStatement(ctx.tupleDecl());
    }

    @Override
    public String visitTupleDecl2Stat(CodegenParser.TupleDecl2StatContext ctx) {
        return simpleStatement(ctx.tupleDecl2());
    }

    @Override
    public String visitUserTypeDeclStat(CodegenParser.UserTypeDeclStatContext ctx) {
        return simpleStatement(ctx.userTypeDecl());
    }

    @Override
    public String visitClassUserTypeDeclStat(CodegenParser.ClassUserTypeDeclStatContext ctx) {
        return simpleStatement(ctx.userTypeDecl());
    }

    protected TypeData scalarInitType = null;
    @Override
    public String visitScalarInit(CodegenParser.ScalarInitContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String name = ctx.id().accept(this);
        name = getReplacement(name);
        result.append(name);
        if (ctx.expr() != null) {
            result.append(" = ");
            result.append(ctx.expr().accept(this));
        }
        addLocalSymbol(scalarInitType, name, isEnumDefScope(), null);
        return result.toString();
    }

    @Override
    public String visitScalarDecl(CodegenParser.ScalarDeclContext ctx) {
        setCurrentContext(ctx);
        scalarInitType = new TypeData(ctx.scalarType(), this);
        StringBuilder result = new StringBuilder();
        String init = null;
        if (ctx.scalarInit().size() > 0 && ctx.scalarInit(0).expr() != null) {
            init = ctx.scalarInit(0).expr().accept(this);
        }
        boolean isStatic = isGlobalScope() || ctx.isStatic != null;
        result.append(composeVarDecl(ctx.scalarInit(0).id().accept(this), scalarInitType, false, false, ctx.isFinal != null, isStatic, false, null, init));
        for (int i = 1; i < ctx.scalarInit().size(); ++i) {
            result.append(", ");
            result.append(ctx.scalarInit(i).accept(this));
   //         addLocalSymbol(scalarInitType, ctx.scalarInit(i).id().accept(this), isStatic, null);
        }
        scalarInitType = null;
        return result.toString();
    }

    @Override
    public String visitListDecl(CodegenParser.ListDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String initList = null;
        String init = null;
        if (ctx.exprList() != null) {
            initList = ctx.exprList().accept(this);
            debug(true, "ListDecl: " + ctx.id().accept(this) + " = {" + initList + "}");
        } else {
            init = "{}";
            debug(true, "ListDecl: " + ctx.id().accept(this) + " = " + init);
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.listType(), this), false, false, ctx.isFinal != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override
    public String visitListDecl2(CodegenParser.ListDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        debug(true, "ListDecl2: " + ctx.id().accept(this) + "=" + ctx.getChild(lastChild).getText());
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.listType(), this), false, false, ctx.isFinal != null, isStatic, true, null, init));
        return result.toString();
    }

    @Override
    public String visitListDecl3(CodegenParser.ListDecl3Context ctx) {
        setCurrentContext(ctx);
        debug(true, "ListDecl3: " + ctx.id().accept(this) + "[" + ctx.expr().getText() + "]");
        StringBuilder result = new StringBuilder();
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        String init = "new Array[" + ctx.expr().accept(this)+ "]";
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.listType(), this), false, false, ctx.isFinal != null, isStatic, false, null, init));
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
            init = "{}";
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.mapType(), this), false, false, ctx.isFinal != null, isStatic, false, initList, init));
        return result.toString();
    }

    @Override
    public String visitMapDecl2(CodegenParser.MapDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        debug(true, "visitMapDecl2Stat:" + lastChild + " - " + init);
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.mapType(), this), false, false, ctx.isFinal != null, isStatic, true, null, init));
        return result.toString();
    }

    @Override
    public String visitTupleDecl(CodegenParser.TupleDeclContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String init = null;
        if (ctx.exprList() != null) {
            init = ctx.exprList().accept(this);
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.tupleType(), this), false, false, ctx.isFinal != null, isStatic, false, init, null));
        return result.toString();
    }

    @Override
    public String visitTupleDecl2(CodegenParser.TupleDecl2Context ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        int lastChild = ctx.getChildCount() - 1;
        String init = ctx.getChild(lastChild).accept(this);
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        result.append(composeVarDecl(ctx.id().accept(this), new TypeData(ctx.tupleType(), this), false, false, ctx.isFinal != null, isStatic, false, null, init));
        return result.toString();
    }

    protected static String[] ordinals = new String[] {"first", "second", "third", "fourth", "fifth", "sixth", "seventh", "eighth", "ninth", "tenth"};
    @Override
    public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String tuple = ctx.tupleExpr.accept(this);
        for (int i = 1; i < ctx.expr().size(); ++i) {
            result.append(indent);
            result.append(ctx.expr(i).accept(this));
            result.append(" = ");
            result.append(tuple);
            result.append(".");
            result.append(ordinals[i - 1]);
            result.append("()");
            appendStatementEnd(result);
        }
        return result.toString();
    }

    @Override
    public String visitUserTypeDecl(CodegenParser.UserTypeDeclContext ctx) {
        setCurrentContext(ctx);
        scalarInitType = new TypeData(ctx.userType(), this);
        StringBuilder result = new StringBuilder();
        String init = null;
        if (ctx.scalarInit().size() > 0 && ctx.scalarInit(0).expr() != null) {
            init = ctx.scalarInit(0).expr().accept(this);
        }
        boolean isStatic = isGlobalScope() ? true : ctx.isStatic != null;
        result.append(composeVarDecl(ctx.scalarInit(0).id().accept(this), scalarInitType, false, false, ctx.isFinal != null, isStatic, false, null, init));
        for (int i = 1; i < ctx.scalarInit().size(); ++i) {
            result.append(", ");
            result.append(ctx.scalarInit(i).accept(this));
        }
        scalarInitType = null;
        return result.toString();
    }

    @Override
    public String visitProgram(CodegenParser.ProgramContext ctx) {
        info(true, "Creating program: " + ctx.ID().getText());
        setCurrentContext(ctx);
        newScope(GLOBAL_SCOPE_NAME);
        String definesHere = "<<<<DEFINES_HERE>>>>";
        String requiresHere = "<<<<REQUIRES_HERE>>>>";
        String namespacesHere = "<<<<NAMESPACES_HERE>>>>";
        StringBuilder result = new StringBuilder();
        result.append(definesHere + "\n\n");
        result.append(requiresHere + "\n\n");
        result.append(namespacesHere + "\n\n");

        result.append(visitChildren(ctx));
        
        String program = result.toString();
        checkForStdRequires(program);
        String[] uniqueDefines = new TreeSet<String>(defines).toArray(new String[0]);
        String[] uniqueRequires = new TreeSet<String>(requires).toArray(new String[0]);
        String[] uniqueNamespaces = new TreeSet<String>(namespaces).toArray(new String[0]);
        return program.replaceFirst(requiresHere, String.join("\n", uniqueRequires))
                .replaceFirst(definesHere, String.join("\n", uniqueDefines))
                .replaceFirst(namespacesHere, String.join("\n", uniqueNamespaces));
    }

    @Override
    public String visitArgDeclClause(CodegenParser.ArgDeclClauseContext ctx) {
        ctx.anyType().accept(this);
        TypeData type = getNodeType(ctx.anyType());
        String name = ctx.id().accept(this);
        setNodeType(ctx, type);
        return composeVarDecl(name, type, false, false, 
            !type.isScalarType() && ctx.isInOut == null, false, true, null, null);
    }

    // 'BeginFunction:' returnType ID '(' argDeclClause? (',' (argDeclClause | '...'))* ')' NL stat+ 'EndFunction' # FunctionDef
    @Override
    public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        TypeData returnType;
        if (ctx.returnType().VOID() == null) {
            returnType = new TypeData(getAnyType(ctx.returnType().anyType()), this);
        } else {
            returnType = new TypeData(ctx.returnType().getText());
        }
        String name = ctx.id().accept(this);
        boolean isStatic = ctx.isStatic != null;
        if (hasStaticGlobalFunctions && isGlobalScope()) isStatic = true;
        result.append(indent);
        boolean isConstructor = isClassDefScope() && CONSTRUCTOR_NAME.equals(name);
        result.append(composeVarDecl(isConstructor ? getScope().name : name, returnType, true, isConstructor, false, isStatic, true, null, null));
        result.append("(");
        newScope("Function", name);
        if (ctx.argDeclList() != null) {
            result.append(String.join(", ", ctx.argDeclList().argDeclClause().stream().map(e -> e.accept(this)).collect(Collectors.toList())));
        }
        if (ctx.argDeclList().vararg != null)
            result.append(", ...");
        result.append(") ");
        
        if (hasFunctionDefThrows && ctx.exceptionTypes != null) {
            result.append("throws ");
            result.append(String.join(", ", ctx.exceptionTypes.scalarType().stream().map(e -> getLanguageSpecificTypeName(e.accept(this))).collect(Collectors.toList())));
            result.append(" ");
        }
        if (hasFunctionDefNoExcept && ctx.exceptionTypes == null) {
            result.append("noexcept ");
        }

        appendBlockBegin(result);
        if (ctx.argDeclList() != null) {
            for (CodegenParser.ArgDeclClauseContext decl : ctx.argDeclList().argDeclClause()) {
                addLocalSymbol(getNodeType(decl), decl.id().accept(this), false, null);
            }
        }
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
    public String visitReturn(CodegenParser.ReturnContext ctx) {
        if (ctx.expr() != null)
            return simpleStatement("return " + ctx.expr().accept(this));
        else
            return simpleStatement("return");
    }

    @Override
    public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        setCurrentContext(ctx);
        return simpleBlock("MAIN ", ctx.stat(), MAIN_SCOPE_TYPE, "");
    }

    @Override
    public String visitBlock(CodegenParser.BlockContext ctx) {
        setCurrentContext(ctx);
        return simpleBlock("", ctx.stat(), BLOCK_SCOPE_TYPE, "");
    }

    @Override
    public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
        setCurrentContext(ctx);
        String className = ctx.id().accept(this);
        newScope(CLASS_DEF_SCOPE_TYPE, className);
        addLocalSymbol("≤" + className + "≥", "this", false, "");
        addLocalSymbol("≤" + className + "≥", "this_", false, "");
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("class ");
        result.append(className);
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
        String enumName = ctx.id().accept(this);
        newScope(ENUM_DEF_SCOPE_TYPE, enumName);
        StringBuilder result = new StringBuilder();
        result.append(indent);
        result.append("enum ");
        result.append(enumName);
        result.append(' ');
        appendBlockBegin(result);
        incrIndentLevel();
        scalarInitType = new TypeData("≤" + enumName + "≥");
        boolean isFirst = true;
        for (int i = 0; i < ctx.scalarInit().size(); ++i) {
            if (!isFirst) result.append(",\n");
            result.append(indent);
            result.append(ctx.scalarInit(i).accept(this));
            isFirst = false;
        }
        result.append("\n");
        decrIndentLevel();
        appendBlockEnd(result);
        scalarInitType = null;
        deleteScope();
        return result.toString();
}

    @Override
    public String visitPublic(CodegenParser.PublicContext ctx) {
        accessLevel = publicAccess;
        return hasNoAccess || hasClassAccessPrefix || hasClassAccessDecoration ? "" : accessLevel + ":\n";
    }

    @Override
    public String visitPrivate(CodegenParser.PrivateContext ctx) {
        accessLevel = privateAccess;
        return hasNoAccess || hasClassAccessPrefix || hasClassAccessDecoration ? "" : accessLevel + ":\n";
    }

    @Override
    public String visitProtected(CodegenParser.ProtectedContext ctx) {
        accessLevel = protectedAccess;
        return hasNoAccess || hasClassAccessPrefix || hasClassAccessDecoration ? "" : accessLevel + ":\n";
    }

    public boolean isPublic() {
        return publicAccess.equals(accessLevel);
    }

    public boolean isProtected() {
        return protectedAccess.equals(accessLevel);
    }

    public boolean isPrivate() {
        return privateAccess.equals(accessLevel);
    }

    @Override
    public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("new ");
        result.append(ctx.id().accept(this));
        result.append("(");
        result.append(ctx.expr0List().accept(this));
        result.append(")");
        setNodeType(ctx, "≤" + ctx.id().accept(this) + "≥");
        return result.toString();
    }

    @Override
    public String visitDeleteObject(CodegenParser.DeleteObjectContext ctx) {
        if (hasDelete) {
            return simpleStatement("delete " + ctx.expr().accept(this));
        } else {
            return "";
        }
    }

    @Override
    public String visitExpressionStat(CodegenParser.ExpressionStatContext ctx) {
        setCurrentContext(ctx);
        return simpleStatement(ctx.expr().accept(this));
    }

    @Override
    public String visitAssignStat(CodegenParser.AssignStatContext ctx) {
        setCurrentContext(ctx);
        return simpleStatement(ctx.assignExpr().accept(this));
    }

    @Override
    public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("PRINT ");
        result.append(concatExprArrayAsString(ctx.expr()));
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override
    public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append("PRINTLINE ");
        result.append(concatExprArrayAsString(ctx.expr()));
        appendStatementEnd(result);
        return indent + result.toString();
    }

    @Override
    public String visitIf(CodegenParser.IfContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.ifClause().accept(this));
        for (CodegenParser.ElseIfClauseContext s : ctx.elseIfClause()) {
            result.append(s.accept(this));
        }
        if (ctx.elseClause() != null) result.append(ctx.elseClause().accept(this));
        appendBlockEnd(result);
        return result.toString();
    }

    @Override
    public String visitIfClause(CodegenParser.IfClauseContext ctx) {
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

    @Override
    public String visitElseIfClause(CodegenParser.ElseIfClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + blockClose + " else if (" + expr + ") ");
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
    public String visitElseClause(CodegenParser.ElseClauseContext ctx) {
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

    @Override
    public String visitEval(CodegenParser.EvalContext ctx) {
        String result = ctx.ifEvalClause().accept(this);
        if (result.length() != 0) return result;
        for (CodegenParser.ElseIfEvalClauseContext ictx : ctx.elseIfEvalClause()) {
            result = ictx.accept(this);
            if (result.length() != 0) return result;
        }
        if (ctx.elseEvalClause() != null) {
            result = ctx.elseEvalClause().accept(this);
            if (result.length() != 0) return result;
        }
        return "";
    }

    @Override
    public String visitClassEval(CodegenParser.ClassEvalContext ctx) {
        String result = ctx.ifEvalClause().accept(this);
        if (result.length() != 0) return result;
        for (CodegenParser.ElseIfEvalClauseContext ictx : ctx.elseIfEvalClause()) {
            result = ictx.accept(this);
            if (result.length() != 0) return result;
        }
        if (ctx.elseEvalClause() != null) {
            result = ctx.elseEvalClause().accept(this);
            if (result.length() != 0) return result;
        }
        return "";
    }

    @Override
    public String visitIfEvalClause(CodegenParser.IfEvalClauseContext ctx) {
        StringBuilder result = new StringBuilder();
        String cond = ctx.evalExpr().accept(this);
        if (cond.equals("T")) {
            for (CodegenParser.StatContext s : ctx.stat()) {
                result.append(s.accept(this));
            }
        }
        return result.toString();
    }

    @Override
    public String visitElseIfEvalClause(CodegenParser.ElseIfEvalClauseContext ctx) {
        StringBuilder result = new StringBuilder();
        String cond = ctx.evalExpr().accept(this);
        if (cond.equals("T")) {
            for (CodegenParser.StatContext s : ctx.stat()) {
                result.append(s.accept(this));
            }
        }
        return result.toString();
    }
    
    @Override
    public String visitElseEvalClause(CodegenParser.ElseEvalClauseContext ctx) {
        StringBuilder result = new StringBuilder();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        return result.toString();
    }

    @Override
    public String visitEvalPragmaTrue(CodegenParser.EvalPragmaTrueContext ctx) {
        if (pragmaDefined(ctx.id().accept(this))) {
            return "T";
        } else {
            return "F";
        }
    }

    @Override
    public String visitEvalPragmaFalse(CodegenParser.EvalPragmaFalseContext ctx) {
        if (pragmaDefined(ctx.id().accept(this))) {
            return "F";
        } else {
            return "T";
        }
    }

    @Override
    public String visitEvalPragmaBoolean(CodegenParser.EvalPragmaBooleanContext ctx) {
        if ("true".equals(ctx.BOOLEAN().getText())) {
            return "T";
        } else {
            return "F";
        }
    }

    @Override
    public String visitEvalPragmaIntEq(CodegenParser.EvalPragmaIntEqContext ctx) {
        boolean reverse = ctx.getChild(1).getText().equals("!=");
        String value = getPragma(ctx.id().accept(this));
        if (value != null) {
            String str = ctx.INT().getText();
            debug(true, "Eval Int: " + str);
            boolean result = value.equals(str);
            if (reverse) result = !result;
            return result ? "T" : "F";
        }
        return reverse ? "T" : "F";
    }

    @Override
    public String visitEvalPragmaStrEq(CodegenParser.EvalPragmaStrEqContext ctx) {
        boolean reverse = ctx.getChild(1).getText().equals("ne");
        String value = getPragma(ctx.id().accept(this));
        if (value != null) {
            String str = ctx.STRING().getText();
            str = str.substring(1, str.length() - 1);
            debug(true, "Eval Str: " + str);
            boolean result = value.equals(str);
            if (reverse) result = !result;
            return result ? "T" : "F";
        }
        return reverse ? "T" : "F";
    }

    @Override
    public String visitEvalPragmaRegex(CodegenParser.EvalPragmaRegexContext ctx) {
        boolean reverse = ctx.getChild(1).getText().equals("!~");
        String value = getPragma(ctx.id().accept(this));
        if (value != null) {
            String regex = ctx.REGEX().getText();
            regex = regex.substring(regex.indexOf('/') + 1, regex.length() - 1);
            debug(true, "Eval Regex: " + regex);
            boolean result = value.matches(regex);
            if (reverse) result = !result;
            return result ? "T" : "F";
        }
        return reverse ? "T" : "F";
    }

    @Override
    public String visitWhile(CodegenParser.WhileContext ctx) {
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

    @Override
    public String visitDoWhile(CodegenParser.DoWhileContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String expr = ctx.expr().accept(this);
        result.append(indent + "do ");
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

    @Override
    public String visitForeachType(CodegenParser.ForeachTypeContext ctx) {
        TypeData type = null;
        if (ctx.AUTO() != null) 
            type = new TypeData(AUTO);
        else {
            visitChildren(ctx);
            type = getNodeType(ctx.getChild(0));
        }
        setNodeType(ctx, type);
        postcondition(type != null, "visitForeachType() can't return null!");
        return type.getActualTypeName();
    }

    @Override
    public String visitRange(CodegenParser.RangeContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.getChild(0).getText());
        result.append("(");
        result.append(String.join(", ", ctx.expr().stream().map(e -> e.accept(this)).collect(Collectors.toList())));
        result.append(")");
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
        String loopVar = tempName(ctx.id().accept(this));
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
        if (loopVarType != null) {
            addLocalSymbol(loopVarType.isAuto() ? 
                autoVarType : loopVarType, loopVar, false, null);
        }
        result.append(indent + "for ");
        if (loopVarType != null) {
            result.append(loopVarType.getActualTypeName());
            result.append(" ");
        }
        result.append(loopVar);
        result.append(" in ");
        result.append(range);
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
    public String visitDoFor(CodegenParser.DoForContext ctx) {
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
                autoVarType : loopVarType, loopVar, false, null);
        }
        result.append(indent + "for (");
        if (loopVarType != null) {
            result.append(loopVarType.getActualTypeName());
            result.append(" ");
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

    @Override
    public String visitForexpr(CodegenParser.ForexprContext ctx) {
        String initExpr = ctx.initExpr != null ? ctx.initExpr.accept(this) : "";
        String condExpr = ctx.condExpr != null ? ctx.condExpr.accept(this) : "";
        String incrExpr = ctx.incrExpr != null ? ctx.incrExpr.accept(this) : "";
        StringBuilder result = new StringBuilder();
        result.append(initExpr);
        result.append("; ");
        result.append(condExpr);
        result.append("; ");
        result.append(incrExpr);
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

    @Override
    public String visitForexpr2(CodegenParser.Forexpr2Context ctx) {
        String initExpr = ctx.initExpr != null ? ctx.initExpr.accept(this) : "";
        String condExpr = ctx.condExpr != null ? ctx.condExpr.accept(this) : "";
        String incrExpr = ctx.incrExpr != null ? ctx.incrExpr.accept(this) : "";
        StringBuilder result = new StringBuilder();
        result.append(initExpr);
        result.append("; ");
        result.append(condExpr);
        result.append("; ");
        result.append(incrExpr);
        return result.toString();
    }

    @Override
    public String visitDoForEach(CodegenParser.DoForEachContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String loopVar = ctx.id().accept(this);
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
                listVarType : loopVarType, loopVar, false, null);
        }
        result.append(indent + "for ");
        if (loopVarType != null) 
            result.append(loopVarType.getActualTypeName() + " ");
        result.append(baseName(loopVar));
        result.append(" in (");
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
    public String visitBreak(CodegenParser.BreakContext ctx) {
        return simpleStatement("break");
    }

    @Override
    public String visitContinue(CodegenParser.ContinueContext ctx) {
        return simpleStatement("continue");
    }

    // 'Switch:' expr NL caseClause+ defaultClause? 'EndSwitch' NL     # Switch
    @Override
    public String visitSwitch(CodegenParser.SwitchContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        newScope("Switch", ctx.expr().getText());
        String switchExpr = ctx.expr().accept(this);
        if (!hasSwitchOnStrings && getNodeType(ctx.expr()).isStringType()) {
            return convertSwitchToIfElse(ctx, "==");
        }
        result.append(indent + "switch (" + switchExpr + ") ");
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
    @Override
    public String visitCaseClause(CodegenParser.CaseClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        for (CodegenParser.ExprContext e : ctx.expr()) {
            String label = e.accept(this);
            if (useBareEnumConsts) {
                Matcher m = Pattern.compile("\\.([^\\.]+)$").matcher(label);
                label = m.find() ? m.group(1) : label;
            }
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

    @Override
    public String visitDefaultClause(CodegenParser.DefaultClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + "default:\n");
        incrIndentLevel();
        result.append(visitChildren(ctx));
        result.append(simpleStatement("break"));
        decrIndentLevel();
        return result.toString();
    }

    public String convertSwitchToIfElse(CodegenParser.SwitchContext ctx, String equalsOp) {
        StringBuilder result = new StringBuilder();
        boolean firstCase = true;
        String switchExpr = ctx.expr().accept(this);
        for (CodegenParser.CaseClauseContext s : ctx.caseClause()) {
            if (firstCase) result.append(indent + "if " + stringCaseClause(s, switchExpr, equalsOp));
            else result.append(indent + blockClose + " else if " + stringCaseClause(s, switchExpr, equalsOp));
            firstCase = false;
        }        
        if (ctx.defaultClause() != null) result.append(indent + blockClose + " else " + stringDefaultClause(ctx.defaultClause()));
        appendBlockEnd(result);
        return result.toString();
    }

    public String stringCaseClause(CodegenParser.CaseClauseContext ctx, String switchExpr, String equalsOp) {
        StringBuilder result = new StringBuilder();
        incrIndentLevel();
        boolean isFirst = true;
        for (CodegenParser.ExprContext e: ctx.expr()) {
            if (!isFirst) result.append(" || " + switchExpr + " " + equalsOp + " " + e.accept(this));
            else result.append(switchExpr + " " + equalsOp + " " + e.accept(this));
            isFirst = false;
        }
        String conditions = result.toString();
        newScope("String Switch Case", conditions);
      
        result = new StringBuilder();
        result.append("(");
        result.append(conditions);
        result.append(") ");
        appendBlockBegin(result);
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        deleteScope();
        decrIndentLevel();
        return result.toString();
    }
        
    public String stringDefaultClause(CodegenParser.DefaultClauseContext ctx) {
        StringBuilder result = new StringBuilder();
        appendBlockBegin(result);
        incrIndentLevel();
        newScope("String Switch Default", "");
        result.append(visitChildren(ctx));
        deleteScope();
        decrIndentLevel();
        return result.toString();
    }
        
    // 'BeginTry:' NL finallyClause? stat+ catchClause+ 'EndTry' NL
    @Override
    public String visitTryCatch(CodegenParser.TryCatchContext ctx) {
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

    @Override
    public String visitCatchClause(CodegenParser.CatchClauseContext ctx) {
        setCurrentContext(ctx);
        TypeData type = new TypeData("basic_exception");
        String id = ctx.id() == null ? "ex" : ctx.id().accept(this);
        if (ctx.scalarType() != null) {
            ctx.scalarType().accept(this);
            type = getNodeType(ctx.scalarType());
        } else if (ctx.userType() != null) {
            ctx.userType().accept(this);
            type = getNodeType(ctx.userType());
        }
        StringBuilder result = new StringBuilder();
        result.append(indent + blockClose + " catch (");
        result.append(type.getActualTypeName());
        result.append(" " + tempName(id) + ") ");
        appendBlockBegin(result);
        newScope("Catch", type.getGenericTypeName());
        addLocalSymbol(type, id, false, null);
        incrIndentLevel();
        for (CodegenParser.StatContext s : ctx.stat()) {
            result.append(s.accept(this));
        }
        decrIndentLevel();
        deleteScope();
        return result.toString();
    }

    @Override
    public String visitFinallyClause(CodegenParser.FinallyClauseContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(indent + blockClose + " finally ");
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
    public String visitCanThrow(CodegenParser.CanThrowContext ctx) {
        setCurrentContext(ctx);
        return simpleStatement(visitChildren(ctx));
    }

    @Override
    public String visitThrow(CodegenParser.ThrowContext ctx) {
        String type = ctx.getChild(1).accept(this);
        StringBuilder result = new StringBuilder(indent);
        result.append("throw ");
        result.append(type);
        result.append("(" + (ctx.expr() != null ? ctx.expr().accept(this) : "") + ")");
        result.append(statementEnd);
        return result.toString();
    }

    @Override
    public String visitAssertion(CodegenParser.AssertionContext ctx) {
        setDebugModePreambleInfo();
        String expr = ctx.expr(0).accept(this);
        if (ctx.expr().size() == 2) {
            String msg = ctx.expr(1).accept(this);
            return simpleStatement("ASSERTION(" + expr + ", " + msg + ")");
        } else {
            return simpleStatement("ASSERTION(" + expr + ", \"" + escapeQuotes(expr) + "\")");
        }
    }

    @Override
    public String visitInvariant(CodegenParser.InvariantContext ctx) {
        setDebugModePreambleInfo();
        String expr = ctx.expr(0).accept(this);
        if (ctx.expr().size() == 2) {
            String msg = ctx.expr(1).accept(this);
            return simpleStatement("INVARIANT(" + expr + ", " + msg + ")");
        } else {
            return simpleStatement("INVARIANT(" + expr + ", \"" + escapeQuotes(expr) + "\")");
        }
    }

    @Override
    public String visitPrecondition(CodegenParser.PreconditionContext ctx) {
        setDebugModePreambleInfo();
        String expr = ctx.expr(0).accept(this);
        if (ctx.expr().size() == 2) {
            String msg = ctx.expr(1).accept(this);
            return simpleStatement("PRECONDITION(" + expr + ", " + msg + ")");
        } else {
            return simpleStatement("PRECONDITION(" + expr + ", \"" + escapeQuotes(expr) + "\")");
        }
    }

    @Override
    public String visitPostcondition(CodegenParser.PostconditionContext ctx) {
        setDebugModePreambleInfo();
        String expr = ctx.expr(0).accept(this);
        if (ctx.expr().size() == 2) {
            String msg = ctx.expr(1).accept(this);
            return simpleStatement("POSTCONDITION(" + expr + ", " + msg + ")");
        } else {
            return simpleStatement("POSTCONDITION(" + expr + ", \"" + escapeQuotes(expr) + "\")");
        }
    }

    @Override
    public String visitDebug(CodegenParser.DebugContext ctx) {
        if (pragmaDefined(DEBUG_PRAGMA)) {
            setDebugModePreambleInfo();
            String condExpr = "true, ";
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

    @Override
    public String visitBlankLine(CodegenParser.BlankLineContext ctx) {
        setCurrentContext(ctx);
        return verbose >= 4 ? singleLineComment + " This line left blank\n" : "\n";
    }

    @Override
    public String visitClassBlankLine(CodegenParser.ClassBlankLineContext ctx) {
        setCurrentContext(ctx);
        return verbose >= 4 ? singleLineComment + " This line left blank\n" : "\n";
    }

//////////////////////////////////////////////////////////////////////////////
// General Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitVariable(CodegenParser.VariableContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.id().accept(this);
        String literal = getLiteral(name);
        if (literal != null) {
            setNodeType(ctx, getLiteralType(name));
            return literal;
        }
        String replacement = getReplacement(name);
        if (replacement != null)
            name = replacement;
        if (!isBlank(name)) {
            StringBuilder result = new StringBuilder();
            SymbolInfo nodeType = getSymbolInfo(name);
            debug(true, "visitVariable SymbolInfo: " + nodeType);
            SymbolInfo scope = getSymbolScope(name);
            debug(true, "visitVariable Scope: " + scope);
            if (nodeType != null)
                setNodeType(ctx, nodeType);
            else
                setNodeType(ctx, undefinedType);
            result.append(decorateMember(tempName(name)));
            return result.toString();
        } else {
            setNodeType(ctx, undefinedType);
            return "";
        }
    }

    @Override
    public String visitObject(CodegenParser.ObjectContext ctx) {
        String object = ctx.getChild(0).accept(this);
        TypeData objectType = getNodeType(ctx.getChild(0));
        setNodeType(ctx, objectType);
        return object;
    }

    @Override
    public String visitObjectMemberAccess(CodegenParser.ObjectMemberAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String object = ctx.object().accept(this);
        TypeData objectType = getNodeType(ctx.object());
        if (!isBlank(object)) {
            result.append(object);
            result.append(instanceMemberAccessOp);
        }
        String member = ctx.id().accept(this);
        SymbolInfo type = null;
        if (objectType.isDefined())
            type = getSymbolInfo(member, objectType != null ? objectType.getGenericTypeName() : null);
        else
            type = getSymbolInfo(member);
        if (type != null) {
            String decoration = hasClassAccessDecoration && type.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        result.append(member);
        if (type != null)
            setNodeType(ctx, type);
        else
            setNodeType(ctx, undefinedType);
        return result.toString();
    }

    @Override
    public String visitMemberAccess(CodegenParser.MemberAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String object = ctx.objectRef().accept(this);
        TypeData objectType = getNodeType(ctx.objectRef());
        result.append(object);
        result.append(instanceMemberAccessOp);
        String member = ctx.id().accept(this);
        SymbolInfo type = getSymbolInfo(member, objectType != null ? objectType.getGenericTypeName() : null);
        if (type != null) {
            String decoration = hasClassAccessDecoration && type.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        result.append(member);
        if (type != null)
            setNodeType(ctx, type);
        else
            setNodeType(ctx, undefinedType);
        return result.toString();
    }

    @Override
    public String visitObjectMethodAccess(CodegenParser.ObjectMethodAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String object = ctx.object().accept(this);
        TypeData objectType = getNodeType(ctx.object());
        if (!isBlank(object)) {
            result.append(object);
            result.append(instanceMemberAccessOp);
        }
        String member = ctx.functionCall().id().accept(this);
        debug(true, "visitObjectMethodAccess(" + object + ", type: " + objectType + ", method: " + member + ")");
        SymbolInfo type = null;
        if (objectType.isDefined())
            type = getSymbolInfo(member, objectType != null ? objectType.getGenericTypeName() : null);
        else
            type = getSymbolInfo(member);
        if (type != null) {
            String decoration = hasClassAccessDecoration && type.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        result.append(ctx.functionCall().accept(this));
        if (type != null)
            setNodeType(ctx, type);
        else
            setNodeType(ctx, undefinedType);
        return result.toString();
    }

    @Override
    public String visitMethodAccess(CodegenParser.MethodAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String object = ctx.objectRef().accept(this);
        TypeData objectType = getNodeType(ctx.objectRef());
        result.append(object);
        result.append(instanceMemberAccessOp);
        String member = ctx.functionCall().id().accept(this);
        debug(true, "visitMethodAccess(" + object + ", type: " + objectType + ", method: " + member + ")");
        SymbolInfo type = getSymbolInfo(member, objectType != null ? objectType.getGenericTypeName() : null);
        if (type != null) {
            String decoration = hasClassAccessDecoration && type.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        result.append(ctx.functionCall().accept(this));
        if (type != null)
            setNodeType(ctx, type);
        else
            setNodeType(ctx, undefinedType);
        return result.toString();
    }

    @Override
    public String visitStaticMemberAccess(CodegenParser.StaticMemberAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        SymbolInfo info = null;
        List<String> names = ctx.id().stream().map(e -> e.accept(this)).collect(Collectors.toList());
        String lastName = names.get(names.size() - 2);
        boolean isOptionalScope = lastName.endsWith("_");
        debug(true, "visitStaticMemberAccess(" + names + ")");
        if (isOptionalScope) {
            lastName = lastName.substring(0, lastName.length() - 1);
            names.set(names.size() - 2, lastName);
        }
        if (names.size() == 2) {
            info = getSymbolInfo(names.get(1), names.get(0));
        }
        if (info == null) {
            info = getSymbolInfoByFullyQualifiedName(names.toArray(new String[names.size()]));
        }
        if (info != null) {
            if (useQualifiedEnumConsts) {
                String fqn = getFullyQualifiedName(info);
                names = new ArrayList<>();
                names.addAll(Arrays.asList(fqn.split("[:\\.]+")));
            }
            String decoration = hasClassAccessDecoration && info.isPrivate() ? privateMemberDecoration : "";
            names.set(names.size() - 1, decoration + names.get(names.size() - 1));
        }
        if (isOptionalScope && !alwaysPrefixStaticClass) {
            result.append(names.get(names.size() - 1));
        } else {
            result.append(String.join(staticMemberAccessOp, names));
        }
        if (info != null)
            setNodeType(ctx, info);
        else
            setNodeType(ctx, undefinedType);
        return result.toString();
    }

    @Override
    public String visitStaticMethodAccess(CodegenParser.StaticMethodAccessContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        SymbolInfo info = null;
        List<String> names = ctx.id().stream().map(e -> e.accept(this)).collect(Collectors.toList());
        String lastName = names.get(names.size() - 1);
        boolean isOptionalScope = lastName.endsWith("_");
        if (isOptionalScope) {
            lastName = lastName.substring(0, lastName.length() - 1);
            names.set(names.size() - 1, lastName);
        }
        String member = ctx.functionCall().accept(this);
        names.add(ctx.functionCall().id().accept(this));
        if (names.get(0).length() == 0) {  // empty scope refers to global
            info = getSymbolInfo(names.get(1));
        } else if (names.size() == 2) {
            info = getSymbolInfo(names.get(1), names.get(0));
        }
        if (info == null) {
            info = getSymbolInfoByFullyQualifiedName(names.toArray(new String[names.size()]));
        }
        if (info != null) {
            if (useQualifiedEnumConsts) {
                String fqn = getFullyQualifiedName(info);
                names = new ArrayList<>();
                names.addAll(Arrays.asList(fqn.split("[:\\.]+")));
            }
            String decoration = hasClassAccessDecoration && info.isPrivate() ? privateMemberDecoration : "";
            result.append(decoration);
        }
        if (isOptionalScope && !alwaysPrefixStaticClass) {
            result.append(member);
        } else {
            names.remove(names.size() - 1);
            names.add(member);
            result.append(String.join(staticMemberAccessOp, names));
        }
        if (info != null)
            setNodeType(ctx, info);
        else
            setNodeType(ctx, undefinedType);
        return result.toString();
    }

    public MacrodefFileVisitor.MacroDef findMacroDef(String name, List<String> argTypesOrig) {
        List<String> argTypes = argTypesOrig.stream().map(e -> e.replaceAll("[!\\\\?]", "")).collect(Collectors.toList());

        debug(true, "Searching for macroDef match: " + name + "(" + String.join(", ", argTypes) + ")");
        MacrodefFileVisitor.MacroDef def = null;

        if (argTypes.size() == 0) {
            debug(true, "Checking for macroDef: " + name + "@0");
            def = macros.getMacro(name + "@" + argTypes.size());
        }
        String argTypesMangled = "";
        if (def == null) {
            argTypesMangled = String.join("", argTypes);
            debug(true, "Checking for macroDef: " + name + argTypesMangled);
            def = macros.getMacro(name + argTypesMangled);
        }
        if (def == null) {
            String re = "^([<\\{\\[«≤]).*?([>\\}\\]»≥])(\\*?\\!?\\??)$";
            argTypesMangled = String.join("", argTypes.stream().map(e -> e.replaceAll(re, "$1any$2$3")).collect(Collectors.toList()));
            debug(true, "Checking for macroDef: " + name + argTypesMangled);
            def = macros.getMacro(name + argTypesMangled);
        }
        if (def == null) {
            String re = "([«≤])any([»≥])(\\*?\\!?\\??)$";
            argTypesMangled = argTypesMangled.replaceAll(re, "<any>$3");
            debug(true, "Checking for macroDef: " + name + argTypesMangled);
            def = macros.getMacro(name + argTypesMangled);
        }
        if (def == null) {
            debug(true, "Checking for macroDef: " + name + "@" + argTypes.size());
            def = macros.getMacro(name + "@" + argTypes.size());
        }
        if (def == null) {
            debug(true, "Checking for macroDef: " + name);
            def = macros.getMacro(name);
        }
        debug(true, "findMacroDef(" + name + ") = " + Objects.toString(def));
        return def;
    }

    public Tuple.T2<String, String> substituteMacro(CodegenParser.FunctionCallContext ctx) {
        String name = ctx.id().accept(this);
        // Build up function arguments
        StringBuilder result = new StringBuilder();
        List<String> allArgs = new ArrayList<String>();
        List<String> argTypes = new ArrayList<String>();
        for (CodegenParser.ExprContext e : ctx.expr0List().expr()) {
            String arg = e.accept(this);
            allArgs.add(arg);
            TypeData type = getNodeType(e);
            argTypes.add(type.getGenericTypeName());
        }
        MacrodefFileVisitor.MacroDef macroDef = null;
        if (!(ctx.getParent() instanceof CodegenParser.MethodAccessContext) && 
            !(ctx.getParent() instanceof CodegenParser.StaticMethodAccessContext))
            macroDef = findMacroDef(name, argTypes);
        if (macroDef != null) {
            String returnType = macroDef.returnType;
            List<String> varArgs = new ArrayList<String>();
            boolean foundVarArg = false;
            int which = 0;
            for (CodegenParser.ExprContext e : ctx.expr0List().expr()) {
                if (which < macroDef.formalArgTypes.length && "...".equals(macroDef.formalArgTypes[which])) foundVarArg = true;
                if (foundVarArg) {
                    String arg = e.accept(this);
                    TypeData type = getNodeType(e);
                    
                    boolean addRef = false;
                    if (shouldPassRef) {
                        if (!type.isReferenceType() && (type.isListType() 
                            || type.isMapType() || type.isTupleType() 
                            || type.isClassType())) {
                            addRef = true;
                        }
                    }
                    varArgs.add(addRef ? composeReference(arg) : arg);
                }
                ++which;
            }
            debug(true, "Var Args: " + String.join(", ", varArgs));
            String require = macroDef.macros.get(language + "Require" + (pragmaDefined(UNICODE_PRAGMA) ? "U" : ""));
            if (require == null)
                require = macroDef.macros.get(language + "Require");
            if (require != null)
                requires.add(require);

            String replacementText = macroDef.macros.get(language + (pragmaDefined(UNICODE_PRAGMA) ? "U" : ""));
            if (replacementText ==  null)
                replacementText = macroDef.macros.get(language);
            if (replacementText ==  null)
                replacementText = macroDef.macros.get("default");
            if (replacementText != null) {
                debug(true, "Macro replacement pattern: " + replacementText);
                Pattern pattern = Pattern.compile("\\\\?&?\\{(-?\\d+)\\}");
                Matcher matcher = pattern.matcher(replacementText);
                while(matcher.find()) {
                    which = Integer.parseInt(matcher.group(1));
                    if (which == -1) {
                        matcher.appendReplacement(result, Matcher.quoteReplacement(String.join(", ", varArgs)));
                    } else if (which == 0) {
                        matcher.appendReplacement(result, Matcher.quoteReplacement(String.join(", ", allArgs)));
                    } else {
                        precondition(ctx.expr0List().expr().size() > which - 1, "Macro " + name + " missing argument " + which);
                        String replacement = allArgs.get(which - 1);
                        // \{1} pattern removes first char of perl replacement
                        if (matcher.group(0).startsWith("\\") && (replacement.startsWith("$") || replacement.startsWith("@") || replacement.startsWith("%"))) {
                            replacement = replacement.substring(1);
                        // \{1} pattern removes quotes
                        } else if (matcher.group(0).startsWith("\\") && replacement.startsWith("\"")) {
                            replacement = replacement.substring(1, replacement.length() - 1);
                        } else if (matcher.group(0).startsWith("\\") && replacement.startsWith("L\"")) {
                            replacement = replacement.substring(2, replacement.length() - 1);
                        // &{1} pattern takes reference
                        } else if (matcher.group(0).startsWith("&")) {
                            replacement = composeReference(replacement);

                        }
                        matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
                    }
                }
                matcher.appendTail(result);
                setNodeType(ctx, macroDef.returnType);
                // Relace !EOF! style literals
                String finalResult = result.toString();
                for (String key : literals.keySet()) {
                    finalResult = finalResult.replace("!" + key + "!", getLiteral(key));
                }
                debug(true, "Final macro: " + finalResult);
                return new Tuple.T2<String, String>(simplifyConstantArithmetic(finalResult), returnType);
            } else {
                String undefinedMacro = name + "(" + String.join(",", allArgs) + ")";
                return new Tuple.T2<String, String>(undefinedMacro, returnType);
            }
        }
        return null;
    }

    public String processFunctionCall(CodegenParser.FunctionCallContext ctx) {
        String name = ctx.id().accept(this);
        // Build up function arguments
        List<String> allArgs = new ArrayList<String>();
        List<String> argTypes = new ArrayList<String>();
        for (CodegenParser.ExprContext e : ctx.expr0List().expr()) {
            String arg = e.accept(this);
            TypeData type = getNodeType(e);
            
            boolean addRef = false;
            if (shouldPassRef) {
                if (!type.isReferenceType() && (type.isListType() 
                    || type.isMapType() || type.isTupleType())) {
                    addRef = true;
                }
            }
            if (shouldPassRefStrings && type.isOwnedStringType()) {
                addRef = true;
            }

            allArgs.add(addRef ? composeReference(arg) : arg);
            argTypes.add(type.getGenericTypeName());
        }
        SymbolInfo returnType = getSymbolInfo(name);
        if (returnType != null)
            setNodeType(ctx, returnType);
        else
            setNodeType(ctx, undefinedType);

        StringBuilder result = new StringBuilder();
        if ((alwaysPrefixThis || alwaysPrefixStaticClass) && 
                !(ctx.getParent() instanceof CodegenParser.ObjectMethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.MethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.StaticMethodAccessContext))  {
            SymbolInfo scope = getSymbolScope(name);
            if (scope != null && scope.isClassDef()) {
                if (returnType.isStatic && alwaysPrefixStaticClass) {
                    result.append(scope.name + staticMemberAccessOp);
                } else if (!returnType.isStatic && alwaysPrefixThis) {
                    result.append(getReplacement("this") + instanceMemberAccessOp);
                }
            }
        }
        result.append(name);
        result.append("(");
        result.append(String.join(", ", allArgs));
        result.append(")");
        return result.toString();
    }

    @Override
    public String visitFunctionCall(CodegenParser.FunctionCallContext ctx) {
        setCurrentContext(ctx);
        if (!(ctx.getParent() instanceof CodegenParser.ObjectMethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.MethodAccessContext) && 
                !(ctx.getParent() instanceof CodegenParser.StaticMethodAccessContext))  {
            Tuple.T2<String, String> macro = substituteMacro(ctx);
            if (macro != null) {
                setNodeType(ctx, macro.second());
                return macro.first();
            }
        }
        return processFunctionCall(ctx);
    }

    @Override
    public String visitListSubscript(CodegenParser.ListSubscriptContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.variable().accept(this);
        TypeData lvalueType = getNodeType(ctx.variable());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(1));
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
        result.append('{');
        result.append(ctx.expr().accept(this));
        result.append('}');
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
        result.append(decorateMember(name) + ".");
        result.append(ordinals[which - 1]);
        result.append("()");
        return result.toString(); 
    }
    
    @Override
    public String visitList2Subscript(CodegenParser.List2SubscriptContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.object().accept(this);
        TypeData lvalueType = getNodeType(ctx.object());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(1));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(name);
        result.append('[');
        result.append(ctx.expr().accept(this));
        result.append(']');
        return result.toString(); 
    }
    
    @Override
    public String visitMap2Lookup(CodegenParser.Map2LookupContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.object().accept(this);
        TypeData lvalueType = getNodeType(ctx.object());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(2));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(name);
        result.append('{');
        result.append(ctx.expr().accept(this));
        result.append('}');
        return result.toString(); 
    }

    @Override
    public String visitTuple2Subscript(CodegenParser.Tuple2SubscriptContext ctx) {
        setCurrentContext(ctx);
        String name = ctx.object().accept(this);
        int which = Integer.valueOf(ctx.expr().accept(this));
        TypeData lvalueType = getNodeType(ctx.object());
        if (lvalueType != null) {
            setNodeType(ctx, lvalueType.getSubtype(which));
        } else {
            setNodeType(ctx, undefinedType);
        }
        StringBuilder result = new StringBuilder();
        result.append(name + ".");
        result.append(ordinals[which - 1]);
        result.append("()");
        return result.toString(); 
    }
    
    @Override
    public String visitExprList(CodegenParser.ExprListContext ctx) {
        setCurrentContext(ctx);
        if (ctx.INLINECOMMENT(0) != null) {
            StringBuilder result = new StringBuilder("\n");
            Pattern p = Pattern.compile("/\\*\\s*(.*?)\\s*\\*/");
            incrIndentLevel();
            int max = ctx.expr().size() - 1;
            for (int i = 0; i <= max; ++i) {
                result.append(indent);
                String expr = ctx.expr(i).accept(this);
                result.append(expr);
                if (i != max) result.append(",");
                if (ctx.INLINECOMMENT(i) != null) {
                    int pad = (40 - expr.length() - (i != max ? 1 : 0) + 3) / 4;
                    if (pad < 0) pad = 0;
                    result.append("\t".repeat(pad));
                    result.append(singleLineComment);
                    result.append(" ");
                    result.append(Utils.findFirst(p, ctx.INLINECOMMENT(i).getText()).get(1));
                }
                result.append("\n");
            }
            decrIndentLevel();
            return result.toString();
        } else {
            return String.join(", ", ctx.expr().stream().map(e -> e.accept(this)).collect(Collectors.toList()));
        }
    }

    @Override
    public String visitExpr0List(CodegenParser.Expr0ListContext ctx) {
        setCurrentContext(ctx);
        return String.join(", ", ctx.expr().stream().map(e -> e.accept(this)).collect(Collectors.toList()));
    }

    @Override
    public String visitMapExprList(CodegenParser.MapExprListContext ctx) {
        setCurrentContext(ctx);
        incrIndentLevel();
        String result = indent;
        result += String.join(",\n" + indent, ctx.mapItem().stream().map(e -> e.accept(this)).collect(Collectors.toList()));
        decrIndentLevel();
        return result;
    }

    @Override
    public String visitMapItem(CodegenParser.MapItemContext ctx) {
        setCurrentContext(ctx);
        return "{" + ctx.expr(0).accept(this) + " => " + ctx.expr(1).accept(this) + "}";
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
        StringBuilder result = new StringBuilder();
        if (op.equals("&&&=")) {    // String append
            fatal(!opType1.isStringType(), "String append not on string type");
            result.append(op1);
            result.append(' ');
            result.append("+=");
            result.append(' ');
            result.append(op2);
        } else if ((op.equals("+=") || op.equals("-=")) && op2.equals("1") && hasIncrementOp) {
            if (op.equals("+=")) {
                result.append("++");
                result.append(op1);
            } else {
                result.append("--");
                result.append(op1);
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

    @Override
    public String visitVariableLValue(CodegenParser.VariableLValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.variable()));
        return result;
    }

    @Override
    public String visitObjectRefLValue(CodegenParser.ObjectRefLValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.getChild(0)));
        return result;
    }

    @Override
    public String visitStaticMemberAccessLValue(CodegenParser.StaticMemberAccessLValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.staticMemberAccess()));
        return result;
    }

//////////////////////////////////////////////////////////////////////////////
// Expression Rules
//////////////////////////////////////////////////////////////////////////////
    
    @Override
    public String visitFormat(CodegenParser.FormatContext ctx) {
        setNodeType(ctx, "<string>");
        StringBuilder result = new StringBuilder();
        result.append("format(");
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
        setNodeType(ctx, "<string>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitCharCast(CodegenParser.CharCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<char>");
        String type = getNodeType(ctx).getActualTypeName();
        if (type.contains(" "))
            type = "(" + type + ")";
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitByteCast(CodegenParser.ByteCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<byte>");
        String type = getNodeType(ctx).getActualTypeName();
        if (type.contains(" "))
            type = "(" + type + ")";
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitShortCast(CodegenParser.ShortCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<short>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitLongCast(CodegenParser.LongCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<long>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitInt16Cast(CodegenParser.Int16CastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int16>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitInt32Cast(CodegenParser.Int32CastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int32>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitInt64Cast(CodegenParser.Int64CastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int64>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        String type = getNodeType(ctx).getActualTypeName();
        return type + "(" + ctx.expr().accept(this) + ")";
    }

    @Override
    public String visitIsNull(CodegenParser.IsNullContext ctx) {
        setNodeType(ctx, "<bool>");
        return ctx.expr().accept(this) + " == " + getLiteral("NULL");
    }

    @Override
    public String visitListSize(CodegenParser.ListSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return baseName(decorateMember(ctx.variable().accept(this))) + ".size()";
    }
    
    @Override
    public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        return baseName(decorateMember(ctx.variable().accept(this))) + ".size()";
    }
    
    // Mapkeys as loop iterator
    @Override
    public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return decorateMember(mapname) + ".keys()";
    }
    
    @Override
    public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        setCurrentContext(ctx);
        String mapname = ctx.variable().accept(this);
        TypeData keysType = getNodeType(ctx.variable()).getSubtype(1);
        setNodeType(ctx, "[" + keysType.getGenericTypeName() + "]");
        return decorateMember(mapname) + ".keys()";
    }
    
    @Override
    public String visitObjectRefRValue(CodegenParser.ObjectRefRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.getChild(0)));
        return result;
    }

    @Override
    public String visitStaticMemberAccessRValue(CodegenParser.StaticMemberAccessRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.staticMemberAccess()));
        return result;
    }

    @Override
    public String visitStaticMethodAccessRValue(CodegenParser.StaticMethodAccessRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.staticMethodAccess()));
        return result;
    }

    @Override
    public String visitFunctionCallRValue(CodegenParser.FunctionCallRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.functionCall()));
        return result;
    }

    @Override
    public String visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.listSubscript()));
        return result;
    }

    @Override
    public String visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.mapLookup()));
        return result;
    }

    @Override
    public String visitTupleSubscriptRValue(CodegenParser.TupleSubscriptRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.tupleSubscript()));
        return result;
    }

    @Override
    public String visitList2SubscriptRValue(CodegenParser.List2SubscriptRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.list2Subscript()));
        return result;
    }

    @Override
    public String visitMap2LookupRValue(CodegenParser.Map2LookupRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.map2Lookup()));
        return result;
    }

    @Override
    public String visitTuple2SubscriptRValue(CodegenParser.Tuple2SubscriptRValueContext ctx) { 
        setCurrentContext(ctx);
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.tuple2Subscript()));
        return result;
    }

    @Override
    public String visitVariableRValue(CodegenParser.VariableRValueContext ctx) {
        String result = visitChildren(ctx);
        setNodeType(ctx, getNodeType(ctx.variable()));
        return result;
    }

//////////////////////////////////////////////////////////////////////////////
// Operator Rules
//////////////////////////////////////////////////////////////////////////////

    public String removeParens(String s) {
    	if (s.charAt(0) == '(' && s.charAt(s.length() - 1) == ')')
    		return s.substring(1, s.length() - 1);
    	else return s;
    }

    @Override
    public String visitExponentiation(CodegenParser.ExponentiationContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(" ** ");
        result.append(ctx.expr(1).accept(this));
        result.append(')');
        
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Exponentiation operands must be numbers not " + opType1 + " and " + opType2);
        return result.toString();
    }

    // '-'|'!'|'~' and '&' for swift inout arguments
    @Override
    public String visitUnaryOps(CodegenParser.UnaryOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        String op = ctx.getChild(0).getText();
        if (op.equals("!") || op.equals("&") || op.equals("~"))
        	op = stringOpConvert.get(op);
        String expr = ctx.expr().accept(this);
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
                setNodeType(ctx, opType);
                break;
            case "&":
                setNodeType(ctx, opType);  // We don't really do real address of
                break;
            default:
                assertion(false, "Unary operator type unknown.");
        }
        return result.toString();
    }

    // '*'|'/'|'//'|'%'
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
        result.append(op1);
        result.append(' ');
        result.append(op);
        result.append(' ');
        result.append(op2);
        setNodeType(ctx, opType1, opType2);
        return result.toString();
    }

    // '+'|'-'
    @Override
    public String visitAddOps(CodegenParser.AddOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(' ');
        result.append(ctx.getChild(1).getText());
        result.append(' ');
        result.append(ctx.expr(1).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Addition/Subtraction operands must be numbers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);
        
        return result.toString();
    }

    public String concatExprArrayAsString(List<ExprContext> expr) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < expr.size(); ++i) {
        	String s = expr.get(i).accept(this);
            TypeData type = getNodeType(expr.get(i));
            if (!type.isStringType())
            	s = "TO_STRING(" + s + ")";
            if (i != 0)
            	result.append(" + ");
            result.append(s);
        }
        return result.toString();
    }

    @Override
    public String visitStringCat(CodegenParser.StringCatContext ctx) {
        setCurrentContext(ctx);
        String result = concatExprArrayAsString(ctx.expr());
        setNodeType(ctx, "<string>");
        return result;
    }

    @Override
    public String visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx) {
        setCurrentContext(ctx);
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        String op = ctx.getChild(1).getText();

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

    @Override
    public String visitComparisonOps(CodegenParser.ComparisonOpsContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(' ');
        result.append(ctx.getChild(1).getText());
        result.append(' ');
        result.append(ctx.expr(1).accept(this));
        
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isNumberType() && opType2.isNumberType(), "Comparison operands must be numbers not " + opType1 + " and " + opType2);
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
                || opType1.isEnumType() && opType2.isEnumType(), "Equivalence operands must be numbers, booleans, or enums not " + opType1 + " and " + opType2);
        setNodeType(ctx, "<bool>");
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
                || opType1.isCharType() && opType2.isCharType(), "String comparison operands must be char or strings not " + opType1 + " and " + opType2);
        String operator = charTypeIsNumber && opType1.isCharType() && opType2.isCharType() ?
        		stringOpConvert.get("c" + ctx.getChild(1).getText()) :
        		stringOpConvert.get(ctx.getChild(1).getText()) ;
        StringBuilder result = new StringBuilder();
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
        String op1 = ctx.expr(0).accept(this);
        String op2 = ctx.expr(1).accept(this);
        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isStringType() && opType2.isStringType()
                || opType1.isCharType() && opType2.isCharType(), "String equivalence operands must be char or strings not " + opType1 + " and " + opType2);
        String operator = charTypeIsNumber && opType1.isCharType() && opType2.isCharType() ?
        		stringOpConvert.get("c" + ctx.getChild(1).getText()) :
        		stringOpConvert.get(ctx.getChild(1).getText()) ;
        StringBuilder result = new StringBuilder();
        result.append(op1);
        result.append(' ');
        result.append(operator);
        result.append(' ');
        result.append(op2);
        
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    @Override
    public String visitBitwiseAnd(CodegenParser.BitwiseAndContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(" & ");
        result.append(ctx.expr(1).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bitwise AND operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);

        return result.toString();
    }

    @Override
    public String visitBitwiseOr(CodegenParser.BitwiseOrContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(" | ");
        result.append(ctx.expr(1).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bitwise OR operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);

        return result.toString();
    }

    @Override
    public String visitBitwiseXor(CodegenParser.BitwiseXorContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(" ^ ");
        result.append(ctx.expr(1).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isIntegerType() && opType2.isIntegerType(), "Bitwise XOR operands must be integers not " + opType1 + " and " + opType2);
        setNodeType(ctx, opType1, opType2);

        return result.toString();
    }

    @Override
    public String visitLogicalAnd(CodegenParser.LogicalAndContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(' ');
        result.append(stringOpConvert.get(ctx.getChild(1).getText()));
        result.append(' ');
        result.append(ctx.expr(1).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isBooleanType() && opType2.isBooleanType(), "Logical AND operands must be booleans not " + opType1 + " and " + opType2);
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    @Override
    public String visitLogicalOr(CodegenParser.LogicalOrContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(' ');
        result.append(stringOpConvert.get(ctx.getChild(1).getText()));
        result.append(' ');
        result.append(ctx.expr(1).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        precondition(opType1.isBooleanType() && opType2.isBooleanType(), "Logical OR operands must be booleans not " + opType1 + " and " + opType2);
        setNodeType(ctx, "<bool>");

        return result.toString();
    }

    @Override
    public String visitTernary(CodegenParser.TernaryContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append(ctx.expr(0).accept(this));
        result.append(" ? ");
        result.append(ctx.expr(1).accept(this));
        result.append(" : ");
        result.append(ctx.expr(2).accept(this));

        TypeData opType1 = getNodeType(ctx.expr(0));
        TypeData opType2 = getNodeType(ctx.expr(1));
        TypeData opType3 = getNodeType(ctx.expr(2));
        precondition(opType1.isBooleanType(), "Ternary first operand must be boolean not " + opType1 );
        precondition(opType2.getGenericTypeName().equals(opType3.getGenericTypeName()) || (opType2.isStringType() && opType3.isStringType()), "Ternary second and third operands must be the same not " + opType2 + " and " + opType3);
        setNodeType(ctx, opType2);

        return result.toString();
    }

//////////////////////////////////////////////////////////////////////////////
//Lexer Rules
//////////////////////////////////////////////////////////////////////////////

    @Override
    public String visitFloat(CodegenParser.FloatContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<double>");
        String text = ctx.FLOAT().getText();
        text = text.replaceAll(",", "");
        return text;
    }

    @Override
    public String visitInteger(CodegenParser.IntegerContext ctx) {
        setCurrentContext(ctx);
        String text = ctx.INT().getText();
        text = text.replaceAll(",", "");
        setNodeType(ctx, text.endsWith("L") ? "<long>" : "<int>");
        try {
            int i = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            setNodeType(ctx, "<long>");
        }
        if (getNodeType(ctx).isInt64Type() && !text.endsWith("L"))
            text += "L";
        return text;
    }

    @Override 
    public String visitHexInteger(CodegenParser.HexIntegerContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<int>");
        String hex = ctx.HEXINT().getText();
        hex = hex.substring(2);     // remove '0x'
        long hexInt = Utils.fromBase(hex, 16);
        precondition(hexInt >= -2147483648 && hexInt < 4294967296L, "Hex literal out of 32-bit range: " + ctx.HEXINT().getText() + " " + hexInt);
        if (hexInt > 2147483647)
            hexInt -= 4294967296L;
        String result = Utils.toBase(hexInt, 16);
        if (hexInt < 0)
            result = result.substring(1);
        result = "0x" + result;
        if (hexInt < 0)
            result = "-" + result;
        return result;
    }

    public String escapeQuotes(String s) {
        return s.replaceAll("\\\"", "\\\\\"");
    }

    public String escapeSingleQuotes(String s) {
        return s.replaceAll("'", "\\\\'");
    }

    public String processEscapes(String s) {
        String patternString = "\\\\u\\{([0-9a-fA-F]+)\\}";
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
            } else if (codepoint < 0x8000) {
                h = "00" + h;
                h = h.substring(h.length() - 4);
                h = "\\u" + h;
            } else {
                h = "0000" + h;
                h = h.substring(h.length() - 8);
                h = "\\U" + h;
            }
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
        int len = s.length();
        String result = s.substring(1, len - 1);
        result = result.toString().replaceAll("\\\\'", "'");
        result = result.replaceAll("\"", "\\\\\"");
        return '"' + result + '"';
    }

    @Override
    public String visitString(CodegenParser.StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String s = processEscapes(ctx.STRING().getText());
        return s;
    }

    protected static MessageFormat backtickStringFormat = new MessageFormat("`{0}`");
    @Override
    public String visitBacktick_String(CodegenParser.Backtick_StringContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<string>");
        String s = processEscapes(ctx.BACKTICK_STRING().getText());
        int len = s.length();
        s = s.substring(1, len - 1);
        Object[] args = {s};
        s = backtickStringFormat.format(args);
        return s;
    }

    public String escapeRegex(String s) {
        return s.replaceAll("\\\\", "\\\\\\\\");
    }

    @Override
    public String visitRegex(CodegenParser.RegexContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<regex>");
        return ctx.REGEX().getText();
    }

    @Override
    public String visitBoolean(CodegenParser.BooleanContext ctx) {
        setCurrentContext(ctx);
        setNodeType(ctx, "<bool>");
        return getLiteral(ctx.BOOLEAN().getText());
    }

    @Override
    public String visitStatementPassthrough(CodegenParser.StatementPassthroughContext ctx) {
        String text = ctx.getText();
        debug(true, "Passthrough: " + text);
        setNodeType(ctx, undefinedType);
        return text.substring(3, text.length() - 3).trim();
    }

    @Override
    public String visitPassthrough(CodegenParser.PassthroughContext ctx) {
        String text = ctx.getText();
        debug(true, "Passthrough: " + text);
        setNodeType(ctx, undefinedType);
        return text.substring(3, text.length() - 3).trim();
    }

    @Override
    public String visitClassPassthrough(CodegenParser.ClassPassthroughContext ctx) {
        String text = ctx.getText();
        debug(true, "Passthrough: " + text);
        setNodeType(ctx, undefinedType);
        return text.substring(3, text.length() - 3).trim();
    }

    @Override
    public String visitParenthesis(CodegenParser.ParenthesisContext ctx) {
        setCurrentContext(ctx);
        StringBuilder result = new StringBuilder();
        result.append('(');
        result.append(ctx.expr().accept(this));
        result.append(')');
        setNodeType(ctx, getNodeType(ctx.expr()));
        return result.toString();
    }

    @Override
    public String visitScalarType(CodegenParser.ScalarTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = "<" + ctx.id().accept(this) + (ctx.isReference != null ? "*" : "") + ">";
        String actualType = getLanguageSpecificTypeName(genericType);
        setNodeType(ctx, new TypeData(ctx, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitListType(CodegenParser.ListTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("List<");
        result.append(convertToWrappers(actualType));
        result.append(">");
        actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitMapType(CodegenParser.MapTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        String actualType1 = ctx.scalarType().accept(this);
        String actualType2 = ctx.anyType().accept(this);
        StringBuilder result = new StringBuilder();
        result.append("Map<");
        result.append(convertToWrappers(actualType1));
        result.append(", ");
        result.append(convertToWrappers(actualType2));
        result.append(">");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitTupleType(CodegenParser.TupleTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = ctx.getText();
        StringBuilder result = new StringBuilder();
        result.append("Tuple<");
        boolean first = true;
        for (CodegenParser.AnyTypeContext x : ctx.anyType()) {
            if (!first) result.append(", ");
            result.append(convertToWrappers(x.accept(this)));
            first = false;
        }
        result.append(">");
        String actualType = result.toString();
        setNodeType(ctx, new TypeData(ctx, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitUserType(CodegenParser.UserTypeContext ctx) {
        setCurrentContext(ctx);
        String genericType = "≤" + ctx.id().accept(this) + "≥";
        String actualType = getLanguageSpecificTypeName(genericType);
        setNodeType(ctx, new TypeData(ctx, actualType, genericType));
        return actualType;
    }

    @Override
    public String visitAnyType(CodegenParser.AnyTypeContext ctx) {
        setCurrentContext(ctx);
        String result = "";
        if (ctx.scalarType() != null) {
            result = ctx.scalarType().accept(this);
        } else if (ctx.listType() != null) {
            result = ctx.listType().accept(this);
        } else if (ctx.mapType() != null) {
            result = ctx.mapType().accept(this);
        } else if (ctx.tupleType() != null) {
            result = ctx.tupleType().accept(this);
        } else if (ctx.userType() != null) {
            result = ctx.userType().accept(this);
        }
        setNodeType(ctx, getNodeType(ctx.getChild(0)));
        return result;
    }

    public static class ErrorListener implements ANTLRErrorListener {

        @Override
        public void reportAmbiguity(Parser arg0, DFA arg1, int arg2, int arg3, boolean arg4, BitSet arg5,
                ATNConfigSet arg6) {
            // TODO Auto-generated method stub
            warning(true, "AMBIGUITY: " + arg1);
        }

        @Override
        public void reportAttemptingFullContext(Parser arg0, DFA arg1, int arg2, int arg3, BitSet arg4,
                ATNConfigSet arg5) {
            // TODO Auto-generated method stub
            warning(true, "ATTEMPTING FULL CONTEXT: " + arg1);
        }

        @Override
        public void reportContextSensitivity(Parser arg0, DFA arg1, int arg2, int arg3, int arg4, ATNConfigSet arg5) {
            // TODO Auto-generated method stub
            warning(true, "CONTEXT SENSITIVITY: " + arg1);
        }

        @Override
        public void syntaxError(Recognizer<?, ?> arg0, Object arg1, int arg2, int arg3, String arg4,
                RecognitionException arg5) {
            // TODO Auto-generated method stub
            warning(true, "SYNTAX ERROR: " + arg1);
        }
        
    }

    public static void genericMain(String[] args, CodegenGenericLanguageVisitor visitor) throws Exception {
        String sourceFile = null;
        String destFile = null;
        
        int i = 0;
        setVerbose("2");
        while (i < args.length && args[i].startsWith("-")) {
            String[] arg = args[i++].split("=");
            if (arg[0].equalsIgnoreCase("--source")) {
                sourceFile = arg[1];
            } else if (arg[0].equalsIgnoreCase("--dest")) {
                destFile = arg[1];
            } else if (arg[0].equalsIgnoreCase("--verbose")) {
                setVerbose(arg[1]);
            }
        }
        info(true, "Verbose: " + verbose);

//        String currentPath = new java.io.File(".").getCanonicalPath();
//        System.out.println("Current dir:" + currentPath);

        InputStream is = System.in;
        if (!isBlank(sourceFile))
            is = new FileInputStream(sourceFile);
        PrintStream os = System.out;
        if (!isBlank(destFile))
            os = new PrintStream(new FileOutputStream(destFile));
        
        ANTLRInputStream input = new ANTLRInputStream(is);
        CodegenLexer lexer = new CodegenLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(new ErrorListener());
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CodegenParser parser = new CodegenParser(tokens);
        ParseTree tree = parser.file();
        
       	visitor.readMacros("codegen_funcs.txt");
        os.println(visitor.visit(tree));
    }


    public static void main(String[] args) throws Exception {
        CodegenGenericLanguageVisitor visitor = new CodegenGenericLanguageVisitor();
        genericMain(args, visitor);
    }

    /* Can have ParserRuleContext (ParseTree) for data type in type and string version in name
     * or null in type and string version in name.
     */
    private static Pattern listMatcher = Pattern.compile("^\\[(.*)\\]");
    private static Pattern mapMatcher = Pattern.compile("^\\{(.*)\\}");
    private static Pattern tupleMatcher = Pattern.compile("^«(.*)»");

    public class TypeData {
        private ParserRuleContext type = null;
        private String actualTypeName = "";
        private String genericTypeName = "";
        public TypeData() {
            type = null;
            actualTypeName = UNDEFINED;
            genericTypeName = UNDEFINED;
        }
        public TypeData(TypeData td) {
            type = td.type;
            actualTypeName = td.actualTypeName;
            genericTypeName = td.genericTypeName;
            if (genericTypeName.endsWith("_C≥"))
                System.out.println("TypeData(" + actualTypeName + "," + genericTypeName + ")");
        }
        public TypeData(ParserRuleContext type, String actualTypeName, String genericTypeName) {
            precondition(actualTypeName != null && genericTypeName != null, "TypeData constructor args can not be null!");
            this.type = type;
            this.actualTypeName = actualTypeName;
            this.genericTypeName = genericTypeName;
            if (genericTypeName.endsWith("_C≥"))
                System.out.println("TypeData(" + actualTypeName + "," + genericTypeName + ")");
        }
        public TypeData(ParserRuleContext type, CodegenGenericLanguageVisitor visitor) {
            precondition(type != null && visitor != null, "TypeData constructor args can not be null!");
            this.type = type;
            this.actualTypeName = type.accept(visitor);
            this.genericTypeName = getNodeType(type).getGenericTypeName();
            if (genericTypeName.endsWith("_C≥"))
                System.out.println("TypeData(" + actualTypeName + "," + genericTypeName + ")");
        }
        public TypeData(String typeName) {
            precondition(typeName != null, "TypeData constructor arg can not be null!");
            this.type = null;
            this.actualTypeName = isBlank(typeName) ? UNDEFINED : getLanguageSpecificTypeName(typeName);
            this.genericTypeName = isBlank(typeName) ? UNDEFINED : typeName;
            if (genericTypeName.endsWith("_C≥"))
                System.out.println("TypeData(" + actualTypeName + "," + genericTypeName + ")");
        }
        public ParserRuleContext getType() { return type; }
        public String getActualTypeName() { return actualTypeName; }
        public String getGenericTypeName() { return genericTypeName; }
        @Override
        public String toString() {
            return "TypeData(" + defaultToString(type) + ", " + actualTypeName + ", " + genericTypeName + ")";
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null) return false;
            if (getClass() != o.getClass()) return false;
            TypeData type = (TypeData) o;
            return Objects.equals(actualTypeName, type.actualTypeName)
                    && Objects.equals(genericTypeName, type.genericTypeName);
        }

        public boolean isDefined() {
            if (UNDEFINED.equals(genericTypeName)) return false;
            return true;
        }

        public boolean isTypeOf(String validTypes) {
            if (genericTypeName != null) {
                int last = genericTypeName.length();
                String name = genericTypeName;
                if ((last = name.lastIndexOf('?')) != -1)
                    name = name.substring(0, last);
                if ((last = name.lastIndexOf('!')) != -1)
                    name = name.substring(0, last);
                return validTypes.contains(name);
            }
            return false;
        }

        public boolean isIntegerType() {
            return isTypeOf("<byte><short><int16><int><uint><int32><long><int64><getbyte_t><codepoint_t>");
        }

        public boolean isInt64Type() {
            return isTypeOf("<long><int64>");
        }

        public boolean isInt32Type() {
            return isTypeOf("<int><int32>");
        }

        public boolean isInt16Type() {
            return isTypeOf("<short><int16>");
        }

        public boolean isInt8Type() {
            return isTypeOf("<byte>");
        }

        public boolean isDoubleType() {
            return isTypeOf("<double>");
        }

        public boolean isNumberType() {
            return isIntegerType() || isDoubleType() || (charTypeIsNumber && isCharType()) || isTypeOf("<any>");
        }

        public boolean isBooleanType() {
            return isTypeOf("<bool>");
        }

        public boolean isCharType() {
            return isTypeOf("<char>");
        }

        public boolean isStringType() {
            if (isTypeOf("<string>") || "<char*>".equals(genericTypeName))
                return true;
/*            String stringActual = actualTypes.get("<string>");
            if (!isBlank(stringActual) &&
                actualTypeName.startsWith(stringActual))
                return true;
*/
            return false;
        }
        
        public boolean isOwnedStringType() {
        	return isTypeOf("<string>") ? true : false;
        }

        public boolean isScalarType() {
            return genericTypeName.matches("<(.*)>!?\\??");
        }

        public boolean isListType() {
            return genericTypeName.matches("\\[(.*)\\]!?\\??\\*?");
        }

        public boolean isMapType() {
            return genericTypeName.matches("\\{(.*)\\}!?\\??\\*?");
        }

        public boolean isTupleType() {
            return genericTypeName.matches("«(.*)»!?\\??\\*?");
        }

        public TypeData makeReference(boolean isReference) {
            if (isReference) {
                if (!isReferenceType()) {
                    TypeData newType = new TypeData(this);
                    newType.genericTypeName += "*";
                    debug(true, "makeReference(" + isReference + ") = " + newType);
                    return newType;
                }
            } else {
                if (isReferenceType()) {
                    TypeData newType = new TypeData(this);
                    newType.genericTypeName = newType.genericTypeName.replaceFirst("^(.*)\\*$", "$1");
                    debug(true, "makeReference(" + isReference + ") = " + newType);
                    return newType;
                }
            }
            return this;
        }

        /**
         * Returns true if a value type is an optional type, i.e. ends with ?.
         * @return True if optional type otherwise false
         */
        public boolean isOptionalType() {
            return genericTypeName.endsWith("?");
        }
        
        public void setOptional(boolean isOptional) {
//            this.isOptional = isOptional;
        }

        /**
         * Returns true if a value type is an implicit optional type, i.e. ends with !.
         * @return True if implicit optional type otherwise false
         */
        public boolean isImplicitType() {
            return genericTypeName.endsWith("!");
        }

        public void setImplicit(boolean isImplicit) {
//            this.isImplicit = isImplicit;
        }

        /**
         * Returns true if a value type is an reference/pointer type, i.e. ends with *.
         * @return True if reference/pointer type otherwise false
         */
        public boolean isReferenceType() {
            return genericTypeName.contains("*");
        }

        public void setReference(boolean isReference) {
//            this.isPointer = isReference;
        }

        public boolean isUserType() {
            return genericTypeName.matches("≤(.*)≥!?\\??\\*?");
        }

        public boolean isEnumType() {
            boolean result = isUserType();
            debug(true, "isEnumType isUserType = " + result);
            if (result) {
                SymbolInfo def = getSymbolInfo(genericTypeName);
                debug(true, "isEnumType getSymbolInfo = " + def);
                if (def == null) def = getTypeDefinition(genericTypeName);
                debug(true, "isEnumType getTypeDefinition = " + def);
                if (def != null && def.isEnumDef()) return true;
            }
            return false;
        }

        public boolean isClassType() {
            boolean result = isUserType();
            if (result) {
                SymbolInfo def = getSymbolInfo(genericTypeName);
                if (def == null) def = getTypeDefinition(genericTypeName);
                if (def != null && def.isClassDef()) return true;
            }
            return false;
        }

        public boolean isAuto() {
            return AUTO.equals(genericTypeName);
        }

        public boolean isVoid() {
            return VOID.equals(genericTypeName);
        }

        // Returns the referred type of a reference, optional or implicit optional
        public TypeData referredType() {
            String newGenericName = genericTypeName;
            newGenericName = newGenericName.replaceAll("[!\\?\\*]$", "");
            String newActualName = actualTypeName;
            newActualName = newActualName.replaceAll("[!\\?\\*]$", "");
            return new TypeData(null, actualTypeName, genericTypeName);
        }

        /**
         * Returns the type of subscripting a list, map or tuple.
         * @param type ParserRuleContext of the type of the subscripted subcomponent
         * @param which The subcomponent value type to get.  Starts with 1.
         * @return Value type of the subcomponent as a ParserRuleContext or null
         */
        private TypeData getSubtype(ParserRuleContext type, CodegenGenericLanguageVisitor visitor, int which) {
            precondition(type != null, "getSubtype() type can not be null!");
            precondition(which >= 1, "Subtype " + which + " not in " + type);
            ParserRuleContext subtype = type;
            if (type instanceof CodegenParser.AnyTypeContext) {
                CodegenParser.AnyTypeContext anytype = (CodegenParser.AnyTypeContext)type;
                if (anytype.scalarType() != null) subtype = anytype.scalarType();
                if (anytype.userType() != null) subtype = anytype.userType();
                if (anytype.listType() != null) subtype = anytype.listType();
                if (anytype.mapType() != null) subtype = anytype.mapType();
                if (anytype.tupleType() != null) subtype = anytype.tupleType();
            }

//            type.accept(visitor);
            int len = subtype.getChildCount() / 2;
            debug(true, "Num subtypes: " + len);
            if (subtype instanceof CodegenParser.ListTypeContext
               || subtype instanceof CodegenParser.MapTypeContext
               || subtype instanceof CodegenParser.TupleTypeContext) {
                precondition(which <= len, "Subtype " + which + " not in " + subtype.getClass().getSimpleName() + " " + subtype.getText());
                subtype = (ParserRuleContext)subtype.children.get(which * 2 - 1);
            }
            TypeData newSubtype = new TypeData(subtype, visitor);
            debug(true, "getSubtype(" + type.accept(visitor) + ", " + which + ") = " + newSubtype.getGenericTypeName());
            return newSubtype;
        }

        public TypeData getSubtype(int which) {
            if (isStringType()) return new TypeData("<char>");
            if (type == null)
                return getSubtypeFromString(genericTypeName, which);
            return getSubtype(type, visitor, which);
        }
        
        public int getSubtypeCount() {
            if (type == null)
                return getSubtypeCountFromString(genericTypeName);
            return type.children.size() / 2;
        }
    }

    /**
     *  This version of getSubtype only works for simple types
     */
    public static TypeData getSubtypeFromString(String type, int which) {
        Matcher m = listMatcher.matcher(type);
        if (m.find()) {
            return visitor.new TypeData(m.group(1));
        }
        m = mapMatcher.matcher(type);
        if (m.find()) {
            String[] parts = m.group(1).split(", *");
            assertion(which <= parts.length, "getSubtype() not enough parts for " + which);
            return visitor.new TypeData(parts[which - 1]);
        }
        m = tupleMatcher.matcher(type);
        if (m.find()) {
            String[] parts = m.group(1).split(", *");
            assertion(which <= parts.length, "getSubtype() not enough parts for " + which);
            return visitor.new TypeData(parts[which - 1]);
        }
        return visitor.new TypeData(type);
    }

    public static int getSubtypeCountFromString(String s) {
        String[] types = s.split("\\|");
        return types.length;
    }
}
