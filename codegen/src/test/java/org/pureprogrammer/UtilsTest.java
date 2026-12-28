package org.pureprogrammer;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringBufferInputStream;
import java.io.StringReader;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UtilsTest {

	@Test
	synchronized void debug() {
		ConsoleOutputCapturer capturer = new ConsoleOutputCapturer();
		capturer.start();
		Utils.debug("debug always");
		Utils.debug(true, "debug true");
		Utils.debug(false, "debug false");
		String result = capturer.stop();
		assertTrue(Utils.contains(".*debug: UtilsTest\\(\\d+\\) debug always.*", result));
		assertTrue(Utils.contains(".*debug: UtilsTest\\(\\d+\\) debug true.*", result));
		assertFalse(Utils.contains(".*debug: UtilsTest\\(\\d+\\) debug false.*", result));
	}

	@Test
	void ipow() {
		assertEquals(1, Utils.ipow(2, 0));
		assertEquals(8, Utils.ipow(2, 3));
		assertEquals(81, Utils.ipow(-3, 4));
		assertEquals(-1024, Utils.ipow(-4, 5));
	}

	@Test
	void lpow() {
		assertEquals(1, Utils.lpow(2, 0));
		assertEquals(8, Utils.lpow(2, 3));
		assertEquals(81, Utils.lpow(-3, 4));
		assertEquals(-1024, Utils.lpow(-4, 5));
	}

	@Test
	void elementFormatter() {
		assertEquals("\"Hello\"", Utils.elementFormatter("Hello"));
		assertEquals("326", Utils.elementFormatter(326));
		assertEquals("null", Utils.elementFormatter(null));
	}

	@Test
	void listToString() {
		assertEquals("[326, \"Hello\", 3.1415]", Utils.listToString(List.of(326, "Hello", 3.1415)));
	}

	@Test
	void mapToString() {
		Map<String, Integer> map = Utils.map(new Object[][]{
				{"Hello", 326},
				{"Hola", -326},
				{"Aloha", 0}
		});
		assertEquals("{\"Aloha\" => 0, \"Hello\" => 326, \"Hola\" => -326}", Utils.mapToString(map));
	}

	@Test
	void tupleToString() {
		Tuple t = Tuple.makeTuple(326, 3.1415);
		assertEquals("<326, 3.1415>", Utils.tupleToString(t));
		t = Tuple.makeTuple(326, 3.1415, "Hello");
		assertEquals("<326, 3.1415, \"Hello\">", Utils.tupleToString(t));
		t = Tuple.makeTuple(326, 3.1415, "Hello", null);
		assertEquals("<326, 3.1415, \"Hello\", null>", Utils.tupleToString(t));
	}

	@Test
	void defined() {
		String s = "Hello";
		assertTrue(Utils.defined(s));
		assertTrue(Utils.isDefined(s));
		s = null;
		assertFalse(Utils.defined(s));
		assertFalse(Utils.isDefined(s));
	}

	@Test
	void isEmpty() {
		String s = "Hello";
		assertFalse(Utils.isEmpty(s));
		s = null;
		assertTrue(Utils.isEmpty(s));
		s = "";
		assertTrue(Utils.isEmpty(s));
		s = "  \t\n";
		assertFalse(Utils.isEmpty(s));
	}

	@Test
	void isBlank() {
		String s = "Hello";
		assertFalse(Utils.isBlank(s));
		s = null;
		assertTrue(Utils.isBlank(s));
		s = "";
		assertTrue(Utils.isBlank(s));
		s = "  \t\n";
		assertTrue(Utils.isBlank(s));
	}

	@Test
	void ltrim() {
		String s = " \t\nHello\n\t ";
		assertEquals("Hello\n\t ", Utils.ltrim(s));
	}

	@Test
	void rtrim() {
		String s = " \t\nHello\n\t ";
		assertEquals(" \t\nHello", Utils.rtrim(s));
	}

	@Test
	void trim() {
		String s = " \t\nHello\n\t ";
		assertEquals("Hello", Utils.trim(s));
	}

	@Test
	void listFromBooleans() {
		List<Boolean> lst = Utils.listFromBooleans(true, false, true);
		assertEquals("[true, false, true]", Utils.listToString(lst));
	}

	@Test
	void listFromBytes() {
		List<Byte> lst = Utils.listFromBytes((byte)48, (byte)49, (byte)50);
		assertEquals("[48, 49, 50]", Utils.listToString(lst));
	}

	@Test
	void listFromShorts() {
		List<Short> lst = Utils.listFromShorts((short)48, (short)49, (short)50);
		assertEquals("[48, 49, 50]", Utils.listToString(lst));
	}

	@Test
	void listFromIntegers() {
		List<Integer> lst = Utils.listFromIntegers(48, 49, 50);
		assertEquals("[48, 49, 50]", Utils.listToString(lst));
	}

	@Test
	void listFromLongs() {
		List<Long> lst = Utils.listFromLongs(48L, 49L, 50L);
		assertEquals("[48, 49, 50]", Utils.listToString(lst));
	}

	@Test
	void listFromDoubles() {
		List<Double> lst = Utils.listFromDoubles(1.2, 3.4, 5.6);
		assertEquals("[1.2, 3.4, 5.6]", Utils.listToString(lst));
	}

	@Test
	void listFromStrings() {
		List<String> lst = Utils.listFromStrings("Hello", "Hola", "Aloha");
		assertEquals("[\"Hello\", \"Hola\", \"Aloha\"]", Utils.listToString(lst));
	}

	@Test
	void getbyte() {
		StringBufferInputStream ss = new StringBufferInputStream("Hello");
		assertEquals('H', Utils.getbyte(ss));
		assertEquals('e', Utils.getbyte(ss));
		assertEquals('l', Utils.getbyte(ss));
		assertEquals('l', Utils.getbyte(ss));
		assertEquals('o', Utils.getbyte(ss));
		assertEquals(-1, Utils.getbyte(ss));
	}

	@Test
	void getbytes() {
		StringBufferInputStream ss = new StringBufferInputStream("Hello");
		byte[] b = new byte[3];
		int count = Utils.getbytes(ss, b);
		assertEquals(3, count);
		assertEquals('H', b[0]);
		assertEquals('e', b[1]);
		assertEquals('l', b[2]);
		count = Utils.getbytes(ss, b);
		assertEquals(2, count);
		assertEquals('l', b[0]);
		assertEquals('o', b[1]);
	}

	@Test
	void getchar() {
		BufferedReader reader = new BufferedReader(new StringReader("olá 😀"));
		assertEquals('o', Utils.getchar(reader));
		assertEquals('l', Utils.getchar(reader));
		assertEquals('á', Utils.getchar(reader));
		assertEquals(' ', Utils.getchar(reader));
		assertEquals(0x1F600, Utils.getchar(reader));
		assertEquals(-1, Utils.getchar(reader));
	}

	@Test
	void getline() {
		BufferedReader reader = new BufferedReader(new StringReader("olá 😀\nciao"));
		assertEquals("olá 😀", Utils.getline(reader));
		assertEquals("ciao", Utils.getline(reader));
		assertEquals(null, Utils.getline(reader));
	}

	@Test
	void cpLength() {
		assertEquals(5, Utils.cpLength("olá 😀"));
	}

	@Test
	void cpAt() {
		String s = "olá 😀!olá 😀!";
		assertEquals('o', Utils.cpAt(s, 0));
		assertEquals('l', Utils.cpAt(s, 1));
		assertEquals('á', Utils.cpAt(s, 2));
		assertEquals(' ', Utils.cpAt(s, 3));
		assertEquals(0x1F600, Utils.cpAt(s, 4));
		assertEquals(-1, Utils.cpAt(s, 12));
	}

	@Test
	void uniAt() {
		String s = "olá 😀!olá 😀!";
		assertEquals("o", Utils.uniAt(s, 0));
		assertEquals("l", Utils.uniAt(s, 1));
		assertEquals("á", Utils.uniAt(s, 2));
		assertEquals(" ", Utils.uniAt(s, 3));
		assertEquals("😀", Utils.uniAt(s, 4));
		assertEquals("", Utils.uniAt(s, 12));
	}

	@Test
	void cpSubstring() {
		String s = "olá 😀!";
		assertEquals("olá 😀!", Utils.cpSubstring(s, 0));
		assertEquals("lá 😀!", Utils.cpSubstring(s, 1));
		assertEquals("á 😀!", Utils.cpSubstring(s, 2));
		assertEquals(" 😀!", Utils.cpSubstring(s, 3));
		assertEquals("😀!", Utils.cpSubstring(s, 4));
		assertEquals("!", Utils.cpSubstring(s, 5));
		assertEquals("", Utils.cpSubstring(s, 6));
	}

	@Test
	void testCpSubstring() {
		String s = "olá 😀!olá 😀!";
		assertEquals("olá 😀!", Utils.cpSubstring(s, 0, 6));
		assertEquals("olá 😀", Utils.cpSubstring(s, 0, 5));
		assertEquals("olá", Utils.cpSubstring(s, 0, 3));
		assertEquals(" 😀!o", Utils.cpSubstring(s, 3, 7));
		assertEquals("!", Utils.cpSubstring(s, 5, 6));
		assertEquals("á 😀", Utils.cpSubstring(s, 2, 5));
	}

	@Test
	void cpIndexOf() {
		String s = "olá 😀!olá 😀!";
		assertEquals(0, Utils.cpIndexOf(s, 'o'));
		assertEquals(1, Utils.cpIndexOf(s, 'l'));
		assertEquals(2, Utils.cpIndexOf(s, 'á'));
		assertEquals(3, Utils.cpIndexOf(s, ' '));
		assertEquals(4, Utils.cpIndexOf(s, 0x1F600));
		assertEquals(5, Utils.cpIndexOf(s, '!'));
		assertEquals(-1, Utils.cpIndexOf(s, 'X'));
	}

	@Test
	void cpIndexOf2() {
		String s = "olá 😀!olá 😀!";
		assertEquals(0, Utils.cpIndexOf(s, "o"));
		assertEquals(1, Utils.cpIndexOf(s, "lá"));
		assertEquals(3, Utils.cpIndexOf(s, " 😀"));
		assertEquals(5, Utils.cpIndexOf(s, "!"));
		assertEquals(-1, Utils.cpIndexOf(s, "XX"));
	}

	@Test
	void cpIndexOf3() {
		String s = "olá 😀!olá 😀!";
		assertEquals(6, Utils.cpIndexOf(s, "o", 2));
		assertEquals(2, Utils.cpIndexOf(s, "á", 1));
		assertEquals(4, Utils.cpIndexOf(s, "😀!", 4));
		assertEquals(5, Utils.cpIndexOf(s, "!", 4));
		assertEquals(-1, Utils.cpIndexOf(s, "o", 7));
	}

	@Test
	void cpLastIndexOf() {
		String s = "olá 😀!olá 😀!";
		assertEquals(6, Utils.cpLastIndexOf(s, 'o'));
		assertEquals(7, Utils.cpLastIndexOf(s, 'l'));
		assertEquals(8, Utils.cpLastIndexOf(s, 'á'));
		assertEquals(9, Utils.cpLastIndexOf(s, ' '));
		assertEquals(10, Utils.cpLastIndexOf(s, 0x1F600));
		assertEquals(11, Utils.cpLastIndexOf(s, '!'));
		assertEquals(-1, Utils.cpLastIndexOf(s, 'X'));
	}

	@Test
	void cpLastIndexOf2() {
		String s = "olá 😀!olá 😀!";
		assertEquals(6, Utils.cpLastIndexOf(s, "o"));
		assertEquals(7, Utils.cpLastIndexOf(s, "lá"));
		assertEquals(9, Utils.cpLastIndexOf(s, " 😀"));
		assertEquals(11, Utils.cpLastIndexOf(s, "!"));
		assertEquals(-1, Utils.cpLastIndexOf(s, "XX"));
	}

	@Test
	void cpLastIndexOf3() {
		String s = "olá 😀!olá 😀!";
		assertEquals(0, Utils.cpLastIndexOf(s, "o", 5));
		assertEquals(2, Utils.cpLastIndexOf(s, "á", 7));
		assertEquals(8, Utils.cpLastIndexOf(s, "á", 8));
		assertEquals(10, Utils.cpLastIndexOf(s, "😀!", 11));
		assertEquals(11, Utils.cpLastIndexOf(s, "!", -1));
		assertEquals(6, Utils.cpLastIndexOf(s, "o", 21));
	}

	@Test
	void cvtPosCP2Char() {
		String s = "olá 😀!olá 😀!";
		assertEquals(0, Utils.cvtPosCP2Char(s, 0));
		assertEquals(1, Utils.cvtPosCP2Char(s, 1));
		assertEquals(2, Utils.cvtPosCP2Char(s, 2));
		assertEquals(3, Utils.cvtPosCP2Char(s, 3));
		assertEquals(4, Utils.cvtPosCP2Char(s, 4));
		assertEquals(6, Utils.cvtPosCP2Char(s, 5));
		assertEquals(7, Utils.cvtPosCP2Char(s, 6));
		assertEquals(8, Utils.cvtPosCP2Char(s, 7));
		assertEquals(9, Utils.cvtPosCP2Char(s, 8));
		assertEquals(10, Utils.cvtPosCP2Char(s, 9));
		assertEquals(11, Utils.cvtPosCP2Char(s, 10));
		assertEquals(13, Utils.cvtPosCP2Char(s, 11));
		assertEquals(14, Utils.cvtPosCP2Char(s, 12));
		assertEquals(14, Utils.cvtPosCP2Char(s, 13));
	}

	@Test
	void cvtPosChar2CP() {
		String s = "olá 😀!olá 😀!";
		assertEquals(0, Utils.cvtPosChar2CP(s, 0));
		assertEquals(1, Utils.cvtPosChar2CP(s, 1));
		assertEquals(2, Utils.cvtPosChar2CP(s, 2));
		assertEquals(3, Utils.cvtPosChar2CP(s, 3));
		assertEquals(4, Utils.cvtPosChar2CP(s, 4));
		assertEquals(4, Utils.cvtPosChar2CP(s, 5));
		assertEquals(5, Utils.cvtPosChar2CP(s, 6));
		assertEquals(6, Utils.cvtPosChar2CP(s, 7));
		assertEquals(7, Utils.cvtPosChar2CP(s, 8));
		assertEquals(8, Utils.cvtPosChar2CP(s, 9));
		assertEquals(9, Utils.cvtPosChar2CP(s, 10));
		assertEquals(10, Utils.cvtPosChar2CP(s, 11));
		assertEquals(10, Utils.cvtPosChar2CP(s, 12));
		assertEquals(11, Utils.cvtPosChar2CP(s, 13));
		assertEquals(12, Utils.cvtPosChar2CP(s, 14));
		assertEquals(12, Utils.cvtPosChar2CP(s, 15));
	}

	@Test
	void cpToString() {
		assertEquals("0", Utils.cpToString(48));
		assertEquals("Z", Utils.cpToString(90));
		assertEquals("¾", Utils.cpToString(190));
		assertEquals("ߐ", Utils.cpToString(2000));
		assertEquals("😀", Utils.cpToString(0x1F600));
	}

	@Test
	void StringCodepointsIterable() {
		String s = "olá 😀!olá 😀!";
		int i = 0;
		for (String c : new Utils.StringCodepointsIterable(s)) {
			assertEquals(Utils.uniAt(s, i), c);
			++i;
		}
	}

	@Test
	void stoiWithDefault() {
		assertEquals(326, Utils.stoiWithDefault("326", -1));
		assertEquals(-326, Utils.stoiWithDefault("-326", -1));
		assertEquals(-1, Utils.stoiWithDefault("Hello", -1));
	}

	@Test
	void stolWithDefault() {
		assertEquals(326326326326L, Utils.stolWithDefault("326326326326", -1));
		assertEquals(-326326326326L, Utils.stolWithDefault("-326326326326", -1));
		assertEquals(-1, Utils.stolWithDefault("Hello", -1));
	}

	@Test
	void stodWithDefault() {
		assertEquals(326.326326326, Utils.stodWithDefault("326.326326326", -1));
		assertEquals(-326.326326326, Utils.stodWithDefault("-326.326326326", -1));
		assertEquals(-1, Utils.stodWithDefault("Hello", -1));
	}

	@Test
	void toHex() {
		assertEquals("0A", Utils.toHex((byte)0xA));
		assertEquals("AB", Utils.toHex((byte)0xAB));
		assertEquals("00AB", Utils.toHex((char)0xAB));
		assertEquals("ABCD", Utils.toHex((char)0xABCD));
		assertEquals("0123", Utils.toHex((short)0x123));
		assertEquals("1234", Utils.toHex((short)0x1234));
		assertEquals("00123456", Utils.toHex(0x123456));
		assertEquals("12345678", Utils.toHex(0x12345678));
		assertEquals("0001234567890ABC", Utils.toHex(0x1234567890ABCL));
		assertEquals("1234567890ABCDEF", Utils.toHex(0x1234567890ABCDEFL));
	}

	@Test
	void toBase() {
		assertEquals("1234567890", Utils.toBase(1234567890L));
		assertEquals("1311768467294899695", Utils.toBase(0x1234567890ABCDEFL));
		assertEquals("1001001100101100000001011010010", Utils.toBase(1234567890L, 2));
		assertEquals("10012001001112202200", Utils.toBase(1234567890L, 3));
		assertEquals("11145401322", Utils.toBase(1234567890L, 8));
		assertEquals("499602D2", Utils.toBase(1234567890L, 16));
		assertEquals("3PNFHMA", Utils.toBase(1234567890L, 26));
	}

	@Test
	void fromBase() {
		assertEquals(1234567890L, Utils.fromBase("1234567890"));
		assertEquals(1311768467294899695L, Utils.fromBase("1311768467294899695"));
		assertEquals(1234567890L, Utils.fromBase("1001001100101100000001011010010", 2));
		assertEquals(1234567890L, Utils.fromBase("10012001001112202200", 3));
		assertEquals(1234567890L, Utils.fromBase("11145401322", 8));
		assertEquals(1234567890L, Utils.fromBase("499602D2", 16));
		assertEquals(1234567890L, Utils.fromBase("3PNFHMA", 26));
	}

	@Test
	void repeat() {
		assertEquals("xxxx", Utils.repeat("x", 4));
		assertEquals("abcab", Utils.repeat("abc", 5));
		assertEquals("😀😀😀😀😀", Utils.repeat("😀", 5));
	}

	@Test
	void padAlign() {
		String s = "123";
		assertEquals("|123  |", "|" + Utils.padAlign(s, 5) + "|");
		assertEquals("|  123|", "|" + Utils.padAlign(s, 5, Utils.PadAlignType.RIGHT) + "|");
		assertEquals("| 123 |", "|" + Utils.padAlign(s, 5, Utils.PadAlignType.CENTER) + "|");
		assertEquals("| 123  |", "|" + Utils.padAlign(s, 6, Utils.PadAlignType.CENTER) + "|");
		assertEquals("|.123..|", "|" + Utils.padAlign(s, 6, Utils.PadAlignType.CENTER, ".") + "|");
		assertEquals("|.$123.|", "|" + Utils.padAlign(s, 6, Utils.PadAlignType.CENTER, ".", "$") + "|");
		assertEquals("|$..0x123..|", "|" + Utils.padAlign(s, 10, Utils.PadAlignType.CENTER, ".", "0x", "$") + "|");
		assertEquals("|¥. . 0x123. . .|", "|" + Utils.padAlign(s, 15, Utils.PadAlignType.CENTER, ". ", "0x", "¥") + "|");
		assertEquals("|CAD. . . .0x123|", "|" + Utils.padAlign(s, 15, Utils.PadAlignType.RIGHT, ". ", "0x", "CAD") + "|");
	}

	@Test
	void buildHeader() {
		assertEquals(
				"\n*******************************************************************************\n" +
				"Hello\n" +
				"*******************************************************************************\n", Utils.buildHeader("Hello"));
		assertEquals(
				"\n=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=\n" +
				"Hello\n" +
				"=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=\n", Utils.buildHeader("Hello", "=:"));
		assertEquals(
				"\n=:=:=:=:=:=:=:=:=:=:\n" +
				"Hello\n" +
				"=:=:=:=:=:=:=:=:=:=:\n", Utils.buildHeader("Hello", "=:", 20));
	}

	@Test
	void simpleMessageFormat() {
		assertEquals("-1 326", Utils.simpleMessageFormat("{1} {0}", 326, -1L));
		assertEquals("3.1415 326 Hello", Utils.simpleMessageFormat("{1} {0} {2}", 326, 3.1415, "Hello"));
	}

	@Test
	void format() {
		assertEquals("101000110", Utils.format("{0:b}", 326));
		assertEquals("0", Utils.format("{0:c}", 48));
		assertEquals("é", Utils.format("{0:c}", 'é'));
		assertEquals("326", Utils.format("{0:d}", 326));
		assertEquals("506", Utils.format("{0:o}", 326));
		assertEquals("146", Utils.format("{0:x}", 326));
		assertEquals("Hello", Utils.format("{0:s}", "Hello"));
		assertEquals("3.141500e+00", Utils.format("{0:e}", 3.1415));
		assertEquals("3.141500", Utils.format("{0:f}", 3.1415));
		assertEquals("3.14150", Utils.format("{0:g}", 3.1415));

		assertEquals("3.142e+00", Utils.format("{0:.3e}", 3.1415));
		assertEquals("3.142", Utils.format("{0:.3f}", 3.1415));
		assertEquals("3.14", Utils.format("{0:.3g}", 3.1415));
		assertEquals("Hel", Utils.format("{0:.3s}", "Hello"));

		assertEquals(" 326", Utils.format("{0: d}", 326));
		assertEquals("326", Utils.format("{0:-d}", 326));
		assertEquals("+326", Utils.format("{0:+d}", 326));
		assertEquals("-326", Utils.format("{0: d}", -326));
		assertEquals("-326", Utils.format("{0:-d}", -326));
		assertEquals("-326", Utils.format("{0:+d}", -326));

		assertEquals("0b101000110", Utils.format("{0:#b}", 326));
		assertEquals("0B101000110", Utils.format("{0:#B}", 326));
		assertEquals("0506", Utils.format("{0:#o}", 326));
		assertEquals("0x146", Utils.format("{0:#x}", 326));
		assertEquals("0X146", Utils.format("{0:#X}", 326));

		assertEquals("0101000110", Utils.format("{0:010b}", 326));
		assertEquals("00326", Utils.format("{0:05d}", 326));
		assertEquals("00506", Utils.format("{0:05o}", 326));
		assertEquals("00146", Utils.format("{0:05x}", 326));

		assertEquals("326..", Utils.format("{0:.<5d}", 326));
		assertEquals(".326.", Utils.format("{0:.^5d}", 326));
		assertEquals("..326", Utils.format("{0:.>5d}", 326));
		assertEquals("é....", Utils.format("{0:.<5c}", 'é'));
		assertEquals("..é..", Utils.format("{0:.^5c}", 'é'));
		assertEquals("....é", Utils.format("{0:.>5c}", 'é'));
		assertEquals("Hello.....", Utils.format("{0:.<10s}", "Hello"));
		assertEquals("..Hello...", Utils.format("{0:.^10s}", "Hello"));
		assertEquals(".....Hello", Utils.format("{0:.>10s}", "Hello"));
	}

	@Test
	void exec() {
		assertDoesNotThrow(() ->
			assertTrue(Utils.exec("date").matches("\\w{3,3} \\w{3,3} +\\d+ \\d+:\\d+:\\d+ \\w{3,3} \\d{4,4}\n"))
		);
		assertThrows(IOException.class, () -> Utils.exec("buckwheat"));
	}

	@Test
	void exceptionMessage() {
		Exception ex = new IOException("Bad Juju!");
		assertEquals("IOException: Bad Juju!", Utils.exceptionMessage(ex));
	}

	@Test
	void sort() {
		List<Integer> lst = Utils.listFromIntegers(326, 3, -1, 1000, 42);
		List<Integer> newlst = Utils.sort(lst);
		assertNotEquals(lst, newlst);
		Set<Integer> set = new HashSet<>(lst);
		List<Integer> newset = Utils.sort(set);
		assertNotEquals(set, newset);
		assertEquals("[-1, 3, 42, 326, 1000]", Utils.listToString(newlst));
		assertEquals("[-1, 3, 42, 326, 1000]", Utils.listToString(newset));
		List<String> strlst = Utils.listFromStrings("Hello", "Ciao", "Hola", "Aloha");
		List<String> newstrlst = Utils.sort(strlst);
		assertNotEquals(strlst, newstrlst);
		Set<String> strset = new HashSet<>(strlst);
		List<String> newstrset = Utils.sort(strset);
		assertNotEquals(strset, newstrset);
		assertEquals("[\"Aloha\", \"Ciao\", \"Hello\", \"Hola\"]", Utils.listToString(newstrlst));
		assertEquals("[\"Aloha\", \"Ciao\", \"Hello\", \"Hola\"]", Utils.listToString(newstrset));
	}

	@Test
	void findFirst() {
		String s = "aabbaaacccaabbccaaaabbccccaacacabc";
		List<String> results = Utils.findFirst("(a+)(b+)(c+)", s);
		assertEquals("[\"aabbcc\", \"aa\", \"bb\", \"cc\"]", Utils.listToString(results));
		results = Utils.findAll("(a+)(b+)(c+)", s);
		assertEquals("[\"aabbcc\", \"aaaabbcccc\", \"abc\"]", Utils.listToString(results));
	}

	@Test
	void findAll() {
	}
}