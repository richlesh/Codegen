package org.pureprogrammer;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.antlr.v4.runtime.ANTLRInputStream;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

public class MacrodefFileVisitor extends MacrodefBaseVisitor<Void> {
    public class MacroDef {
        public final String name;
        public final String returnType;
        public final String[] formalArgTypes;
        public final Map<String, String> macros;

        public MacroDef(String name, String[] formalArgTypes, String returnType, Map<String, String> macros) {
            this.name = name;
            this.formalArgTypes = formalArgTypes;
            this.returnType = returnType;
            this.macros = macros;
        }
        
        @Override
        public String toString() {
            StringBuilder result = new StringBuilder();
            result.append(name + "(");
            result.append(String.join(", ", formalArgTypes));
            result.append(") => " + returnType);
            return result.toString();
        }
    }

    private Map<String, MacroDef> macros = new HashMap<>();

    public MacroDef getMacro(String name) {
        return macros.get(name);
    }

    public void setMacro(String name, MacroDef def) {
        macros.put(name, def);
    }

    @Override public Void visitFile(MacrodefParser.FileContext ctx) { return visitChildren(ctx); }

    @Override public Void visitDefinition(MacrodefParser.DefinitionContext ctx) { return visitChildren(ctx); }

    @Override public Void visitBlankLine(MacrodefParser.BlankLineContext ctx) { return null; }

    // ID '(' argType? (',' (argType | '...'))* ')' '=>' returnType NL (MACROENTRY)+ ;
    private static String[] emptyArray = new String[0];
    // MACROENTRY:  ID ':' [ \t]* .*? [ \t]* NL ;
    private static Pattern macroRegex = Pattern.compile("([_a-zA-Z][_0-9a-zA-Z]*):[ \t]*(.*?)[ \t]*$");
    @Override public Void visitMacroDef(MacrodefParser.MacroDefContext ctx) {
        String name = ctx.ID().getText();
        String returnType = ctx.returnType().getText();
        List<String> formalArgs = new ArrayList<>();
        for (MacrodefParser.ArgTypeContext a : ctx.argType()) {
            formalArgs.add(a.getText());
        }
// System.err.println("Reading macro " + name + "...");
        Map<String, String> macros = new HashMap<>();
        for (TerminalNode me : ctx.MACROENTRY()) {
            Matcher m = macroRegex.matcher(me.getText());
            if (m.find()) {
                macros.put(m.group(1), m.group(2));
            }
        }
        MacroDef def = new MacroDef(name, formalArgs.toArray(emptyArray), returnType, macros);
        setMacro(name, def);
        return null;
    }

    // (SCALAR|LIST|MAP|...) ;
    @Override public Void visitArgType(MacrodefParser.ArgTypeContext ctx) { return null; }

    // (SCALAR|LIST|MAP|VOID) ;
    @Override public Void visitReturnType(MacrodefParser.ReturnTypeContext ctx) { return null; }
    
    public static MacrodefFileVisitor readFile(String sourceFile) throws Exception {
//System.out.println(System.getProperty("user.dir"));
        try {
        	InputStream is = new FileInputStream(sourceFile);
        	return readFile(is);
        }
        catch (Exception ex) {
//        	System.out.println("Couldn't read external macros file: " + sourceFile);
        }
    	InputStream is;
        String msg = "Couldn't read internal macros file: " + sourceFile;
		try {
			is = MacrodefFileVisitor.class.getClassLoader()
			        .getResourceAsStream(sourceFile);
		} catch (Exception e) {
//        	System.out.println(msg);
        	throw e;
		}
        if (is == null) {
//            System.out.println(msg);
            throw new IOException(msg);
        }
    	return readFile(is);
    }

    public static MacrodefFileVisitor readFile(InputStream is) throws Exception {
        ANTLRInputStream input = new ANTLRInputStream(is);
        MacrodefLexer lexer = new MacrodefLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        MacrodefParser parser = new MacrodefParser(tokens);
        ParseTree tree = parser.file();
        
        MacrodefFileVisitor visitor = new MacrodefFileVisitor();
        visitor.visit(tree);
        return visitor;
    }
    
    public void printFile() {
        for (Object name : macros.keySet().toArray()) {
            MacroDef md = getMacro((String)name);
            System.out.print(md.name + "(");
            System.out.print(String.join(", ", md.formalArgTypes));
            System.out.println(") => " + md.returnType);
            for (Object key : md.macros.keySet().toArray()) {
                System.out.println("\t" + key + ":\t" + md.macros.get(key));
            }
        }
    }
}

