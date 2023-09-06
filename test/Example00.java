/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class Example00 {
	static boolean GLOBAL_BOOL;
	static byte GLOBAL_BYTE;
	static String GLOBAL_CHAR;
	static short GLOBAL_SHORT;
	static short GLOBAL_INT16;
	static int GLOBAL_INT;
	static int GLOBAL_INT32;
	static long GLOBAL_LONG;
	static long GLOBAL_INT64;
	static double GLOBAL_DOUBLE;
	static String GLOBAL_STRING;
	static int GLOBAL_GET_BYTE;
	static int GLOBAL_CODEPOINT;
	static final boolean GLOBAL_BOOL_CONST = false;
	static final byte GLOBAL_BYTE_CONST = 0x7F;
	static final String GLOBAL_CHAR_CONST = "a";
	static final short GLOBAL_SHORT_CONST = 32767;
	static final short GLOBAL_INT16_CONST = 0x7FFF;
	static final int GLOBAL_INT_CONST = 2147483647;
	static final int GLOBAL_INT32_CONST = 0x7FFFFFFF;
	static final long GLOBAL_LONG_CONST = 9223372036854775807L;
	static final long GLOBAL_INT64_CONST = 0x7FFFFFFF;
	static final double GLOBAL_DOUBLE_CONST = 3.141593;
	static final String GLOBAL_STRING_CONST = "Hello, World";
	static final int GLOBAL_GET_BYTE_CONST = 65;
	static final int GLOBAL_CODEPOINT_CONST = 65;

	enum Color {
		RED, GREEN, BLUE
	}

	enum Days {
		MON(1),
		TUE(2),
		WED(3);

		private static Map<Integer, Days> byValue = new HashMap<>();
		static {
		    for (Days e: values()) {
		        byValue.put(e.value, e);
		    }
		}
		public final int value;
		private Days(int v) { value = v; }
		public int value() { return value; }
		public static Days valueOf(int i) {
		    Days result = byValue.get(i);
		    return result;
		}
	}

	static class Temperature {
		private double temperatureInCelsius;

		public Temperature(double tempInCelsius) {
			temperatureInCelsius = tempInCelsius;
		}

		public double getCelsius() {
			return temperatureInCelsius;
		}

		public double getFahrenheit() {
			return temperatureInCelsius * 9.0 / 5.0 + 32.0;
		}

		public void setCelsius(double c) {
			temperatureInCelsius = c;
		}

		public void setFahrenheit(double f) {
			temperatureInCelsius = (f - 32.0) * 5.0 / 9.0;
		}
	}

	public static void main(String[] args) {
		boolean localBool = true;
		int localInt;
		double localDouble = 1.23;
		String localString = "Hello";
		Exception localException;
		final int constInt32 = 326;
		final long constInt64 = 3261963L;
		final double constDouble = 3.1415926;
		final String constString = "Goodbye";
		List<Boolean> boolList = new ArrayList<>();
		List<Integer> intList = new ArrayList<>();
		List<Integer> codepointList = new ArrayList<>();
		List<Exception> exceptionList = new ArrayList<>();
		Map<String, Integer> intMap = new HashMap<>();
		Map<String, Exception> exceptionMap = new HashMap<>();
		Tuple.T2<Integer, String> twoTuple;
		Tuple.T3<String, Double, Exception> threeTuple;
		Pattern reggie = Pattern.compile("^.*x$", Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE);
		Color c = Color.RED;
		Temperature t = new Temperature(0.0);
		List<List<Integer>> int2DList = new ArrayList<>();
		List<Map<String, Color>> mapList = new ArrayList<>();
		List<Tuple.T3<String, Integer, Double>> tupleList = new ArrayList<>();
		Map<String, List<Integer>> listMap = new HashMap<>();
		Map<String, Map<String, Double>> mapMap = new HashMap<>();
		Map<String, Tuple.T2<String, Integer>> tupleMap = new HashMap<>();
		Tuple.T3<List<Integer>, Map<String, Temperature>, Tuple.T3<String, Integer, Double>> fancyTuple;

		localInt = 0x7FFFFFFF;
		System.out.println("localInt: " + String.valueOf(localInt));
		localInt = -0x7FFFFFFF;
		System.out.println("localInt: " + String.valueOf(localInt));
		localInt = -0x80000000;
		System.out.println("localInt: " + String.valueOf(localInt));
		localInt = ~(-0x80000000);
		System.out.println("localInt: " + String.valueOf(localInt));
		localInt = -0x1;
		System.out.println("localInt: " + String.valueOf(localInt));
		localInt = -0x1;
		System.out.println("localInt: " + String.valueOf(localInt));

		localBool = false;
		System.out.println("localBool: " + String.valueOf(localBool));
		localDouble = 3.14;
		System.out.println("localDouble: " + String.valueOf(localDouble));
		localString = "Aloha";
		System.out.println("localString: " + localString);
		System.out.println("constInt32: " + String.valueOf(constInt32));
		System.out.println("constInt64: " + String.valueOf(constInt64));
		System.out.println("constDouble: " + String.valueOf(constDouble));
		System.out.println("constString: " + constString);
		System.out.println("boolList: " + String.valueOf(boolList.size()));
		System.out.println("intList: " + String.valueOf(intList.size()));
		System.out.println("codepointList: " + String.valueOf(codepointList.size()));
		System.out.println("exceptionList: " + String.valueOf(exceptionList.size()));
		System.out.println("intMap: " + String.valueOf(intMap.size()));
		System.out.println("exceptionMap: " + String.valueOf(exceptionMap.size()));
	}
}

