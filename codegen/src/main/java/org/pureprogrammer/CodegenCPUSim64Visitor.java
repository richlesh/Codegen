package org.pureprogrammer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;

/**
 * Generates CPUSim64 assembly language from Codegen source files.
 *
 * Design: every expression visit returns assembly text that leaves its value in r0 (integers,
 * booleans, characters, string/list/map/object references) or f0 (doubles). Temporaries live on
 * the machine stack (push/pop), so all registers are scratch across any expression or call.
 * Functions use the CPUSim64 stack convention: arguments are pushed left to right (so the first
 * argument is at the highest address), the caller removes them, and the result is in r0 or f0.
 * The i-th of n arguments is at sf[3 + (n-1-i)]; locals are at sf[0], sf[-1], ...
 * Booleans are TRUE (-1) and FALSE (0). Strings are CPUSim64 UTF-8 strings (byte count word followed
 * by packed bytes). Lists are headers [size, capacity, data] on the heap.
 */
public class CodegenCPUSim64Visitor extends CodegenBaseVisitor<String> {

    // ------------------------------------------------------------------ types
    enum K { INT, BOOL, CHAR, DOUBLE, STRING, VOID, LIST, MAP, ENUM, CLASS, NIL, TUPLE }

    static final class Ty {
        final K k; final Ty a; final Ty b; final String name; final List<Ty> elems;
        Ty(K k, Ty a, Ty b, String name) { this(k, a, b, name, null); }
        Ty(K k, Ty a, Ty b, String name, List<Ty> elems) { this.k = k; this.a = a; this.b = b; this.name = name; this.elems = elems; }
        boolean isTuple() { return k == K.TUPLE; }
        boolean isD() { return k == K.DOUBLE; }
        boolean isStr() { return k == K.STRING; }
        boolean isList() { return k == K.LIST; }
        boolean isMap() { return k == K.MAP; }
        boolean isIntLike() { return k == K.INT || k == K.CHAR || k == K.BOOL || k == K.ENUM; }
        boolean isNum() { return k == K.INT || k == K.CHAR || k == K.DOUBLE; }
        boolean same(Ty o) {
            if (k != o.k) return false;
            if (k == K.LIST) return a.same(o.a);
            if (k == K.MAP) return a.same(o.a) && b.same(o.b);
            if (k == K.TUPLE) { if (elems.size() != o.elems.size()) return false; for (int i = 0; i < elems.size(); i++) if (!elems.get(i).same(o.elems.get(i))) return false; return true; }
            if (k == K.ENUM || k == K.CLASS) return name.equals(o.name);
            return true;
        }
        @Override public String toString() {
            switch (k) {
                case LIST: return "[" + a + "]";
                case MAP: return "{" + a + "|" + b + "}";
                case ENUM: case CLASS: return name;
                case TUPLE: return "tuple" + elems;
                default: return k.name().toLowerCase();
            }
        }
    }
    static final Ty T_INT = new Ty(K.INT, null, null, "int");
    static final Ty T_BOOL = new Ty(K.BOOL, null, null, "bool");
    static final Ty T_CHAR = new Ty(K.CHAR, null, null, "char");
    static final Ty T_DOUBLE = new Ty(K.DOUBLE, null, null, "double");
    static final Ty T_STRING = new Ty(K.STRING, null, null, "string");
    static final Ty T_VOID = new Ty(K.VOID, null, null, "void");
    static final Ty T_NIL = new Ty(K.NIL, null, null, "nil");
    static Ty listOf(Ty e) { return new Ty(K.LIST, e, null, null); }
    static Ty mapOf(Ty k, Ty v) { return new Ty(K.MAP, k, v, null); }

    // ------------------------------------------------------------------ symbols
    static final int LOCAL = 0, ARG = 1, GLOBAL = 2, CONST = 3, FIELD = 4;
    static final class ClassInfo {
        String name; ClassInfo parent; int nfields = 0;
        Map<String, Sym> fields = new LinkedHashMap<>(); Map<String, Fn> methods = new LinkedHashMap<>();
        List<Fn> vtable = new ArrayList<>(); List<Object[]> inits = new ArrayList<>(); // {Sym, Ty, ExprContext}
        List<Object[]> staticInits = new ArrayList<>();
    }
    private final Map<String, ClassInfo> classes = new LinkedHashMap<>();
    private ClassInfo curClass = null;
    static final class Sym {
        String name; Ty ty; int kind; int off; String label; boolean byRef; long value;
        String asm;       // the name the assembler source uses for a local variable or argument
        boolean reg;      // a register variable (#var / #fvar) rather than a stack variable (#svar)
        int seq = -1;     // the order in which the function declares its variables
        Sym(String name, Ty ty, int kind) { this.name = name; this.ty = ty; this.kind = kind; }
    }
    static final class Fn {
        String name, label; Ty ret = T_VOID; List<Ty> ptypes = new ArrayList<>();
        List<String> pnames = new ArrayList<>(); List<Boolean> inout = new ArrayList<>();
        String cls; boolean isStatic; int vidx = -1; boolean vararg;
    }
    static final class FnCtx {
        Fn fn; int nextSlot = 0; Deque<String[]> loops = new ArrayDeque<>(); // {breakLabel, continueLabel, tryDepth}
        Ty ret = T_VOID; String frameMarker; int thisOff = 0; List<Integer> tryRecs = new ArrayList<>();
        boolean allStack;                          // keep every variable on the stack (functions with try, the start-up code)
        Set<Integer> forceStack = new HashSet<>(); // variables (by declaration order) that must live on the stack
        Set<Integer> needStack = new LinkedHashSet<>(); // variables found to need an address, so a second pass keeps them on the stack
        int seq = 0;
        List<String> svars = new ArrayList<>();    // #svar name per stack slot (null for unnamed temporaries)
        List<String> ivars = new ArrayList<>();    // #var names, r28 downward
        List<String> fvars = new ArrayList<>();    // #fvar names, f31 downward
        Map<String, Sym> pool = new HashMap<>();   // storage already created, by assembler name, so sibling blocks share it
        Set<String> live = new HashSet<>();        // assembler names of the variables currently in scope
        Map<Integer, String> slotNames = new HashMap<>(); // frame offset -> #svar or parameter name
        List<Object> tmpLive = new ArrayList<>();  // temporaries (Sym) and try records (int[]) in use, innermost last
        List<int[]> tryFree = new ArrayList<>();   // try records no longer in use
    }
    /** How many register variables a function may have. The run-time routines use r0-r23 and f0-f13 freely. */
    static final int INT_REGS = 14, FLT_REGS = 18;
    /** Registers the run-time support routines may clobber: r17..r23 overlap the register variables. */
    static final int RT_CLOBBER_TOP = 23;

    // ------------------------------------------------------------------ state
    private final Map<ParseTree, Ty> types = new IdentityHashMap<>();
    private final Deque<Map<String, Sym>> scopes = new ArrayDeque<>();
    private final Map<String, Fn> funcs = new LinkedHashMap<>();
    private final Map<String, List<String>> enums = new LinkedHashMap<>();
    private final Map<String, Long> enumValues = new HashMap<>();
    private final Map<Long, String> dblLabels = new LinkedHashMap<>();
    private final StringBuilder funcText = new StringBuilder();
    private final StringBuilder globalDecls = new StringBuilder();
    private final StringBuilder globalInit = new StringBuilder();
    private final Set<String> runtime = new LinkedHashSet<>();
    private final Map<String, String> pragmas = new HashMap<>();
    private FnCtx cur = null;
    private int labelCounter = 0;
    private ParserRuleContext where = null;
    private String programName = "Program";
    private String sourceName = "";

    String newLabel(String p) { return "__" + p + (++labelCounter); }

    RuntimeException fail(String msg) {
        int line = where == null ? 0 : where.getStart().getLine();
        return new RuntimeException(sourceName + ":" + line + ": CPUSim64 code generation: " + msg);
    }
    void at(ParserRuleContext c) { where = c; }

    // ------------------------------------------------------------------ emit helpers
    static String ln(String s) { return "\t" + s + "\n"; }
    /** Uses a macro from system/*.def (string.def, system.def): they wrap the interrupts and set up the registers. */
    static String mac(String name, String... args) { return ln("#macro " + name + "(" + String.join(", ", args) + ")"); }
    /** A call of a library function from system/*.asm. */
    static String call(String name, String... args) { return ln("#call " + name + "(" + String.join(", ", args) + ")"); }
    /** Concatenates two strings (not in r3) into a new string in r0. */
    static String strcat(String a, String b) { return ln("move r3, 0") + mac("STRCAT", a, b); }
    /** The registers first, first+1, ... as a macro argument list. */
    static String[] regs(int first, int n) { String[] r = new String[n]; for (int k = 0; k < n; k++) r[k] = "r" + (first + k); return r; }
    static String lbl(String s) { return s + ":\n"; }

    static String ldi(String reg, long v) {
        if (v >= -(1L << 41) && v < (1L << 41)) return ln("move " + reg + ", " + v);
        return ln("load " + reg + ", " + bigConst(v));   // too big for an immediate: a data word
    }
    static final Map<Long, String> BIG = new LinkedHashMap<>();
    static String bigConst(long v) {
        String l = BIG.get(v);
        if (l == null) { l = "__k" + BIG.size(); BIG.put(v, l); }
        return l;
    }
    /** Loads a double. The assembler keeps the literal in the data for us; NaN and infinity have no literal. */
    String ldd(double d) {
        if (!Double.isNaN(d) && !Double.isInfinite(d)) return ln("load f0, " + d);
        long bits = Double.doubleToRawLongBits(d);
        String l = dblLabels.get(bits);
        if (l == null) { l = "__d" + dblLabels.size(); dblLabels.put(bits, l); }
        return ln("load f0, " + l);
    }
    /** A string literal for an operand: the assembler keeps the string in the data for us. */
    String strConst(String s) { return "\"" + asmEscape(s) + "\""; }
    String ldStr(String s) { return ln("move r0, " + strConst(s)); }
    static String push(Ty t) { return ln(t.isD() ? "push f0" : "push r0"); }
    static String ldMem(Ty t, String addr) { return ln("load " + (t.isD() ? "f0" : "r0") + ", " + addr); }
    static String stMem(Ty t, String addr) { return ln("store " + (t.isD() ? "f0" : "r0") + ", " + addr); }
    /** Calls a run-time routine. Those that return may use r17-r23, which can hold register variables: preserve them. */
    String rt(String name) {
        runtime.add(name);
        String call = ln("call __rt_" + name);
        int k = cur == null ? 0 : cur.ivars.size();
        boolean returns = !(name.equals("throw") || name.equals("oob") || name.equals("empty"));
        if (!returns || k < 29 - RT_CLOBBER_TOP) return call;
        String range = "r" + (29 - k) + ", r" + RT_CLOBBER_TOP;
        return ln("save " + range) + call + ln("restore " + range);
    }

    Ty ty(ParseTree n) {
        Ty t = types.get(n);
        if (t == null) throw fail("internal: untyped node " + n.getText());
        return t;
    }
    String r(ParseTree n, Ty t, String code) { types.put(n, t); return code; }

    // ------------------------------------------------------------------ source line comments
    private String[] sourceLines = new String[0];
    /** Generates a statement, preceded by a comment holding the source line it came from. */
    String stat(ParseTree s) {
        int mark = cur == null ? 0 : cur.tmpLive.size();
        String code = s.accept(this);
        releaseTemps(mark);
        if (code.isEmpty() || s instanceof CodegenParser.CommentStatContext || s instanceof CodegenParser.CommentBlockContext
                || s instanceof CodegenParser.ProgramContext
                || !(s instanceof ParserRuleContext)) return code;
        int line = ((ParserRuleContext) s).getStart().getLine();
        if (line < 1 || line > sourceLines.length) return code;
        String text = sourceLines[line - 1].strip();
        return text.isEmpty() ? code : ln("// " + text) + code;
    }
    @Override public String visitChildren(RuleNode node) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < node.getChildCount(); i++) {
            ParseTree c = node.getChild(i);
            b.append(c instanceof CodegenParser.StatContext ? stat(c) : c.accept(this));
        }
        return b.toString();
    }
    @Override protected String defaultResult() { return ""; }
    @Override protected String aggregateResult(String a, String b) { return a + b; }

    // ------------------------------------------------------------------ scopes
    void pushScope() { scopes.push(new HashMap<>()); }
    void popScope() {
        Map<String, Sym> m = scopes.pop();
        if (cur != null) for (Sym v : m.values()) if (v.kind == LOCAL && v.asm != null) cur.live.remove(v.asm.toLowerCase());
    }
    Sym lookup(String name) {
        for (Map<String, Sym> m : scopes) { Sym s = m.get(name); if (s != null) return s; }
        for (ClassInfo c = curClass; c != null; c = c.parent) { Sym f = c.fields.get(name); if (f != null) return f; }
        return null;
    }
    ClassInfo classOf(Ty t) {
        ClassInfo c = t.k == K.CLASS ? classes.get(t.name) : null;
        if (c == null) throw fail("member access on a value of type " + t);
        return c;
    }
    Sym findField(ClassInfo c, String name) {
        for (; c != null; c = c.parent) { Sym f = c.fields.get(name); if (f != null) return f; }
        throw fail("unknown member " + name);
    }
    Fn findMethod(ClassInfo c, String name) {
        for (; c != null; c = c.parent) { Fn f = c.methods.get(name); if (f != null) return f; }
        return null;
    }
    Sym declare(String name, Ty t) {
        if (scopes.size() == 1) {
            Sym s = new Sym(name, t, GLOBAL); s.label = "g_" + name;
            globalDecls.append("#global\t").append(s.label).append(": .dci 0\n");
            scopes.peek().put(name, s);
            return s;
        }
        Sym s = local("v_" + name, name, t);
        scopes.peek().put(name, s);
        return s;
    }
    /** A compiler-made variable (loop limit, list index, ...). It is released when the current scope ends. */
    Sym hidden(String base, Ty t) {
        Sym s = local("t_" + base, "$" + base, t);
        scopes.peek().put("$" + s.asm, s);
        return s;
    }
    /** Allocates a function variable: a register when one is free, otherwise a named stack slot. */
    Sym local(String base, String name, Ty t) { return local(base, name, t, false); }
    Sym local(String base, String name, Ty t, boolean stackOnly) {
        FnCtx c = cur;
        int seq = c.seq++;
        boolean wantReg = !stackOnly && !c.allStack && !c.forceStack.contains(seq);
        boolean room = t.isD() ? c.fvars.size() < FLT_REGS : c.ivars.size() < INT_REGS;
        boolean reg = wantReg && room;
        Sym s = new Sym(name, t, LOCAL);
        s.seq = seq;
        for (int n = 1; ; n++) {
            String cand = n == 1 ? base : base + "_" + n;
            String key = cand.toLowerCase();
            Sym p = c.pool.get(key);
            if (p == null) {
                s.asm = cand; s.reg = reg;
                if (reg) (t.isD() ? c.fvars : c.ivars).add(cand);
                else { s.off = -(c.nextSlot++); c.svars.add(cand); c.slotNames.put(s.off, cand); }
                c.pool.put(key, s);
                c.live.add(key);
                return s;
            }
            boolean sameClass = p.ty.isD() == t.isD();
            if (!c.live.contains(key) && p.kind == LOCAL && sameClass && (p.reg ? wantReg : (!wantReg || !room))) {   // free again: reuse the storage
                s.asm = p.asm; s.reg = p.reg; s.off = p.off;
                c.live.add(key);
                return s;
            }
        }
    }
    /**
     * A temporary that holds a value while other code runs: a register variable (#var or #fvar) when one is free,
     * otherwise a stack variable. It is released, and its storage reused, when the statement being generated ends.
     */
    Sym temp(Ty t) { Sym s = local("t_tmp", "$tmp", t); cur.tmpLive.add(s); return s; }
    /** Like temp(), but always on the stack, for a value whose address is needed. */
    Sym tempStack(Ty t) { Sym s = local("t_stk", "$stk", t, true); cur.tmpLive.add(s); return s; }
    /** Five consecutive stack slots for a try block's record; returns their frame offsets. */
    int[] tryBlock() {
        if (!cur.tryFree.isEmpty()) { int[] b = cur.tryFree.remove(cur.tryFree.size() - 1); cur.tmpLive.add(b); return b; }
        int id = cur.slotNames.size();
        String[] names = {"label", "sf", "sp", "prev", "msg"};
        int[] b = new int[5];
        for (int k = 0; k < 5; k++) {
            b[k] = -(cur.nextSlot++);
            String n = "t_try" + id + "_" + names[k];
            cur.svars.add(n); cur.slotNames.put(b[k], n);
        }
        cur.tmpLive.add(b);
        return b;
    }
    /** Releases the temporaries allocated since the mark. */
    void releaseTemps(int mark) {
        while (cur != null && cur.tmpLive.size() > mark) {
            Object o = cur.tmpLive.remove(cur.tmpLive.size() - 1);
            if (o instanceof Sym) cur.live.remove(((Sym) o).asm.toLowerCase()); else cur.tryFree.add((int[]) o);
        }
    }
    /** The operand for a frame slot: its #svar or parameter name. */
    String sfRef(int off) {
        String n = cur.slotNames.get(off);
        return n != null ? n : "sf[" + off + "]";
    }

    /** Memory operand for a variable's own storage (the word holding its value or, if byRef, its address). */
    String slot(Sym s) {
        switch (s.kind) {
            case GLOBAL: return s.label;
            default: return s.asm != null ? s.asm : sfRef(s.off);
        }
    }

    // ------------------------------------------------------------------ type parsing
    Ty scalarByName(String n) {
        switch (n) {
            case "bool": return T_BOOL;
            case "char": return T_CHAR;
            case "byte": case "short": case "int16": case "int": case "uint": case "int32":
            case "long": case "int64": case "codepoint_t": case "getbyte_t": return T_INT;
            case "double": case "float": return T_DOUBLE;
            case "string": case "char*": case "regex": return T_STRING;
            case "byte_buffer": return listOf(T_INT);
            case "ifilehandle": case "ofilehandle": case "ifilehandleBinary": case "ofilehandleBinary": case "filehandle": return T_INT;
            case "void": return T_VOID;
            default: throw fail("unsupported type <" + n + ">");
        }
    }
    Ty parseType(ParseTree c) {
        if (c instanceof CodegenParser.AnyTypeContext || c instanceof CodegenParser.ReturnTypeContext
                || c instanceof CodegenParser.ForeachTypeContext) {
            if (c.getChildCount() == 0) throw fail("bad type");
            String t = c.getChild(0).getText();
            if (t.equals("void")) return T_VOID;
            if (t.equals("auto")) return null;
            return parseType(c.getChild(0));
        }
        if (c instanceof CodegenParser.ScalarTypeContext) return scalarByName(((CodegenParser.ScalarTypeContext) c).id().getText());
        if (c instanceof CodegenParser.ListTypeContext) return listOf(parseType(((CodegenParser.ListTypeContext) c).anyType()));
        if (c instanceof CodegenParser.MapTypeContext) {
            CodegenParser.MapTypeContext m = (CodegenParser.MapTypeContext) c;
            return mapOf(parseType(m.scalarType()), parseType(m.anyType()));
        }
        if (c instanceof CodegenParser.TupleTypeContext) {
            List<Ty> es = new ArrayList<>();
            for (CodegenParser.AnyTypeContext a : ((CodegenParser.TupleTypeContext) c).anyType()) es.add(parseType(a));
            return new Ty(K.TUPLE, null, null, null, es);
        }
        if (c instanceof CodegenParser.UserTypeContext) {
            String n = ((CodegenParser.UserTypeContext) c).existingID().getText();
            return userType(n);
        }
        throw fail("unsupported type " + c.getText());
    }
    Ty userType(String n) {
        if (enums.containsKey(n)) return new Ty(K.ENUM, null, null, n);
        return new Ty(K.CLASS, null, null, n);
    }

    // ------------------------------------------------------------------ pre-pass
    void collect(List<CodegenParser.StatContext> stats) {
        for (CodegenParser.StatContext s : stats) {
            if (s instanceof CodegenParser.ProgramContext) {
                programName = ((CodegenParser.ProgramContext) s).ID().getText();
                collect(((CodegenParser.ProgramContext) s).stat());
            } else if (s instanceof CodegenParser.PragmaContext) {
                CodegenParser.PragmaContext p = (CodegenParser.PragmaContext) s;
                pragmas.put(p.name.getText(), p.value == null ? "1" : p.value.getText());
            } else if (s instanceof CodegenParser.EnumDefContext) {
                registerEnum(((CodegenParser.EnumDefContext) s).sharedEnumDef());
            }
        }
        for (CodegenParser.StatContext s : stats) {
            if (s instanceof CodegenParser.ProgramContext) {
                // already handled above (functions registered after enums so types resolve)
                registerFunctions(((CodegenParser.ProgramContext) s).stat());
            }
        }
        for (CodegenParser.StatContext s : stats)
            if (s instanceof CodegenParser.ClassDefContext) registerClass(((CodegenParser.ClassDefContext) s).sharedClassDef());
        registerFunctions(stats);
    }
    void registerClass(CodegenParser.SharedClassDefContext d) {
        at(d);
        ClassInfo ci = new ClassInfo();
        ci.name = d.newID().getText();
        if (d.extendsClause() != null) {
            ci.parent = classes.get(d.extendsClause().existingID().getText());
            if (ci.parent == null) throw fail("unknown base class " + d.extendsClause().existingID().getText());
            ci.nfields = ci.parent.nfields;
            ci.vtable.addAll(ci.parent.vtable);
        }
        classes.put(ci.name, ci);
        Ty self = new Ty(K.CLASS, null, null, ci.name);
        for (CodegenParser.ClassMemberContext m : d.classMember()) {
            if (m instanceof CodegenParser.ClassScalarDeclStatContext) {
                CodegenParser.ScalarDeclContext sd = ((CodegenParser.ClassScalarDeclStatContext) m).scalarDecl();
                Ty t = parseType(sd.scalarType());
                for (CodegenParser.ScalarInitContext si : sd.scalarInit()) addField(ci, si.newID().getText(), t, sd.isStatic != null, si.expr());
            } else if (m instanceof CodegenParser.ClassUserTypeDeclStatContext) {
                CodegenParser.UserTypeDeclContext ud = ((CodegenParser.ClassUserTypeDeclStatContext) m).userTypeDecl();
                Ty t = parseType(ud.userType());
                for (CodegenParser.ScalarInitContext si : ud.scalarInit()) addField(ci, si.newID().getText(), t, ud.isStatic != null, si.expr());
            } else if (m instanceof CodegenParser.ClassListDeclStatContext) {
                CodegenParser.ListDeclContext ld = ((CodegenParser.ClassListDeclStatContext) m).listDecl();
                if (ld.exprList() != null) throw fail("list initializers in class members are not supported");
                addField(ci, ld.newID().getText(), parseType(ld.listType()), ld.isStatic != null, null);
            } else if (m instanceof CodegenParser.ClassListDecl2StatContext) {
                CodegenParser.ListDecl2Context ld = ((CodegenParser.ClassListDecl2StatContext) m).listDecl2();
                addField(ci, ld.newID().getText(), parseType(ld.listType()), ld.isStatic != null, ld.expr());
            } else if (m instanceof CodegenParser.ClassMapDeclStatContext) {
                CodegenParser.MapDeclContext md = ((CodegenParser.ClassMapDeclStatContext) m).mapDecl();
                if (md.mapExprList() != null) throw fail("map initializers in class members are not supported");
                addField(ci, md.newID().getText(), parseType(md.mapType()), md.isStatic != null, null);
            } else if (m instanceof CodegenParser.ClassMapDecl2StatContext) {
                CodegenParser.MapDecl2Context md = ((CodegenParser.ClassMapDecl2StatContext) m).mapDecl2();
                addField(ci, md.newID().getText(), parseType(md.mapType()), md.isStatic != null, md.expr());
            } else if (m instanceof CodegenParser.ClassListDecl3StatContext || m instanceof CodegenParser.ClassTupleDeclStatContext) {
                throw fail("this kind of class member is not supported");
            } else if (m instanceof CodegenParser.ClassFunctionDefContext) {
                CodegenParser.SharedFunctionDefContext fd = ((CodegenParser.ClassFunctionDefContext) m).sharedFunctionDef();
                Fn f = new Fn();
                f.name = fd.newID().getText(); f.cls = ci.name; f.label = "m_" + ci.name + "_" + f.name;
                f.isStatic = fd.isStatic != null;
                f.ret = parseType(fd.returnType());
                if (!f.isStatic) { f.ptypes.add(self); f.pnames.add("this"); f.inout.add(false); }
                for (CodegenParser.ArgDeclClauseContext a : fd.argDeclList().argDeclClause()) {
                    f.ptypes.add(parseType(a.anyType())); f.pnames.add(a.newID().getText()); f.inout.add(a.isInOut != null);
                }
                if (!f.isStatic && !f.name.equals("__INIT")) {
                    Fn inherited = ci.parent == null ? null : findMethod(ci.parent, f.name);
                    if (inherited != null && inherited.vidx >= 0) { f.vidx = inherited.vidx; ci.vtable.set(f.vidx, f); }
                    else { f.vidx = ci.vtable.size(); ci.vtable.add(f); }
                }
                ci.methods.put(f.name, f);
            }
        }
    }
    void addField(ClassInfo ci, String name, Ty t, boolean isStatic, CodegenParser.ExprContext init) {
        Sym s;
        if (isStatic) {
            s = new Sym(name, t, GLOBAL); s.label = "g_" + ci.name + "_" + name;
            globalDecls.append("#global\t").append(s.label).append(": .dci 0\n");
            ci.staticInits.add(new Object[]{s, t, init});
        } else {
            s = new Sym(name, t, FIELD); s.off = 1 + ci.nfields++;
            ci.inits.add(new Object[]{s, t, init});
        }
        ci.fields.put(name, s);
    }
    void registerFunctions(List<CodegenParser.StatContext> stats) {
        for (CodegenParser.StatContext s : stats) {
            if (s instanceof CodegenParser.FunctionDefContext) {
                at(s);
                CodegenParser.SharedFunctionDefContext d = ((CodegenParser.FunctionDefContext) s).sharedFunctionDef();
                String name = d.newID().getText();
                if (funcs.containsKey(name)) continue;
                Fn f = new Fn();
                f.name = name; f.label = "f_" + name;
                f.ret = parseType(d.returnType());
                for (CodegenParser.ArgDeclClauseContext a : d.argDeclList().argDeclClause()) {
                    f.ptypes.add(parseType(a.anyType()));
                    f.pnames.add(a.newID().getText());
                    f.inout.add(a.isInOut != null);
                }
                if (d.argDeclList().vararg != null) {
                    f.vararg = true; f.ptypes.add(listOf(T_STRING)); f.pnames.add("varargs"); f.inout.add(false);
                }
                funcs.put(name, f);
            }
        }
    }
    void registerEnum(CodegenParser.SharedEnumDefContext d) {
        String name = d.newID().getText();
        List<String> names = new ArrayList<>();
        long next = 0;
        for (CodegenParser.ScalarInitContext si : d.scalarInit()) {
            if (si.expr() != null) next = parseIntLiteral(si.expr().getText());
            names.add(si.newID().getText());
            enumValues.put(name + "::" + si.newID().getText(), next);
            next++;
        }
        enums.put(name, names);
    }
    long parseIntLiteral(String t) {
        t = t.replace(",", "");
        if (t.endsWith("L")) t = t.substring(0, t.length() - 1);
        try {
            if (t.startsWith("0x") || t.startsWith("0X")) return Long.parseUnsignedLong(t.substring(2), 16);
            if (t.startsWith("-0x") || t.startsWith("-0X")) return -Long.parseUnsignedLong(t.substring(3), 16);
            return Long.parseLong(t);
        } catch (NumberFormatException e) { throw fail("bad integer constant " + t); }
    }

    // ------------------------------------------------------------------ top level
    @Override public String visitFile(CodegenParser.FileContext ctx) {
        at(ctx);
        pushScope();
        collect(ctx.stat());
        for (Map.Entry<String, Long> e : enumValues.entrySet()) {
            Sym s = new Sym(e.getKey(), userType(e.getKey().substring(0, e.getKey().indexOf("::"))), CONST);
            s.value = e.getValue();
            scopes.peek().put(e.getKey(), s);
        }
        FnCtx g = new FnCtx(); g.fn = new Fn(); g.allStack = true; cur = g;
        String init = visitChildren(ctx);
        // The start-up function exists only if there is something for it to do.
        boolean hasCode = false;
        for (String l : init.split("\n")) if (!l.isBlank() && !l.strip().startsWith("//")) hasCode = true;
        if (!hasCode && g.svars.isEmpty()) init = "";     // only comments: there is nothing for __ginit to do
        String initFn = init.isEmpty() ? "" : "#def_func\t__ginit()\n" + variableDecls(g) + init + "#end_func\n\n";
        cur = null;
        return assemble(initFn);
    }

    String assemble(String initFn) {
        StringBuilder o = new StringBuilder();
        o.append("// Generated by CodegenCPUSim64Visitor from ").append(sourceName).append("\n");
        o.append(fileComments);
        o.append("#include <system/io.asm>\n#include <system/string.asm>\n#include <system/system.asm>\n#include <system/math.asm>\n\n");
        if (!initFn.isEmpty()) o.append(ln("call __ginit"));
        o.append(ln("call __main")).append(ln("move r0, 0")).append(ln("#call exit(r0)")).append("\n");
        o.append(peephole(initFn, List.of(), List.of()));
        o.append(funcText);
        o.append(runtimeText());
        o.append("\n");
        for (Map.Entry<Long, String> e : BIG.entrySet())
            o.append(e.getValue()).append(": .dci 0x").append(Long.toHexString(e.getKey())).append("\n");
        BIG.clear();
        for (Map.Entry<Long, String> e : dblLabels.entrySet()) {
            o.append(e.getValue()).append(": .dci 0x").append(Long.toHexString(e.getKey())).append("\n");   // NaN or infinity
        }
        o.append(globalDecls);
        // The data structure libraries are included only if the program uses them.
        String adt = "";
        if (o.indexOf("hashMap") >= 0) adt += "#include <adt/hashmap.asm>\n";
        else if (Pattern.compile("[Vv]ector").matcher(o).find()) adt += "#include <adt/vector.asm>\n";
        if (!adt.isEmpty()) { int at = o.indexOf("#include <system/math.asm>\n") + "#include <system/math.asm>\n".length(); o.insert(at, adt); }
        // The exception state is declared only if something in the program uses it.
        if (o.indexOf("g_exc_top") >= 0) o.append("#global\tg_exc_top: .dci 0\n");
        if (o.indexOf("g_exc_type") >= 0) o.append("#global\tg_exc_type: .dci 0\n");
        return o.toString();
    }
    /** A pattern for consecutive instructions at the same indentation; group 1 is the indentation. */
    static Pattern lines(String... l) { return Pattern.compile("(?m)^(\\t+)" + String.join("\\n\\1", l) + "\\n"); }
    /** move acc, a; op acc, b; op acc, c; move n, acc  becomes  op n, a, b; op n, c  (c must not be n). */
    static String chain(String code, String acc, String v, String right) {
        Pattern p = lines("move " + acc + ", (" + v + ")", "((?:(?:add|sub|mult|div) " + acc + ", " + right + "\\n\\1)+)move (" + v + "), " + acc);
        java.util.regex.Matcher m = p.matcher(code);
        StringBuilder out = new StringBuilder();
        int last = 0;
        while (m.find()) {
            out.append(code, last, m.start());
            last = m.end();
            String ind = m.group(1), n = m.group(4);
            String[] ops = m.group(3).strip().split("\\s*\\n\\s*");
            boolean ok = true;
            for (int k = 1; k < ops.length; k++) if (ops[k].substring(ops[k].lastIndexOf(' ') + 1).equals(n)) ok = false;
            if (!ok) { out.append(m.group()); continue; }
            for (int k = 0; k < ops.length; k++) {
                String[] w = ops[k].strip().split("[ ,]+");        // op acc b
                out.append(ind).append(w[0]).append(' ').append(n).append(", ").append(k == 0 ? m.group(2) + ", " : "").append(w[2]).append('\n');
            }
        }
        out.append(code.substring(last));
        // the same when the chain starts with a three-operand instruction: op acc, a, b; op acc, c; move n, acc
        Pattern p3 = lines("(add|sub|mult|div) " + acc + ", (" + v + "|-?\\d+), (" + v + "|-?\\d+)", "((?:(?:add|sub|mult|div) " + acc + ", " + right + "\\n\\1)+)move (" + v + "), " + acc);
        m = p3.matcher(out.toString());
        StringBuilder out2 = new StringBuilder();
        String text = out.toString();
        last = 0;
        while (m.find()) {
            out2.append(text, last, m.start());
            last = m.end();
            String ind = m.group(1), n = m.group(6);
            String[] ops = m.group(5).strip().split("\\s*\\n\\s*");
            boolean ok = true;
            for (String o : ops) if (o.substring(o.lastIndexOf(' ') + 1).equals(n)) ok = false;
            if (!ok) { out2.append(m.group()); continue; }
            out2.append(ind).append(m.group(2)).append(' ').append(n).append(", ").append(m.group(3)).append(", ").append(m.group(4)).append('\n');
            for (String o : ops) {
                String[] w = o.strip().split("[ ,]+");
                out2.append(ind).append(w[0]).append(' ').append(n).append(", ").append(w[2]).append('\n');
            }
        }
        return out2.append(text.substring(last)).toString();
    }
    /** Small clean-ups of the generated code, using instructions the assembler offers for what the generator wrote. */
    static String peephole(String code, Collection<String> ivars, Collection<String> fvars) {
        // the names of the integer and the floating point register variables: "move f0, v_n" converts when v_n is an int
        String iv = ivars.isEmpty() ? "(?!)" : "(?:" + String.join("|", ivars) + ")", fv = fvars.isEmpty() ? "(?!)" : "(?:" + String.join("|", fvars) + ")";
        code = lines("move r0, (\\S+)", "#macro FMT_DEC\\(r0\\)").matcher(code).replaceAll("$1#macro FMT_DEC($2)\n");
        // r = a op b on register variables or literals is one three-operand instruction. (A literal first operand is
        // used for add and mult only: the simulators compute a - 10 for "sub rd, 10, a", not 10 - a.)
        String vl = "(?:" + iv + "|-?\\d+)";
        for (String acc : new String[]{"r0", "f0"}) {
            String one = acc.equals("r0") ? "r1" : "f1";
            String v = acc.equals("r0") ? iv : fv;
            String right = acc.equals("r0") ? vl : fv;
            code = chain(code, acc, v, right);
            code = lines("move " + acc + ", (" + v + ")", "move " + one + ", (" + v + ")", "(add|sub|mult|div) " + acc + ", " + one, "move (" + v + "), " + acc)
                .matcher(code).replaceAll("$1$4 $5, $2, $3\n");
        }
        code = lines("move r0, (-?\\d+)", "(add|mult) r0, (" + iv + ")", "move (" + iv + "), r0").matcher(code).replaceAll("$1$3 $5, $2, $4\n");
        code = lines("move r0, (" + iv + ")", "move r1, (" + vl + ")", "div r2, r3, r0, r1", "move (" + iv + "), r3")
            .matcher(code).replaceAll("$1div r2, $4, $2, $3\n");
        // the same for a value that is not stored in a variable: move acc, a; op acc, b  is  op acc, a, b
        code = lines("move r0, (" + iv + ")", "(add|sub|mult|div) r0, (" + vl + ")").matcher(code).replaceAll("$1$3 r0, $2, $4\n");
        code = lines("move f0, (" + fv + ")", "(add|sub|mult|div) f0, (" + fv + ")").matcher(code).replaceAll("$1$3 f0, $2, $4\n");
        code = code.replaceAll("(?m)^(\\t+)(add|sub|mult|div) (\\w+), \\3, ([^,\\n]+)$", "$1$2 $3, $4");   // x = x op y
        code = code.replaceAll("(?m)^(\\t+)(add|mult) (\\w+), ([^,\\n]+), \\3$", "$1$2 $3, $4");       // x = y op x, for + and *
        // a value moved into r0 only to be printed is printed from where it is
        return lines("move r0, (\"(?:[^\"\\\\]|\\\\.)*\"|[A-Za-z_][A-Za-z0-9_]*|-?\\d+)", "#call (puts|put_dec|putc)\\(r0\\)")
            .matcher(code).replaceAll("$1#call $3($2)\n");
    }
    static String asmEscape(String s) {
        StringBuilder b = new StringBuilder();
        s.codePoints().forEach(cp -> {
            if (cp < 32 || cp == '"' || cp == '\\' || cp == 127) b.append("\\u{").append(Integer.toHexString(cp)).append("}");
            else b.appendCodePoint(cp);
        });
        return b.toString();
    }

    /** Comments written just before a function, class or main block; emitted ahead of the generated code for it. */
    private final StringBuilder pendingComments = new StringBuilder();

    String flushComments() {
        String c = pendingComments.toString();
        pendingComments.setLength(0);
        return c;
    }
    /** The next statement after this one, skipping blank lines, pragmas and other comments (null if none). */
    static ParseTree nextStatement(ParserRuleContext stat) {
        ParserRuleContext parent = stat.getParent();
        if (parent == null) return null;
        int i = parent.children.indexOf(stat);
        for (i++; i < parent.getChildCount(); i++) {
            ParseTree n = parent.getChild(i);
            if (n instanceof CodegenParser.BlankLineContext || n instanceof CodegenParser.CommentStatContext
                    || n instanceof CodegenParser.CommentBlockContext || n instanceof CodegenParser.ClassCommentBlockContext
                    || n instanceof CodegenParser.ClassCommentStatContext || n instanceof CodegenParser.PragmaContext
                    || !(n instanceof ParserRuleContext)) continue;
            return n;
        }
        return null;
    }
    /** Comments written ahead of BeginProgram: they go at the top of the file. */
    private final StringBuilder fileComments = new StringBuilder();

    /** Emits comment lines: inline (indented) in code, or held for the definition that follows them. */
    String comment(ParserRuleContext stat, List<String> lines) {
        StringBuilder b = new StringBuilder();
        ParseTree next = nextStatement((ParserRuleContext) stat.getParent());
        boolean global = cur == null || cur.fn.name == null;
        boolean toFile = global && next instanceof CodegenParser.ProgramContext;
        boolean hold = global && (next instanceof CodegenParser.FunctionDefContext || next instanceof CodegenParser.ClassFunctionDefContext
                || next instanceof CodegenParser.ClassDefContext || next instanceof CodegenParser.MainBlockContext);
        for (String l : lines) {
            String t = l.stripTrailing();
            String text = t.isEmpty() ? "//" : "// " + t;
            b.append(hold || toFile ? text + "\n" : ln(text));
        }
        if (toFile) { fileComments.append(b); return ""; }
        if (hold) { pendingComments.append(b); return ""; }
        return b.toString();
    }
    @Override public String visitSharedCommentStat(CodegenParser.SharedCommentStatContext ctx) {
        at(ctx);
        String t = ctx.COMMENT().getText();
        t = t.substring("Comment:".length());
        if (t.startsWith(" ")) t = t.substring(1);
        return comment(ctx, Collections.singletonList(t.stripTrailing()));
    }
    @Override public String visitSharedCommentBlock(CodegenParser.SharedCommentBlockContext ctx) {
        at(ctx);
        String[] lines = ctx.BLOCKCOMMENT().getText().split("\\r?\\n");
        List<String> body = new ArrayList<>();
        for (int i = 1; i < lines.length - 1; i++) body.add(lines[i].strip());
        return comment(ctx, body);
    }
    @Override public String visitBlankLine(CodegenParser.BlankLineContext ctx) { return ""; }
    @Override public String visitPragma(CodegenParser.PragmaContext ctx) { return ""; }
    @Override public String visitSharedEnumDef(CodegenParser.SharedEnumDefContext ctx) { return ""; }
    @Override public String visitStatementPassthrough(CodegenParser.StatementPassthroughContext ctx) {
        at(ctx);
        String t = ctx.PASSTHROUGH().getText();
        t = t.substring(3, t.length() - 3);
        StringBuilder b = new StringBuilder();
        for (String l : t.split("\n")) if (!l.trim().isEmpty()) b.append(ln(l.trim()));
        return b.toString();
    }
    @Override public String visitDebug(CodegenParser.DebugContext ctx) { return ""; }

    @Override public String visitProgram(CodegenParser.ProgramContext ctx) {
        at(ctx);
        return visitChildren(ctx);
    }

    /**
     * The result of a function whose code runs off its end without a Return: 0 in r0 for a function that returns an
     * integer, string, list or object. Nothing when the code ends with a return, or for a void or double function.
     */
    static String fallThroughResult(String code, Ty ret) {
        String t = code.stripTrailing();
        String lastLine = t.substring(t.lastIndexOf('\n') + 1).strip();
        if (lastLine.startsWith("#return") || lastLine.startsWith("#freturn")) return "";
        if (ret == null || ret.k == K.VOID || ret.isD()) return "";
        return ln("move r0, 0");
    }
    /** The #svar, #var and #fvar lines that declare a function's variables. */
    static String variableDecls(FnCtx c) {
        StringBuilder b = new StringBuilder();
        if (!c.svars.isEmpty()) {
            List<String> names = new ArrayList<>();
            for (int k = 0; k < c.svars.size(); k++) names.add(c.svars.get(k));
            b.append(ln("#svar\t" + String.join(", ", names)));
        }
        if (!c.ivars.isEmpty()) b.append(ln("#var\t" + String.join(", ", c.ivars)));
        if (!c.fvars.isEmpty()) b.append(ln("#fvar\t" + String.join(", ", c.fvars)));
        return b.toString();
    }
    /** True if the parse tree contains a try/catch: such a function keeps its variables on the stack. */
    static boolean containsTry(ParseTree n) {
        if (n instanceof CodegenParser.TryCatchContext) return true;
        for (int i = 0; i < n.getChildCount(); i++) if (containsTry(n.getChild(i))) return true;
        return false;
    }
    /**
     * Generates one function as a #def_func block. The body is generated first, because the #svar, #var and #fvar
     * lines at the top depend on which variables it turned out to need. A register variable whose address is needed
     * (an in/out argument, say) is moved to the stack and the function is generated again.
     */
    String function(String label, Fn f, ParseTree tree, java.util.function.Supplier<String> gen) {
        Set<Integer> force = new HashSet<>();
        FnCtx saved = cur;
        for (int pass = 0; ; pass++) {
            FnCtx c = new FnCtx(); c.fn = f; c.ret = f.ret; c.allStack = tree != null && containsTry(tree); c.forceStack = force;
            cur = c;
            pushScope();
            StringBuilder params = new StringBuilder(), prologue = new StringBuilder();
            Sym[] argSyms = new Sym[f.ptypes.size()];
            int n = f.ptypes.size();
            for (int i = n - 1; i >= 0; i--) {   // the first listed parameter is the one nearest the frame, sf[3]
                Sym a = new Sym(f.pnames.get(i), f.ptypes.get(i), ARG);
                a.off = 3 + (n - 1 - i); a.byRef = f.inout.get(i);
                a.asm = "p_" + f.pnames.get(i);   // the argument as it was passed, on the stack
                argSyms[i] = a;
                if (c.pool.containsKey(a.asm.toLowerCase())) a.asm += "_" + i;
                c.pool.put(a.asm.toLowerCase(), a); c.live.add(a.asm.toLowerCase());
                if (a.name.equals("this") && i == 0 && f.cls != null && !f.isStatic) c.thisOff = a.off;
                scopes.peek().put(a.name, a);
                c.slotNames.put(a.off, a.asm);
                if (params.length() > 0) params.append(", ");
                params.append(a.asm);
            }
            // An argument that is passed by value is copied into a register variable, which the code then uses.
            for (int i = 0; i < n; i++) {
                Sym a = argSyms[i];
                boolean isThis = a.name.equals("this") && i == 0 && f.cls != null && !f.isStatic;
                if (a.byRef || isThis) continue;
                Ty pt = f.ptypes.get(i);
                boolean room = pt.isD() ? c.fvars.size() < FLT_REGS : c.ivars.size() < INT_REGS;
                if (!c.allStack && !c.forceStack.contains(c.seq) && room) {
                    Sym r = local("v_" + a.name, a.name, pt);
                    scopes.peek().put(a.name, r);
                    prologue.append(ln("load " + r.asm + ", " + a.asm));
                } else c.seq++;
            }
            String body;
            try { body = gen.get(); } finally { popScope(); cur = saved; }
            if (!c.needStack.isEmpty() && !force.containsAll(c.needStack)) { force = new HashSet<>(force); force.addAll(c.needStack); continue; }
            StringBuilder o = new StringBuilder(flushComments());
            o.append("#def_func\t").append(label).append("(").append(params).append(")\n");
            String code = peephole(prologue + body, c.ivars, c.fvars);
            o.append(variableDecls(c)).append(code).append(fallThroughResult(code, f.ret)).append("#end_func\n\n");
            funcText.append(o);
            return "";
        }
    }

    @Override public String visitMainBlock(CodegenParser.MainBlockContext ctx) {
        at(ctx);
        Fn f = new Fn(); f.name = "main"; f.label = "__main";
        return function("__main", f, ctx, () -> {
            StringBuilder body = new StringBuilder();
            for (CodegenParser.StatContext s : ctx.stat()) body.append(stat(s));
            return body.toString();
        });
    }

    @Override public String visitSharedFunctionDef(CodegenParser.SharedFunctionDefContext ctx) {
        at(ctx);
        Fn f = curClass != null ? curClass.methods.get(ctx.newID().getText()) : funcs.get(ctx.newID().getText());
        return function(f.label, f, ctx, () -> {
            StringBuilder body = new StringBuilder();
            for (CodegenParser.StatContext s : ctx.stat()) body.append(stat(s));
            return body.toString();
        });
    }

    @Override public String visitBlock(CodegenParser.BlockContext ctx) {
        at(ctx);
        pushScope();
        StringBuilder b = new StringBuilder();
        for (CodegenParser.StatContext s : ctx.stat()) b.append(stat(s));
        popScope();
        return b.toString();
    }

    // ------------------------------------------------------------------ classes
    @Override public String visitSharedClassDef(CodegenParser.SharedClassDefContext ctx) {
        at(ctx);
        ClassInfo ci = classes.get(ctx.newID().getText());
        ClassInfo saved = curClass;
        curClass = ci;
        StringBuilder init = new StringBuilder();
        for (Object[] in : ci.staticInits) {
            Sym f = (Sym) in[0]; Ty ft = (Ty) in[1]; CodegenParser.ExprContext e = (CodegenParser.ExprContext) in[2];
            String v = e != null ? gen(e, ft) : defaultValue(ft);
            init.append(v).append(stMem(ft, f.label));
        }
        for (CodegenParser.ClassMemberContext m : ctx.classMember())
            if (m instanceof CodegenParser.ClassFunctionDefContext || m instanceof CodegenParser.ClassCommentBlockContext
                    || m instanceof CodegenParser.ClassCommentStatContext) m.accept(this);
        funcText.append(flushComments());
        curClass = saved;
        int n = Math.max(1, ci.vtable.size());
        globalDecls.append("#global\tvt_").append(ci.name).append(": .dca ").append(n).append("\n");
        init.append(ln("move r1, vt_" + ci.name));
        for (int k = 0; k < ci.vtable.size(); k++) init.append(ln("move r0, " + ci.vtable.get(k).label)).append(ln("store r0, r1[" + (k + 1) + "]"));
        return init.toString();
    }

    // ------------------------------------------------------------------ conversions
    String coerce(Ty from, Ty to) {
        if (to == null || from == null) return "";
        if (to.isD() && !from.isD()) return ln("move f0, r0");
        if (!to.isD() && from.isD() && to.isIntLike()) return ln("move r0, f0");
        return "";
    }
    /** The code followed by the conversion of its result; an int register variable is converted as it is moved. */
    String coerceTo(String code, Ty from, Ty to) {
        String c = coerce(from, to);
        if (c.equals("\tmove f0, r0\n")) {
            int cut = code.lastIndexOf('\n', code.length() - 2) + 1;
            java.util.regex.Matcher m = Pattern.compile("\tmove r0, ([vt]_\\w+)\n").matcher(code.substring(cut));
            if (m.matches() && isRegVar(m.group(1))) return code.substring(0, cut) + ln("move f0, " + m.group(1));
        }
        return code + c;
    }
    /** Evaluates an expression and converts it to the wanted type. */
    String gen(CodegenParser.ExprContext e, Ty want) {
        return coerceTo(e.accept(this), ty(e), want);
    }
    /** Converts the value in r0/f0 of type t to a string in r0. */
    String toStr(Ty t) {
        switch (t.k) {
            case STRING: return "";
            case INT: case ENUM: return mac("FMT_DEC", "r0");
            case CHAR: return ln("move r1, r0") + rt("cp2s");
            case BOOL: return rt("bool2s");
            case DOUBLE: return ln("move f1, f0") + rt("dtos");
            default: throw fail("cannot convert " + t + " to a string");
        }
    }
    String printValue(Ty t) {
        if (t.k == K.INT || t.k == K.ENUM) return ln("#call put_dec(r0)");
        if (t.k == K.CHAR) return ln("#call putc(r0)");
        return toStr(t) + ln("#call puts(r0)");
    }
    String defaultValue(Ty t) {
        switch (t.k) {
            case STRING: return ldStr("");
            case LIST: return call("newVector", "4");
            case MAP: return call("newHashMap", "4", t.a.isStr() ? "TRUE" : "FALSE");
            default: return ln("move r0, 0");
        }
    }

    // ------------------------------------------------------------------ variables
    String loadVar(Sym s) {
        if (s.kind == CONST) return ldi("r0", s.value);
        if (s.kind == FIELD) return ln("load r1, " + sfRef(cur.thisOff)) + ldMem(s.ty, "r1[" + s.off + "]");
        if (s.byRef) return ln("load r1, " + slot(s)) + ldMem(s.ty, "r1[0]");
        if (s.reg) return ln("move " + (s.ty.isD() ? "f0" : "r0") + ", " + s.asm);
        return ldMem(s.ty, slot(s));
    }
    String storeVar(Sym s) {
        if (s.kind == FIELD) return ln("load r1, " + sfRef(cur.thisOff)) + stMem(s.ty, "r1[" + s.off + "]");
        if (s.byRef) return ln("load r1, " + slot(s)) + stMem(s.ty, "r1[0]");
        if (s.reg) return ln("move " + s.asm + ", " + (s.ty.isD() ? "f0" : "r0"));
        return stMem(s.ty, slot(s));
    }
    /**
     * Stores the value computed by code into a variable. When the last instruction of the code loads or moves the
     * value into r0/f0 (a literal, a string, another variable, a list element) and the variable is a register
     * variable, that instruction loads it straight into the variable.
     */
    String assign(String code, Sym s) {
        if (s.reg && s.kind == LOCAL && !s.byRef) {
            String acc = s.ty.isD() ? "f0" : "r0";
            int cut = code.lastIndexOf('\n', code.length() - 2) + 1;       // start of the last instruction
            java.util.regex.Matcher m = Pattern.compile("\t(load|move) " + acc + ", (.+)\n").matcher(code.substring(cut));
            if (m.matches() && !mentions(m.group(2), "r0") && !mentions(m.group(2), "f0"))
                return code.substring(0, cut) + ln(m.group(1) + " " + s.asm + ", " + m.group(2));
            java.util.regex.Matcher m3 = Pattern.compile("\t(add|sub|mult|div) " + acc + ", ([^,]+), ([^,]+)\n").matcher(code.substring(cut));
            if (m3.matches()) return code.substring(0, cut) + ln(m3.group(1) + " " + s.asm + ", " + m3.group(2) + ", " + m3.group(3));
        }
        return code + storeVar(s);
    }
    String addrOfVar(Sym s) {
        if (s.kind == FIELD) return ln("load r0, " + sfRef(cur.thisOff)) + ln("add r0, " + s.off);
        if (s.kind == GLOBAL) return ln("move r0, " + s.label);
        if (s.byRef) return ln("load r0, " + slot(s));
        if (s.reg) { cur.needStack.add(s.seq); return ln("// (a register variable has no address: this function is generated again)"); }
        return ln("add r0, sf, " + s.off);
    }

    // ------------------------------------------------------------------ declarations
    String declInit(String name, Ty t, CodegenParser.ExprContext init) {
        String code = init == null ? defaultValue(t) : gen(init, t);
        Sym s = declare(name, t);
        if (s.reg) {   // a register variable can be set straight from a literal or another register
            String o = operandOf(code, t);
            if (o != null && t.isD() == isDoubleOperand(o)) return ln("move " + s.asm + ", " + o);
        }
        return assign(code, s);
    }
    @Override public String visitScalarDeclStat(CodegenParser.ScalarDeclStatContext ctx) {
        at(ctx);
        CodegenParser.ScalarDeclContext d = ctx.scalarDecl();
        Ty t = parseType(d.scalarType());
        StringBuilder b = new StringBuilder();
        for (CodegenParser.ScalarInitContext si : d.scalarInit()) b.append(declInit(si.newID().getText(), t, si.expr()));
        return b.toString();
    }
    @Override public String visitUserTypeDeclStat(CodegenParser.UserTypeDeclStatContext ctx) {
        at(ctx);
        CodegenParser.UserTypeDeclContext d = ctx.userTypeDecl();
        Ty t = parseType(d.userType());
        StringBuilder b = new StringBuilder();
        for (CodegenParser.ScalarInitContext si : d.scalarInit()) b.append(declInit(si.newID().getText(), t, si.expr()));
        return b.toString();
    }
    @Override public String visitListDecl2Stat(CodegenParser.ListDecl2StatContext ctx) {
        at(ctx);
        CodegenParser.ListDecl2Context d = ctx.listDecl2();
        return declInit(d.newID().getText(), parseType(d.listType()), d.expr());
    }
    @Override public String visitListDeclStat(CodegenParser.ListDeclStatContext ctx) {
        at(ctx);
        CodegenParser.ListDeclContext d = ctx.listDecl();
        Ty t = parseType(d.listType());
        String table = d.exprList() == null ? null : byteTable(d.listType(), d.exprList());
        Sym s = declare(d.newID().getText(), t);
        if (table != null) return ln("move r1, " + table) + rt("bytes2list") + storeVar(s);
        StringBuilder b = new StringBuilder(defaultValue(t)).append(storeVar(s));
        if (d.exprList() != null) {
            for (CodegenParser.ExprContext e : d.exprList().expr()) b.append(listAppend(s, gen(e, t.a), t.a));
        }
        return b.toString();
    }
    /**
     * A [<byte>] list initialized only with literals in 0..255 is emitted as one .dcb table, which the start-up
     * code copies into a new list, instead of one vectorAdd call per element. Returns the table label, or null.
     */
    String byteTable(CodegenParser.ListTypeContext lt, CodegenParser.ExprListContext l) {
        if (!lt.anyType().getText().equals("<byte>") || lt.isOptional != null || l.expr().size() < 4) return null;
        StringBuilder vals = new StringBuilder();
        for (CodegenParser.ExprContext e : l.expr()) {
            String t = e.getText();
            if (!t.matches("0[xX][0-9a-fA-F]+|\\d+")) return null;
            long v;
            try { v = parseIntLiteral(t); } catch (RuntimeException x) { return null; }
            if (v < 0 || v > 255) return null;
            vals.append(vals.length() == 0 ? "" : ", ").append(v);
        }
        String label = newLabel("bytes");
        globalDecls.append(label).append(": .dcb ").append(vals).append("\n");
        return label;
    }
    /** Appends the value computed by valueCode to the list held in variable s. */
    String listAppend(Sym s, String valueCode, Ty elem) {
        return valueCode + bitsToR2(elem) + loadVar0(s, "r1") + call("vectorAdd", "r1", "r2");
    }
    String bitsToR2(Ty t) { return t.isD() ? ln("push f0") + ln("pop r2") : ln("move r2, r0"); }
    String loadVar0(Sym s, String reg) {
        if (s.kind == FIELD) return ln("load " + reg + ", " + sfRef(cur.thisOff)) + ln("load " + reg + ", " + reg + "[" + s.off + "]");
        if (s.byRef) return ln("load " + reg + ", " + slot(s)) + ln("load " + reg + ", " + reg + "[0]");
        if (s.reg) return ln("move " + reg + ", " + s.asm);
        return ln("load " + reg + ", " + slot(s));
    }
    @Override public String visitListDecl3Stat(CodegenParser.ListDecl3StatContext ctx) {
        at(ctx);
        CodegenParser.ListDecl3Context d = ctx.listDecl3();
        Ty t = parseType(d.listType());
        String size = gen(d.expr(), T_INT);
        Sym s = declare(d.newID().getText(), t);
        return size + ln("move r1, r0") + rt("list_sized") + storeVar(s)
            + (t.a.isStr() ? loadVar0(s, "r1") + ln("move r2, " + strConst("")) + rt("list_fill") : "");
    }
    @Override public String visitMapDeclStat(CodegenParser.MapDeclStatContext ctx) {
        at(ctx);
        CodegenParser.MapDeclContext d = ctx.mapDecl();
        Ty t = parseType(d.mapType());
        Sym s = declare(d.newID().getText(), t);
        StringBuilder b = new StringBuilder(defaultValue(t)).append(storeVar(s));
        if (d.mapExprList() != null) b.append(mapFill(s, t, d.mapExprList()));
        return b.toString();
    }
    String mapFill(Sym s, Ty t, CodegenParser.MapExprListContext l) {
        StringBuilder b = new StringBuilder();
        for (CodegenParser.MapItemContext it : l.mapItem()) {
            b.append(gen(it.expr(0), t.a)).append(ln("push r0")).append(gen(it.expr(1), t.b)).append(bitsToR2(t.b).replace("move r2, r0", "move r3, r0").replace("pop r2", "pop r3"))
             .append(ln("pop r2")).append(loadVar0(s, "r1")).append(call("hashMapPut", "r1", "r2", "r3"));
        }
        return b.toString();
    }
    @Override public String visitMapDecl2Stat(CodegenParser.MapDecl2StatContext ctx) {
        at(ctx);
        CodegenParser.MapDecl2Context d = ctx.mapDecl2();
        return declInit(d.newID().getText(), parseType(d.mapType()), d.expr());
    }
    @Override public String visitTupleDeclStat(CodegenParser.TupleDeclStatContext ctx) {
        at(ctx);
        CodegenParser.TupleDeclContext d = ctx.tupleDecl();
        Ty t = parseType(d.tupleType());
        String code = d.exprList() == null ? ln("move r0, 0") : buildTuple(d.exprList().expr(), t.elems);
        Sym s = declare(d.newID().getText(), t);
        return code + storeVar(s);
    }
    @Override public String visitTupleDecl2Stat(CodegenParser.TupleDecl2StatContext ctx) {
        at(ctx);
        CodegenParser.TupleDecl2Context d = ctx.tupleDecl2();
        return declInit(d.newID().getText(), parseType(d.tupleType()), d.expr());
    }
    /** Builds a tuple on the heap from the expressions (converted to want when given); result in r0, type in lastTupleTy. */
    String buildTuple(List<CodegenParser.ExprContext> es, List<Ty> want) {
        Sym tmp = temp(T_INT);
        StringBuilder b = new StringBuilder(call("alloc", "" + Math.max(1, es.size()))).append(storeVar(tmp));
        List<Ty> got = new ArrayList<>();
        for (int i = 0; i < es.size(); i++) {
            String c = es.get(i).accept(this);
            Ty t = ty(es.get(i));
            if (want != null) { c += coerce(t, want.get(i)); t = want.get(i); }
            got.add(t);
            b.append(c).append(loadVar0(tmp, "r1")).append(stMem(t, "r1[" + i + "]"));
        }
        lastTupleTy = new Ty(K.TUPLE, null, null, null, got);
        return b.append(loadVar0(tmp, "r0")).toString();
    }
    Ty lastTupleTy;
    String tupleGet(ParserRuleContext node, String base, Ty tt, CodegenParser.ExprContext idx) {
        if (!tt.isTuple()) throw fail("tuple subscript of " + tt);
        long i = parseIntLiteral(idx.getText());
        if (i < 1 || i > tt.elems.size()) throw fail("tuple index " + i + " out of range");
        Ty et = tt.elems.get((int) i - 1);
        return r(node, et, base + ldMem(et, "r0[" + (i - 1) + "]"));
    }
    @Override public String visitTupleSubscriptRValue(CodegenParser.TupleSubscriptRValueContext ctx) {
        at(ctx); String c = ctx.expr(0).accept(this); return tupleGet(ctx, c, ty(ctx.expr(0)), ctx.expr(1));
    }
    @Override public String visitTupleSubscript(CodegenParser.TupleSubscriptContext ctx) {
        at(ctx); String c = ctx.variable().accept(this); return tupleGet(ctx, c, ty(ctx.variable()), ctx.expr());
    }
    @Override public String visitUnpackTupleStat(CodegenParser.UnpackTupleStatContext ctx) {
        at(ctx);
        String c = ctx.expr(0).accept(this);
        Ty tt = ty(ctx.expr(0));
        if (!tt.isTuple()) throw fail("UnpackTuple needs a tuple");
        if (ctx.expr().size() - 1 != tt.elems.size()) throw fail("UnpackTuple target count does not match the tuple size");
        Sym tmp = temp(T_INT);
        StringBuilder b = new StringBuilder(c).append(storeVar(tmp));
        for (int i = 1; i < ctx.expr().size(); i++) {
            CodegenParser.ExprContext e = ctx.expr(i);
            if (!(e instanceof CodegenParser.VariableRValueContext)) throw fail("UnpackTuple targets must be variables");
            Sym s = lookup(((CodegenParser.VariableRValueContext) e).variable().existingID().getText());
            if (s == null) throw fail("undefined variable " + e.getText());
            Ty et = tt.elems.get(i - 1);
            b.append(loadVar0(tmp, "r0")).append(ldMem(et, "r0[" + (i - 1) + "]")).append(coerce(et, s.ty)).append(storeVar(s));
        }
        return b.toString();
    }
    @Override public String visitClassDef(CodegenParser.ClassDefContext ctx) { at(ctx); return ctx.sharedClassDef().accept(this); }

    // ------------------------------------------------------------------ lvalues and assignment
    static final class LV { String code; Ty ty; Sym sym; }
    LV genLV(CodegenParser.LvalueContext lv) {
        at(lv);
        LV r = new LV();
        if (lv instanceof CodegenParser.VariableLValueContext) {
            String name = ((CodegenParser.VariableLValueContext) lv).variable().existingID().getText();
            Sym s = lookup(name);
            if (s == null) throw fail("undefined variable " + name);
            if (s.kind == CONST) throw fail("cannot assign to constant " + name);
            r.sym = s; r.ty = s.ty;   // no address: a variable is read and written with loadVar/storeVar
            return r;
        }
        if (lv instanceof CodegenParser.ListSubscriptLValueContext) {
            CodegenParser.ListSubscriptLValueContext l = (CodegenParser.ListSubscriptLValueContext) lv;
            LV base = genLV(l.lvalue());
            if (!base.ty.isList()) throw fail("subscript of non-list");
            r.ty = base.ty.a;
            r.code = hold2(lvValue(base), T_INT, gen(l.expr(), T_INT), ln("move r1, r0"), "r0") + rt("list_at");
            return r;
        }
        if (lv instanceof CodegenParser.MapLookupLValueContext) {
            CodegenParser.MapLookupLValueContext l = (CodegenParser.MapLookupLValueContext) lv;
            LV base = genLV(l.lvalue());
            if (!base.ty.isMap()) throw fail("lookup in non-map");
            r.ty = base.ty.b;
            r.code = hold2(lvValue(base), T_INT, gen(l.expr(), base.ty.a), ln("move r2, r0"), "r1") + call("hashMapSlot", "r1", "r2");
            return r;
        }
        if (lv instanceof CodegenParser.ObjectRefLValueContext) {
            CodegenParser.ObjectRefContext o = ((CodegenParser.ObjectRefLValueContext) lv).objectRef();
            String baseCode; Ty bt; String member;
            if (o instanceof CodegenParser.ObjectMemberAccessContext) {
                CodegenParser.ObjectMemberAccessContext m = (CodegenParser.ObjectMemberAccessContext) o;
                baseCode = m.object().accept(this); bt = ty(m.object()); member = m.existingID().getText();
            } else if (o instanceof CodegenParser.MemberAccessContext) {
                CodegenParser.MemberAccessContext m = (CodegenParser.MemberAccessContext) o;
                baseCode = m.objectRef().accept(this); bt = ty(m.objectRef()); member = m.existingID().getText();
            } else throw fail("unsupported assignment target " + lv.getText());
            Sym f = findField(classOf(bt), member);
            r.ty = f.ty;
            r.code = f.kind == GLOBAL ? ln("move r0, " + f.label) : baseCode + ln("add r0, " + f.off);
            return r;
        }
        if (lv instanceof CodegenParser.StaticMemberAccessLValueContext) {
            List<CodegenParser.ExistingIDContext> ids = ((CodegenParser.StaticMemberAccessLValueContext) lv).staticMemberAccess().existingID();
            ClassInfo ci = classes.get(ids.get(ids.size() - 2).getText());
            if (ci == null) throw fail("unknown class in " + lv.getText());
            Sym f = findField(ci, ids.get(ids.size() - 1).getText());
            r.ty = f.ty; r.code = ln("move r0, " + f.label);
            return r;
        }
        throw fail("unsupported assignment target " + lv.getText());
    }
    /** Loads the current value of an assignment target that holds a list or map. */
    String lvValue(LV lv) { return lv.sym != null ? loadVar(lv.sym) : lv.code + ln("load r0, r0[0]"); }
    String arith(String op, Ty t) {
        if (t.isD()) {
            switch (op) {
                case "+": return ln("add f0, f1");
                case "-": return ln("sub f0, f1");
                case "*": return ln("mult f0, f1");
                case "/": case "//": return ln("div f0, f1");
                default: throw fail("operator " + op + " not supported on doubles");
            }
        }
        switch (op) {
            case "+": return ln("add r0, r1");
            case "-": return ln("sub r0, r1");
            case "*": return ln("mult r0, r1");
            case "/": case "//": return ln("div r0, r1");
            case "%": return ln("div r2, r3, r0, r1") + ln("move r0, r3");
            case "&": return ln("and r0, r1");
            case "|": return ln("or r0, r1");
            case "^": return ln("xor r0, r1");
            case "<<": return ln("lshift r0, r1");
            case ">>": return ln("arshift r0, r1");
            case ">>>": return ln("rshift r0, r1");
            default: throw fail("unknown operator " + op);
        }
    }
    String genAssign(CodegenParser.AssignExprContext a) {
        at(a);
        String op = a.getChild(1).getText();
        LV lv = genLV(a.lvalue());
        Ty t = lv.ty;
        if (op.equals("=")) {
            String val = gen(a.expr(), t);
            if (lv.sym != null && lv.sym.reg) {   // register variable: move a literal or another register directly
                String o = operandOf(val, a.expr());
                if (o != null && !lv.sym.byRef) return ln("move " + lv.sym.asm + ", " + o);
            }
            if (lv.sym != null) return assign(val, lv.sym);
            return val + push(t) + lv.code + ln(t.isD() ? "pop f1" : "pop r1") + ln("store " + (t.isD() ? "f1" : "r1") + ", r0[0]");
        }
        String rhs = a.expr().accept(this);
        Ty rt = ty(a.expr());
        if (lv.sym != null && lv.sym.reg && (op.equals("+=") || op.equals("-=") || op.equals("*="))) {
            String o = operandOf(rhs, a.expr());
            if (o != null && rt.isD() == t.isD() && (t.isD() ? isRegVar(o) : true))
                return ln((op.equals("+=") ? "add " : op.equals("-=") ? "sub " : "mult ") + lv.sym.asm + ", " + o);
        }
        StringBuilder b = new StringBuilder();
        String bop = op.substring(0, op.length() - 1);
        if (lv.sym != null) {
            if (bop.equals("&&&")) b.append(hold2(loadVar(lv.sym), t, rhs + toStr(rt), "", "r4")).append(strcat("r4", "r0"));
            else b.append(hold2(loadVar(lv.sym), t, coerceTo(rhs, rt, t), ln(t.isD() ? "move f1, f0" : "move r1, r0"), t.isD() ? "f0" : "r0")).append(arith(bop, t));
        } else {
            b.append(lv.code).append(ln("push r0")).append(ldMem(t, "r0[0]")).append(push(t));
            if (bop.equals("&&&")) {
                b.append(rhs).append(toStr(rt)).append(ln("pop r4")).append(strcat("r4", "r0"));
            } else {
                b.append(rhs).append(coerce(rt, t));
                if (t.isD()) b.append(ln("move f1, f0")).append(ln("pop f0"));
                else b.append(ln("move r1, r0")).append(ln("pop r0"));
                b.append(arith(bop, t));
            }
        }
        if (lv.sym != null) return b.append(storeVar(lv.sym)).toString();
        return b.append(ln("pop r2")).append(stMem(t, "r2[0]")).toString();
    }
    @Override public String visitAssignStat(CodegenParser.AssignStatContext ctx) {
        at(ctx);
        return genAssign(ctx.assignExpr());
    }

    // ------------------------------------------------------------------ statements
    String body(List<CodegenParser.StatContext> stats) {
        pushScope();
        StringBuilder b = new StringBuilder();
        for (CodegenParser.StatContext s : stats) b.append(stat(s));
        popScope();
        return b.toString();
    }
    @Override public String visitExpressionStat(CodegenParser.ExpressionStatContext ctx) {
        at(ctx);
        return ctx.expr().accept(this);
    }
    @Override public String visitPrintStat(CodegenParser.PrintStatContext ctx) {
        at(ctx);
        StringBuilder b = new StringBuilder();
        for (CodegenParser.ExprContext e : ctx.expr()) { b.append(e.accept(this)).append(printValue(ty(e))); }
        return b.toString();
    }
    @Override public String visitPrintLineStat(CodegenParser.PrintLineStatContext ctx) {
        at(ctx);
        StringBuilder b = new StringBuilder();
        for (CodegenParser.ExprContext e : ctx.expr()) { b.append(e.accept(this)).append(printValue(ty(e))); }
        return b.append(ln("#call put_nl()")).toString();
    }
    // ---- structured control flow
    // Conditions and loops are written with the assembler macros (#if_cond, #while, #do_while, #break,
    // #continue). The macros compare registers or literals, so each condition first computes its
    // operands into registers and then hands them to the macro.

    /** Indents each line of code one level, to show the nesting of a macro block. */
    static String ind(String code) {
        if (code.isEmpty()) return code;
        StringBuilder b = new StringBuilder();
        for (String l : code.split("\n", -1)) { if (l.isEmpty()) continue; b.append('\t').append(l).append('\n'); }
        return b.toString();
    }
    String[] macroLoop() { return new String[]{"#break", "#continue", "" + cur.tryRecs.size()}; }
    String[] labelLoop(String end, String cont) { return new String[]{end, cont, "" + cur.tryRecs.size()}; }
    static boolean isMacro(String[] l) { return "#break".equals(l[0]); }
    static String symbol(String cond) {
        switch (cond) {
            case "lt": return "<"; case "gt": return ">"; case "le": return "<="; case "ge": return ">=";
            case "eq": return "=="; default: return "!=";
        }
    }
    /**
     * Returns {setup, condition} for a macro such as #if_cond: the setup code leaves the operands in
     * registers and the condition text compares them. The condition holds when e is true, or when
     * e is false if negate is set.
     */
    String[] cond(CodegenParser.ExprContext e, boolean negate) {
        at(e);
        if (e instanceof CodegenParser.ParenthesisContext) return cond(((CodegenParser.ParenthesisContext) e).expr(), negate);
        if (e instanceof CodegenParser.UnaryOpsContext && e.getChild(0).getText().equals("!"))
            return cond(((CodegenParser.UnaryOpsContext) e).expr(), !negate);
        if (isCompare(e)) {
            String[] p = compareParts(e);
            if (p.length > 4) return new String[]{"", p[4] + " " + symbol(negate ? invert(p[3]) : p[3]) + " " + p[5]};   // register variables and literals
            return new String[]{p[0], p[1] + " " + symbol(negate ? invert(p[3]) : p[3]) + " " + p[2]};
        }
        String o = opnd(e);
        if (o != null && isRegVar(o) && !ty(e).isD()) return new String[]{"", negate ? o + " == 0" : o};
        String code = e.accept(this);
        if (ty(e).isD()) throw fail("condition must not be a double");
        return new String[]{code, negate ? "r0 == 0" : "r0"};
    }
    private static final Pattern MOVE_OPND = Pattern.compile("\tmove [rf]0, (-?\\d+|[A-Za-z_][A-Za-z0-9_]*)\n");
    boolean isRegVar(String t) {
        if (cur == null) return false;
        for (String v : cur.ivars) if (v.equalsIgnoreCase(t)) return true;
        for (String v : cur.fvars) if (v.equalsIgnoreCase(t)) return true;
        return false;
    }
    /** The operand (an integer literal or a register variable) that an expression boils down to, or null. */
    String opnd(CodegenParser.ExprContext e) {
        String c = e.accept(this);
        java.util.regex.Matcher m = MOVE_OPND.matcher(c);
        if (!m.matches()) return null;
        String t = m.group(1);
        if (t.matches("-?\\d+")) return ty(e).isD() ? null : t;
        return isRegVar(t) ? t : null;
    }
    /** True if a Continue in these statements belongs to the loop around them (not to a loop nested inside). */
    static boolean hasOwnContinue(ParseTree n) {
        if (n instanceof CodegenParser.ContinueContext) return true;
        if (n instanceof CodegenParser.DoForRangeContext || n instanceof CodegenParser.DoForContext || n instanceof CodegenParser.DoFor2Context
                || n instanceof CodegenParser.DoForEachContext || n instanceof CodegenParser.WhileContext || n instanceof CodegenParser.DoWhileContext)
            return false;
        for (int i = 0; i < n.getChildCount(); i++) if (hasOwnContinue(n.getChild(i))) return true;
        return false;
    }
    static boolean hasOwnContinue(List<CodegenParser.StatContext> stats) {
        for (CodegenParser.StatContext s : stats) if (hasOwnContinue(s)) return true;
        return false;
    }
    /** #while 1 loop that leaves when the test code (which must end by evaluating to a condition) says so. */
    String whileLoop(String testSetup, String exitCond, String body, String after) {
        StringBuilder b = new StringBuilder(ln("#while 1"));
        StringBuilder in = new StringBuilder();
        if (exitCond != null) in.append(testSetup).append(ln("#if_cond " + exitCond)).append(ind(ln("#break"))).append(ln("#end_cond"));
        in.append(body).append(after);
        return b.append(ind(in.toString())).append(ln("#end_while")).toString();
    }

    String ifChain(List<CodegenParser.ExprContext> conds, List<List<CodegenParser.StatContext>> bodies,
                   List<CodegenParser.StatContext> elseBody, int i) {
        String[] c = cond(conds.get(i), false);
        StringBuilder b = new StringBuilder(c[0]).append(ln("#if_cond " + c[1])).append(ind(body(bodies.get(i))));
        if (i + 1 < conds.size()) b.append(ln("#else_cond")).append(ind(ifChain(conds, bodies, elseBody, i + 1)));
        else if (elseBody != null) b.append(ln("#else_cond")).append(ind(body(elseBody)));
        return b.append(ln("#end_cond")).toString();
    }
    @Override public String visitIf(CodegenParser.IfContext ctx) {
        at(ctx);
        List<CodegenParser.ExprContext> conds = new ArrayList<>();
        List<List<CodegenParser.StatContext>> bodies = new ArrayList<>();
        conds.add(ctx.ifClause().expr()); bodies.add(ctx.ifClause().stat());
        for (CodegenParser.ElseIfClauseContext c : ctx.elseIfClause()) { conds.add(c.expr()); bodies.add(c.stat()); }
        return ifChain(conds, bodies, ctx.elseClause() == null ? null : ctx.elseClause().stat(), 0);
    }
    @Override public String visitWhile(CodegenParser.WhileContext ctx) {
        at(ctx);
        String[] t = cond(ctx.expr(), false);
        if (t[0].isEmpty()) {   // the test compares registers and literals, so #while can state it
            cur.loops.push(macroLoop());
            String body = body(ctx.stat());
            cur.loops.pop();
            return ln("#while " + t[1]) + ind(body) + ln("#end_while");
        }
        String[] c = cond(ctx.expr(), true);   // otherwise compute the test inside the loop and #break out of it
        cur.loops.push(macroLoop());
        String body = body(ctx.stat());
        cur.loops.pop();
        return whileLoop(c[0], c[1], body, "");
    }
    @Override public String visitDoWhile(CodegenParser.DoWhileContext ctx) {
        at(ctx);
        String[] c = cond(ctx.expr(), false);
        if (!c[0].isEmpty() && hasOwnContinue(ctx.stat())) {   // #continue would skip a test that has to be computed inside the block
            String top = newLabel("do"), cont = newLabel("docond"), end = newLabel("enddo");
            cur.loops.push(labelLoop(end, cont));
            String code = lbl(top) + body(ctx.stat()) + lbl(cont) + jumpTrue(ctx.expr(), top) + lbl(end);
            cur.loops.pop();
            return code;
        }
        cur.loops.push(macroLoop());
        String body = body(ctx.stat());
        cur.loops.pop();
        return ln("#do_while") + ind(body + c[0]) + ln("#end_do_while " + c[1]);
    }
    @Override public String visitBreak(CodegenParser.BreakContext ctx) {
        at(ctx);
        if (cur.loops.isEmpty()) throw fail("Break outside of a loop or switch");
        String[] l = cur.loops.peek();
        return leaveTries(Integer.parseInt(l[2])) + (isMacro(l) ? ln("#break") : ln("jump " + l[0]));
    }
    @Override public String visitContinue(CodegenParser.ContinueContext ctx) {
        at(ctx);
        for (String[] l : cur.loops)
            if (l[1] != null) return leaveTries(Integer.parseInt(l[2])) + (isMacro(l) ? ln("#continue") : ln("jump " + l[1]));
        throw fail("Continue outside of a loop");
    }
    @Override public String visitReturn(CodegenParser.ReturnContext ctx) {
        at(ctx);
        if (ctx.expr() == null) return ln("move r0, 0") + unwindTries() + ln("#return r0");
        if (cur.ret.k == K.VOID) throw fail("Return with a value in a void function");
        return gen(ctx.expr(), cur.ret) + unwindTries() + (cur.ret.isD() ? ln("#freturn f0") : ln("#return r0"));
    }
    @Override public String visitDeleteObject(CodegenParser.DeleteObjectContext ctx) { return ""; }
    @Override public String visitCanThrow(CodegenParser.CanThrowContext ctx) {
        at(ctx);
        if (ctx.assignExpr() != null) return genAssign(ctx.assignExpr());
        return ctx.expr().accept(this);
    }

    String assertion(List<CodegenParser.ExprContext> es, String kind) {
        String msg = kind + " failed";
        String[] c = cond(es.get(0), true);
        StringBuilder f = new StringBuilder();
        if (es.size() > 1) {
            f.append(es.get(1).accept(this)).append(toStr(ty(es.get(1)))).append(ln("move r1, r0"))
             .append(ldStr(msg + ": %s\n")).append(ln("#call fatal(r0, r1)"));
        } else {
            f.append(ldStr(msg + "\n")).append(ln("#call fatal(r0)"));
        }
        return c[0] + ln("#if_cond " + c[1]) + ind(f.toString()) + ln("#end_cond");
    }
    @Override public String visitAssertion(CodegenParser.AssertionContext ctx) { at(ctx); return assertion(ctx.expr(), "Assertion"); }
    @Override public String visitInvariant(CodegenParser.InvariantContext ctx) { at(ctx); return assertion(ctx.expr(), "Invariant"); }
    @Override public String visitPrecondition(CodegenParser.PreconditionContext ctx) { at(ctx); return assertion(ctx.expr(), "Precondition"); }
    @Override public String visitPostcondition(CodegenParser.PostconditionContext ctx) { at(ctx); return assertion(ctx.expr(), "Postcondition"); }

    // ---- for loops
    @Override public String visitDoForRange(CodegenParser.DoForRangeContext ctx) {
        at(ctx);
        CodegenParser.RangeContext rg = ctx.range();
        String kind = rg.getChild(0).getText();
        Ty t = kind.equals("FRANGE") ? T_DOUBLE : T_INT;
        pushScope();
        String name = ctx.newID().getText();
        Ty declared = ctx.foreachType() == null ? null : parseType(ctx.foreachType());
        Sym v;
        String startCode = gen(rg.expr(0), declared != null ? declared : t);
        if (ctx.foreachType() != null) { v = declare(name, declared != null ? declared : t); }
        else { v = lookup(name); if (v == null) throw fail("undefined loop variable " + name); }
        Ty vt = v.ty;
        boolean down = rg.expr().size() > 2 && rg.expr(2).getText().startsWith("-");
        String exit = kind.equals("IRANGE") ? (down ? "lt" : "gt") : (down ? "le" : "ge");
        String viaFor = v.kind == LOCAL && v.reg ? rangeFor(ctx, rg, v, invert(exit), startCode) : null;
        if (viaFor != null) { popScope(); return viaFor; }
        StringBuilder b = new StringBuilder(startCode).append(storeVar(v));
        String limit = gen(rg.expr(1), vt) + ln(vt.isD() ? "move f1, f0" : "move r1, r0") + loadVar(v);
        String test = (vt.isD() ? "f0 " : "r0 ") + symbol(exit) + (vt.isD() ? " f1" : " r1");
        StringBuilder incr = new StringBuilder();
        if (rg.expr().size() > 2) incr.append(gen(rg.expr(2), vt)); else incr.append(vt.isD() ? ldd(1.0) : ln("move r0, 1"));
        incr.append(ln(vt.isD() ? "move f1, f0" : "move r1, r0")).append(loadVar(v)).append(arith("+", vt)).append(storeVar(v));
        boolean macro = !hasOwnContinue(ctx.stat());
        cur.loops.push(macro ? macroLoop() : labelLoop(newLabel("endfor"), newLabel("forinc")));
        String body = body(ctx.stat());
        String[] lp = cur.loops.pop();
        if (macro) b.append(whileLoop(limit, test, body, incr.toString()));
        else {
            String top = newLabel("for");
            b.append(lbl(top)).append(limit).append(ln(vt.isD() ? "cmp f0, f1" : "cmp r0, r1")).append(ln("jump " + exit + ", " + lp[0]));
            b.append(body).append(lbl(lp[1])).append(incr).append(ln("jump " + top)).append(lbl(lp[0]));
        }
        popScope();
        return b.toString();
    }
    /**
     * A range loop over a register variable as #for. The limit and the step must be literals or registers: anything
     * else is computed once, before the loop, into a hidden register variable. Returns null if no register is free.
     */
    String rangeFor(CodegenParser.DoForRangeContext ctx, CodegenParser.RangeContext rg, Sym v, String cont, String startCode) {
        Ty vt = v.ty;
        StringBuilder pre = new StringBuilder();
        String init = null;
        String lit = vt.isD() ? null : operandOf(startCode, rg.expr(0));
        if (lit != null && !isRegVar(lit)) init = lit; else pre.append(startCode).append(storeVar(v));
        String[] lim = rangeOperand(rg.expr(1), vt, "limit");
        if (lim == null) return null;
        pre.append(lim[0]);
        String step;
        if (rg.expr().size() > 2) { String[] st = rangeOperand(rg.expr(2), vt, "step"); if (st == null) return null; pre.append(st[0]); step = st[1]; }
        else if (vt.isD()) { Sym h = hidden("step", vt); if (!h.reg) return null; pre.append(ldd(1.0)).append(storeVar(h)); step = h.asm; }
        else step = "1";
        cur.loops.push(macroLoop());
        String body = body(ctx.stat());
        cur.loops.pop();
        return pre + ln("#for " + (init != null ? init + ", " : "") + v.asm + " " + symbol(cont) + " " + lim[1] + ", " + step)
            + ind(body) + ln("#end_for");
    }
    /** {setup, operand} for the limit or step of a #for: a literal or register variable, else a hidden register variable. */
    String[] rangeOperand(CodegenParser.ExprContext e, Ty vt, String base) {
        String code = gen(e, vt);
        String o = operandOf(code, e);
        if (o != null) return new String[]{"", o};
        Sym h = hidden(base, vt);
        if (!h.reg) return null;
        return new String[]{code + storeVar(h), h.asm};
    }
    /** Shared tail of the C-style for loops: test, body and increment. */
    String forLoop(CodegenParser.ExprContext condExpr, List<CodegenParser.StatContext> stats, java.util.function.Supplier<String> incr) {
        boolean macro = !hasOwnContinue(stats);
        if (macro) {
            String[] c = condExpr == null ? new String[]{"", null} : cond(condExpr, true);
            cur.loops.push(macroLoop());
            String body = body(stats);
            cur.loops.pop();
            return whileLoop(c[0], c[1], body, incr.get());
        }
        String top = newLabel("for"), cont = newLabel("forinc"), end = newLabel("endfor");
        StringBuilder b = new StringBuilder(lbl(top));
        if (condExpr != null) b.append(jumpFalse(condExpr, end));
        cur.loops.push(labelLoop(end, cont));
        b.append(body(stats));
        cur.loops.pop();
        return b.append(lbl(cont)).append(incr.get()).append(ln("jump " + top)).append(lbl(end)).toString();
    }
    /**
     * Recognizes the C-style loops that #for can express: the test compares a register variable with a literal or
     * register, and the increment adds a literal or register to that variable. Returns the loop, or null.
     */
    String simpleFor(CodegenParser.ExprContext condExpr, CodegenParser.AssignExprContext incr, List<CodegenParser.StatContext> stats) {
        if (condExpr == null || incr == null) return null;
        String[] c = cond(condExpr, false);
        if (!c[0].isEmpty()) return null;
        String[] parts = c[1].split(" ");
        if (parts.length != 3 || !isRegVar(parts[0])) return null;
        String op = incr.getChild(1).getText();
        if (!(incr.lvalue() instanceof CodegenParser.VariableLValueContext) || !(op.equals("+=") || op.equals("-="))) return null;
        Sym v = lookup(((CodegenParser.VariableLValueContext) incr.lvalue()).variable().existingID().getText());
        if (v == null || !v.reg || !v.asm.equalsIgnoreCase(parts[0])) return null;
        String step = operandOf(incr.expr().accept(this), incr.expr());
        if (step == null) return null;
        if (op.equals("-=")) { if (isRegVar(step)) return null; step = step.startsWith("-") ? step.substring(1) : "-" + step; }
        if (v.ty.isD() != isDoubleOperand(step)) return null;
        cur.loops.push(macroLoop());
        String body = body(stats);
        cur.loops.pop();
        return ln("#for " + c[1] + ", " + step) + ind(body) + ln("#end_for");
    }
    boolean isDoubleOperand(String o) {
        for (String f : cur.fvars) if (f.equalsIgnoreCase(o)) return true;
        return false;
    }
    @Override public String visitDoFor(CodegenParser.DoForContext ctx) {
        at(ctx);
        pushScope();
        CodegenParser.ForexprContext fe = ctx.forexpr();
        StringBuilder b = new StringBuilder();
        if (fe.initExpr != null) {
            if (ctx.foreachType() != null) {
                Ty t = parseType(ctx.foreachType());
                String name = fe.initExpr.lvalue().getText();
                if (t == null) { // auto
                    String init = fe.initExpr.expr().accept(this);
                    t = ty(fe.initExpr.expr());
                    Sym v = declare(name, t);
                    b.append(init).append(storeVar(v));
                } else {
                    String init = gen(fe.initExpr.expr(), t);
                    Sym v = declare(name, t);
                    b.append(init).append(storeVar(v));
                }
            } else b.append(genAssign(fe.initExpr));
        }
        String viaFor = simpleFor(fe.condExpr, fe.incrExpr, ctx.stat());
        b.append(viaFor != null ? viaFor : forLoop(fe.condExpr, ctx.stat(), () -> fe.incrExpr != null ? genAssign(fe.incrExpr) : ""));
        popScope();
        return b.toString();
    }
    @Override public String visitDoFor2(CodegenParser.DoFor2Context ctx) {
        at(ctx);
        CodegenParser.Forexpr2Context fe = ctx.forexpr2();
        StringBuilder b = new StringBuilder();
        if (fe.initExpr != null) b.append(fe.initExpr.accept(this));
        b.append(forLoop(fe.condExpr, ctx.stat(), () -> fe.incrExpr != null ? fe.incrExpr.accept(this) : ""));
        return b.toString();
    }
    @Override public String visitDoForEach(CodegenParser.DoForEachContext ctx) {
        at(ctx);
        String coll = ctx.expr().accept(this);
        Ty ct = ty(ctx.expr());
        if (ct.isMap()) { coll += call("hashMapKeys", "r0"); ct = listOf(ct.a); }
        pushScope();
        Ty et;
        if (ct.isList()) et = ct.a; else if (ct.isStr()) et = T_CHAR; else throw fail("ForEach over " + ct + " is not supported");
        Ty declared = ctx.foreachType() == null ? null : parseType(ctx.foreachType());
        Ty vt = declared != null ? declared : et;
        Sym v = declare(ctx.newID().getText(), vt);
        StringBuilder b = new StringBuilder(coll);
        Sym list = hidden("list", T_INT), size = hidden("size", T_INT), idx = hidden("idx", T_INT);
        if (list.reg && size.reg && idx.reg) {
            // A snapshot of the list and its size is walked by a #for loop.
            b = new StringBuilder(assign(coll, list));
            if (ct.isList()) b.append(call("vectorSize", list.asm)).append(ln("move " + size.asm + ", r0"));
            else b.append(ln("load " + size.asm + ", " + list.asm + "[0]"));
            StringBuilder fetch = new StringBuilder();
            if (ct.isList()) {
                fetch.append(call("getVectorAt", list.asm, idx.asm)).append(fromBits(et)).append(coerce(et, vt));
            } else {
                fetch.append(ln("move r1, " + list.asm)).append(ln("add r1, 1")).append(ln("mult r1, 8")).append(ln("add r1, " + idx.asm)).append(ln("ldb r0, r1[0]"));
            }
            fetch = new StringBuilder(assign(fetch.toString(), v));
            cur.loops.push(macroLoop());
            String body = body(ctx.stat());
            cur.loops.pop();
            b.append(ln("#for 0, " + idx.asm + " < " + size.asm + ", 1")).append(ind(fetch + body)).append(ln("#end_for"));
            popScope();
            return b.toString();
        }
        // No registers left: the list and index stay on the stack.
        Sym listSlot = temp(T_INT), idxSlot = temp(T_INT);
        // The index starts at -1 and is advanced at the top of each pass, so #continue needs no special care.
        b.append(storeVar(listSlot)).append(ln("move r0, -1")).append(storeVar(idxSlot));
        StringBuilder next = new StringBuilder();
        next.append(loadVar0(idxSlot, "r0")).append(ln("add r0, 1")).append(storeVar(idxSlot))
            .append(loadVar0(listSlot, "r1")).append(ln("load r2, r1[0]"));
        if (ct.isList()) next.append(ln("load r2, r2[0]"));        // a vector: r1[0] is its data, which starts with the length
        StringBuilder fetch = new StringBuilder();
        if (ct.isList()) {
            fetch.append(ln("load r1, r1[0]")).append(ln("add r1, r0")).append(ldMem(et, "r1[1]")).append(coerce(et, vt));
        } else {
            fetch.append(ln("add r1, 1")).append(ln("mult r1, 8")).append(ln("add r1, r0")).append(ln("ldb r0, r1[0]"));
        }
        fetch.append(storeVar(v));
        cur.loops.push(macroLoop());
        String body = body(ctx.stat());
        cur.loops.pop();
        b.append(whileLoop(next.toString(), "r0 >= r2", fetch + body, ""));
        popScope();
        return b.toString();
    }

    // ---- switch
    @Override public String visitSwitch(CodegenParser.SwitchContext ctx) {
        at(ctx);
        String sw = ctx.expr().accept(this);
        Ty st = ty(ctx.expr());
        pushScope();
        Sym subject = hidden("switch", st.isD() ? T_INT : st);
        String end = newLabel("endswitch");
        StringBuilder tests = new StringBuilder(sw).append(storeVar(subject));
        StringBuilder bodies = new StringBuilder();
        cur.loops.push(labelLoop(end, null));
        for (CodegenParser.CaseClauseContext cc : ctx.caseClause()) {
            String cl = newLabel("case");
            for (CodegenParser.ExprContext e : cc.expr()) {
                String v = e.accept(this);
                tests.append(v);
                if (st.isStr()) {
                    tests.append(loadVar0(subject, "r3")).append(mac("STRCMP", "r3", "r0")).append(ln("test r0"));
                } else {
                    tests.append(loadVar0(subject, "r1")).append(ln("cmp r0, r1"));
                }
                tests.append(ln("jump z, " + cl));
            }
            bodies.append(lbl(cl)).append(body(cc.stat())).append(ln("jump " + end));
        }
        String dl = newLabel("default");
        tests.append(ln("jump " + (ctx.defaultClause() != null ? dl : end)));
        if (ctx.defaultClause() != null) bodies.append(lbl(dl)).append(body(ctx.defaultClause().stat()));
        cur.loops.pop();
        popScope();
        return tests.toString() + bodies + lbl(end);
    }

    // ---- compile-time evaluation
    @Override public String visitEval(CodegenParser.EvalContext ctx) {
        at(ctx);
        String saved = language;
        try {
            for (String lang : new String[]{"asm", "pl"}) {
                language = lang;
                if (evalCond(ctx.ifEvalClause().evalExpr())) return stats(ctx.ifEvalClause().stat());
                for (CodegenParser.ElseIfEvalClauseContext c : ctx.elseIfEvalClause())
                    if (evalCond(c.evalExpr())) return stats(c.stat());
                if (ctx.elseEvalClause() != null) return stats(ctx.elseEvalClause().stat());
                // No branch applies to this target: programs written for the dynamic languages
                // usually keep the language neutral version in the Perl branch, so try that one.
            }
        } finally { language = saved; }
        return "";
    }
    String stats(List<CodegenParser.StatContext> l) {
        StringBuilder b = new StringBuilder();
        for (CodegenParser.StatContext s : l) b.append(stat(s));
        return b.toString();
    }
    boolean pragmaOn(String n) { String v = pragmas.get(n); return v != null && !v.equals("0"); }
    String language = "asm";
    String pragmaValue(String n) { return n.equals("language") ? language : pragmas.get(n); }
    boolean evalCond(CodegenParser.EvalExprContext e) {
        if (e instanceof CodegenParser.EvalPragmaTrueContext) return pragmaOn(((CodegenParser.EvalPragmaTrueContext) e).id().getText());
        if (e instanceof CodegenParser.EvalPragmaFalseContext) return !pragmaOn(((CodegenParser.EvalPragmaFalseContext) e).id().getText());
        if (e instanceof CodegenParser.EvalPragmaBooleanContext) return e.getText().equals("true");
        if (e instanceof CodegenParser.EvalPragmaIntEqContext) {
            CodegenParser.EvalPragmaIntEqContext c = (CodegenParser.EvalPragmaIntEqContext) e;
            String v = pragmaValue(c.id().getText());
            boolean eq = v != null && v.equals(c.INT().getText());
            return c.getChild(1).getText().equals("==") == eq;
        }
        if (e instanceof CodegenParser.EvalPragmaStrEqContext) {
            CodegenParser.EvalPragmaStrEqContext c = (CodegenParser.EvalPragmaStrEqContext) e;
            String v = pragmaValue(c.id().getText());
            String lit = c.STRING().getText(); lit = lit.substring(lit.indexOf('"') + 1, lit.length() - 1);
            return c.getChild(1).getText().equals("eq") == (v != null && v.equals(lit));
        }
        if (e instanceof CodegenParser.EvalPragmaRegexContext) {
            CodegenParser.EvalPragmaRegexContext c = (CodegenParser.EvalPragmaRegexContext) e;
            String v = pragmaValue(c.id().getText());
            String re = c.REGEX().getText();
            re = re.substring(re.indexOf('/') + 1, re.lastIndexOf('/'));
            boolean m = v != null && Pattern.compile(re).matcher(v).find();
            return c.getChild(1).getText().equals("=~") == m;
        }
        throw fail("unsupported Eval expression");
    }

    // ---- exceptions
    static final Map<String, String> EXC_PARENT = new HashMap<>();
    static {
        EXC_PARENT.put("number_format_exception", "invalid_argument_exception");
        EXC_PARENT.put("invalid_argument_exception", "runtime_exception");
        EXC_PARENT.put("runtime_exception", "basic_exception");
        EXC_PARENT.put("io_exception", "basic_exception");
    }
    String excParent(String n) {
        String p = EXC_PARENT.get(n);
        if (p != null) return p;
        ClassInfo c = classes.get(n);
        return c != null && c.parent != null ? c.parent.name : null;
    }
    boolean excIsA(String d, String t) {
        for (String x = d; x != null; x = excParent(x)) if (x.equals(t)) return true;
        return false;
    }
    /** A try block saves the registers that hold variables, so that an exception which skips the returns of the
     *  functions in between still leaves the registers of its callers as they were. */
    static String saveWindow() { return ln("save r" + (29 - INT_REGS) + ", r28") + ln("save f" + (32 - FLT_REGS) + ", f31"); }
    static String restoreWindow() { return ln("restore f" + (32 - FLT_REGS) + ", f31") + ln("restore r" + (29 - INT_REGS) + ", r28"); }
    /** Code that leaves the try blocks nested deeper than depth (for Return, Break and Continue). */
    String leaveTries(int depth) {
        if (cur.tryRecs.size() <= depth) return "";
        StringBuilder b = new StringBuilder();
        for (int k = cur.tryRecs.size() - 1; k >= depth; k--) b.append(restoreWindow());
        return b.append(ln("load r1, " + sfRef(cur.tryRecs.get(depth)))).append(ln("store r1, g_exc_top")).toString();
    }
    String unwindTries() { return leaveTries(0); }
    String excTypeName(ParserRuleContext c) {
        if (c instanceof CodegenParser.ScalarTypeContext) return ((CodegenParser.ScalarTypeContext) c).id().getText();
        return ((CodegenParser.UserTypeContext) c).existingID().getText();
    }
    @Override public String visitThrow(CodegenParser.ThrowContext ctx) {
        at(ctx);
        String tn = excTypeName(ctx.scalarType() != null ? ctx.scalarType() : ctx.userType());
        String msg = ldStr("");
        if (ctx.expr() != null) msg = ctx.expr().accept(this) + toStr(ty(ctx.expr()));
        return msg + ln("move r1, " + strConst(tn)) + ln("store r1, g_exc_type") + rt("throw");
    }
    @Override public String visitTryCatch(CodegenParser.TryCatchContext ctx) {
        at(ctx);
        int[] blk = tryBlock();
        int s0 = blk[0], s1 = blk[1], s2 = blk[2], s3 = blk[3], msg = blk[4];
        String lc = newLabel("catch"), lf = newLabel("endtry");
        StringBuilder b = new StringBuilder();
        b.append(saveWindow());
        b.append(ln("load r0, g_exc_top")).append(ln("store r0, " + sfRef(s3)));
        b.append(ln("move r0, sp")).append(ln("store r0, " + sfRef(s2)));
        b.append(ln("move r0, sf")).append(ln("store r0, " + sfRef(s1)));
        b.append(ln("move r0, " + lc)).append(ln("store r0, " + sfRef(s0)));
        b.append(ln("add r0, sf, " + s3)).append(ln("store r0, g_exc_top"));
        cur.tryRecs.add(s3);
        b.append(body(ctx.stat()));
        cur.tryRecs.remove(cur.tryRecs.size() - 1);
        b.append(restoreWindow()).append(ln("load r0, " + sfRef(s3))).append(ln("store r0, g_exc_top")).append(ln("jump " + lf));
        String fin = ctx.finallyClause() == null ? "" : body(ctx.finallyClause().stat());
        b.append(lbl(lc)).append(restoreWindow()).append(ln("store r0, " + sfRef(msg)));
        List<String> clauseLabels = new ArrayList<>();
        for (CodegenParser.CatchClauseContext cc : ctx.catchClause()) {
            String cl = newLabel("clause");
            clauseLabels.add(cl);
            if (cc.catchAll != null) { b.append(ln("jump " + cl)); continue; }
            String tn = excTypeName(cc.scalarType() != null ? cc.scalarType() : cc.userType());
            if (tn.equals("basic_exception")) { b.append(ln("jump " + cl)); continue; }
            Set<String> names = new LinkedHashSet<>(Arrays.asList("number_format_exception", "invalid_argument_exception", "runtime_exception", "io_exception"));
            names.addAll(classes.keySet());
            for (String d : names) {
                if (!excIsA(d, tn)) continue;
                b.append(ln("load r1, g_exc_type")).append(ln("move r2, " + strConst(d))).append(ln("cmp r1, r2")).append(ln("jump z, " + cl));
            }
        }
        b.append(fin).append(ln("load r0, " + sfRef(msg))).append(rt("throw"));
        for (int k = 0; k < ctx.catchClause().size(); k++) {
            CodegenParser.CatchClauseContext cc = ctx.catchClause(k);
            b.append(lbl(clauseLabels.get(k)));
            pushScope();
            if (cc.newID() != null) {
                Sym v = declare(cc.newID().getText(), T_STRING);
                b.append(ln("load r0, " + sfRef(msg))).append(storeVar(v));
            }
            for (CodegenParser.StatContext st : cc.stat()) b.append(stat(st));
            popScope();
            b.append(ln("jump " + lf));
        }
        b.append(lbl(lf)).append(fin);
        return b.toString();
    }

    // ------------------------------------------------------------------ literals
    static String unescape(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) { b.append(c); continue; }
            char n = s.charAt(++i);
            switch (n) {
                case 'n': case 'N': b.append('\n'); break;
                case 't': b.append('\t'); break;
                case 'r': b.append('\r'); break;
                case '0': b.append('\0'); break;
                case 'b': b.append('\b'); break;
                case 'u':
                    int e = s.indexOf('}', i);
                    b.appendCodePoint(Integer.parseInt(s.substring(i + 2, e), 16));
                    i = e; break;
                default: b.append(n);
            }
        }
        return b.toString();
    }
    @Override public String visitInteger(CodegenParser.IntegerContext ctx) {
        at(ctx); return r(ctx, T_INT, ldi("r0", parseIntLiteral(ctx.getText())));
    }
    @Override public String visitHexInteger(CodegenParser.HexIntegerContext ctx) {
        at(ctx); return r(ctx, T_INT, ldi("r0", parseIntLiteral(ctx.getText())));
    }
    @Override public String visitFloat(CodegenParser.FloatContext ctx) {
        at(ctx); return r(ctx, T_DOUBLE, ldd(Double.parseDouble(ctx.getText().replace(",", ""))));
    }
    @Override public String visitBoolean(CodegenParser.BooleanContext ctx) {
        at(ctx); return r(ctx, T_BOOL, ln("move r0, " + (ctx.getText().equals("true") ? -1 : 0)));
    }
    @Override public String visitChar(CodegenParser.CharContext ctx) {
        at(ctx);
        String t = ctx.getText();
        String u = unescape(t.substring(1, t.length() - 1));
        return r(ctx, T_CHAR, ldi("r0", u.codePointAt(0)));
    }
    @Override public String visitString(CodegenParser.StringContext ctx) {
        at(ctx);
        String t = ctx.getText();
        t = t.substring(t.indexOf('"') + 1, t.length() - 1);
        return r(ctx, T_STRING, ldStr(unescape(t)));
    }
    @Override public String visitBacktick_String(CodegenParser.Backtick_StringContext ctx) {
        at(ctx);
        String t = ctx.BACKTICK_STRING().getText();
        return r(ctx, T_STRING, ldStr(unescape(t.substring(1, t.length() - 1))) + ln("move r1, r0") + rt("exec"));
    }
    @Override public String visitRegex(CodegenParser.RegexContext ctx) {
        at(ctx);
        String t = ctx.getText();
        int first = t.indexOf('/'), last = t.lastIndexOf('/');
        String re = t.substring(first + 1, last);
        String flags = t.substring(last + 1);
        if (flags.contains("i")) re = "(?i)" + re;
        return r(ctx, T_STRING, ldStr(re.replace("\\/", "/")));
    }
    @Override public String visitRegexCompareOps(CodegenParser.RegexCompareOpsContext ctx) {
        at(ctx);
        String c = hold2(ctx.expr(0).accept(this), T_INT, ctx.expr(1).accept(this), "", "r3") + mac("MATCHES", "r3", "r0");
        if (ctx.getChild(1).getText().equals("!~")) c += ln("compl r0");
        return r(ctx, T_BOOL, c);
    }
    @Override public String visitPassthrough(CodegenParser.PassthroughContext ctx) { at(ctx); throw fail("passthrough expressions are not supported"); }
    @Override public String visitParenthesis(CodegenParser.ParenthesisContext ctx) {
        String c = ctx.expr().accept(this); return r(ctx, ty(ctx.expr()), c);
    }

    // ------------------------------------------------------------------ variables
    @Override public String visitVariableRValue(CodegenParser.VariableRValueContext ctx) {
        at(ctx);
        String name = ctx.variable().existingID().getText();
        Sym s = lookup(name);
        if (s == null) {
            switch (name) {
                case "TRUE": return r(ctx, T_BOOL, ln("move r0, -1"));
                case "FALSE": return r(ctx, T_BOOL, ln("move r0, 0"));
                case "NULL": return r(ctx, T_NIL, ln("move r0, 0"));
                case "EOF": case "STRING_NOT_FOUND": return r(ctx, T_INT, ln("move r0, -1"));
                case "ARGC": return r(ctx, T_INT, ln("int iARGC") + ln("sub r0, 1"));
                case "PROGRAM_NAME": return r(ctx, T_STRING, ldStr(programName));
                default: throw fail("undefined variable " + name);
            }
        }
        return r(ctx, s.ty, loadVar(s));
    }
    @Override public String visitStaticMemberAccessRValue(CodegenParser.StaticMemberAccessRValueContext ctx) {
        at(ctx);
        List<CodegenParser.ExistingIDContext> ids = ctx.staticMemberAccess().existingID();
        String key = ids.get(ids.size() - 2).getText() + "::" + ids.get(ids.size() - 1).getText();
        Sym s = lookup(key);
        if (s == null) {
            ClassInfo ci = classes.get(ids.get(ids.size() - 2).getText());
            if (ci != null) { Sym f = findField(ci, ids.get(ids.size() - 1).getText()); return r(ctx, f.ty, ldMem(f.ty, f.label)); }
            throw fail("unsupported static member " + ctx.getText());
        }
        return r(ctx, s.ty, ldi("r0", s.value));
    }
    @Override public String visitObjectRefRValue(CodegenParser.ObjectRefRValueContext ctx) {
        at(ctx); String c = ctx.objectRef().accept(this); return r(ctx, ty(ctx.objectRef()), c);
    }
    @Override public String visitObject(CodegenParser.ObjectContext ctx) {
        String c = ctx.getChild(0).accept(this); types.put(ctx, ty(ctx.getChild(0))); return c;
    }
    String memberLoad(ParserRuleContext node, String baseCode, Ty bt, String member) {
        Sym f = findField(classOf(bt), member);
        if (f.kind == GLOBAL) return r(node, f.ty, ldMem(f.ty, f.label));
        return r(node, f.ty, baseCode + ldMem(f.ty, "r0[" + f.off + "]"));
    }
    @Override public String visitObjectMemberAccess(CodegenParser.ObjectMemberAccessContext ctx) {
        at(ctx); String c = ctx.object().accept(this);
        return memberLoad(ctx, c, ty(ctx.object()), ctx.existingID().getText());
    }
    @Override public String visitMemberAccess(CodegenParser.MemberAccessContext ctx) {
        at(ctx); String c = ctx.objectRef().accept(this);
        return memberLoad(ctx, c, ty(ctx.objectRef()), ctx.existingID().getText());
    }
    @Override public String visitObjectMethodAccess(CodegenParser.ObjectMethodAccessContext ctx) {
        at(ctx); String c = ctx.object().accept(this);
        return methodCall(ctx, c, ty(ctx.object()), ctx.functionCall());
    }
    @Override public String visitMethodAccess(CodegenParser.MethodAccessContext ctx) {
        at(ctx); String c = ctx.objectRef().accept(this);
        return methodCall(ctx, c, ty(ctx.objectRef()), ctx.functionCall());
    }
    /** Calls an instance method; objCode leaves the object reference in r0. */
    String methodCall(ParserRuleContext node, String objCode, Ty ot, CodegenParser.FunctionCallContext fc) {
        ClassInfo ci = classOf(ot);
        String name = fc.existingID().getText();
        Fn m = findMethod(ci, name);
        if (m == null) throw fail("unknown method " + name + " in class " + ci.name);
        List<CodegenParser.ExprContext> args = fc.expr0List().expr();
        int off = m.isStatic ? 0 : 1;
        if (args.size() != m.ptypes.size() - off) throw fail("method " + name + " expects " + (m.ptypes.size() - off) + " arguments");
        StringBuilder b = new StringBuilder();
        if (!m.isStatic) b.append(objCode).append(ln("push r0"));
        for (int i = 0; i < args.size(); i++) {
            Ty pt = m.ptypes.get(i + off);
            if (m.inout.get(i + off)) b.append(addrArg(args.get(i))).append(ln("push r0"));
            else b.append(gen(args.get(i), pt)).append(push(pt));
        }
        int n = args.size() + off;
        if (m.vidx >= 0) b.append(ln("load r1, sp[" + n + "]")).append(ln("load r1, r1[0]")).append(ln("load r1, r1[" + (m.vidx + 1) + "]")).append(ln("call r1"));
        else b.append(ln("call " + m.label));
        if (n > 0) b.append(ln("add sp, " + n));
        return r(node, m.ret, b.toString());
    }
    @Override public String visitNewObject(CodegenParser.NewObjectContext ctx) {
        at(ctx);
        if (ctx.existingID().getText().equals("byte_buffer")) {
            List<CodegenParser.ExprContext> ba = ctx.expr0List().expr();
            return r(ctx, listOf(T_INT), gen(ba.get(0), T_INT) + ln("move r1, r0") + rt("list_sized"));
        }
        ClassInfo ci = classes.get(ctx.existingID().getText());
        if (ci == null) throw fail("unknown class " + ctx.existingID().getText());
        List<CodegenParser.ExprContext> args = ctx.expr0List().expr();
        LinkedList<ClassInfo> chain = new LinkedList<>();
        for (ClassInfo c = ci; c != null; c = c.parent) chain.addFirst(c);
        Sym tmp = temp(T_INT);
        StringBuilder b = new StringBuilder();
        b.append(call("alloc", "" + (ci.nfields + 1))).append(storeVar(tmp));
        b.append(ln("move r1, r0")).append(ln("add r1, 1")).append(call("memclear", "r1", "" + ci.nfields));
        b.append(loadVar0(tmp, "r0")).append(ln("move r1, vt_" + ci.name)).append(ln("store r1, r0[0]"));
        for (ClassInfo c : chain) {
            for (Object[] in : c.inits) {
                Sym f = (Sym) in[0]; Ty ft = (Ty) in[1]; CodegenParser.ExprContext init = (CodegenParser.ExprContext) in[2];
                String v = init != null ? gen(init, ft) : (ft.isStr() || ft.isList() || ft.isMap() ? defaultValue(ft) : null);
                if (v == null) continue;
                b.append(v).append(loadVar0(tmp, "r1")).append(stMem(ft, "r1[" + f.off + "]"));
            }
        }
        for (ClassInfo c : chain) {
            Fn ctor = c.methods.get("__INIT");
            if (c != ci) {
                if (ctor != null && ctor.ptypes.size() == 1)
                    b.append(loadVar0(tmp, "r0")).append(ln("push r0")).append(ln("call " + ctor.label)).append(ln("add sp, 1"));
            } else if (ctor != null) {
                if (args.size() != ctor.ptypes.size() - 1) throw fail("constructor of " + ci.name + " expects " + (ctor.ptypes.size() - 1) + " arguments");
                b.append(loadVar0(tmp, "r0")).append(ln("push r0"));
                for (int i = 0; i < args.size(); i++) {
                    Ty pt = ctor.ptypes.get(i + 1);
                    if (ctor.inout.get(i + 1)) b.append(addrArg(args.get(i))).append(ln("push r0"));
                    else b.append(gen(args.get(i), pt)).append(push(pt));
                }
                b.append(ln("call " + ctor.label)).append(ln("add sp, " + (args.size() + 1)));
            } else if (!args.isEmpty()) throw fail("class " + ci.name + " has no constructor taking arguments");
        }
        b.append(loadVar0(tmp, "r0"));
        return r(ctx, new Ty(K.CLASS, null, null, ci.name), b.toString());
    }
    @Override public String visitStaticMethodAccessRValue(CodegenParser.StaticMethodAccessRValueContext ctx) {
        at(ctx);
        CodegenParser.StaticMethodAccessContext m = ctx.staticMethodAccess();
        if (m.existingID().size() == 1 && m.existingID(0).getText().equals("_")) {
            String c = callNamed(m.functionCall(), ctx);
            return c;
        }
        ClassInfo ci = classes.get(m.existingID(m.existingID().size() - 1).getText());
        if (ci != null) {
            Fn f = findMethod(ci, m.functionCall().existingID().getText());
            if (f != null && f.isStatic) return userCall(f, m.functionCall().expr0List().expr(), ctx);
        }
        throw fail("unsupported static call " + ctx.getText());
    }
    @Override public String visitListSubscriptRValue(CodegenParser.ListSubscriptRValueContext ctx) {
        at(ctx);
        String base = ctx.expr(0).accept(this);
        Ty bt = ty(ctx.expr(0));
        if (bt.isList()) {
            return r(ctx, bt.a, hold2(base, T_INT, gen(ctx.expr(1), T_INT), ln("move r1, r0"), "r0") + vectorGet(bt.a));
        }
        if (bt.isStr()) {
            return r(ctx, T_CHAR, hold2(base, T_INT, gen(ctx.expr(1), T_INT), ln("move r2, r0"), "r1")
                + ln("add r1, 1") + ln("mult r1, 8") + ln("add r1, r2") + ln("ldb r0, r1[0]"));
        }
        throw fail("subscript of " + bt);
    }
    @Override public String visitMapLookupRValue(CodegenParser.MapLookupRValueContext ctx) {
        at(ctx);
        String base = ctx.expr(0).accept(this);
        Ty bt = ty(ctx.expr(0));
        if (!bt.isMap()) throw fail("lookup in non-map");
        return r(ctx, bt.b, hold2(base, T_INT, gen(ctx.expr(1), bt.a), ln("move r2, r0"), "r1") + call("hashMapGet", "r1", "r2") + fromBits(bt.b));
    }
    @Override public String visitMapLookup(CodegenParser.MapLookupContext ctx) {
        at(ctx);
        String base = ctx.variable().accept(this);
        Ty bt = ty(ctx.variable());
        return r(ctx, bt.b, hold2(base, T_INT, gen(ctx.expr(), bt.a), ln("move r2, r0"), "r1") + call("hashMapGet", "r1", "r2") + fromBits(bt.b));
    }
    @Override public String visitListSubscript(CodegenParser.ListSubscriptContext ctx) {
        at(ctx);
        String base = ctx.variable().accept(this);
        Ty bt = ty(ctx.variable());
        if (!bt.isList()) throw fail("subscript of " + bt);
        return r(ctx, bt.a, hold2(base, T_INT, gen(ctx.expr(), T_INT), ln("move r1, r0"), "r0") + vectorGet(bt.a));
    }
    @Override public String visitNewList(CodegenParser.NewListContext ctx) {
        at(ctx);
        Ty t = parseType(ctx.listType());
        return r(ctx, t, call("newVector", "4"));
    }
    @Override public String visitNewMap(CodegenParser.NewMapContext ctx) {
        at(ctx);
        Ty t = parseType(ctx.mapType());
        StringBuilder b = new StringBuilder(defaultValue(t));
        if (ctx.mapExprList() != null) {
            Sym tmp = temp(T_INT);
            b.append(storeVar(tmp));
            b.append(mapFill(tmp, t, ctx.mapExprList())).append(loadVar0(tmp, "r0"));
        }
        return r(ctx, t, b.toString());
    }
    @Override public String visitListSize(CodegenParser.ListSizeContext ctx) {
        at(ctx);
        String c = ctx.variable().accept(this);
        if (ty(ctx.variable()).isStr()) return r(ctx, T_INT, c + mac("STRLEN", "r0"));
        return r(ctx, T_INT, c + call("vectorSize", "r0"));
    }
    @Override public String visitMapSize(CodegenParser.MapSizeContext ctx) {
        at(ctx);
        String c = ctx.variable().accept(this);
        return r(ctx, T_INT, c + call("hashMapSize", "r0"));
    }
    /** Reads element r1 of the list in r0 with getVectorAt(), throwing if the index is out of range. */
    String vectorGet(Ty et) { return call("getVectorAt", "r0", "r1") + statusCheck("oob") + fromBits(et); }
    /** Throws (with the run-time routine oob or empty) when a vector function reports FALSE in r1. */
    String statusCheck(String thrower) { return ln("#if_cond r1 == FALSE") + ind(rt(thrower)) + ln("#end_cond"); }
    @Override public String visitMapKeys(CodegenParser.MapKeysContext ctx) {
        at(ctx);
        String c = ctx.variable().accept(this);
        return r(ctx, listOf(ty(ctx.variable()).a), c + call("hashMapKeys", "r0"));
    }
    @Override public String visitMapKeysAsList(CodegenParser.MapKeysAsListContext ctx) {
        at(ctx);
        String c = ctx.variable().accept(this);
        return r(ctx, listOf(ty(ctx.variable()).a), c + call("hashMapKeys", "r0"));
    }
    @Override public String visitIsNull(CodegenParser.IsNullContext ctx) {
        at(ctx);
        String c = ctx.expr().accept(this);
        return r(ctx, T_BOOL, c + mac("TO_NOT_BOOLEAN", "r0"));
    }
    @Override public String visitVariable(CodegenParser.VariableContext ctx) {
        at(ctx);
        String name = ctx.existingID().getText();
        Sym s = lookup(name);
        if (s == null) {
            switch (name) {
                case "TRUE": return r(ctx, T_BOOL, ln("move r0, -1"));
                case "FALSE": return r(ctx, T_BOOL, ln("move r0, 0"));
                case "NULL": return r(ctx, T_NIL, ln("move r0, 0"));
                default: throw fail("undefined variable " + name);
            }
        }
        return r(ctx, s.ty, loadVar(s));
    }

    // ------------------------------------------------------------------ operators
    /** A one-line load of r0/f0 can be retargeted at r1/f1 so it does not need the stack. */
    String retarget(String code, boolean dbl) {
        if (code.indexOf('\n') != code.length() - 1) return null;
        String reg = dbl ? "f0" : "r0", to = dbl ? "f1" : "r1";
        for (String op : new String[]{"load", "move"}) {
            String pre = "\t" + op + " " + reg + ", ";
            if (code.startsWith(pre)) {
                String rest = code.substring(pre.length());
                if (rest.contains("r0") || rest.contains("f0")) return null;
                if (op.equals("move") && !rest.trim().matches("-?\\d+") && !isRegVar(rest.trim())) return null;
                return "\t" + op + " " + to + ", " + rest;
            }
        }
        return null;
    }
    // ------------------------------------------------------------------ holding a value while another expression runs
    /** Where a value waits while code that computes another value runs: a register, or the stack if reg is null. */
    static final class Held {
        final String reg; final boolean dbl;
        Held(String reg, boolean dbl) { this.reg = reg; this.dbl = dbl; }
        String save() { return reg != null ? "\tmove " + reg + ", " + (dbl ? "f0" : "r0") + "\n" : "\tpush " + (dbl ? "f0" : "r0") + "\n"; }
        String restore(String dest) { return reg != null ? "\tmove " + dest + ", " + reg + "\n" : "\tpop " + dest + "\n"; }
    }
    private static final Pattern CLOBBERS = Pattern.compile("\\b(call|int)\\b|#call|#macro (?!COMPARE|STRLEN|TO_BOOLEAN|TO_NOT_BOOLEAN|IN0|IN1|OUT0|OUT1)");
    static boolean mentions(String code, String reg) {
        return Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(reg) + "(?![A-Za-z0-9_])", Pattern.CASE_INSENSITIVE).matcher(code).find();
    }
    /**
     * Chooses where to keep a value in r0/f0 while the code in scan runs. A short-term register (r2-r7, f2-f7) that the
     * code does not mention will do if it makes no calls. Otherwise a register variable the code does not use, which
     * calls leave alone. When no register is free the stack is used.
     */
    Held hold(Ty t, String scan) {
        boolean d = t.isD();
        if (!CLOBBERS.matcher(scan).find())
            for (int k = 2; k <= 7; k++) { String reg = (d ? "f" : "r") + k; if (!mentions(scan, reg)) return new Held(reg, d); }
        if (cur != null && !cur.allStack) {
            int mark = cur.tmpLive.size();
            Sym found = null;
            for (int tries = 0; tries < 24 && found == null; tries++) {
                Sym tv = temp(d ? T_DOUBLE : T_INT);
                if (!tv.reg) break;
                if (!mentions(scan, tv.asm)) found = tv;
            }
            Held h = found != null ? new Held(found.asm, d) : null;
            releaseTemps(mark);   // the code is already written: later code may reuse the register, as the value is not needed by then
            if (h != null) return h;
        }
        return new Held(null, d);
    }
    /** left; keep r0 aside; right; between; then bring the kept value back into dest. */
    String hold2(String left, Ty t, String right, String between, String dest) {
        Held h = hold(t, right + between + dest);
        return left + h.save() + right + between + h.restore(dest);
    }
    /** Combines the code of the left (a) and right (b) operands converted to type t; left ends in r0/f0 and right in r1/f1. */
    String operands(String ca, Ty ta, String cb, Ty tb, Ty t) {
        ca = coerceTo(ca, ta, t);
        cb = coerceTo(cb, tb, t);
        String rb = tb.isD() == t.isD() ? retarget(cb, t.isD()) : null;
        if (rb != null) return ca + rb;
        String mv = t.isD() ? "move f1, f0" : "move r1, r0";
        return hold2(ca, t, cb, ln(mv), t.isD() ? "f0" : "r0");
    }
    String operands(CodegenParser.ExprContext a, CodegenParser.ExprContext b, Ty t) {
        String ca = a.accept(this), cb = b.accept(this);
        return operands(ca, ty(a), cb, ty(b), t);
    }
    Ty numType(Ty a, Ty b) { return a.isD() || b.isD() ? T_DOUBLE : T_INT; }
    void needNum(Ty a, Ty b, String op) {
        if (!(a.isNum() || a.k == K.ENUM) || !(b.isNum() || b.k == K.ENUM)) throw fail("operator " + op + " needs numbers, not " + a + " and " + b);
    }
    String binaryArith(ParserRuleContext ctx, List<CodegenParser.ExprContext> es, String op) {
        String ca = es.get(0).accept(this), cb = es.get(1).accept(this);
        Ty ta = ty(es.get(0)), tb = ty(es.get(1));
        needNum(ta, tb, op);
        Ty t = numType(ta, tb);
        if (op.equals("/") && !t.isD()) t = T_DOUBLE;       // Codegen: int / int is a floating point division
        String mn = op.equals("+") ? "add" : op.equals("-") ? "sub" : op.equals("*") ? "mult" : op.equals("/") || (op.equals("//") && !t.isD()) ? "div" : null;
        if (mn != null) {
            String acc = t.isD() ? "f0" : "r0";
            String ca2 = coerceTo(ca, ta, t), cb2 = coerceTo(cb, tb, t);
            String rb = operandOf(cb2, t);
            if (rb == null && t.isD()) {      // an int register variable: the floating point instructions convert it themselves
                java.util.regex.Matcher im = Pattern.compile("\tmove f0, ([vt]_\\w+)\n").matcher(cb2);
                if (im.matches() && isRegVar(im.group(1)) && !isDoubleOperand(im.group(1))) rb = im.group(1);
            }
            if (rb != null) return r(ctx, t, applyTo(ca2, mn, acc, rb));                        // right is a register variable or literal
            String la = operandOf(ca2, t);
            if (la != null && (!la.matches("-?\\d+") || mn.equals("add") || mn.equals("mult")))   // left is: nothing to keep aside
                return r(ctx, t, cb2 + ln(mn + " " + acc + ", " + la + ", " + acc));
            Held h = hold(t, cb2);
            if (h.reg != null) {                                                                   // keep the left value in a register
                String keep = retargetLast(ca2, acc, h.reg);
                return r(ctx, t, (keep != null ? keep : ca2 + h.save()) + cb2 + ln(mn + " " + acc + ", " + h.reg + ", " + acc));
            }
        }
        String c = operands(ca, ta, cb, tb, t);
        if (op.equals("//") && t.isD()) return r(ctx, T_INT, c + arith("/", t) + ln("move r0, f0"));
        return r(ctx, t, c + arith(op, t));
    }
    /** The code followed by "op acc, b"; when it ends by moving a register variable into acc, one three-operand instruction. */
    String applyTo(String code, String mn, String acc, String b) {
        int cut = code.lastIndexOf('\n', code.length() - 2) + 1;
        java.util.regex.Matcher m = Pattern.compile("\tmove " + acc + ", ([vt]_\\w+)\n").matcher(code.substring(cut));
        if (m.matches() && isRegVar(m.group(1)) && isDoubleOperand(m.group(1)) == acc.equals("f0"))
            return code.substring(0, cut) + ln(mn + " " + acc + ", " + m.group(1) + ", " + b);
        return code + ln(mn + " " + acc + ", " + b);
    }
    /** If the last instruction of code loads or moves into acc, the same code loading into reg instead; else null. */
    static String retargetLast(String code, String acc, String reg) {
        int cut = code.lastIndexOf('\n', code.length() - 2) + 1;
        java.util.regex.Matcher m = Pattern.compile("\t(load|move) " + acc + ", (.+)\n").matcher(code.substring(cut));
        if (m.matches() && !mentions(m.group(2), acc) && !mentions(m.group(2), reg))
            return code.substring(0, cut) + "\t" + m.group(1) + " " + reg + ", " + m.group(2) + "\n";
        m = Pattern.compile("\t(add|sub|mult|div) " + acc + ", (.+)\n").matcher(code.substring(cut));   // three operands: the result can go anywhere
        if (m.matches() && m.group(2).contains(",")) return code.substring(0, cut) + "\t" + m.group(1) + " " + reg + ", " + m.group(2) + "\n";
        return null;
    }
    @Override public String visitAddOps(CodegenParser.AddOpsContext ctx) {
        at(ctx); typeCheckOperands(ctx.expr());
        return binaryArith(ctx, ctx.expr(), ctx.getChild(1).getText());
    }
    @Override public String visitMultOps(CodegenParser.MultOpsContext ctx) {
        at(ctx); typeCheckOperands(ctx.expr());
        return binaryArith(ctx, ctx.expr(), ctx.getChild(1).getText());
    }
    void typeCheckOperands(List<CodegenParser.ExprContext> es) { /* types are computed when each operand is visited */ }
    @Override public String visitBitShiftOps(CodegenParser.BitShiftOpsContext ctx) {
        at(ctx);
        String c = operands(ctx.expr(0), ctx.expr(1), T_INT) + arith(ctx.getChild(1).getText(), T_INT);
        return r(ctx, T_INT, c);
    }
    String bitop(ParserRuleContext ctx, List<CodegenParser.ExprContext> es, String op) {
        String c = operands(es.get(0), es.get(1), T_INT) + arith(op, T_INT);
        Ty t = ty(es.get(0)).k == K.BOOL && ty(es.get(1)).k == K.BOOL ? T_BOOL : T_INT;
        return r(ctx, t, c);
    }
    @Override public String visitBitwiseAnd(CodegenParser.BitwiseAndContext ctx) { at(ctx); return bitop(ctx, ctx.expr(), "&"); }
    @Override public String visitBitwiseOr(CodegenParser.BitwiseOrContext ctx) { at(ctx); return bitop(ctx, ctx.expr(), "|"); }
    @Override public String visitBitwiseXor(CodegenParser.BitwiseXorContext ctx) { at(ctx); return bitop(ctx, ctx.expr(), "^"); }
    @Override public String visitExponentiation(CodegenParser.ExponentiationContext ctx) {
        at(ctx);
        String ca = ctx.expr(0).accept(this), cb = ctx.expr(1).accept(this);
        Ty ta = ty(ctx.expr(0)), tb = ty(ctx.expr(1));
        if (!ta.isD() && !tb.isD())
            return r(ctx, T_INT, operands(ca, ta, cb, tb, T_INT) + ln("#call ifastpow(r0, r1)"));
        return r(ctx, T_DOUBLE, operands(ca, ta, cb, tb, T_DOUBLE) + ln("#call pow(f0, f1)"));
    }
    @Override public String visitUnaryOps(CodegenParser.UnaryOpsContext ctx) {
        at(ctx);
        String op = ctx.getChild(0).getText();
        String c = ctx.expr().accept(this);
        Ty t = ty(ctx.expr());
        switch (op) {
            case "-": return r(ctx, t, c + ln(t.isD() ? "neg f0" : "neg r0"));
            case "!": return r(ctx, T_BOOL, c + ln("compl r0"));
            case "~": return r(ctx, T_INT, c + ln("compl r0"));
            case "&": return r(ctx, t, c);       // reference to a value: lists, maps and objects are already references
            default: throw fail("unary operator " + op + " is not supported");
        }
    }
    @Override public String visitStringCatOps(CodegenParser.StringCatOpsContext ctx) {
        at(ctx);
        String acc = null;
        for (CodegenParser.ExprContext e : ctx.expr()) {
            String piece = e.accept(this) + toStr(ty(e));
            acc = acc == null ? piece : hold2(acc, T_STRING, piece, "", "r4") + strcat("r4", "r0");
        }
        return r(ctx, T_STRING, acc);
    }

    // ------------------------------------------------------------------ comparisons and logic
    static String invert(String c) {
        switch (c) {
            case "lt": return "ge"; case "ge": return "lt"; case "gt": return "le"; case "le": return "gt";
            case "eq": return "ne"; default: return "eq";
        }
    }
    static String condOf(String op) {
        switch (op) {
            case "<": return "lt"; case ">": return "gt"; case "<=": return "le"; case ">=": return "ge";
            case "==": return "eq"; case "!=": return "ne";
            default: return op; // lt gt le ge eq ne
        }
    }
    boolean isCompare(CodegenParser.ExprContext e) {
        return e instanceof CodegenParser.ComparisonOpsContext || e instanceof CodegenParser.EquivalenceOpsContext
            || e instanceof CodegenParser.StringCompOpsContext || e instanceof CodegenParser.StringEquivOpsContext;
    }
    /** Computes the two operands of a comparison; returns {code, left, right, cond} where left and right are registers or 0. */
    String[] compareParts(CodegenParser.ExprContext e) {
        List<CodegenParser.ExprContext> es = e.getRuleContexts(CodegenParser.ExprContext.class);
        String op = e.getChild(1).getText();
        boolean strOp = e instanceof CodegenParser.StringCompOpsContext || e instanceof CodegenParser.StringEquivOpsContext;
        String ca = es.get(0).accept(this), cb = es.get(1).accept(this);
        Ty ta = ty(es.get(0)), tb = ty(es.get(1));
        if (ta.isStr() && tb.isStr()) strOp = true;
        if (strOp)
            return new String[]{hold2(ca, T_INT, cb, "", "r3") + mac("STRCMP", "r3", "r0"), "r0", "0", condOf(op)};
        Ty t = numType(ta, tb);
        String[] plain = ta.isD() == tb.isD() ? plainOperands(es.get(0), ca, es.get(1), cb, condOf(op)) : null;
        if (plain != null) return new String[]{"", "", "", plain[2], plain[0], plain[1]};
        return new String[]{operands(ca, ta, cb, tb, t), t.isD() ? "f0" : "r0", t.isD() ? "f1" : "r1", condOf(op)};
    }
    /** If both sides are literals or register variables, returns {left, right, cond}, with the register first. */
    String[] plainOperands(CodegenParser.ExprContext a, String ca, CodegenParser.ExprContext b, String cb, String cond) {
        String x = operandOf(ca, a), y = operandOf(cb, b);
        if (x == null || y == null) return null;
        boolean rx = isRegVar(x), ry = isRegVar(y);
        if (rx) return new String[]{x, y, cond};
        if (!ry) return null;
        String mirror = cond.equals("lt") ? "gt" : cond.equals("gt") ? "lt" : cond.equals("le") ? "ge" : cond.equals("ge") ? "le" : cond;
        return new String[]{y, x, mirror};
    }
    String operandOf(String code, CodegenParser.ExprContext e) { return operandOf(code, ty(e)); }
    String operandOf(String code, Ty ty) {
        java.util.regex.Matcher m = MOVE_OPND.matcher(code);
        if (!m.matches()) return null;
        String t = m.group(1);
        if (t.matches("-?\\d+")) return ty.isD() ? null : t;
        if (!isRegVar(t)) return null;
        return ty.isD() == isDoubleOperand(t) ? t : null;       // an int register is not a double operand, nor the reverse
    }
    /** Emits code that sets the status register from comparing the two operands; returns {code, cond}. */
    String[] compareSetup(CodegenParser.ExprContext e) {
        String[] p = compareParts(e);
        if (p.length > 4) return new String[]{ln("cmp " + p[4] + ", " + p[5]), p[3]};
        return new String[]{p[0] + ln("cmp " + p[1] + ", " + p[2]), p[3]};
    }
    String compareValue(CodegenParser.ExprContext e) {
        String[] p = compareParts(e);
        return r(e, T_BOOL, p.length > 4 ? mac("COMPARE", p[4], p[3], p[5]) : p[0] + mac("COMPARE", p[1], p[3], p[2]));
    }
    @Override public String visitComparisonOps(CodegenParser.ComparisonOpsContext ctx) { at(ctx); return compareValue(ctx); }
    @Override public String visitEquivalenceOps(CodegenParser.EquivalenceOpsContext ctx) { at(ctx); return compareValue(ctx); }
    @Override public String visitStringCompOps(CodegenParser.StringCompOpsContext ctx) { at(ctx); return compareValue(ctx); }
    @Override public String visitStringEquivOps(CodegenParser.StringEquivOpsContext ctx) { at(ctx); return compareValue(ctx); }

    String jumpFalse(CodegenParser.ExprContext e, String label) { return jump(e, label, false); }
    String jumpTrue(CodegenParser.ExprContext e, String label) { return jump(e, label, true); }
    String jump(CodegenParser.ExprContext e, String label, boolean onTrue) {
        at(e);
        if (e instanceof CodegenParser.ParenthesisContext) return jump(((CodegenParser.ParenthesisContext) e).expr(), label, onTrue);
        if (e instanceof CodegenParser.UnaryOpsContext && e.getChild(0).getText().equals("!"))
            return jump(((CodegenParser.UnaryOpsContext) e).expr(), label, !onTrue);
        if (e instanceof CodegenParser.LogicalAndContext) {
            CodegenParser.LogicalAndContext c = (CodegenParser.LogicalAndContext) e;
            if (!onTrue) return jump(c.expr(0), label, false) + jump(c.expr(1), label, false);
            String skip = newLabel("skip");
            return jump(c.expr(0), skip, false) + jump(c.expr(1), label, true) + lbl(skip);
        }
        if (e instanceof CodegenParser.LogicalOrContext) {
            CodegenParser.LogicalOrContext c = (CodegenParser.LogicalOrContext) e;
            if (onTrue) return jump(c.expr(0), label, true) + jump(c.expr(1), label, true);
            String skip = newLabel("skip");
            return jump(c.expr(0), skip, true) + jump(c.expr(1), label, false) + lbl(skip);
        }
        if (isCompare(e)) {
            String[] c = compareSetup(e);
            return c[0] + ln("jump " + (onTrue ? c[1] : invert(c[1])) + ", " + label);
        }
        String code = e.accept(this);
        if (ty(e).isD()) throw fail("condition must not be a double");
        return code + ln("test r0") + ln("jump " + (onTrue ? "nz" : "z") + ", " + label);
    }
    @Override public String visitLogicalAnd(CodegenParser.LogicalAndContext ctx) {
        at(ctx);
        String[] c = cond(ctx.expr(0), false);
        String rhs = ctx.expr(1).accept(this);
        return r(ctx, T_BOOL, c[0] + ln("#if_cond " + c[1]) + ind(rhs) + ln("#else_cond") + ind(ln("move r0, 0")) + ln("#end_cond"));
    }
    @Override public String visitLogicalOr(CodegenParser.LogicalOrContext ctx) {
        at(ctx);
        String[] c = cond(ctx.expr(0), false);
        String rhs = ctx.expr(1).accept(this);
        return r(ctx, T_BOOL, c[0] + ln("#if_cond " + c[1]) + ind(ln("move r0, -1")) + ln("#else_cond") + ind(rhs) + ln("#end_cond"));
    }
    @Override public String visitTernary(CodegenParser.TernaryContext ctx) {
        at(ctx);
        String[] c = cond(ctx.expr(0), false);
        String a = ctx.expr(1).accept(this), b = ctx.expr(2).accept(this);
        Ty ta = ty(ctx.expr(1)), tb = ty(ctx.expr(2));
        Ty t = ta.isD() || tb.isD() ? T_DOUBLE : (ta.k == K.NIL ? tb : ta);
        return r(ctx, t, c[0] + ln("#if_cond " + c[1]) + ind(a + coerce(ta, t)) + ln("#else_cond") + ind(b + coerce(tb, t)) + ln("#end_cond"));
    }

    // ------------------------------------------------------------------ casts
    String cast(ParserRuleContext ctx, CodegenParser.ExprContext e, Ty target) {
        String c = e.accept(this);
        Ty f = ty(e);
        String code = c;
        if (target.isStr()) code += toStr(f);
        else if (target.isD()) {
            if (f.isStr()) code += mac("PARSE_FLOAT", "r0");
            else code = coerceTo(code, f, T_DOUBLE);
        } else {
            if (f.isStr()) code += mac("PARSE_INT", "r0");
            else if (f.isD()) code += ln("move r0, f0");
        }
        return r(ctx, target, code);
    }
    @Override public String visitStringCast(CodegenParser.StringCastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_STRING); }
    @Override public String visitCharCast(CodegenParser.CharCastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_CHAR); }
    @Override public String visitByteCast(CodegenParser.ByteCastContext ctx) { at(ctx); return r(ctx, T_INT, cast(ctx, ctx.expr(), T_INT) + ln("and r0, 255")); }
    @Override public String visitShortCast(CodegenParser.ShortCastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_INT); }
    @Override public String visitIntegerCast(CodegenParser.IntegerCastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_INT); }
    @Override public String visitLongCast(CodegenParser.LongCastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_INT); }
    @Override public String visitInt16Cast(CodegenParser.Int16CastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_INT); }
    @Override public String visitInt32Cast(CodegenParser.Int32CastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_INT); }
    @Override public String visitInt64Cast(CodegenParser.Int64CastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_INT); }
    @Override public String visitDoubleCast(CodegenParser.DoubleCastContext ctx) { at(ctx); return cast(ctx, ctx.expr(), T_DOUBLE); }

    // ------------------------------------------------------------------ calls
    /** Evaluates arguments left to right and leaves argument i in r(i+first) or f(i+first). */
    String evalArgs(List<CodegenParser.ExprContext> args, Ty[] want, int first) {
        StringBuilder b = new StringBuilder();
        Ty[] got = new Ty[args.size()];
        for (int i = 0; i < args.size(); i++) {
            b.append(args.get(i).accept(this));
            Ty t = ty(args.get(i));
            if (want != null && i < want.length && want[i] != null) { b.append(coerce(t, want[i])); t = want[i]; }
            got[i] = t;
            b.append(push(t));
        }
        for (int i = args.size() - 1; i >= 0; i--) b.append(ln("pop " + (got[i].isD() ? "f" : "r") + (i + first)));
        lastArgTypes = got;
        return b.toString();
    }
    Ty[] lastArgTypes;
    String addrArg(CodegenParser.ExprContext e) {
        if (e instanceof CodegenParser.VariableRValueContext) {
            String name = ((CodegenParser.VariableRValueContext) e).variable().existingID().getText();
            Sym s = lookup(name);
            if (s != null && s.kind != CONST) { types.put(e, s.ty); return addrOfVar(s); }
        }
        String c = e.accept(this);
        Sym tmp = tempStack(ty(e));
        return c + storeVar(tmp) + ln("add r0, sf, " + tmp.off);
    }
    String userCall(Fn f, List<CodegenParser.ExprContext> args, ParserRuleContext node) {
        int nfixed = f.vararg ? f.ptypes.size() - 1 : f.ptypes.size();
        if (f.vararg ? args.size() < nfixed : args.size() != nfixed) throw fail("function " + f.name + " expects " + (f.vararg ? "at least " : "") + nfixed + " arguments");
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < nfixed; i++) {
            if (f.inout.get(i)) b.append(addrArg(args.get(i))).append(ln("push r0"));
            else b.append(gen(args.get(i), f.ptypes.get(i))).append(push(f.ptypes.get(i)));
        }
        if (f.vararg) {
            // extra arguments are passed as a list of strings named "varargs"
            Sym tmp = temp(T_INT);
            b.append(call("newVector", "4")).append(storeVar(tmp));
            for (int i = nfixed; i < args.size(); i++)
                b.append(args.get(i).accept(this)).append(toStr(ty(args.get(i)))).append(ln("move r2, r0")).append(loadVar0(tmp, "r1")).append(call("vectorAdd", "r1", "r2"));
            b.append(loadVar0(tmp, "r0")).append(ln("push r0"));
        }
        b.append(ln("call " + f.label));
        if (f.ptypes.size() > 0) b.append(ln("add sp, " + f.ptypes.size()));
        return r(node, f.ret, b.toString());
    }
    String callNamed(CodegenParser.FunctionCallContext fc, ParserRuleContext node) {
        at(fc);
        String name = fc.existingID().getText();
        List<CodegenParser.ExprContext> args = fc.expr0List().expr();
        if (curClass != null) {
            Fn m = findMethod(curClass, name);
            if (m != null) {
                if (m.isStatic) return userCall(m, args, node);
                return methodCall(node, ln("load r0, " + sfRef(cur.thisOff)), new Ty(K.CLASS, null, null, curClass.name), fc);
            }
        }
        Fn f = funcs.get(name);
        if (f != null) return userCall(f, args, node);
        String code = builtin(name, args, node);
        if (code == null) throw fail("unknown function " + name);
        return code;
    }
    @Override public String visitFunctionCallRValue(CodegenParser.FunctionCallRValueContext ctx) {
        at(ctx);
        return callNamed(ctx.functionCall(), ctx);
    }
    @Override public String visitFormat(CodegenParser.FormatContext ctx) {
        at(ctx);
        return r(ctx, T_STRING, genFormat(ctx.expr()));
    }
    static final Pattern FMT_SPEC = Pattern.compile("^(?:(.)?([<>^]))?([+\\- ])?(#)?(0)?(\\d+)?(?:\\.(\\d+))?([a-zA-Z])?$");
    /**
     * Compiles format("{0:d} {1:.2f}", ...) with a literal format string into a call of string.asm's format(). Its
     * fields {n}, {n:d}, {n:f} and {n:s} (with alignment, sign, zero fill, width and precision) take a string, an
     * integer, a double and a string. A field it cannot show that way is turned into a string first, applying its
     * format specification.
     */
    String genFormat(List<CodegenParser.ExprContext> es) {
        CodegenParser.ExprContext fe = es.get(0);
        if (!(fe instanceof CodegenParser.StringContext)) throw fail("the format string must be a string literal");
        String t = fe.getText();
        String fmt = unescape(t.substring(t.indexOf('"') + 1, t.length() - 1));
        int n = es.size() - 1;
        Ty[] ats = new Ty[n];
        String[] acode = new String[n], aop = new String[n];
        boolean pure = true;
        for (int k = 0; k < n; k++) {
            acode[k] = es.get(k + 1).accept(this);
            ats[k] = ty(es.get(k + 1));
            aop[k] = operandOf(acode[k], ats[k]);
            if (aop[k] == null && ats[k].isStr()) {          // a string literal can be an argument of the call as it is
                java.util.regex.Matcher sm = STRING_LITERAL_LOAD.matcher(acode[k]);
                if (sm.matches()) aop[k] = sm.group(1);
            }
            if (CLOBBERS.matcher(acode[k]).find()) pure = false;
        }
        // Split the format string into literal text and fields.
        List<Object[]> segs = new ArrayList<>();   // {literal} or {argument index, spec}
        StringBuilder lit = new StringBuilder();
        int auto = 0;
        int[] uses = new int[n];
        for (int p = 0; p < fmt.length(); p++) {
            char c = fmt.charAt(p);
            if (c == '{' && p + 1 < fmt.length() && fmt.charAt(p + 1) == '{') { lit.append('{'); p++; continue; }
            if (c == '}' && p + 1 < fmt.length() && fmt.charAt(p + 1) == '}') { lit.append('}'); p++; continue; }
            if (c != '{') { lit.append(c); continue; }
            int e = fmt.indexOf('}', p);
            if (e < 0) throw fail("unterminated { in format string");
            String field = fmt.substring(p + 1, e);
            p = e;
            if (lit.length() > 0) { segs.add(new Object[]{lit.toString()}); lit.setLength(0); }
            String idx = field, spec = "";
            int colon = field.indexOf(':');
            if (colon >= 0) { idx = field.substring(0, colon); spec = field.substring(colon + 1); }
            int ai = idx.isEmpty() ? auto++ : Integer.parseInt(idx.trim());
            if (ai >= n) throw fail("format string refers to argument " + ai + " but only " + n + " were given");
            uses[ai]++;
            segs.add(new Object[]{ai, spec});
        }
        if (lit.length() > 0) segs.add(new Object[]{lit.toString()});
        int fields = 0;
        for (Object[] sg : segs) if (sg.length == 2 || needsArgument((String) sg[0])) fields++;
        if (fields > MAX_FORMAT_FIELDS) return genFormatConcat(es, segs, ats, acode, aop);

        // Values used more than once, or computed after code with calls in it, are kept in temporaries first.
        StringBuilder body = new StringBuilder();
        Sym[] slots = new Sym[n];
        for (int k = 0; k < n; k++)
            if (aop[k] == null && (!pure || uses[k] > 1)) { slots[k] = temp(ats[k]); body.append(assign(acode[k], slots[k])); }
        StringBuilder text = new StringBuilder();
        List<String> ops = new ArrayList<>();
        List<Object[]> reloads = new ArrayList<>();       // stack temporaries that have to come back into a register
        int fieldNo = 0;
        for (Object[] sg : segs) {
            if (sg.length == 1) {
                String l = (String) sg[0];
                if (!needsArgument(l)) { text.append(l); continue; }
                text.append('{').append(ops.size()).append('}');
                ops.add(strConst(l));
                fieldNo++;
                continue;
            }
            int k = (Integer) sg[0]; String spec = (String) sg[1];
            Ty at = ats[k];
            String load = aop[k] != null ? ln("move " + (at.isD() ? "f0" : "r0") + ", " + aop[k]) : slots[k] != null ? loadVar(slots[k]) : acode[k];
            boolean last = ++fieldNo == fields;
            String direct = formatSpec(at, spec, ops.size());
            if (direct != null) {
                boolean dbl = direct.endsWith("f}");
                text.append(direct);
                if (aop[k] != null && at.isD() == dbl) ops.add(aop[k]);                  // the value itself
                else stash(body, ops, reloads, load + (dbl && !at.isD() ? coerce(at, T_DOUBLE) : ""), dbl, last);
                continue;
            }
            text.append("{" + ops.size() + "}");
            stash(body, ops, reloads, fmtField(at, load, spec), false, last);
        }
        StringBuilder out = new StringBuilder(body);
        for (Object[] rl : reloads) out.append(loadVar0((Sym) rl[0], (String) rl[1]));
        List<String> all = new ArrayList<>();
        all.add(strConst(text.toString())); all.addAll(ops);
        return out.append(call("format", all.toArray(new String[0]))).toString();
    }
    private static final Pattern STRING_LITERAL_LOAD = Pattern.compile("\tmove r0, (\"(?:[^\"\\\\]|\\\\.)*\")\n");
    /** Computes a value into r0/f0 and keeps it for the call: in r0/f0 itself if it is the last one, else in a temporary. */
    void stash(StringBuilder body, List<String> ops, List<Object[]> reloads, String code, boolean dbl, boolean last) {
        body.append(code);
        if (last) { ops.add(dbl ? "f0" : "r0"); return; }
        Sym tv = temp(dbl ? T_DOUBLE : T_INT);
        body.setLength(body.length() - code.length());
        body.append(assign(code, tv));
        if (tv.reg) { ops.add(tv.asm); return; }
        String reg = (dbl ? "f" : "r") + (5 + reloads.size());
        reloads.add(new Object[]{tv, reg});
        ops.add(reg);
    }
    /**
     * The field of the format text, such as {1:>8.2f}, that format() can show for a value of type t, or null when the
     * value has to be turned into a string first. format() has no fill characters, # or other bases, and no zero
     * fill with centering.
     */
    String formatSpec(Ty t, String spec, int index) {
        java.util.regex.Matcher m = FMT_SPEC.matcher(spec);
        if (!m.matches()) return null;
        String fill = m.group(1), align = m.group(2), sign = m.group(3), width = m.group(6) == null ? "" : m.group(6), prec = m.group(7);
        boolean alt = m.group(4) != null, zero = m.group(5) != null;
        char type = m.group(8) == null ? 0 : m.group(8).charAt(0);
        if (fill != null || alt) return null;
        String plus = "+".equals(sign) || " ".equals(sign) ? sign : "";
        boolean left = "<".equals(align), center = "^".equals(align);
        String id = "{" + index;
        if (t.isStr() && (type == 0 || type == 's')) {
            if (!plus.isEmpty() || zero) return null;
            String p = prec == null ? "" : "." + prec + "s";                               // the precision truncates
            if (width.isEmpty()) return id + (p.isEmpty() ? "" : ":" + p) + "}";
            return id + ":" + (center ? "^" : ">".equals(align) ? ">" : "<") + width + p + "}";  // strings are left aligned unless asked
        }
        boolean intLike = t.k == K.INT || t.k == K.ENUM;
        if ((intLike && (type == 0 || type == 'd')) || ((intLike || t.isD()) && type == 'f')) {
            if (zero && (left || center || width.isEmpty())) return null;
            if (type != 'f' && prec != null) return null;
            String body = (left ? "<" : center ? "^" : ">".equals(align) ? ">" : "") + plus + (zero ? "0" : "") + width;
            return id + ":" + body + (type == 'f' ? "." + (prec == null ? "6" : prec) + "f" : "d") + "}";
        }
        return null;
    }
    /** The old way, for formats with more fields than registers: build the result piece by piece. */
    String genFormatConcat(List<CodegenParser.ExprContext> es, List<Object[]> segs, Ty[] ats, String[] acode, String[] aop) {
        StringBuilder out = new StringBuilder();
        Sym[] slots = new Sym[ats.length];
        for (int k = 0; k < ats.length; k++) { slots[k] = temp(ats[k]); out.append(acode[k]).append(storeVar(slots[k])); }
        out.append(ldStr(""));
        for (Object[] sg : segs) {
            if (sg.length == 1) out.append(appendPiece(ldStr((String) sg[0])));
            else { int ai = (Integer) sg[0]; out.append(appendPiece(fmtField(ats[ai], loadVar(slots[ai]), (String) sg[1]))); }
        }
        return out.toString();
    }
    /** Most fields one call of format() takes: the values go in r5-r14, below the registers that hold variables. */
    static final int MAX_FORMAT_FIELDS = 10;   // r5..r14, below the register variables (r15 and up)
    /**
     * format() treats {...} in its text as a field, so literal text with a brace is passed as a value instead of
     * being left in the format text.
     */
    static boolean needsArgument(String literal) { return literal.indexOf('{') >= 0 || literal.indexOf('}') >= 0; }
    /** Appends the string produced by pieceCode (in r0) to the accumulated result held in the previous r0. */
    String appendPiece(String pieceCode) {
        return hold2("", T_STRING, pieceCode, "", "r4") + strcat("r4", "r0");
    }
    String fmtField(Ty t, String load, String spec) {
        java.util.regex.Matcher m = FMT_SPEC.matcher(spec);
        if (!m.matches()) throw fail("unsupported format specification {" + spec + "}");
        String fill = m.group(1), align = m.group(2), sign = m.group(3);
        boolean alt = m.group(4) != null, zero = m.group(5) != null;
        int width = m.group(6) == null ? 0 : Integer.parseInt(m.group(6));
        int prec = m.group(7) == null ? -1 : Integer.parseInt(m.group(7));
        char type = m.group(8) == null ? 0 : m.group(8).charAt(0);
        StringBuilder b = new StringBuilder(load);
        boolean numeric = t.isNum() && t.k != K.CHAR;
        switch (type) {
            case 0: case 's':
                b.append(toStr(t));
                if (prec >= 0 && (type == 's' || t.isStr())) b.append(mac("SUBSTRING", "r0", "0", String.valueOf(prec)));
                break;
            case 'd':
                if (t.isD()) b.append(ln("move r0, f0"));
                b.append(toStr(T_INT)); numeric = true;
                if ("+".equals(sign)) b.append(rt("plus"));
                break;
            case 'f':
                if (!t.isD()) b.append(coerce(t, T_DOUBLE));
                b.append(ln("move r1, " + (prec < 0 ? 6 : prec))).append(mac("FMT_FLOAT", "f0")); numeric = true;
                if ("+".equals(sign)) b.append(rt("plus"));
                break;
            case 'x': case 'X': case 'b': case 'o': {
                int base = type == 'b' ? 2 : type == 'o' ? 8 : 16;
                if (t.isD()) b.append(ln("move r0, f0"));
                b.append(ln("move r1, r0")).append(ln("move r2, " + base)).append(ln("move r3, " + (type == 'X' ? 1 : 0))).append(rt("itoa"));
                if (alt) b.append(strcat(strConst(type == 'b' ? "0b" : type == 'o' ? "0o" : type == 'X' ? "0X" : "0x"), "r0"));
                numeric = true; break;
            }
            case 'c': b.append(ln("move r1, r0")).append(rt("cp2s")); break;
            case 'e': case 'E': case 'g': case 'G':
                if (!t.isD()) b.append(coerce(t, T_DOUBLE));
                b.append(ln("move f1, f0")).append(ln("move r1, " + (prec < 0 ? 6 : prec))).append(rt(type == 'e' || type == 'E' ? "fmt_e" : "fmt_g"));
                if (type == 'E' || type == 'G') b.append(mac("TO_UPPER_STR", "r0"));
                numeric = true;
                if ("+".equals(sign)) b.append(rt("plus"));
                break;
            default: throw fail("unsupported format type '" + type + "'");
        }
        if (width > 0) {
            int al = align == null ? ((zero || numeric) ? 1 : 0) : (align.equals("<") ? 0 : align.equals(">") ? 1 : 2);
            int fc = fill != null ? fill.codePointAt(0) : (zero ? '0' : ' ');
            b.append(ln("move r1, r0")).append(ln("move r2, " + width)).append(ln("move r3, " + al)).append(ln("move r4, " + fc))
             .append(ln("move r5, " + (zero && fill == null ? 1 : 0))).append(rt("pad"));
        }
        return b.toString();
    }
    /** Calls a CPUSim64 library function that takes a format string and a variable number of values. */
    String varCall(String fn, List<CodegenParser.ExprContext> args) {
        StringBuilder b = new StringBuilder();
        Ty[] got = new Ty[args.size()];
        for (int i = 0; i < args.size(); i++) {
            b.append(args.get(i).accept(this));
            Ty t = ty(args.get(i));
            if (t.k == K.BOOL) { b.append(toStr(t)); t = T_STRING; }
            got[i] = t;
            b.append(push(t));
        }
        StringBuilder names = new StringBuilder();
        for (int i = args.size() - 1; i >= 0; i--) b.append(ln("pop " + (got[i].isD() ? "f" : "r") + (i + 5)));
        for (int i = 0; i < args.size(); i++) names.append(i > 0 ? ", " : "").append(got[i].isD() ? "f" : "r").append(i + 5);
        return b.append(ln("#call " + fn + "(" + names + ")")).toString();
    }

    // ------------------------------------------------------------------ built-in functions
    static final Set<String> MATH1 = new HashSet<>(Arrays.asList("sqrt", "sin", "cos", "tan", "asin", "acos", "atan",
        "sinh", "cosh", "tanh", "asinh", "acosh", "atanh", "exp", "log", "log10", "fabs", "floor", "ceil", "round"));
    static final Set<String> CLASSIFY = new HashSet<>(Arrays.asList("isdigit", "isalpha", "isalnum", "isspace",
        "isupper", "islower", "ispunct", "isctrl"));
    static final Ty[] D1 = {T_DOUBLE}, D2 = {T_DOUBLE, T_DOUBLE};

    int elemKind(Ty t) {
        switch (t.k) {
            case DOUBLE: return 1; case STRING: return 2; case CHAR: return 3; case BOOL: return 4; default: return 0;
        }
    }
    String fromBits(Ty t) { return t.isD() ? ln("push r0") + ln("pop f0") : ""; }

    String builtin(String name, List<CodegenParser.ExprContext> a, ParserRuleContext node) {
        int n = a.size();
        if (MATH1.contains(name) && n == 1)
            return r(node, T_DOUBLE, evalArgs(a, D1, 1) + ln("#call " + name + "(f1)"));
        if (CLASSIFY.contains(name) && n == 1)
            return r(node, T_BOOL, evalArgs(a, null, 1) + rt(name));
        switch (name) {
            case "trunc": return r(node, T_DOUBLE, evalArgs(a, D1, 1) + ln("move r0, f1") + ln("move f0, r0"));
            case "pow": case "atan2": case "fmax": case "fmin":
                return r(node, T_DOUBLE, evalArgs(a, D2, 1) + ln("#call " + name + "(f1, f2)"));
            case "abs": {
                String c = evalArgs(a, null, 1);
                if (lastArgTypes[0].isD()) return r(node, T_DOUBLE, c + ln("#call fabs(f1)"));
                return r(node, T_INT, c + ln("#call abs(r1)"));
            }
            case "max": case "min": {
                String c = evalArgs(a, null, 1);
                if (lastArgTypes[0].isD() || lastArgTypes[1].isD()) {
                    c = evalArgs(a, D2, 1);
                    return r(node, T_DOUBLE, c + ln("#call f" + name + "(f1, f2)"));
                }
                return r(node, T_INT, c + ln("#call " + name + "(r1, r2)"));
            }
            case "pi": return r(node, T_DOUBLE, ldd(Math.PI));
            case "e": return r(node, T_DOUBLE, ldd(Math.E));
            case "random": return r(node, T_DOUBLE, ln("#call random()"));
            case "srand": return r(node, T_VOID, "");
            case "irandom": return r(node, T_INT, evalArgs(a, null, 1) + ln("move r2, r1") + ln("sub r2, 1") + ln("move r1, 0") + ln("#call rand(r1, r2)"));
            case "exit": return r(node, T_VOID, evalArgs(a, null, 1) + ln("#call exit(r1)"));
            case "clock_millis": return r(node, T_INT, ln("int iCLOCK") + ln("div r0, 1000000"));
            case "toOwned": { String c = a.get(0).accept(this); return r(node, ty(a.get(0)), c); }
            case "exception_msg": { String c = a.get(0).accept(this); return r(node, T_STRING, c); }
            case "mask32": { String c = a.get(0).accept(this); return r(node, T_INT, c + ldi("r1", 0xffffffffL) + ln("and r0, r1")); }
            case "ref": case "as_ref": case "deref": case "clone": { String c = a.get(0).accept(this); return r(node, ty(a.get(0)), c); }
            case "chomp": return r(node, T_VOID, "");
            case "cwd": return r(node, T_STRING, ln("move r1, " + strConst("PWD")) + ln("int iENV"));
            case "ltrim": return r(node, T_STRING, evalArgs(a, null, 4) + mac("REPLACE_FIRST", "r4", strConst("^\\s+"), strConst("")));
            case "rtrim": return r(node, T_STRING, evalArgs(a, null, 4) + mac("REPLACE_FIRST", "r4", strConst("\\s+$"), strConst("")));
            case "frombase": return r(node, T_INT, evalArgs(a, null, 1) + rt("frombase"));
            case "list": {
                if (n == 0) return r(node, listOf(T_INT), call("newVector", "4"));
                String c0 = a.get(0).accept(this); Ty et = ty(a.get(0));
                Sym tmp = temp(T_INT);
                StringBuilder b = new StringBuilder(call("newVector", "" + Math.max(4, n))).append(storeVar(tmp));
                for (int k = 0; k < n; k++) b.append(gen(a.get(k), et)).append(bitsToR2(et)).append(loadVar0(tmp, "r1")).append(call("vectorAdd", "r1", "r2"));
                return r(node, listOf(et), b.append(loadVar0(tmp, "r0")).toString());
            }
            case "defined": { String c = a.get(0).accept(this); return r(node, T_BOOL, c + mac("TO_BOOLEAN", "r0")); }
            case "ord": { String c = a.get(0).accept(this); return r(node, T_INT, c); }
            case "chr": { String c = a.get(0).accept(this); return r(node, T_CHAR, c); }
            case "printf": return r(node, T_VOID, varCall("printf", a));
            case "sprintf": return r(node, T_STRING, varCall("sprintf", a));
            case "stoi": case "stol": return r(node, T_INT, evalArgs(a, null, 4) + mac("PARSE_INT", "r4"));
            case "stod": return r(node, T_DOUBLE, evalArgs(a, null, 4) + mac("PARSE_FLOAT", "r4"));
            case "tohex": return r(node, T_STRING, evalArgs(a, null, 1) + ln("move r2, 16") + ln("move r3, 1") + rt("itoa") + ln("move r1, r0") + ln("move r2, 8") + ln("move r3, 1") + ln("move r4, 48") + ln("move r5, 0") + rt("pad"));
            // ---- strings
            case "strlen": { String c = a.get(0).accept(this); return r(node, T_INT, c + mac("STRLEN", "r0")); }
            case "isempty": { String c = a.get(0).accept(this); return r(node, T_BOOL, c + mac("STRLEN", "r0") + mac("TO_NOT_BOOLEAN", "r0")); }
            case "char_at": case "codepoint_at":
                return r(node, name.equals("char_at") ? T_CHAR : T_INT, evalArgs(a, null, 1)
                    + ln("add r1, 1") + ln("mult r1, 8") + ln("add r1, r2") + ln("ldb r0, r1[0]"));
            case "substr": return r(node, T_STRING, evalArgs(a, null, 4) + ln("sub r6, r5") + mac("SUBSTRING", "r4", "r5", "r6"));
            case "substrByLen": return r(node, T_STRING, evalArgs(a, null, 4) + mac("SUBSTRING", "r4", "r5", "r6"));
            case "prefix": return r(node, T_STRING, evalArgs(a, null, 4) + mac("PREFIX", "r4", "r5"));
            case "suffix": return r(node, T_STRING, evalArgs(a, null, 4) + mac("SUFFIX", "r4", "r5"));
            case "right_tail": return r(node, T_STRING, evalArgs(a, null, 4) + mac("SUBSTRING", "r4", "r5", "-1"));
            case "find": case "rfind": {
                String c = evalArgs(a, null, 4);
                boolean str = lastArgTypes[1].isStr();
                boolean last = name.equals("rfind");
                String macro = str ? (last ? "LAST_SUBSTRING_SEARCH" : "SUBSTRING_SEARCH") : (last ? "LAST_CHAR_SEARCH" : "CHAR_SEARCH");
                if (last) return r(node, T_INT, c + mac("STRLEN", "r4") + mac(macro, "r4", "r5", "r0"));
                return r(node, T_INT, c + mac(macro, "r4", "r5", "0"));
            }
            case "compareto": return r(node, T_INT, evalArgs(a, null, 4) + mac("STRCMP", "r4", "r5"));
            case "trim": return r(node, T_STRING, evalArgs(a, null, 4) + mac("TRIM", "r4"));
            case "toupper": case "tolower": {
                String c = evalArgs(a, null, 4);
                String u = name.equals("toupper") ? "UPPER" : "LOWER";
                Ty t = lastArgTypes[0];
                if (t.isStr()) return r(node, T_STRING, c + mac("TO_" + u + "_STR", "r4"));
                return r(node, t, c + mac("TO_" + u, "r4"));
            }
            case "repeat": case "repeatString": {
                String c = evalArgs(a, null, 1);
                if (!lastArgTypes[0].isStr()) c += ln("push r2") + rt("cp2s") + ln("move r1, r0") + ln("pop r2");
                return r(node, T_STRING, c + rt("str_repeat"));
            }
            // ---- lists
            case "push": case "unshift": {
                String l = a.get(0).accept(this);
                Ty lt = ty(a.get(0));
                if (!lt.isList()) throw fail(name + " needs a list");
                String v = gen(a.get(1), lt.a);
                return r(node, T_VOID, l + ln("push r0") + v + bitsToR2(lt.a) + ln("pop r1") + (name.equals("push") ? call("vectorAdd", "r1", "r2") : call("vectorAddAt", "r1", "0", "r2")));
            }
            case "pop": case "shift": case "back": case "peek": case "front": case "peek_front": {
                String l = a.get(0).accept(this);
                Ty lt = ty(a.get(0));
                if (!lt.isList()) throw fail(name + " needs a list");
                String fn = name.equals("peek") ? "back" : name.equals("peek_front") ? "front" : name;
                String op = fn.equals("pop") ? call("vectorRemoveAtEnd", "r0") : fn.equals("shift") ? call("vectorRemoveAt", "r0", "0")
                    : fn.equals("back") ? call("vectorLast", "r0") : call("vectorFirst", "r0");
                return r(node, lt.a, l + op + statusCheck("empty") + fromBits(lt.a));
            }
            case "isEmptyList": { String c = a.get(0).accept(this); return r(node, T_BOOL, c + call("vectorIsEmpty", "r0")); }
            case "clearList": { String c = a.get(0).accept(this); return r(node, T_VOID, c + call("clearVector", "r0")); }
            case "listContains": {
                String l = a.get(0).accept(this);
                Ty lt = ty(a.get(0));
                String v = gen(a.get(1), lt.a);
                if (!lt.a.isStr())       // integers, doubles and references are compared word by word
                    return r(node, T_BOOL, l + ln("push r0") + v + bitsToR2(lt.a) + ln("pop r1") + call("vectorIndexOf", "r1", "r2", "0") + mac("COMPARE", "r0", "nn", "0"));
                return r(node, T_BOOL, l + ln("push r0") + v + bitsToR2(lt.a) + ln("pop r1") + ln("move r3, 1") + rt("list_contains"));
            }
            case "listToString": {
                String l = a.get(0).accept(this);
                Ty lt = ty(a.get(0));
                return r(node, T_STRING, l + ln("move r1, r0") + ln("move r2, " + elemKind(lt.a)) + rt("list_tostr"));
            }
            case "sort": case "sortNumeric": {
                String l = a.get(0).accept(this);
                Ty lt = ty(a.get(0));
                return r(node, lt, l + ln("move r1, r0") + ln("move r2, " + elemKind(lt.a)) + rt("list_sort"));
            }
            case "join": {
                String c = evalArgs(a, null, 1);
                return r(node, T_STRING, c + ln("move r3, r1") + ln("move r1, r2") + ln("move r2, r3") + rt("list_join"));
            }
            case "loadAtomic": { String c = a.get(0).accept(this); return r(node, ty(a.get(0)), c); }
            case "storeAtomic": case "addAtomic": case "subAtomic": {
                String ad = atomAddr(a.get(0));
                Ty t = ty(a.get(0));
                String v = gen(a.get(1), t);
                String op = name.equals("addAtomic") ? "add" : name.equals("subAtomic") ? "sub" : "";
                String body = op.isEmpty() ? ln("move r0, r1") : ln("load r0, r2[0]") + ln(op + " r0, r1");
                if (t.isD()) throw fail(name + " on doubles is not supported");
                return r(node, T_VOID, ad + ln("push r0") + v + ln("move r1, r0") + ln("pop r2") + body + ln("store r0, r2[0]"));
            }
            // ---- files
            case "openFileRead": case "openBinaryFileRead": case "openFileWrite": case "openBinaryFileWrite": {
                int mode = name.equals("openFileRead") ? 0 : name.equals("openFileWrite") ? 1 : name.equals("openBinaryFileRead") ? 2 : 3;
                if (n == 1) return r(node, T_INT, gen(a.get(0), T_STRING) + ln("move r1, r0") + ln("move r2, " + mode) + rt("open"));
                return r(node, T_BOOL, addrArg(a.get(0)) + ln("push r0") + gen(a.get(1), T_STRING) + ln("move r1, r0") + ln("move r2, " + mode) + rt("open")
                    + ln("pop r3") + ln("store r0, r3[0]") + mac("COMPARE", "r0", "nn", "0"));
            }
            case "createFile": return r(node, T_BOOL, gen(a.get(0), T_STRING) + ln("move r1, r0") + rt("create_file"));
            case "close": return r(node, T_VOID, gen(a.get(0), T_INT) + ln("move r1, r0") + ln("#call closeFile(r1)"));
            case "isBad": return r(node, T_BOOL, gen(a.get(0), T_INT) + mac("COMPARE", "r0", "n", "0"));
            case "isGood": return r(node, T_BOOL, gen(a.get(0), T_INT) + mac("COMPARE", "r0", "nn", "0"));
            case "getcodepoint": case "getbyte": case "getbyteNoCheck": {
                String size = name.equals("getcodepoint") ? "0" : "1";
                String port = n >= 2 ? gen(a.get(1), T_INT) + ln("move r2, r0") : ln("move r2, 0");
                String eof = newLabel("eof"), end = newLabel("gend");
                return r(node, T_BOOL, addrArg(a.get(0)) + ln("push r0") + port + mac(size.equals("0") ? "IN0" : "IN1", "r0", "r2") + ln("cmp r0, -1") + ln("jump z, " + eof)
                    + ln("pop r3") + ln("store r0, r3[0]") + ln("move r0, -1") + ln("jump " + end)
                    + lbl(eof) + ln("pop r3") + ln("move r0, -1") + ln("store r0, r3[0]") + ln("move r0, 0") + lbl(end));
            }
            case "putbyte": case "putcodepoint": case "putchar": {
                String size = name.equals("putbyte") ? "1" : "0";
                String port = n >= 2 ? gen(a.get(1), T_INT) + ln("move r2, r0") : ln("move r2, 1");
                return r(node, T_VOID, gen(a.get(0), T_INT) + ln("push r0") + port + ln("pop r1") + mac(size.equals("0") ? "OUT0" : "OUT1", "r1", "r2"));
            }
            case "print": case "printLine": {
                if (n != 2) return null;
                return r(node, T_VOID, gen(a.get(0), T_STRING) + ln("push r0") + gen(a.get(1), T_INT) + ln("move r2, r0") + ln("pop r1")
                    + ln(name.equals("print") ? "#call fputs(r2, r1)" : "#call fputline(r2, r1)"));
            }
            case "filesize": {
                String c = a.get(0).accept(this);
                if (!ty(a.get(0)).isStr()) throw fail("filesize of an open file handle is not supported");
                return r(node, T_INT, c + ln("move r1, r0") + rt("filesize"));
            }
            case "fread": case "fwrite":
                return r(node, T_INT, evalArgs(a, new Ty[]{null, T_INT, T_INT}, 1) + rt(name));
            case "buffer_get": {
                String c = evalArgs(a, new Ty[]{null, T_INT}, 0);
                return r(node, T_INT, c + ln("move r0, r0") + ln("move r1, r1") + rt("list_at") + ln("load r0, r0[0]"));
            }
            case "buffer_set": {
                String c = evalArgs(a, new Ty[]{null, T_INT, T_INT}, 0);
                return r(node, T_INT, c + ln("push r2") + rt("list_at") + ln("pop r2") + ln("and r2, 255") + ln("store r2, r0[0]") + ln("move r0, r2"));
            }
            case "exec_backtick": return r(node, T_STRING, gen(a.get(0), T_STRING) + ln("move r1, r0") + rt("exec"));
            // ---- tuples
            case "tuple": { String c = buildTuple(a, null); return r(node, lastTupleTy, c); }
            case "tupleToString": {
                String c = a.get(0).accept(this); Ty tt = ty(a.get(0));
                if (!tt.isTuple()) throw fail("tupleToString needs a tuple");
                Sym tmp = temp(T_INT);
                StringBuilder b = new StringBuilder(c).append(storeVar(tmp)).append(ldStr("<"));
                for (int i = 0; i < tt.elems.size(); i++) {
                    if (i > 0) b.append(appendPiece(ldStr(", ")));
                    b.append(appendPiece(loadVar0(tmp, "r0") + ln("load r0, r0[" + i + "]") + ln("move r1, " + elemKind(tt.elems.get(i))) + rt("elem2s")));
                }
                b.append(appendPiece(ldStr(">")));
                return r(node, T_STRING, b.toString());
            }
            // ---- maps
            case "isEmptyMap": { String c = a.get(0).accept(this); return r(node, T_BOOL, c + call("hashMapIsEmpty", "r0")); }
            case "clearMap": { String c = a.get(0).accept(this); return r(node, T_VOID, c + call("hashMapClear", "r0")); }
            case "mapContains": {
                String m = a.get(0).accept(this); Ty mt = ty(a.get(0));
                return r(node, T_BOOL, m + ln("push r0") + gen(a.get(1), mt.a) + ln("move r2, r0") + ln("pop r1") + call("hashMapContains", "r1", "r2"));
            }
            case "mapRemove": {
                String m = a.get(0).accept(this); Ty mt = ty(a.get(0));
                return r(node, T_VOID, m + ln("push r0") + gen(a.get(1), mt.a) + ln("move r2, r0") + ln("pop r1") + call("hashMapRemove", "r1", "r2"));
            }
            case "mapToString": {
                String m = a.get(0).accept(this); Ty mt = ty(a.get(0));
                return r(node, T_STRING, m + ln("move r1, r0") + ln("move r2, " + elemKind(mt.a)) + ln("move r3, " + elemKind(mt.b)) + rt("map_tostr"));
            }
            case "sortedKeys": case "sortedNumericKeys": {
                String m = a.get(0).accept(this); Ty mt = ty(a.get(0));
                return r(node, listOf(mt.a), m + call("hashMapKeys", "r0") + ln("move r1, r0") + ln("move r2, " + (mt.a.isStr() ? 2 : 0)) + rt("list_sort"));
            }
            // ---- casts spelled as functions
            case "Double": return cast(node, a.get(0), T_DOUBLE);
            case "Int": case "Long": case "Int16": case "Int32": case "Int64": case "Short": case "UInt8": case "USize": case "SubscriptInt":
                return cast(node, a.get(0), T_INT);
            case "Char": return cast(node, a.get(0), T_CHAR);
            case "String": return cast(node, a.get(0), T_STRING);
            // ---- program arguments
            case "program_args_equal": case "program_args_not_equal": case "program_args_equal_or_more": case "program_args_less_than": {
                String cond = name.endsWith("_not_equal") ? "ne" : name.endsWith("_equal") ? "eq" : name.endsWith("_or_more") ? "ge" : "lt";
                return r(node, T_BOOL, evalArgs(a, null, 1) + ln("int iARGC") + ln("sub r0, 1") + mac("COMPARE", "r0", cond, "r1"));
            }
            case "program_arg": return r(node, T_STRING, evalArgs(a, null, 4) + call("args", "r4"));
            case "binmode": case "utf8mode": case "utfmode": case "imbue": case "global": case "flush": return r(node, T_VOID, "");
            // ---- input
            case "getline": {
                if (n == 1) return r(node, T_BOOL, addrArg(a.get(0)) + ln("move r1, r0") + ln("move r2, 0") + rt("getline"));
                return r(node, T_BOOL, addrArg(a.get(0)) + ln("push r0") + gen(a.get(1), T_INT) + ln("move r2, r0") + ln("pop r1") + rt("getline"));
            }
            case "prompt": return r(node, T_STRING, evalArgs(a, null, 1) + rt("prompt"));
            // ---- regular expressions (patterns are strings)
            case "match": return r(node, T_BOOL, evalArgs(a, null, 4) + mac("MATCHES", "r4", "r5"));
            case "replaceAll": return r(node, T_STRING, evalArgs(a, null, 4) + mac("REPLACE_ALL", "r4", "r5", "r6"));
            case "replaceFirst": return r(node, T_STRING, evalArgs(a, null, 4) + mac("REPLACE_FIRST", "r4", "r5", "r6"));
            case "findFirst": return r(node, listOf(T_STRING), evalArgs(a, null, 1) + rt("find_first"));
            case "findAll": return r(node, listOf(T_STRING), evalArgs(a, null, 1) + rt("find_all"));
            case "split": return r(node, listOf(T_STRING), evalArgs(a, null, 4) + ln("move r3, -1") + mac("SPLIT", "r4", "r5") + ln("move r1, r0") + rt("arr2list"));
            case "tobase": return r(node, T_STRING, evalArgs(a, null, 1) + ln("move r3, 0") + rt("itoa"));
            case "stoi_w_default": case "stol_w_default": case "stod_w_default": {
                boolean dbl = name.startsWith("stod");
                String c = evalArgs(a, dbl ? new Ty[]{null, T_DOUBLE} : null, 4);
                String re = dbl ? "^[+-]?([0-9]+\\.?[0-9]*|\\.[0-9]+)([eE][+-]?[0-9]+)?$" : "^[+-]?[0-9]+$";
                return r(node, dbl ? T_DOUBLE : T_INT, c + mac("MATCHES", "r4", strConst(re)) + ln("#if_cond r0")
                    + ind(mac(dbl ? "PARSE_FLOAT" : "PARSE_INT", "r4")) + ln("#else_cond")
                    + ind(ln(dbl ? "move f0, f5" : "move r0, r5")) + ln("#end_cond"));
            }
            default: return null;
        }
    }

    String atomAddr(CodegenParser.ExprContext e) {
        if (e instanceof CodegenParser.StaticMemberAccessRValueContext) {
            e.accept(this);
            List<CodegenParser.ExistingIDContext> ids = ((CodegenParser.StaticMemberAccessRValueContext) e).staticMemberAccess().existingID();
            Sym f = findField(classes.get(ids.get(ids.size() - 2).getText()), ids.get(ids.size() - 1).getText());
            return ln("move r0, " + f.label);
        }
        return addrArg(e);
    }

    // ------------------------------------------------------------------ run-time library
    static final Map<String, String[]> RT_DEPS = new HashMap<>();
    static {
        
        RT_DEPS.put("list_at", new String[]{"oob"});
        RT_DEPS.put("oob", new String[]{"throw"});
        RT_DEPS.put("empty", new String[]{"throw"});
        RT_DEPS.put("pad", new String[]{"cp2s", "str_repeat"});
        RT_DEPS.put("itoa", new String[]{"cp2s"});
        RT_DEPS.put("map_tostr", new String[]{"list_sort", "elem2s"});
        RT_DEPS.put("elem2s", new String[]{"dtos", "cp2s", "bool2s"});
        RT_DEPS.put("list_tostr", new String[]{"elem2s"});
        RT_DEPS.put("find_first", new String[]{"re_groups"});
        RT_DEPS.put("find_all", new String[]{"re_groups"});
        RT_DEPS.put("create_file", new String[]{"open"});
        RT_DEPS.put("filesize", new String[]{"open"});
        RT_DEPS.put("exec", new String[]{"open"});
        RT_DEPS.put("fmt_g", new String[]{"fmt_e", "strip0"});
    }
    static String rtl(String s) { return s + ":\n"; }
    static String i(String s) { return "\t" + s + "\n"; }

    String classFn(String name, int[][] ranges) {
        StringBuilder b = new StringBuilder(rtl("__rt_" + name));
        String yes = "__rt_" + name + "_y";
        for (int[] rg : ranges) {
            String skip = "__rt_" + name + "_s" + rg[0];
            b.append(i("cmp r1, " + rg[0])).append(i("jump lt, " + skip));
            b.append(i("cmp r1, " + rg[1])).append(i("jump le, " + yes));
            b.append(rtl(skip));
        }
        b.append(i("move r0, 0")).append(i("return")).append(rtl(yes)).append(i("move r0, -1")).append(i("return"));
        return b.toString();
    }

    String runtimeText() {
        Set<String> need = new LinkedHashSet<>(runtime);
        boolean grew = true;
        while (grew) {
            grew = false;
            for (String k : new ArrayList<>(need)) {
                String[] d = RT_DEPS.get(k);
                if (d != null) for (String x : d) if (need.add(x)) grew = true;
            }
        }
        StringBuilder o = new StringBuilder("\n// ---- run-time support\n");
        for (String k : need) o.append(rtBody(k));
        return useLibrary(o.toString());
    }

    // ------------------------------------------------------------------ library macros and functions for the run-time routines
    /** Interrupts that system/string.def wraps in a macro: name -> {macro, number of arguments (r1, r2, ...)}. */
    static final Map<String, Object[]> INT_MACROS = new HashMap<>();
    /** Interrupts that system/system.asm wraps in a function: name -> {function, number of arguments}. */
    static final Map<String, Object[]> INT_FUNCS = new HashMap<>();
    static {
        Object[][] m = {{"iFMT_DEC", "FMT_DEC", 1}, {"iPARSE_INT", "PARSE_INT", 1}, {"iPARSE_DEC", "PARSE_DEC", 1}, {"iPARSE_HEX", "PARSE_HEX", 1},
            {"iPARSE_FLOAT", "PARSE_FLOAT", 1}, {"iTO_LOWER", "TO_LOWER", 1}, {"iTO_UPPER", "TO_UPPER", 1}, {"iTO_LOWER_STR", "TO_LOWER_STR", 1},
            {"iTO_UPPER_STR", "TO_UPPER_STR", 1}, {"iSTRCOPY", "STRCOPY", 1}, {"iSTRCMP", "STRCMP", 2}, {"iSTRICMP", "STRICMP", 2},
            {"iSUBSTRING", "SUBSTRING", 3}, {"iPREFIX", "PREFIX", 2}, {"iSUFFIX", "SUFFIX", 2}, {"iCHAR_SEARCH", "CHAR_SEARCH", 3},
            {"iLAST_CHAR_SEARCH", "LAST_CHAR_SEARCH", 3}, {"iSUBSTRING_SEARCH", "SUBSTRING_SEARCH", 3},
            {"iLAST_SUBSTRING_SEARCH", "LAST_SUBSTRING_SEARCH", 3}, {"iGET_CODEPOINTS", "GET_CODEPOINTS", 1},
            {"iFROM_CODEPOINTS", "FROM_CODEPOINTS", 1}, {"iHASHCODE", "HASH_CODE", 1}, {"iTRIM", "TRIM", 1}, {"iMATCHES", "MATCHES", 2},
            {"iREPLACE_FIRST", "REPLACE_FIRST", 3}, {"iREPLACE_ALL", "REPLACE_ALL", 3}, {"iJOIN", "JOIN", 2}};
        for (Object[] e : m) INT_MACROS.put((String) e[0], new Object[]{e[1], e[2]});
        Object[][] f = {{"iALLOC", "alloc", 1}, {"iREALLOC", "realloc", 2}, {"iFREE", "free", 1}, {"iMEMMOVE", "memmove", 3},
            {"iMEMCLEAR", "memclear", 2}, {"iSYSTEM", "system", 1}, {"iARGS", "args", 1}};
        for (Object[] e : f) INT_FUNCS.put((String) e[0], new Object[]{e[1], e[2]});
    }
    private static final Pattern MOVE_LINE = Pattern.compile("\tmove ([rf]\\d+), (.+)");
    private static final Pattern INT_LINE = Pattern.compile("\tint (i[A-Z_]+)");
    /**
     * Rewrites the run-time routines so that they call the library instead of using bare interrupts: where the
     * instructions before an interrupt load r1, r2, ... for it, the macro in string.def (or the function in
     * system.asm) that does the same is used.
     */
    static String useLibrary(String text) {
        List<String> out = new ArrayList<>();
        for (String line : text.split("\n", -1)) {
            java.util.regex.Matcher im = INT_LINE.matcher(line);
            if (!im.matches()) { out.add(line); continue; }
            String name = im.group(1);
            boolean extra = name.equals("iSTRCAT") || name.equals("iSPLIT");   // these also take a buffer or limit in r3
            boolean fmtFloat = name.equals("iFMT_FLOAT");                        // f1 holds the value and r1 the precision
            boolean isMacro = INT_MACROS.containsKey(name);
            if (!isMacro && !INT_FUNCS.containsKey(name) && !extra && !fmtFloat) { out.add(line); continue; }
            String lib = fmtFloat ? "FMT_FLOAT" : extra ? (name.equals("iSTRCAT") ? "STRCAT" : "SPLIT") : (String) (isMacro ? INT_MACROS : INT_FUNCS).get(name)[0];
            int n = fmtFloat ? 1 : extra ? 2 : (Integer) (isMacro ? INT_MACROS : INT_FUNCS).get(name)[1];
            // the moves directly before the interrupt
            int first = out.size();
            while (first > 0 && MOVE_LINE.matcher(out.get(first - 1)).matches()) first--;
            Map<String, String> src = new LinkedHashMap<>();
            Map<String, Integer> pos = new HashMap<>();
            boolean ok = true;
            for (int k = first; k < out.size() && ok; k++) {
                java.util.regex.Matcher mm = MOVE_LINE.matcher(out.get(k));
                mm.matches();
                pos.put(mm.group(1), k);
                ok = src.put(mm.group(1), mm.group(2)) == null;       // each register is loaded once
            }
            // the interrupt's registers
            Set<String> argRegs = new HashSet<>();
            for (int k = 0; k < n; k++) argRegs.add(fmtFloat ? "f1" : "r" + (k + 1));
            if (extra) argRegs.add("r3");
            if (fmtFloat) argRegs.add("r1");
            // the moves for them are done together, at the end: that must not change what any other move reads or loads
            for (Map.Entry<String, String> e : src.entrySet()) {
                for (Map.Entry<String, String> f : src.entrySet()) {
                    String t = f.getKey();
                    boolean eArg = argRegs.contains(e.getKey()), fArg = argRegs.contains(t);
                    if (e.getKey().equals(t)) continue;
                    if (eArg && fArg && e.getValue().equals(t)) ok = false;                       // one argument reads another's register
                    if (eArg && !fArg && pos.get(t) > pos.get(e.getKey()) && (e.getValue().equals(t) || f.getValue().equals(e.getKey()))) ok = false;
                }
            }
            if (!ok) { out.add(line); continue; }
            // arguments not loaded here are already in place
            String[] args = new String[n];
            for (int k = 0; k < n; k++) {
                String reg = fmtFloat ? "f1" : "r" + (k + 1);
                args[k] = src.containsKey(reg) ? src.get(reg) : reg;
            }
            Set<String> consumed = new HashSet<>();
            for (int k = 0; k < n; k++) consumed.add(fmtFloat ? "f1" : "r" + (k + 1));
            String r3 = null;
            if (extra) { if (!src.containsKey("r3") || isTarget(args[0], 0) || args[0].equals("r3") || args[1].equals("r3")) { out.add(line); continue; } r3 = src.get("r3"); consumed.add("r3"); }
            String pre = null;
            if (fmtFloat) { if (!src.containsKey("r1") || args[0].equals("r1")) { out.add(line); continue; } pre = src.get("r1"); consumed.add("r1"); }
            // keep the moves that are not arguments, in front
            List<String> kept = new ArrayList<>();
            for (int k = first; k < out.size(); k++) {
                java.util.regex.Matcher mm = MOVE_LINE.matcher(out.get(k)); mm.matches();
                if (!consumed.contains(mm.group(1))) kept.add(out.get(k));
            }
            while (out.size() > first) out.remove(out.size() - 1);
            out.addAll(kept);
            if (r3 != null) out.add("\tmove r3, " + r3);
            if (pre != null) out.add("\tmove r1, " + pre);
            out.add((isMacro || extra || fmtFloat ? "\t#macro " : "\t#call ") + lib + "(" + String.join(", ", args) + ")");
        }
        return String.join("\n", out);
    }
    /** True if the last n move targets are r1, r2, ..., rn. */
    static boolean matchesTail(List<String> targets, int n) {
        for (int k = 0; k < n; k++) if (!targets.get(targets.size() - n + k).equals("r" + (k + 1))) return false;
        return true;
    }
    static boolean isTarget(String reg, int n) {
        for (int k = 1; k <= n; k++) if (reg.equals("r" + k)) return true;
        return false;
    }

    String rtBody(String k) {
        switch (k) {
            case "oob": return rtl("__rt_oob") + i("move r0, " + strConst("Index out of range")) + i("move r1, " + strConst("runtime_exception"))
                + i("store r1, g_exc_type") + i("jump __rt_throw");
            case "empty": return rtl("__rt_empty") + i("move r0, " + strConst("Empty list")) + i("move r1, " + strConst("runtime_exception"))
                + i("store r1, g_exc_type") + i("jump __rt_throw");
            case "throw":
                return rtl("__rt_throw") + i("load r1, g_exc_top") + i("cmp r1, 0") + i("jump z, __rt_throw_u") + i("load r2, r1[0]") + i("store r2, g_exc_top")
                    + i("load r3, r1[1]") + i("move sp, r3") + i("load r3, r1[2]") + i("move sf, r3") + i("load r3, r1[3]") + i("jump r3")
                    + rtl("__rt_throw_u") + i("move r2, " + strConst("Uncaught exception: %s\n")) + i("#call fatal(r2, r0)");
            case "isdigit": return classFn(k, new int[][]{{48, 57}});
            case "isupper": return classFn(k, new int[][]{{65, 90}});
            case "islower": return classFn(k, new int[][]{{97, 122}});
            case "isalpha": return classFn(k, new int[][]{{65, 90}, {97, 122}});
            case "isalnum": return classFn(k, new int[][]{{48, 57}, {65, 90}, {97, 122}});
            case "isspace": return classFn(k, new int[][]{{9, 13}, {32, 32}});
            case "ispunct": return classFn(k, new int[][]{{33, 47}, {58, 64}, {91, 96}, {123, 126}});
            case "isctrl": return classFn(k, new int[][]{{0, 31}, {127, 127}});
            case "list_sized":
                return rtl("__rt_list_sized") + i("push r1") + i("#call newVector(r1)") + i("pop r6") + i("load r1, r0[0]") + i("store r6, r1[0]")
                    + i("push r0") + i("add r1, 1") + i("#call memclear(r1, r6)") + i("pop r0") + i("return");
            case "list_fill":
                return rtl("__rt_list_fill") + i("load r4, r1[0]") + i("load r3, r4[0]") + i("add r4, 1") + rtl("__rt_list_fill_l")
                    + i("cmp r3, 0") + i("jump le, __rt_list_fill_e") + i("store r2, r4[0]") + i("add r4, 1") + i("sub r3, 1")
                    + i("jump __rt_list_fill_l") + rtl("__rt_list_fill_e") + i("return");
            case "list_at":
                return rtl("__rt_list_at") + i("load r3, r0[0]") + i("load r2, r3[0]") + i("cmp r1, 0") + i("jump n, __rt_oob") + i("cmp r1, r2")
                    + i("jump ge, __rt_oob") + i("add r0, r3, r1") + i("add r0, 1") + i("return");
            case "list_contains":
                return rtl("__rt_list_contains") + i("load r5, r1[0]") + i("load r4, r5[0]") + i("add r5, 1") + i("move r6, r3") + rtl("__rt_lc_l")
                    + i("cmp r4, 0") + i("jump le, __rt_lc_no") + i("load r7, r5[0]") + i("cmp r6, 1") + i("jump z, __rt_lc_s")
                    + i("cmp r7, r2") + i("jump z, __rt_lc_yes") + i("jump __rt_lc_next") + rtl("__rt_lc_s")
                    + i("move r1, r7") + i("int iSTRCMP") + i("test r0") + i("jump z, __rt_lc_yes") + rtl("__rt_lc_next")
                    + i("add r5, 1") + i("sub r4, 1") + i("jump __rt_lc_l") + rtl("__rt_lc_no") + i("move r0, 0") + i("return")
                    + rtl("__rt_lc_yes") + i("move r0, -1") + i("return");
            case "cp2s":
                return rtl("__rt_cp2s") + i("cmp r1, 128") + i("jump ge, __rt_cp2s_big") + i("move r4, r1") + i("move r1, 2")
                    + i("int iALLOC") + i("move r5, 1") + i("store r5, r0[0]") + i("lshift r4, 56") + i("store r4, r0[1]") + i("return")
                    + rtl("__rt_cp2s_big") + i("move r4, r1") + i("move r1, 2") + i("int iALLOC") + i("move r5, 1") + i("store r5, r0[0]")
                    + i("store r4, r0[1]") + i("move r1, r0") + i("int iFROM_CODEPOINTS") + i("return");
            case "bool2s":
                return rtl("__rt_bool2s") + i("test r0") + i("jump z, __rt_bool2s_f") + i("move r0, " + strConst("true")) + i("return")
                    + rtl("__rt_bool2s_f") + i("move r0, " + strConst("false")) + i("return");
            case "dtos":
                return rtl("__rt_dtos") + i("move f6, f1") + i("move r6, 1") + rtl("__rt_dtos_l") + i("move f1, f6") + i("move r1, r6")
                    + i("int iFMT_FLOAT") + i("move r7, r0") + i("move r1, r0") + i("int iPARSE_FLOAT") + i("cmp f0, f6")
                    + i("jump z, __rt_dtos_d") + i("add r6, 1") + i("cmp r6, 17") + i("jump le, __rt_dtos_l")
                    + rtl("__rt_dtos_d") + i("move r0, r7") + i("return");
            case "str_repeat":
                return rtl("__rt_str_repeat") + i("move r6, r1") + i("move r7, r2") + i("move r0, " + strConst("")) + rtl("__rt_sr_l")
                    + i("cmp r7, 0") + i("jump le, __rt_sr_d") + i("move r1, r0") + i("move r2, r6") + i("move r3, 0") + i("int iSTRCAT")
                    + i("sub r7, 1") + i("jump __rt_sr_l") + rtl("__rt_sr_d") + i("return");
            case "list_join":
                return rtl("__rt_list_join") + i("move r10, r1") + i("move r11, r2") + i("load r13, r10[0]") + i("load r12, r13[0]") + i("add r13, 1")
                    + i("move r14, 0") + i("move r15, " + strConst("")) + rtl("__rt_lj_l") + i("cmp r14, r12") + i("jump ge, __rt_lj_d")
                    + i("cmp r14, 0") + i("jump z, __rt_lj_n") + i("move r1, r15") + i("move r2, r11") + i("move r3, 0") + i("int iSTRCAT")
                    + i("move r15, r0") + rtl("__rt_lj_n") + i("move r1, r13") + i("add r1, r14") + i("load r2, r1[0]") + i("move r1, r15")
                    + i("move r3, 0") + i("int iSTRCAT") + i("move r15, r0") + i("add r14, 1") + i("jump __rt_lj_l")
                    + rtl("__rt_lj_d") + i("move r0, r15") + i("return");
            case "list_sort":
                return rtl("__rt_list_sort") + i("move r10, r1") + i("move r11, r2") + i("load r13, r10[0]") + i("load r12, r13[0]") + i("add r13, 1")
                    + i("move r14, 1") + rtl("__rt_ls_o") + i("cmp r14, r12") + i("jump ge, __rt_ls_d") + i("move r15, r13") + i("add r15, r14")
                    + i("load r16, r15[0]") + i("move r17, r14") + i("sub r17, 1") + rtl("__rt_ls_i") + i("cmp r17, 0") + i("jump n, __rt_ls_p")
                    + i("move r18, r13") + i("add r18, r17") + i("load r19, r18[0]") + i("cmp r11, 1") + i("jump z, __rt_ls_dbl")
                    + i("cmp r11, 2") + i("jump z, __rt_ls_str") + i("cmp r19, r16") + i("jump le, __rt_ls_p") + i("jump __rt_ls_s")
                    + rtl("__rt_ls_dbl") + i("push r19") + i("pop f4") + i("push r16") + i("pop f5") + i("cmp f4, f5") + i("jump le, __rt_ls_p")
                    + i("jump __rt_ls_s") + rtl("__rt_ls_str") + i("move r1, r19") + i("move r2, r16") + i("int iSTRCMP") + i("cmp r0, 0")
                    + i("jump le, __rt_ls_p") + rtl("__rt_ls_s") + i("store r19, r18[1]") + i("sub r17, 1") + i("jump __rt_ls_i")
                    + rtl("__rt_ls_p") + i("move r18, r13") + i("add r18, r17") + i("add r18, 1") + i("store r16, r18[0]")
                    + i("add r14, 1") + i("jump __rt_ls_o") + rtl("__rt_ls_d") + i("move r0, r10") + i("return");
            case "plus":
                return rtl("__rt_plus") + i("move r1, r0") + i("add r1, 1") + i("mult r1, 8") + i("ldb r2, r1[0]") + i("cmp r2, 45")
                    + i("jump z, __rt_plus_r") + i("move r2, r0") + i("move r1, " + strConst("+")) + i("move r3, 0") + i("int iSTRCAT")
                    + rtl("__rt_plus_r") + i("return");
            case "itoa":
                return rtl("__rt_itoa") + i("move r10, r1") + i("move r11, r2") + i("move r12, r3") + i("move r13, 0") + i("cmp r10, 0")
                    + i("jump nn, __rt_itoa_p") + i("neg r10") + i("move r13, 1") + rtl("__rt_itoa_p") + i("move r15, " + strConst(""))
                    + rtl("__rt_itoa_l") + i("div r2, r3, r10, r11") + i("move r10, r2") + i("cmp r3, 10") + i("jump lt, __rt_itoa_d")
                    + i("add r3, 87") + i("cmp r12, 0") + i("jump z, __rt_itoa_w") + i("sub r3, 32") + i("jump __rt_itoa_w")
                    + rtl("__rt_itoa_d") + i("add r3, 48") + rtl("__rt_itoa_w") + i("move r1, r3") + i("call __rt_cp2s") + i("move r2, r15")
                    + i("move r1, r0") + i("move r3, 0") + i("int iSTRCAT") + i("move r15, r0") + i("cmp r10, 0") + i("jump nz, __rt_itoa_l")
                    + i("cmp r13, 0") + i("jump z, __rt_itoa_e") + i("move r1, " + strConst("-")) + i("move r2, r15") + i("move r3, 0")
                    + i("int iSTRCAT") + i("move r15, r0") + rtl("__rt_itoa_e") + i("move r0, r15") + i("return");
            case "pad":
                return rtl("__rt_pad") + i("load r6, r1[0]") + i("cmp r6, r2") + i("jump ge, __rt_pad_r0") + i("move r10, r1") + i("move r14, r5")
                    + i("move r7, r2") + i("sub r7, r6") + i("move r12, 0") + i("cmp r3, 1") + i("jump nz, __rt_pad_a1") + i("move r12, r7")
                    + i("jump __rt_pad_a3") + rtl("__rt_pad_a1") + i("cmp r3, 2") + i("jump nz, __rt_pad_a3") + i("move r12, r7") + i("div r12, 2")
                    + rtl("__rt_pad_a3") + i("move r13, r7") + i("sub r13, r12") + i("move r1, r4") + i("call __rt_cp2s") + i("move r11, r0")
                    + i("move r1, r11") + i("move r2, r12") + i("call __rt_str_repeat") + i("move r15, r0")
                    + i("cmp r14, 0") + i("jump z, __rt_pad_ns") + i("cmp r12, 0") + i("jump le, __rt_pad_ns") + i("move r1, r10")
                    + i("add r1, 1") + i("mult r1, 8") + i("ldb r2, r1[0]") + i("cmp r2, 43") + i("jump z, __rt_pad_sg") + i("cmp r2, 45")
                    + i("jump nz, __rt_pad_ns") + rtl("__rt_pad_sg") + i("move r1, r10") + i("move r2, 0") + i("move r3, 1") + i("int iSUBSTRING")
                    + i("move r16, r0") + i("move r1, r10") + i("move r2, 1") + i("move r3, -1") + i("int iSUBSTRING") + i("move r10, r0")
                    + i("move r1, r16") + i("move r2, r15") + i("move r3, 0") + i("int iSTRCAT") + i("move r15, r0")
                    + rtl("__rt_pad_ns") + i("move r1, r15") + i("move r2, r10") + i("move r3, 0") + i("int iSTRCAT") + i("move r15, r0")
                    + i("move r1, r11") + i("move r2, r13") + i("call __rt_str_repeat") + i("move r2, r0") + i("move r1, r15") + i("move r3, 0")
                    + i("int iSTRCAT") + i("return") + rtl("__rt_pad_r0") + i("move r0, r1") + i("return");
            case "getline":
                return rtl("__rt_getline") + i("move r10, r1") + i("move r12, r2") + i("move r1, 256") + i("int iALLOC") + i("move r11, r0")
                    + i("#call fgetline(r12, r11)") + i("test r0") + i("jump z, __rt_getline_e") + i("store r0, r10[0]") + i("move r0, -1")
                    + i("return") + rtl("__rt_getline_e") + i("move r0, 0") + i("return");
            case "prompt":
                return rtl("__rt_prompt") + i("#call puts(r1)") + i("move r1, 256") + i("int iALLOC") + i("move r11, r0")
                    + i("#call fgetline(STDIN, r11)") + i("test r0") + i("jump nz, __rt_prompt_r") + i("move r0, " + strConst(""))
                    + rtl("__rt_prompt_r") + i("return");
            case "bytes2list":   // r1 = a .dcb table (byte count, then packed bytes); returns a new list of its bytes
                return rtl("__rt_bytes2list") + i("move r10, r1") + i("load r12, r10[0]") + i("#call newVector(r12)") + i("move r11, r0")
                    + i("move r13, r10") + i("add r13, 1") + i("mult r13, 8") + i("move r14, 0")
                    + rtl("__rt_b2l_l") + i("cmp r14, r12") + i("jump ge, __rt_b2l_d")
                    + i("ldb r2, r13[0]") + i("#call vectorAdd(r11, r2)")
                    + i("add r13, 1") + i("add r14, 1") + i("jump __rt_b2l_l") + rtl("__rt_b2l_d") + i("move r0, r11") + i("return");
            case "arr2list":
                return rtl("__rt_arr2list") + i("move r10, r1") + i("load r12, r10[0]") + i("#call newVector(r12)") + i("move r11, r0")
                    + i("move r13, 1") + rtl("__rt_a2l_l") + i("cmp r13, r12") + i("jump gt, __rt_a2l_d")
                    + i("load r2, r10[r13]") + i("#call vectorAdd(r11, r2)")
                    + i("add r13, 1") + i("jump __rt_a2l_l") + rtl("__rt_a2l_d") + i("move r0, r11") + i("return");
            case "map_tostr": return mapTostrBody();
            case "elem2s":
                return rtl("__rt_elem2s") + i("cmp r1, 1") + i("jump z, __rt_e2s_d") + i("cmp r1, 2") + i("jump z, __rt_e2s_s") + i("cmp r1, 3") + i("jump z, __rt_e2s_c")
                    + i("cmp r1, 4") + i("jump z, __rt_e2s_b") + i("move r1, r0") + i("int iFMT_DEC") + i("return")
                    + rtl("__rt_e2s_d") + i("push r0") + i("pop f1") + i("jump __rt_dtos") + rtl("__rt_e2s_b") + i("jump __rt_bool2s")
                    + rtl("__rt_e2s_c") + i("move r1, r0") + i("call __rt_cp2s") + rtl("__rt_e2s_s") + i("move r4, r0") + i("move r1, " + strConst("\""))
                    + i("move r2, r4") + i("move r3, 0") + i("int iSTRCAT") + i("move r1, r0") + i("move r2, " + strConst("\"")) + i("move r3, 0")
                    + i("int iSTRCAT") + i("return");
            case "re_groups":
                return rtl("__rt_re_groups") + i("load r2, r1[0]") + i("add r1, 1") + i("mult r1, 8") + i("move r0, 0") + i("move r5, 0") + i("move r6, 0")
                    + rtl("__rt_rg_l") + i("cmp r5, r2") + i("jump ge, __rt_rg_d") + i("move r8, r1") + i("add r8, r5") + i("ldb r7, r8[0]") + i("cmp r7, 92")
                    + i("jump nz, __rt_rg_1") + i("add r5, 2") + i("jump __rt_rg_l") + rtl("__rt_rg_1") + i("cmp r6, 0") + i("jump z, __rt_rg_2")
                    + i("cmp r7, 93") + i("jump nz, __rt_rg_n") + i("move r6, 0") + i("jump __rt_rg_n") + rtl("__rt_rg_2") + i("cmp r7, 91")
                    + i("jump nz, __rt_rg_3") + i("move r6, 1") + i("jump __rt_rg_n") + rtl("__rt_rg_3") + i("cmp r7, 40") + i("jump nz, __rt_rg_n")
                    + i("add r8, 1") + i("ldb r9, r8[0]") + i("cmp r9, 63") + i("jump z, __rt_rg_n") + i("add r0, 1") + rtl("__rt_rg_n")
                    + i("add r5, 1") + i("jump __rt_rg_l") + rtl("__rt_rg_d") + i("return");
            case "find_first":
                return rtl("__rt_find_first") + i("move r10, r1") + i("move r11, r2") + i("#call newVector(4)") + i("move r14, r0")
                    + i("move r1, r10") + i("move r2, r11") + i("int iMATCHES") + i("test r0") + i("jump z, __rt_ff_d") + i("move r1, r11") + i("call __rt_re_groups")
                    + i("move r12, r0") + i("move r1, " + strConst("(?s)^.*?(")) + i("move r2, r11") + i("move r3, 0") + i("int iSTRCAT") + i("move r1, r0")
                    + i("move r2, " + strConst(").*$")) + i("move r3, 0") + i("int iSTRCAT") + i("move r13, r0") + i("move r15, 0")
                    + rtl("__rt_ff_l") + i("cmp r15, r12") + i("jump gt, __rt_ff_d") + i("move r1, r15") + i("add r1, 1") + i("int iFMT_DEC") + i("move r2, r0")
                    + i("move r1, " + strConst("$")) + i("move r3, 0") + i("int iSTRCAT") + i("move r3, r0") + i("move r1, r10") + i("move r2, r13")
                    + i("int iREPLACE_FIRST") + i("move r2, r0") + i("#call vectorAdd(r14, r2)") + i("add r15, 1") + i("jump __rt_ff_l")
                    + rtl("__rt_ff_d") + i("move r0, r14") + i("return");
            case "find_all":
                return rtl("__rt_find_all") + i("move r10, r1") + i("move r11, r2") + i("#call newVector(4)") + i("move r14, r0")
                    + i("move r1, r11") + i("call __rt_re_groups") + i("move r12, r0") + i("move r1, " + strConst("(?s)^.*?(")) + i("move r2, r11") + i("move r3, 0")
                    + i("int iSTRCAT") + i("move r1, r0") + i("move r2, " + strConst(")(.*)$")) + i("move r3, 0") + i("int iSTRCAT") + i("move r13, r0")
                    + i("move r1, r12") + i("add r1, 2") + i("int iFMT_DEC") + i("move r2, r0") + i("move r1, " + strConst("$")) + i("move r3, 0") + i("int iSTRCAT")
                    + i("move r15, r0") + rtl("__rt_fa_l") + i("move r1, r10") + i("move r2, r11") + i("int iMATCHES") + i("test r0") + i("jump z, __rt_fa_d")
                    + i("move r1, r10") + i("move r2, r13") + i("move r3, " + strConst("$1")) + i("int iREPLACE_FIRST") + i("move r16, r0") + i("move r2, r16")
                    + i("#call vectorAdd(r14, r2)") + i("move r1, r10") + i("move r2, r13") + i("move r3, r15") + i("int iREPLACE_FIRST")
                    + i("move r10, r0") + i("load r17, r16[0]") + i("cmp r17, 0") + i("jump nz, __rt_fa_l") + i("load r17, r10[0]") + i("cmp r17, 0")
                    + i("jump le, __rt_fa_d") + i("move r1, r10") + i("move r2, 1") + i("move r3, -1") + i("int iSUBSTRING") + i("move r10, r0") + i("jump __rt_fa_l")
                    + rtl("__rt_fa_d") + i("move r0, r14") + i("return");
            case "open":
                return rtl("__rt_open") + i("cmp r2, 2") + i("jump ge, __rt_open_raw") + i("move r3, r2") + i("#call openTextFile(r1, r3)") + i("return")
                    + rtl("__rt_open_raw") + i("sub r2, 2") + i("#call openRawFile(r1, r2)") + i("return");
            case "create_file":
                return rtl("__rt_create_file") + i("move r2, 1") + i("call __rt_open") + i("move r4, r0") + i("cmp r4, 0") + i("jump n, __rt_cf_f")
                    + i("move r1, r4") + i("#call closeFile(r1)") + i("move r0, -1") + i("return") + rtl("__rt_cf_f") + i("move r0, 0") + i("return");
            case "filesize":
                return rtl("__rt_filesize") + i("move r2, 2") + i("call __rt_open") + i("move r12, r0") + i("cmp r12, 0") + i("jump n, __rt_fs_f") + i("move r13, 0")
                    + rtl("__rt_fs_l") + i("#macro IN1(r0, r12)") + i("cmp r0, -1") + i("jump z, __rt_fs_d") + i("add r13, 1") + i("jump __rt_fs_l")
                    + rtl("__rt_fs_d") + i("move r1, r12") + i("#call closeFile(r1)") + i("move r0, r13") + i("return") + rtl("__rt_fs_f") + i("move r0, -1") + i("return");
            case "fread":
                return rtl("__rt_fread") + i("move r10, r1") + i("move r11, r2") + i("move r12, r3") + i("move r13, 0") + rtl("__rt_fr_l") + i("cmp r13, r11")
                    + i("jump ge, __rt_fr_d") + i("#macro IN1(r0, r12)") + i("cmp r0, -1") + i("jump z, __rt_fr_d") + i("load r4, r10[0]") + i("add r4, r13") + i("store r0, r4[1]")
                    + i("add r13, 1") + i("jump __rt_fr_l") + rtl("__rt_fr_d") + i("move r0, r13") + i("return");
            case "fwrite":
                return rtl("__rt_fwrite") + i("move r10, r1") + i("move r11, r2") + i("move r12, r3") + i("move r13, 0") + rtl("__rt_fw_l") + i("cmp r13, r11")
                    + i("jump ge, __rt_fw_d") + i("load r4, r10[0]") + i("add r4, r13") + i("load r0, r4[1]") + i("#macro OUT1(r0, r12)") + i("add r13, 1")
                    + i("jump __rt_fw_l") + rtl("__rt_fw_d") + i("move r0, r13") + i("return");
            case "exec":
                return rtl("__rt_exec") + i("move r10, r1") + i("move r1, " + strConst("cgx")) + i("move r2, " + strConst(".tmp")) + i("#call tempFile(r1, r2)")
                    + i("move r11, r0") + i("move r1, " + strConst("cgs")) + i("move r2, " + strConst(".sh")) + i("#call tempFile(r1, r2)") + i("move r14, r0")
                    + i("move r1, r10") + i("move r2, " + strConst(" > ")) + i("move r3, 0") + i("int iSTRCAT") + i("move r1, r0") + i("move r2, r11") + i("move r3, 0") + i("int iSTRCAT") + i("move r13, r0")
                    + i("move r1, r14") + i("move r2, 1") + i("call __rt_open") + i("move r12, r0") + i("#call fputs(r12, r13)") + i("#call fput_nl(r12)")
                    + i("move r1, r12") + i("#call closeFile(r1)")
                    + i("move r1, " + strConst("sh ")) + i("move r2, r14") + i("move r3, 0") + i("int iSTRCAT") + i("move r1, r0") + i("int iSYSTEM")
                    + i("move r1, r11") + i("move r2, 0") + i("call __rt_open") + i("move r12, r0")
                    + i("move r15, " + strConst("")) + i("cmp r12, 0") + i("jump n, __rt_ex_d") + rtl("__rt_ex_l") + i("move r1, 256") + i("int iALLOC") + i("move r13, r0")
                    + i("#call fgetline(r12, r13)") + i("test r0") + i("jump z, __rt_ex_c") + i("move r1, r15") + i("move r2, r0") + i("move r3, 0") + i("int iSTRCAT")
                    + i("move r1, r0") + i("move r2, " + strConst("\n")) + i("move r3, 0") + i("int iSTRCAT") + i("move r15, r0") + i("jump __rt_ex_l")
                    + rtl("__rt_ex_c") + i("move r1, r12") + i("#call closeFile(r1)")
                    + rtl("__rt_ex_d") + i("move r1, r11") + i("#call deleteFile(r1)") + i("move r1, r14") + i("#call deleteFile(r1)") + i("move r0, r15") + i("return");
            case "fmt_e":
                return rtl("__rt_fmt_e") + i("move r10, r1") + i("move f10, f1") + i("move r11, 0") + i("clear f11") + i("move r12, 0") + i("cmp f10, f11")
                    + i("jump z, __rt_fe_m") + i("jump nn, __rt_fe_p") + i("neg f10") + i("move r11, 1") + rtl("__rt_fe_p") + i("move f1, f10")
                    + i("#call log10(f1)") + i("move f1, f0") + i("#call floor(f1)") + i("move r12, f0")
                    + rtl("__rt_fe_m") + ldd(10.0).replace("f0", "f1") + i("move f2, r12") + i("#call pow(f1, f2)") + i("move f12, f0") + i("move f13, f10")
                    + i("div f13, f12") + i("move f1, f13") + i("move r1, r10") + i("int iFMT_FLOAT") + i("move r13, r0") + i("cmp f10, f11") + i("jump z, __rt_fe_ok")
                    + i("move r1, r0") + i("add r1, 1") + i("mult r1, 8") + i("ldb r2, r1[0]") + i("cmp r2, 49") + i("jump nz, __rt_fe_ok") + i("add r1, 1")
                    + i("ldb r2, r1[0]") + i("cmp r2, 48") + i("jump nz, __rt_fe_ok") + i("add r12, 1") + i("jump __rt_fe_m")
                    + rtl("__rt_fe_ok") + i("cmp r11, 0") + i("jump z, __rt_fe_np") + i("move r1, " + strConst("-")) + i("move r2, r13") + i("move r3, 0") + i("int iSTRCAT") + i("move r13, r0")
                    + rtl("__rt_fe_np") + i("move r14, r12") + i("move r15, " + strConst("e+")) + i("cmp r14, 0") + i("jump nn, __rt_fe_ep") + i("neg r14")
                    + i("move r15, " + strConst("e-")) + rtl("__rt_fe_ep") + i("move r1, r14") + i("int iFMT_DEC") + i("move r16, r0") + i("cmp r14, 10")
                    + i("jump ge, __rt_fe_2") + i("move r1, " + strConst("0")) + i("move r2, r16") + i("move r3, 0") + i("int iSTRCAT") + i("move r16, r0")
                    + rtl("__rt_fe_2") + i("move r1, r15") + i("move r2, r16") + i("move r3, 0") + i("int iSTRCAT") + i("move r17, r0") + i("move r1, r13") + i("move r2, r17") + i("move r3, 0") + i("int iSTRCAT")
                    + i("move r18, r0") + i("move r1, r12") + i("move r2, r13") + i("move r3, r17") + i("move r0, r18") + i("return");
            case "strip0":
                return rtl("__rt_strip0") + i("load r2, r1[0]") + i("move r3, r1") + i("add r3, 1") + i("mult r3, 8") + i("move r4, 0") + i("move r5, 0")
                    + rtl("__rt_s0_c") + i("cmp r4, r2") + i("jump ge, __rt_s0_d") + i("move r6, r3") + i("add r6, r4") + i("ldb r7, r6[0]") + i("cmp r7, 46")
                    + i("jump nz, __rt_s0_n") + i("move r5, 1") + rtl("__rt_s0_n") + i("add r4, 1") + i("jump __rt_s0_c")
                    + rtl("__rt_s0_d") + i("cmp r5, 0") + i("jump z, __rt_s0_same") + i("move r4, r2")
                    + rtl("__rt_s0_t") + i("cmp r4, 0") + i("jump le, __rt_s0_e") + i("move r6, r3") + i("add r6, r4") + i("sub r6, 1") + i("ldb r7, r6[0]")
                    + i("cmp r7, 48") + i("jump nz, __rt_s0_e") + i("sub r4, 1") + i("jump __rt_s0_t")
                    + rtl("__rt_s0_e") + i("cmp r4, 0") + i("jump le, __rt_s0_cut") + i("move r6, r3") + i("add r6, r4") + i("sub r6, 1") + i("ldb r7, r6[0]")
                    + i("cmp r7, 46") + i("jump nz, __rt_s0_cut") + i("sub r4, 1")
                    + rtl("__rt_s0_cut") + i("move r2, 0") + i("move r3, r4") + i("int iSUBSTRING") + i("return")
                    + rtl("__rt_s0_same") + i("move r0, r1") + i("return");
            case "fmt_g":
                return rtl("__rt_fmt_g") + i("move r20, r1") + i("cmp r20, 0") + i("jump nz, __rt_fg_a") + i("move r20, 1") + rtl("__rt_fg_a")
                    + i("move f9, f1") + i("move r1, r20") + i("sub r1, 1") + i("call __rt_fmt_e") + i("move r21, r1") + i("move r22, r2") + i("move r23, r3")
                    + i("cmp r21, -4") + i("jump lt, __rt_fg_s") + i("cmp r21, r20") + i("jump ge, __rt_fg_s") + i("move r1, r20") + i("sub r1, 1") + i("sub r1, r21")
                    + i("#macro FMT_FLOAT(f9)") + i("move r1, r0") + i("call __rt_strip0") + i("return")
                    + rtl("__rt_fg_s") + i("move r1, r22") + i("call __rt_strip0") + i("move r2, r23") + i("move r1, r0") + i("move r3, 0") + i("int iSTRCAT") + i("return");
            case "frombase":
                return rtl("__rt_frombase") + i("load r3, r1[0]") + i("move r4, r1") + i("add r4, 1") + i("mult r4, 8") + i("move r0, 0") + i("move r5, 0")
                    + rtl("__rt_fb_l") + i("cmp r5, r3") + i("jump ge, __rt_fb_d") + i("move r6, r4") + i("add r6, r5") + i("ldb r7, r6[0]") + i("cmp r7, 57")
                    + i("jump gt, __rt_fb_a") + i("sub r7, 48") + i("jump __rt_fb_c") + rtl("__rt_fb_a") + i("cmp r7, 90") + i("jump gt, __rt_fb_w") + i("sub r7, 55")
                    + i("jump __rt_fb_c") + rtl("__rt_fb_w") + i("sub r7, 87") + rtl("__rt_fb_c") + i("mult r0, r2") + i("add r0, r7") + i("add r5, 1")
                    + i("jump __rt_fb_l") + rtl("__rt_fb_d") + i("return");
            case "list_tostr": return tostrBody();
            default: throw fail("internal: missing run-time routine " + k);
        }
    }

    String tostrBody() {
        String lb = strConst("["), rb = strConst("]"), sep = strConst(", ");
        String cat = i("move r3, 0") + i("int iSTRCAT");
        return rtl("__rt_list_tostr") + i("move r10, r1") + i("move r11, r2") + i("move r12, " + lb) + i("load r14, r10[0]")
            + i("load r13, r14[0]") + i("add r14, 1") + i("move r15, 0")
            + rtl("__rt_lts_l") + i("cmp r15, r13") + i("jump ge, __rt_lts_d") + i("cmp r15, 0") + i("jump z, __rt_lts_n")
            + i("move r1, r12") + i("move r2, " + sep) + cat + i("move r12, r0")
            + rtl("__rt_lts_n") + i("move r1, r14") + i("add r1, r15") + i("load r0, r1[0]") + i("move r1, r11") + i("call __rt_elem2s")
            + i("move r2, r0") + i("move r1, r12") + cat + i("move r12, r0") + i("add r15, 1") + i("jump __rt_lts_l")
            + rtl("__rt_lts_d") + i("move r1, r12") + i("move r2, " + rb) + cat + i("return");
    }
    String mapTostrBody() {
        String cat = i("move r3, 0") + i("int iSTRCAT");
        return rtl("__rt_map_tostr") + i("push r3") + i("push r2") + i("push r1") + i("#call hashMapKeys(r1)") + i("move r1, r0") + i("load r2, sp[2]")
            + i("cmp r2, 2") + i("jump z, __rt_mts_k") + i("move r2, 0") + rtl("__rt_mts_k") + i("call __rt_list_sort") + i("move r13, r0")
            + i("pop r10") + i("pop r11") + i("pop r12") + i("move r15, " + strConst("{")) + i("load r16, r13[0]") + i("load r16, r16[0]") + i("move r17, 0")
            + rtl("__rt_mts_l") + i("cmp r17, r16") + i("jump ge, __rt_mts_d") + i("cmp r17, 0") + i("jump z, __rt_mts_n")
            + i("move r1, r15") + i("move r2, " + strConst(", ")) + cat + i("move r15, r0")
            + rtl("__rt_mts_n") + i("load r1, r13[0]") + i("add r1, r17") + i("load r18, r1[1]") + i("move r0, r18") + i("move r1, r11") + i("call __rt_elem2s")
            + i("move r2, r0") + i("move r1, r15") + cat + i("move r15, r0")
            + i("move r1, r15") + i("move r2, " + strConst(" => ")) + cat + i("move r15, r0")
            + i("#call hashMapGet(r10, r18)") + i("move r1, r12") + i("call __rt_elem2s")
            + i("move r2, r0") + i("move r1, r15") + cat + i("move r15, r0") + i("add r17, 1") + i("jump __rt_mts_l")
            + rtl("__rt_mts_d") + i("move r1, r15") + i("move r2, " + strConst("}")) + cat + i("return");
    }

    // ------------------------------------------------------------------ driver
    static final class QuietErrors extends BaseErrorListener {
        String source;
        QuietErrors(String s) { source = s; }
        @Override public void syntaxError(Recognizer<?, ?> rec, Object sym, int line, int col, String msg, RecognitionException e) {
            throw new RuntimeException(source + ":" + line + ":" + col + ": syntax error: " + msg);
        }
    }

    /** Translates Codegen source text into CPUSim64 assembly. */
    public String translate(InputStream is, String name) throws IOException {
        sourceName = name;
        String text = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        sourceLines = text.split("\\r?\\n", -1);
        CodegenLexer lexer = new CodegenLexer(CharStreams.fromString(text));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new QuietErrors(name));
        CodegenParser parser = new CodegenParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(new QuietErrors(name));
        return visit(parser.file());
    }

    public static void main(String[] args) throws Exception {
        String source = null, dest = null;
        for (String a : args) {
            if (a.startsWith("--source=")) source = a.substring(9);
            else if (a.startsWith("--dest=")) dest = a.substring(7);
        }
        InputStream is = source == null ? System.in : new FileInputStream(source);
        String name = source == null ? "<stdin>" : source;
        String asm;
        try {
            asm = new CodegenCPUSim64Visitor().translate(is, name);
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return;
        }
        if (dest == null) System.out.print(asm);
        else try (PrintStream os = new PrintStream(dest, StandardCharsets.UTF_8)) { os.print(asm); }
    }
}
