package org.pureprogrammer;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodegenCPUSim64VisitorTest {
	private String translate(String src) throws Exception {
		return new CodegenCPUSim64Visitor().translate(new ByteArrayInputStream(src.getBytes(StandardCharsets.UTF_8)), "test.src");
	}

	private static String program(String body) {
		return "BeginProgram: T\nBeginMain:\n" + body + "EndMain\nEndProgram\n";
	}

	@Test
	void helloWorld() throws Exception {
		String asm = translate(program("    PrintLine: \"Hello\"\n"));
		assertTrue(asm.contains("#include <system/io.asm>"));
		assertTrue(asm.contains("#def_func\t__main()"));
		assertTrue(asm.contains("#end_func"));
		assertTrue(asm.contains("#call puts(\"Hello\")"));
		assertFalse(asm.contains(".dcs"));
		assertFalse(asm.contains("move r0, \"Hello\""));
	}

	@Test
	void functionsUseStackConvention() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: <int> twice(<int> n)\n    Return: n * 2\nEndFunction\n"
			+ "BeginMain:\n    PrintLine: twice(4)\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("#def_func\tf_twice(p_n)"));
		assertTrue(asm.contains("#return r0"));
		assertTrue(asm.contains("load v_n, p_n"));
		assertTrue(asm.contains("call f_twice"));
		assertTrue(asm.contains("add sp, 1"));
		assertTrue(asm.contains("mult r0, v_n, 2"));
	}

	@Test
	void loopsAndConditions() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> s = 0\n    BeginFor: <int> i in IRANGE(1, 10)\n"
			+ "        BeginIf: i % 2 == 0\n            Assign: s += i\n        EndIf\n    EndFor\n    PrintLine: s\n"));
		assertTrue(asm.contains("#var\tv_s, v_i"));
		assertTrue(asm.contains("#for 1, v_i <= 10, 1"));
		assertTrue(asm.contains("#if_cond r0 == r1"));
		assertTrue(asm.contains("add v_s, v_i"));
		assertTrue(asm.contains("#end_for"));
		assertFalse(asm.contains("__endfor"));
	}

	@Test
	void breakAndContinueUseMacros() throws Exception {
		String asm = translate(program("    ListDecl: [<int>] l := 1, 2\n    BeginForEach: auto x in l\n        Continue\n    EndForEach\n"
			+ "    ScalarDecl: <int> n = 0\n    BeginWhile: n < 3\n        Assign: n += 1\n        Continue\n    EndWhile\n"));
		assertTrue(asm.contains("#for 0, t_idx < t_size, 1"));
		assertTrue(asm.contains("#while v_n < 3"));
		assertTrue(asm.contains("#continue"));
		asm = translate(program("    BeginFor: <int> i in IRANGE(1, 3)\n        Continue\n    EndFor\n"));
		assertTrue(asm.contains("#for 1, v_i <= 3, 1"));
		assertTrue(asm.contains("#continue"));
	}

	@Test
	void doWhileTestsAfterTheBody() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 3\n    BeginDoWhile:\n        Assign: n -= 1\n    EndDoWhile: n > 0\n"));
		assertTrue(asm.contains("#do_while"));
		assertTrue(asm.contains("sub v_n, 1"));
		assertTrue(asm.contains("#end_do_while v_n > 0"));
	}

	@Test
	void ifElseIfElseUsesConditionMacros() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 3\n    BeginIf: n < 1\n        PrintLine: \"a\"\n    ElseIf: n < 2\n"
			+ "        PrintLine: \"b\"\n    Else:\n        PrintLine: \"c\"\n    EndIf\n"));
		assertTrue(asm.contains("#if_cond v_n < 1"));
		assertTrue(asm.contains("#if_cond v_n < 2"));
		assertTrue(asm.contains("#else_cond"));
		assertTrue(asm.contains("#end_cond"));
		assertFalse(asm.contains("__endif"));
	}

	@Test
	void commentsAreGenerated() throws Exception {
		String asm = translate("Comment: header\nBeginProgram: T\nComment: about f\nBeginFunction: <int> f()\n    Comment: inside f\n    Return: 1\nEndFunction\n"
			+ "BeginComment:\nAbout main\nsecond line\nEndComment\nBeginMain:\n    Comment: in main\n    PrintLine: f()\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("// header\n#include"));
		assertTrue(asm.contains("// about f\n#def_func\tf_f()"));
		assertTrue(asm.contains("\t// inside f\n"));
		assertTrue(asm.contains("// About main\n// second line\n#def_func\t__main()"));
		assertTrue(asm.contains("\t// in main\n"));
	}

	@Test
	void variablesLiveInRegisters() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 3\n    ScalarDecl: <double> x = 1.5\n    Assign: n += 2\n    PrintLine: n, x\n"));
		assertTrue(asm.contains("#var\tv_n"));
		assertTrue(asm.contains("#fvar\tv_x"));
		assertTrue(asm.contains("move v_n, 3"));
		assertTrue(asm.contains("add v_n, 2"));
		assertTrue(asm.contains("load v_x, 1.5"));
	}

	@Test
	void variablesBeyondTheRegistersGoOnTheStack() throws Exception {
		StringBuilder src = new StringBuilder();
		for (int i = 1; i <= 16; i++) src.append("    ScalarDecl: <int> a").append(i).append(" = ").append(i).append("\n");
		String asm = translate(program(src.toString()));
		assertTrue(asm.contains("#svar\tv_a15, v_a16"));
		assertTrue(asm.contains("#var\tv_a1, v_a2"));
	}

	@Test
	void inOutArgumentsNeedTheStack() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: void bump(inout <int> v)\n    Assign: v += 1\nEndFunction\n"
			+ "BeginMain:\n    ScalarDecl: <int> q = 1\n    Expression: bump(q)\n    PrintLine: q\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("#svar\tv_q"));
		assertFalse(asm.contains("#var\tv_q"));
	}

	@Test
	void tryBlocksSaveTheVariableRegisters() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 1\n    BeginTry:\n        Throw: <runtime_exception> : \"x\"\n"
			+ "    Catch: <runtime_exception> e\n        Assign: n = 2\n    EndTry\n    PrintLine: n\n"));
		assertTrue(asm.contains("save r15, r28"));
		assertTrue(asm.contains("restore r15, r28"));
		assertTrue(asm.contains("#svar\t"));
		assertFalse(asm.contains("#var\t"));
	}

	@Test
	void formatIsCompiledAtTranslationTime() throws Exception {
		String asm = translate(program("    PrintLine: format(\"{0:>8.2f}|\", 3.14159)\n"));
		assertTrue(asm.contains("#call format(\"{0:>8.2f}|\", f0)"));
		assertFalse(asm.contains("FMT_FLOAT"));
		assertFalse(asm.contains("__rt_pad"));
	}

	@Test
	void formatTruncatesStringsToThePrecision() throws Exception {
		String asm = translate(program("    ScalarDecl: <string> s = \"abcdefgh\"\n    PrintLine: format(\"s: {0:.4s}|{0:8.4s}|{0:>8.4}|\", s)\n"));
		assertTrue(asm.contains("#call format(\"s: {0:.4s}|{1:<8.4s}|{2:>8.4s}|\", v_s, v_s, v_s)"), asm);
	}

	@Test
	void formatPassesCenteringToFormat() throws Exception {
		String asm = translate(program("    ScalarDecl: <string> s = \"abc\"\n    ScalarDecl: <int> n = 42\n"
			+ "    PrintLine: format(\"{0:^8.2} {1:^+7d} {2:^10.2f}\", s, n, 3.14159)\n"));
		assertTrue(asm.contains("#call format(\"{0:^8.2s} {1:^+7d} {2:^10.2f}\", v_s, v_n, "), asm);
		assertFalse(asm.contains("__rt_pad"));
	}

	@Test
	void formatTakesIntegersAndDoublesAsTheyAre() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 7\n    PrintLine: format(\"|{0:d}| = {1:d} it's\", n, (n < 0 ? -n : n))\n"));
		assertTrue(asm.contains("#call format(\"|{0:d}| = {1:d} it's\", v_n, r0)"));
		assertFalse(asm.contains("FMT_DEC"));
	}

	@Test
	void formatTurnsOtherFieldsIntoStrings() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 255\n    PrintLine: format(\"{0:x} {0:*^7}\", n)\n"));
		assertTrue(asm.contains("call __rt_itoa"));
		assertTrue(asm.contains("call __rt_pad"));
		assertTrue(asm.contains("#call format(\"{0} {1}\", "));
	}

	@Test
	void formatPassesBracesAsValues() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> n = 7\n    PrintLine: format(\"{{x}} {0}\", n)\n"));
		assertTrue(asm.contains("#call format(\"{0}{1:d}\", \"{x} \", v_n)"));
	}

	@Test
	void stringsUseTheLibraryMacros() throws Exception {
		String asm = translate(program("    ScalarDecl: <string> s = \"abc\"\n    PrintLine: substr(s, 0, 2), strlen(s), toupper(s), trim(s), s < \"b\", 5 &&& s\n    ListDecl: [<string>] parts = split(s, \",\")\n"));
		for (String m : new String[]{"#macro SUBSTRING(r4, r5, r6)", "#macro STRLEN(", "#macro TO_UPPER_STR(r4)", "#macro TRIM(r4)",
				"#macro STRCMP(r3, r0)", "#macro COMPARE(r0, lt, 0)", "#macro SPLIT(r4, r5)", "#macro STRCAT(", "#macro FMT_DEC(5)"})
			assertTrue(asm.contains(m), m);
		assertFalse(asm.contains("int iSUBSTRING"));
		assertFalse(asm.contains("int iSTRCAT"));
		assertFalse(asm.contains("int iFMT_DEC"));
	}

	@Test
	void temporariesAreRegistersAndAreReused() throws Exception {
		String asm = translate(program("    TupleDecl: «<int>|<int>» a := 1, 2\n    TupleDecl: «<int>|<int>» b := 3, 4\n    TupleDecl: «<int>|<int>» c := 5, 6\n"
			+ "    PrintLine: tupleToString(a)\n    PrintLine: tupleToString(b)\n"));
		assertFalse(asm.contains("#svar"));
		assertTrue(asm.contains("t_tmp"));
	}

	@Test
	void expressionsUseRegistersNotTheStack() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> a = 2\n    ScalarDecl: <int> b = 3\n    ScalarDecl: <int> c = (a + 1) * (b + 2)\n"
			+ "    ScalarDecl: <int> d = a + b\n    PrintLine: c, d\n"));
		assertTrue(asm.contains("add v_d, v_a, v_b"));  // three operands: a register variable on each side
		assertTrue(asm.contains("add r2, v_a, 1"));     // the left operand computed straight into a short-term register
		assertFalse(asm.contains("push"));
		assertFalse(asm.contains("pop"));
	}

	@Test
	void commentsBeforeBeginProgramGoAtTheTop() throws Exception {
		String asm = translate("BeginComment:\nMy program\nsecond line\nEndComment\nPragma: UseUtils\n\nComment: more\nBeginProgram: T\nBeginMain:\n    PrintLine: \"x\"\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("// My program\n// second line\n// more\n#include"));
	}

	@Test
	void valuesLoadStraightIntoRegisterVariables() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: <int> f(<int> p)\n    ScalarDecl: <int> q = p\n    Return: q\nEndFunction\n"
			+ "BeginMain:\n    ScalarDecl: <double> sum = 0.0\n    Assign: sum = 2.5\n    PrintLine: f(1), sum\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("load v_sum, 0.0"));
		assertTrue(asm.contains("load v_sum, 2.5"));
		assertTrue(asm.contains("move v_q, v_p"));
		assertFalse(asm.contains("move v_sum, f0"));
	}

	@Test
	void stringsLoadStraightIntoVariablesAndTemporaries() throws Exception {
		String asm = translate(program("    ScalarDecl: <string> s = \"count\"\n    PrintLine: format(\"{0} {1} {2}\", \"naive sum\", \"naive error\", s)\n"));
		assertTrue(asm.contains("move v_s, \"count\""));
		assertTrue(asm.contains("#call format(\"{0} {1} {2}\", \"naive sum\", \"naive error\", v_s)"));
		assertFalse(asm.contains("t_tmp"));
	}

	@Test
	void arithmeticOnRegistersUsesThreeOperands() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: <double> f(<double> value, <double> c)\n    ScalarDecl: const <double> y = value - c\n"
			+ "    ScalarDecl: const <double> t = c + y\n    Return: t\nEndFunction\n"
			+ "BeginFunction: <int> g(<int> a, <int> b)\n    ScalarDecl: <int> s = a + b\n    ScalarDecl: <int> d = 10 - a\n    ScalarDecl: <int> m = a * 3\n"
			+ "    ScalarDecl: <int> r = a % b\n    ScalarDecl: <int> q = a // b\n    Assign: s = s + 7\n    Return: s + d + m + r + q\nEndFunction\n"
			+ "BeginMain:\n    PrintLine: f(1.5, 0.5), g(17, 5)\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("sub v_y, v_value, v_c"));
		assertTrue(asm.contains("add v_t, v_c, v_y"));
		assertTrue(asm.contains("add v_s, v_a, v_b"));
		assertTrue(asm.contains("mult v_m, v_a, 3"));
		assertTrue(asm.contains("div r2, v_r, v_a, v_b"));     // remainder
		assertTrue(asm.contains("div v_q, v_a, v_b"));
		assertTrue(asm.contains("add v_s, 7"));                 // x = x + 7
		assertTrue(asm.contains("sub r0, v_a"));                // 10 - a keeps the constant in a register
	}

	@Test
	void chainsOfOperationsStartWithTheThreeOperandForm() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: <double> f(<double> value, <double> c0)\n    ScalarDecl: <double> sum = 0.0\n    ScalarDecl: <double> c = c0\n"
			+ "    ScalarDecl: const <double> t = sum + value\n    Assign: c = (t - sum) - value\n    Assign: sum = sum + value\n    Assign: c = (c - sum) - c\n"
			+ "    Return: sum + c\nEndFunction\nBeginMain:\n    PrintLine: f(2.5, 0.5)\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("sub v_c, v_t, v_sum\n\tsub v_c, v_value"));
		assertTrue(asm.contains("add v_sum, v_value"));
		assertTrue(asm.contains("add f0, v_sum, v_c"));
		assertTrue(asm.contains("sub f0, v_c, v_sum\n\tsub f0, v_c\n\tmove v_c, f0"));   // reads c after it would be overwritten
	}

	@Test
	void indentedCodeInsideLoopsGetsTheSameTreatment() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: <double> f([<double>] values)\n    ScalarDecl: <double> sum = 0.0\n    ScalarDecl: <double> c = 0.0\n"
			+ "    BeginForEach: auto value in values\n        ScalarDecl: const <double> y = value - c\n        ScalarDecl: const <double> t = sum + y\n"
			+ "        Assign: c = (t - sum) - y\n        Assign: sum = sum + value\n    EndForEach\n    Return: sum\nEndFunction\n"
			+ "BeginMain:\n    ListDecl: [<double>] v := 1.5, 2.5\n    PrintLine: f(v)\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("\t\tsub v_y, v_value, v_c\n"));
		assertTrue(asm.contains("\t\tadd v_t, v_sum, v_y\n"));
		assertTrue(asm.contains("\t\tsub v_c, v_t, v_sum\n\t\tsub v_c, v_y\n"));
		assertTrue(asm.contains("\t\tadd v_sum, v_value\n"));
		assertTrue(asm.contains("\t\t#call getVectorAt(t_list, t_idx)\n"));
	}

	@Test
	void nestedArithmeticHasNoUselessMoves() throws Exception {
		String asm = translate(program("    ScalarDecl: <double> sum = 0.0\n    BeginFor: <int> k in IRANGE(1, 10)\n"
			+ "        Assign: sum = sum + 1.0 / (double(k) * double(k))\n    EndFor\n    PrintLine: sum\n"));
		String body = asm.substring(asm.indexOf("// Assign: sum"), asm.indexOf("#end_for"));
		assertTrue(body.contains("move f0, v_k\n\t\tmult f0, v_k\n"));   // the int is converted by the instructions themselves
		assertTrue(body.contains("div f0, f2, f0\n"));
		assertTrue(body.contains("add v_sum, f0\n"));
		assertFalse(body.contains("move r0, v_k"));
		assertFalse(body.contains("move f0, r0"));
		assertFalse(body.contains("move f1, f0"));
		assertTrue(body.split("\n").length <= 8, body);
	}

	@Test
	void addAndMultIntoAnOperandUseTwoOperands() throws Exception {
		String asm = translate(program("    ScalarDecl: <int> a = 7\n    ScalarDecl: <int> b = 3\n    PrintLine: (a + b) * (a - b)\n"
			+ "    ScalarDecl: <double> x = 2.0\n    ScalarDecl: <double> y = 3.0 * (x * x + 4.0)\n    PrintLine: y\n"));
		assertTrue(asm.contains("\tmult r0, r2\n"));
		assertTrue(asm.contains("\tadd f0, f2\n"));
		assertFalse(asm.contains("mult r0, r2, r0"));
		assertFalse(asm.contains("add f0, f2, f0"));
	}

	@Test
	void noDefaultResultAfterAReturnOrInVoidAndDoubleFunctions() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: <double> d(<double> x)\n    Return: x\nEndFunction\n"
			+ "BeginFunction: void v(<int> n)\n    PrintLine: n\nEndFunction\n"
			+ "BeginFunction: <int> i(<int> n)\n    BeginIf: n > 0\n        Return: 1\n    EndIf\nEndFunction\n"
			+ "BeginMain:\n    Expression: v(i(2))\n    PrintLine: d(1.5)\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("#freturn f0\n#end_func"));
		assertTrue(asm.contains("#call put_nl()\n#end_func"));             // void v and __main
		assertTrue(asm.contains("#end_cond\n\tmove r0, 0\n#end_func"));   // int i can run off its end
	}

	@Test
	void listsUseTheVectorLibraryAndThrowOnBadIndexes() throws Exception {
		String asm = translate(program("    ListDecl: [<int>] l := 1, 2\n    Expression: unshift(l, 0)\n    PrintLine: l[1], pop(l), shift(l), peek(l), listContains(l, 2)\n"
			+ "    Expression: clearList(l)\n    PrintLine: isEmptyList(l)\n"));
		assertTrue(asm.contains("#include <adt/vector.asm>"));
		assertFalse(asm.contains("#include <adt/hashmap.asm>"));
		for (String c : new String[]{"#call vectorAddAt(r1, 0, r2)", "#call getVectorAt(r0, r1)", "#call vectorRemoveAtEnd(r0)",
				"#call vectorRemoveAt(r0, 0)", "#call vectorLast(r0)", "#call vectorIndexOf(r1, r2, 0)", "#call clearVector(r0)", "#call vectorIsEmpty(r0)"})
			assertTrue(asm.contains(c), c);
		assertTrue(asm.contains("#if_cond r1 == FALSE\n\t\tcall __rt_oob\n"));
		assertTrue(asm.contains("#if_cond r1 == FALSE\n\t\tcall __rt_empty\n"));
	}

	@Test
	void mapsUseTheHashMapLibrary() throws Exception {
		String asm = translate(program("    MapDecl: {<int>|<int>} m\n    Assign: m{3} = 9\n    Assign: m{3} += 1\n    PrintLine: m{3}, mapsize(m), mapContains(m, 4)\n"
			+ "    Expression: mapRemove(m, 3)\n    BeginForEach: auto k in m\n        PrintLine: k\n    EndForEach\n"));
		for (String c : new String[]{"#include <adt/hashmap.asm>", "#call newHashMap(4, FALSE)", "#call hashMapSlot(r1, r2)", "#call hashMapGet(r1, r2)",
				"#call hashMapSize(r0)", "#call hashMapContains(r1, r2)", "#call hashMapRemove(r1, r2)", "#call hashMapKeys(r0)"})
			assertTrue(asm.contains(c), c);
	}

	@Test
	void startUpFunctionOnlyWhenThereIsSomethingToRun() throws Exception {
		String asm = translate("Comment: just a comment\nBeginProgram: T\nComment: another\nBeginMain:\n    PrintLine: \"x\"\nEndMain\nEndProgram\n");
		assertFalse(asm.contains("__ginit"));
		asm = translate("BeginProgram: T\nScalarDecl: <int> g = 3\nBeginMain:\n    PrintLine: g\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("#def_func\t__ginit()"));
	}

	@Test
	void floatingPointConstantsAreLoadedInline() throws Exception {
		String asm = translate(program("    ScalarDecl: <double> x = 2.5\n    PrintLine: x * 1.0e-5\n"));
		assertTrue(asm.contains("load v_x, 2.5"));
		assertTrue(asm.contains("load f1, 1.0E-5") || asm.contains("load f0, 1.0E-5"));
		assertFalse(asm.contains(".dc"));
	}

	@Test
	void listsMapsAndClasses() throws Exception {
		String asm = translate("BeginProgram: T\nBeginClass: P\nPublic:\n    ScalarDecl: <int> x\n"
			+ "    BeginFunction: <int> getX()\n        Return: x\n    EndFunction\nEndClass\n"
			+ "BeginMain:\n    ListDecl: [<int>] l := 1, 2\n    MapDecl: {<string>|<int>} m := \"a\" => 1\n"
			+ "    UserTypeDecl: ≤P≥ p = new P()\n    PrintLine: listsize(l), m{\"a\"}, p.getX()\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("#include <adt/hashmap.asm>"));
		assertTrue(asm.contains("#call newVector(4)"));
		assertTrue(asm.contains("#call vectorAdd(r1, r2)"));
		assertTrue(asm.contains("#call newHashMap(4, TRUE)"));
		assertTrue(asm.contains("#call hashMapPut(r1, r2, r3)"));
		assertTrue(asm.contains("#call vectorSize("));
		assertTrue(asm.contains("#call hashMapGet(r1, r2)"));
		assertFalse(asm.contains("__rt_list_push"));
		assertFalse(asm.contains("__rt_map"));
		assertTrue(asm.contains("vt_P"));
		assertTrue(asm.contains("#def_func\tm_P_getX(p_this)"));
	}

	@Test
	void exceptions() throws Exception {
		String asm = translate(program("    BeginTry:\n        Throw: <runtime_exception> : \"x\"\n"
			+ "    Catch: <runtime_exception> e\n        PrintLine: exception_msg(e)\n    EndTry\n"));
		assertTrue(asm.contains("__rt_throw:"));
		assertTrue(asm.contains("store r0, g_exc_top"));
	}

	@Test
	void unsupportedFeatureReportsLine() {
		RuntimeException e = assertThrows(RuntimeException.class,
			() -> translate(program("    ScalarDecl: <int> x = unknownFunction(1)\n")));
		assertTrue(e.getMessage().contains("test.src:3"), e.getMessage());
		assertTrue(e.getMessage().contains("unknown function unknownFunction"));
	}

	@Test
	void tuples() throws Exception {
		String asm = translate(program("    TupleDecl: «<string>|<int>» p := \"a\", 1\n    PrintLine: p«2», tupleToString(p)\n"
			+ "    ScalarDecl: <int> n = 0\n    ScalarDecl: <string> s = \"\"\n    UnpackTuple: p -> s, n\n"));
		assertTrue(asm.contains("#call alloc(2)"));
		assertFalse(asm.contains("int iALLOC"));
		assertTrue(asm.contains("call __rt_elem2s"));
	}

	@Test
	void regexCaptures() throws Exception {
		String asm = translate(program("    ListDecl: [<string>] g = findFirst(\"ab\", qr/(a)(b)/)\n    ListDecl: [<string>] h = findAll(\"ab\", qr/\\w/g)\n"));
		assertTrue(asm.contains("call __rt_find_first"));
		assertTrue(asm.contains("call __rt_find_all"));
	}

	@Test
	void fileIo() throws Exception {
		String asm = translate(program("    ScalarDecl: <ofilehandle> o\n    ScalarDecl: <bool> ok = openFileWrite(o, \"x.txt\")\n"
			+ "    Statement: printLine(\"hi\", o)\n    Statement: close(o)\n    ScalarDecl: <int> b = 0\n    ScalarDecl: <bool> more = getbyte(b)\n"
			+ "    ScalarDecl: <string> out = `echo hi`\n"));
		assertTrue(asm.contains("call __rt_open"));
		assertTrue(asm.contains("#call fputline(r2, r1)"));
		assertTrue(asm.contains("#macro IN1(r0, r2)"));
		assertTrue(asm.contains("call __rt_exec"));
	}

	@Test
	void exponentAndGeneralFormats() throws Exception {
		String asm = translate(program("    PrintLine: format(\"{0:.3e} {0:g}\", 1234.5)\n"));
		assertTrue(asm.contains("call __rt_fmt_e"));
		assertTrue(asm.contains("call __rt_fmt_g"));
	}

	@Test
	void varargsFunctions() throws Exception {
		String asm = translate("BeginProgram: T\nBeginFunction: void show(<string> label, ...)\n    PrintLine: label, listsize(varargs)\nEndFunction\n"
			+ "BeginMain:\n    Statement: show(\"a\", 1, 2)\nEndMain\nEndProgram\n");
		assertTrue(asm.contains("#call vectorAdd(r1, r2)"));
		assertTrue(asm.contains("add sp, 2"));
	}

	@Test
	void syntaxErrorIsReported() {
		assertThrows(RuntimeException.class, () -> translate("BeginProgram: T\nBeginMain:\n  Bogus: 1\nEndMain\nEndProgram\n"));
	}
}
