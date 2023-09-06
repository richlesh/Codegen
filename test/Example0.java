/******************************************************************************
 * This program tests basic language features.
 * 
 * Supply a command line argument of "assertion", "invariant", "precondition"
 * or "postcondition" to test assertions with messages.  Use "assert" to test
 * assertion without message.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import org.pureprogrammer.Utils;

public class Example0 {
	static final boolean global_bool_const_k = true;
	static final byte global_byte_const_k = 0x7F;
	static final String global_char_const_k = "a";
	static final short global_short_const_k = 32767;
	static final short global_int16_const_k = 0x7FFF;
	static final int global_int_const_k = 2147483647;
	static final int global_int32_const_k = 0x7FFFFFFF;
	static final long global_long_const_k = 9223372036854775807L;
	static final long global_int64_const_k = 0x7FFFFFFF;
	static final double global_double_const_k = 3.141593;
	static final String global_string_const_k = "Hello, World!";
	static final int global_getbyte_t_const_k = 65;
	static final int global_codepoint_t_const_k = 65536;

	static String bubbaFunc(String a, String b, double c, int d) {
		return a + b + String.valueOf(c) + String.valueOf(d);
	}

	static void thrower1() throws NumberFormatException {
		throw new NumberFormatException("Test Throw 1");
	}

	static void thrower2() throws Exception {
		throw new RuntimeException("Test Throw 2");
	}

// One line comment
	public static void main(String[] args) {
		System.out.println("Debug Test");
		Utils.debug(global_bool_const_k, "Should see this debug statement.");
		Utils.debug(!global_bool_const_k, "Should not see this debug statement.");
		Utils.debug(true, "Should see this debug statement also.");
		Utils.debug(true, String.valueOf(123) + String.valueOf(456) + String.valueOf(768) + " Concat debug.");

		System.out.println("UseUnicode Test");
		System.out.println("Unicode");

		System.out.println("Utils Test");
		System.out.println("Utils");

		System.out.println("Language Pragma eq Test");
		final String sourceLang = "Source Language: ";
		System.out.println(sourceLang + "java");

		System.out.println("Language Pragma Regex Test");
		System.out.println(sourceLang + "cpp or java");

		System.out.println("UseCmdArgs Integer Test");
		System.out.println("UseCmdArgs == 1");

		System.out.println("UseCmdArgs Test");
		System.out.println("Program: " + "Example0");
		System.out.println("ARGC: " + String.valueOf(args.length));

		if (args.length >= 1) {
			System.out.println("Command Arg 1: " + args[0]);
			assert !args[0].equals("assertion")  : "Assertion bummer";
			assert !args[0].equals("invariant")  : "Invariant bummer";
			assert !args[0].equals("precondition")  : "Precondition bummer";
			assert !args[0].equals("postcondition")  : "Postcondition bummer";
			assert !args[0].equals("assert")  : "!args[0].equals(\"assert\") ";
		}

		if (args.length >= 2) {
			System.out.println("Command Arg 2: " + args[1]);
		}

		String a = "C-3PO";
		int b = 32;
		double c = 3.1415;
		boolean d = true;
		String e = "e";

		System.out.println(String.valueOf(global_bool_const_k));
		System.out.println(String.valueOf(global_byte_const_k));
		System.out.println(String.valueOf(global_char_const_k));
		System.out.println(String.valueOf(global_short_const_k));
		System.out.println(String.valueOf(global_int16_const_k));
		System.out.println(String.valueOf(global_int_const_k));
		System.out.println(String.valueOf(global_int32_const_k));
		System.out.println(String.valueOf(global_long_const_k));
		System.out.println(String.valueOf(global_int64_const_k));
		System.out.println(String.valueOf(global_double_const_k));
		System.out.println(global_string_const_k);
		System.out.println(String.valueOf(global_getbyte_t_const_k));
		System.out.println(String.valueOf(global_codepoint_t_const_k));

		System.out.println(a);
		System.out.println(String.valueOf(b));
		System.out.println(String.valueOf(c));
		System.out.println(String.valueOf(d));
		System.out.println(String.valueOf(e));

		a = "Goodbye";
		b = 128;
		c = 1.23;
		d = false;
		e = "f";

		System.out.println(a);
		System.out.println(String.valueOf(b));
		System.out.println(String.valueOf(c));
		System.out.println(String.valueOf(d));
		System.out.println(String.valueOf(e));

		System.out.print("Hello, world " + a);
		System.out.print(String.valueOf("-"));
		System.out.println(String.valueOf(b));
		b = 326;
		System.out.println("Hello, world " + a + String.valueOf("-") + String.valueOf(b));
		System.out.println("Hello, \u0052\u00ed\u00E7\u0125 \u263A😎 \ud83d\ude48\ud83d\ude49\ud83d\ude4a");
		System.out.print(String.valueOf("\"") + String.valueOf("\t") + String.valueOf("'") + String.valueOf("\n"));
		System.out.print("'\t\"\t$fred[$x]\t@barney\t$wilma{$x}\t%betty\n");

		final int four = 4;
		b = 2 + Utils.ipow(b, 3) * four;
		System.out.println(String.valueOf(b));
		assert b == 138583906 : "b == 138583906";
		System.out.println(String.valueOf(Utils.lpow(2L, 50)));
		assert Utils.lpow(2L, 50) == 1125899906842624L : "Utils.lpow(2L, 50) == 1125899906842624L";
		c = Math.pow((2.0 / 5.0), 4.0);
		System.out.println(String.valueOf((int)(c * 10000.0)));
		assert (int)(c * 10000.0) == 256 : "(int)(c * 10000.0) == 256";
		d = a.equals("C-3PO")  ? false : true;
		assert d : "d";
		a = a + " R2-D2 " + String.valueOf(42);
		System.out.println(a);
		assert a.equals("Goodbye R2-D2 42")  : "a.equals(\"Goodbye R2-D2 42\") ";
		d = a.equals("R2-D2")  ? true : false;
		assert !d : "!d";
		d = !d;
		assert d : "d";
		System.out.println("b: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		b = ~b;
		System.out.println("~b: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -138583907 : "b == -138583907";
		b = ~b;
		System.out.println("~~b: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 138583906 : "b == 138583906";
		b = -b;
		c = -c;
		assert (int)(c * 10000.0) == -256 : "(int)(c * 10000.0) == -256";
		assert !(b > 16) : "!(b > 16)";
		assert b < 16 : "b < 16";
		assert !(b >= 16) : "!(b >= 16)";
		assert b <= 16 : "b <= 16";
		assert !(b == 16) : "!(b == 16)";
		assert b != 16 : "b != 16";
		assert !(a.compareTo("abc") > 0) : "!(a.compareTo(\"abc\") > 0)";
		assert a.compareTo("abc") < 0 : "a.compareTo(\"abc\") < 0";
		assert !(a.compareTo("abc") >= 0) : "!(a.compareTo(\"abc\") >= 0)";
		assert a.compareTo("abc") <= 0 : "a.compareTo(\"abc\") <= 0";
		assert !(a.equals("abc") ) : "!(a.equals(\"abc\") )";
		assert (!a.equals("abc") ) : "(!a.equals(\"abc\") )";
		assert e.compareTo("g") < 0 : "e.compareTo(\"g\") < 0";
		assert "h".compareTo(e) > 0 : "\"h\".compareTo(e) > 0";
		assert e.equals("f")  : "e.equals(\"f\") ";

		System.out.println("Test Hex Constants");
		b = 0x12345678;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 305419896 : "b == 305419896";
		b = -(0x12345678);
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -305419896 : "b == -305419896";
		b = -0x1234568;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -19088744 : "b == -19088744";
		b = -(-0x1234568);
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 19088744 : "b == 19088744";
		b = 0xFFFFFFF;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 268435455 : "b == 268435455";
		b = -(0xFFFFFFF);
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -268435455 : "b == -268435455";
		b = -0x80000000;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -2147483648 : "b == -2147483648";
		b = -0x1;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -1 : "b == -1";
		b = -(-0x1);
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 1 : "b == 1";

		System.out.println("Test Bit Shift Operators");
		final int INITIAL = 0x12345678;
		b = INITIAL;
		System.out.println("Initial: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		b = b << 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 591751040 : "b == 591751040";
		b = INITIAL;
		b = b >> 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 19088743 : "b == 19088743";
		b = INITIAL;
		b = b >>> 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 19088743 : "b == 19088743";

		b = -INITIAL;
		System.out.println("Initial: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		b = b << 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -591751040 : "b == -591751040";
		b = -INITIAL;
		b = b >> 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -19088744 : "b == -19088744";
		b = -INITIAL;
		b = b >>> 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 249346712 : "b == 249346712";

		b = 0xA123456;
		System.out.println("Initial: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		b = b << 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -1591524000 : "b == -1591524000";
		b = 0xA123456;
		b = b >> 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 10560325 : "b == 10560325";
		b = 0xA123456;
		b = b >>> 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 10560325 : "b == 10560325";

		System.out.println("Test Bit Shift Assignment Operators");
		b = INITIAL;
		System.out.println("Initial: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		b <<= 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 0x23456780 : "b == 0x23456780";
		b = INITIAL;
		b >>= 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 0x1234567 : "b == 0x1234567";
		b = INITIAL;
		b >>>= 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 0x1234567 : "b == 0x1234567";

		b = -INITIAL;
		System.out.println("Initial: " + String.valueOf(b) + " = 0x" + Utils.toHex(b));
		b <<= 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -0x23456780 : "b == -0x23456780";
		b = -INITIAL;
		b >>= 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -19088744 : "b == -19088744";
		b = -INITIAL;
		b >>>= 4;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 0xEDCBA98 : "b == 0xEDCBA98";

		System.out.println("Bitwise AND");
		b = INITIAL;
		b = b & -0x5555AAAB;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 35673168 : "b == 35673168";
		System.out.println("Bitwise OR");
		b = INITIAL;
		b = b | -0x5555AAAB;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -0x4541A883 : "b == -0x4541A883";
		System.out.println("Bitwise XOR");
		b = INITIAL;
		b = b ^ -0x5555AAAB;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == -0x4761FCD3 : "b == -0x4761FCD3";
		b = -1431677611 ^ -0x5555AAAB;
		System.out.println(String.valueOf(b) + " = 0x" + Utils.toHex(b));
		assert b == 0 : "b == 0";

		System.out.println("Arithmetic and Logic Test");
		b = 16846864;
		System.out.println("b: " + String.valueOf(b));
		System.out.println("c: " + String.valueOf(c));
		System.out.println("d: " + String.valueOf(d));
		d = c > 3.0 && b > 16;
		System.out.println(String.valueOf(d));
		assert !d : "!d";
		d = c > 3.0 || b > 16;
		System.out.println(String.valueOf(d));
		assert d : "d";
		System.out.println(String.valueOf(3.0 + (int)(7.0 / 5.0)));
		assert 3.0 + (int)(7.0 / 5.0) == 4.0 : "3.0 + (int)(7.0 / 5.0) == 4.0";
		System.out.println(String.valueOf(3.0 + b / 5));
		assert 3.0 + b / 5 == 3369375.0 : "3.0 + b / 5 == 3369375.0";
		System.out.println(String.valueOf(2 / (double)(5)));
		assert 2 / (double)(5) == 0.4 : "2 / (double)(5) == 0.4";
		System.out.println(String.valueOf(b / (double)(32)));
		assert b / (double)(32) == 526464.5 : "b / (double)(32) == 526464.5";
		System.out.println(String.valueOf((int)(c / 0.0001)));
		assert (int)(c / 0.0001) == -256 : "(int)(c / 0.0001) == -256";
		System.out.println(String.valueOf((int)(1.0 / c * 10000.0 - 0.5)));
		assert (int)(1.0 / c * 10000.0 - 0.5) == -390625 : "(int)(1.0 / c * 10000.0 - 0.5) == -390625";

		System.out.println("If Statement Test");
		b = 42;
		int result;
		if (b > 10) {
			result = 1;
		} else if (b > 0) {
			result = 2;
		} else if (b > -10) {
			result = 3;
		} else {
			result = 4;
		}
		System.out.println(String.valueOf(result));
		assert result == 1 : "result == 1";

		b = 5;
		if (b > 10) {
			result = 1;
		} else if (b > 0) {
			result = 2;
		} else if (b > -10) {
			result = 3;
		} else {
			result = 4;
		}
		System.out.println(String.valueOf(result));
		assert result == 2 : "result == 2";

		b = -5;
		if (b > 10) {
			result = 1;
		} else if (b > 0) {
			result = 2;
		} else if (b > -10) {
			result = 3;
		} else {
			result = 4;
		}
		System.out.println(String.valueOf(result));
		assert result == 3 : "result == 3";

		b = -15;
		if (b > 10) {
			result = 1;
		} else if (b > 0) {
			result = 2;
		} else if (b > -10) {
			result = 3;
		} else {
			result = 4;
		}
		System.out.println(String.valueOf(result));
		assert result == 4 : "result == 4";

		result = 0;
		c = 0.0;
		d = false;
		if (c >= 0.0) {
			result = 1;
			if (d) {
				++result;
			}
		} else {
			result = -1;
		}
		System.out.println(String.valueOf(result));
		assert result == 1 : "result == 1";

		result = 0;
		c = 0.0;
		d = true;
		if (c >= 0.0) {
			result = 1;
			if (d) {
				++result;
			}
		} else {
			result = -1;
		}
		System.out.println(String.valueOf(result));
		assert result == 2 : "result == 2";

		result = 0;
		c = -1.0;
		d = false;
		if (c >= 0.0) {
			result = 1;
			if (d) {
				++result;
			}
		} else {
			result = -1;
		}
		System.out.println(String.valueOf(result));
		assert result == -1 : "result == -1";

		System.out.println("While Statement Test");
		b = 0;
		while (b < 10) {
			System.out.println(String.valueOf(b));
			if (b % 2 == 1) {
				System.out.println("odd");
			}
			++b;
		}
		assert b == 10 : "b == 10";

		do {
			System.out.println(String.valueOf(b));
			--b;
		} while (b > 0);
		assert b == 0 : "b == 0";

		System.out.println("For Statement Test");
		int lastValue = 0;
		for (b = 1; b <= 5; ++b) {
			System.out.println(String.valueOf(b));
			lastValue = b;
		}
		assert lastValue == 5 : "lastValue == 5";

		lastValue = 0;
		for (b = 1; b < 5; ++b) {
			System.out.println(String.valueOf(b));
			lastValue = b;
		}
		assert lastValue == 4 : "lastValue == 4";

		for (int i = 5; i >= 1; --i) {
			System.out.println(String.valueOf(i));
			lastValue = i;
		}
		assert lastValue == 1 : "lastValue == 1";

		for (int i = 5; i > 1; --i) {
			System.out.println(String.valueOf(i));
			lastValue = i;
		}
		assert lastValue == 2 : "lastValue == 2";

		for (int i = 1; i <= 5; i += 2) {
			System.out.println(String.valueOf(i));
			lastValue = i;
		}
		assert lastValue == 5 : "lastValue == 5";

		for (int i = 1; i < 9; i += 2) {
			System.out.println(String.valueOf(i));
			lastValue = i;
		}
		assert lastValue == 7 : "lastValue == 7";

		double lastDouble = 0.0;
		for (c = 1.0; c < 5.0; ++c) {
			System.out.println(String.valueOf(c));
			lastDouble = c;
		}
		assert lastDouble == 4.0 : "lastDouble == 4.0";

		for (c = 1.0; c < 7.0; c += 2.0) {
			System.out.println(String.valueOf(c));
			lastDouble = c;
		}
		assert lastDouble == 5.0 : "lastDouble == 5.0";

		for (double x = 5.0; x > 2.0; x -= 1.0) {
			System.out.println(String.valueOf(x));
			lastDouble = x;
		}
		assert lastDouble == 3.0 : "lastDouble == 3.0";

		for (double x = 5.0; x > 0.0; x -= 2.0) {
			System.out.println(String.valueOf(x));
			lastDouble = x;
		}
		assert lastDouble == 1.0 : "lastDouble == 1.0";

		System.out.println("Old-Style For Statement Test");
		for (int b3 = 0; b3 < 10; ++b3) {
			if (b3 % 2 != 1) {
				System.out.println(String.valueOf(b3));
				lastValue = b3;
			}
		}
		assert lastValue == 8 : "lastValue == 8";

		for (int i = 0; i < 7; i += 2) {
			if (i == 3) {
				break;
			}
			if (i == 4) {
				break;
			}
			System.out.println(String.valueOf(i));
			lastValue = i;
		}
		assert lastValue == 2 : "lastValue == 2";

		System.out.println("ForEach Statement Test");
		String loopStr = "Hello";
		String lastChar = " ";
		for (String ch : new Utils.StringCodepointsIterable(loopStr)) {
			System.out.println(String.valueOf(ch));
			lastChar = ch;
		}
		System.out.println("lastChar: " + String.valueOf(lastChar));
		assert lastChar.equals("o")  : "lastChar.equals(\"o\") ";

		loopStr = "Hello, world! 🥰🇺🇸";
		for (String ch : new Utils.StringCodepointsIterable(loopStr)) {
			System.out.println(String.valueOf(ch));
		}

		for (String ch : new Utils.StringCodepointsIterable(loopStr)) {
			System.out.println(String.valueOf(ch));
		}

		System.out.println("Test Result: Hello, \u0052\u00ed\u00E7\u01253.141593326");
		a = "Hello, ";
		System.out.println(bubbaFunc(a, "\u0052\u00ed\u00E7\u0125", global_double_const_k, 326));

		System.out.println("Test Result: Same as above but one letter per row.");
		loopStr = bubbaFunc(a, "\u0052\u00ed\u00E7\u0125", global_double_const_k, 326);
		for (String ch : new Utils.StringCodepointsIterable(loopStr)) {
			System.out.println(String.valueOf(ch));
		}

		System.out.println("Test Result: Alphabet one letter per row.");
		for (String ch : new Utils.StringCodepointsIterable("abcdefghijklmnopqrstuvwxyz")) {
			System.out.println(String.valueOf(ch));
		}

		System.out.println("Switch Statement Test");
		int f;
		f = 1;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 1 : "result == 1";

		f = 2;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 2 : "result == 2";

		f = 3;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 2 : "result == 2";

		f = 4;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 4 : "result == 4";

		f = 5;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 4 : "result == 4";

		f = 6;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 4 : "result == 4";

		f = 7;
		switch (f) {
			case 1:
				result = 1;
				break;
			case 2:
			case 3:
				result = 2;
				break;
			case 4:
			case 5:
			case 6:
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 0 : "result == 0";

		String ch = "b";
		switch (ch) {
			case "a":
				result = 1;
				break;
			case "b":
			case "c":
				result = 2;
				break;
			case "d":
			case "e":
			case "f":
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 2 : "result == 2";

		ch = "f";
		switch (ch) {
			case "a":
				result = 1;
				break;
			case "b":
			case "c":
				result = 2;
				break;
			case "d":
			case "e":
			case "f":
				result = 4;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 4 : "result == 4";

		final String s = "bubba";
		switch (s) {
			case "not bubba":
				result = 1;
				break;
			case "mamma":
			case "daddy":
				result = 2;
				break;
			case "bro":
			case "sis":
			case "bubba":
				result = 3;
				break;
			default:
				result = 0;
				break;
		}
		System.out.println(String.valueOf(result));
		assert result == 3 : "result == 3";

		System.out.println("Passthrough Statement Test");
		System.out.println("Passthrough code");

		System.out.println("Exec Expression Test");
		String execValue = Utils.exec("date -u");
		System.out.println("Date: " + execValue);
		execValue = Utils.exec("bash test.sh");
		System.out.println("Source Files: " + execValue);

		try {
			System.out.println("Try 1");
			thrower1();
		} catch (NumberFormatException ex) {
			System.out.println("Caught " + Utils.exceptionMessage(ex));
		} catch (Exception ex) {
			System.out.println("CatchAll" + Utils.exceptionMessage(ex));
		}
		System.out.println("End Try 1");

		try {
			System.out.println("Try 2");
			thrower2();
		} catch (NumberFormatException ex) {
			System.out.println("Caught " + Utils.exceptionMessage(ex));
		} catch (Exception ex) {
			System.out.println("CatchAll " + Utils.exceptionMessage(ex));
		}
		System.out.println("End Try 2");

		try {
			System.out.println("Try 3");
			thrower2();
		} catch (NumberFormatException ex) {
			System.out.println("Caught " + Utils.exceptionMessage(ex));
		} catch (Exception ex) {
			System.out.println("Catch...");
		} finally {
			System.out.println("This is not universally supported.");
		}
		System.out.println("End Try 3");

	}
}

