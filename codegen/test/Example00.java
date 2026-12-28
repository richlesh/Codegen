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
	static short GLOBAL_SHORT;
	static short GLOBAL_INT16;
	static int GLOBAL_INT;
	static int GLOBAL_INT32;
	static long GLOBAL_LONG;
	static long GLOBAL_INT64;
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
		RED,GREEN,BLUE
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
		private static int count = 0;

		public Temperature(double tempInCelsius) {
			Temperature.incrCount();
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

		public static int getCount() {
			return count;
		}

		public static void incrCount() {
			count = count + 1;
		}

		public String toString() {
			final String s = Utils.join("", "Temperature(", String.valueOf(temperatureInCelsius), ")");
			return s;
		}
	}

	public static void main(String[] args) {
		boolean localBool = true;
		int localInt = 0;
		double localDouble = 1.23;
		String localString = "Hello";
		final int constInt32 = 326;
		final long constInt64 = 3261963L;
		final double constDouble = 3.1415926;
		final String constString = "Goodbye";
		List<Boolean> boolList = Utils.listFromBooleans(new boolean[]{true, false});
		List<Integer> intList = Utils.listFromIntegers(new int[]{1, 2, 3});
		List<Integer> codepointList = Utils.listFromIntegers(new int[]{100, 200, 300});
		List<String> stringList = Utils.listFromStrings(new String[]{"abc", "def"});
		Map<String, Integer> intMap = Utils.map(new Object[][] {
			{"Hello", 326},
			{"Goodbye", 623}
		});
		final Tuple.T2<Integer, String> twoTuple = Tuple.makeTuple(326, "Chao");
		final Tuple.T3<String, Double, Integer> threeTuple = Tuple.makeTuple("Hello", 3.1415, 326);
		final Pattern REGGIE = Pattern.compile("^.*x$", Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE);
		final Color c = Color.RED;
		Temperature t = new Temperature(0.0);
		System.out.println(Utils.join("", "Temperature Count: ", Temperature.getCount()));
		final List<List<Integer>> int2dList = new ArrayList<>();
		final List<Map<String, Color>> mapList = new ArrayList<>();
		final List<Tuple.T3<String, Integer, Double>> tupleList = new ArrayList<>();
		final Map<String, List<Integer>> listMap = new HashMap<>();
		final Map<String, Map<String, Double>> mapMap = new HashMap<>();
		final Map<String, Tuple.T2<String, Integer>> tupleMap = new HashMap<>();
		final Tuple.T2<Integer, List<Integer>> listTuple = Tuple.makeTuple(326, new ArrayList<>(intList));
		final Tuple.T2<Integer, Map<String, Integer>> mapTuple = Tuple.makeTuple(326, new HashMap<>(intMap));
		final Tuple.T2<Integer, Tuple.T2<Integer, String>> tupleTuple = Tuple.makeTuple(326, twoTuple);
		final Tuple.T4<List<Integer>, List<String>, Map<String, Integer>, Tuple.T3<String, Integer, Double>> fancyTuple = Tuple.makeTuple(new ArrayList<>(intList), new ArrayList<>(stringList), new HashMap<>(intMap), Tuple.makeTuple("Goodbye", 1963, 3.1415926));

		System.out.println(Utils.join("", "localBool: ", localBool));
		localBool = false;
		System.out.println(Utils.join("", "localBool: ", localBool));
		System.out.println(Utils.join("", "localInt: ", localInt));
		localInt = 0x7FFFFFFF;
		System.out.println(Utils.join("", "localInt: ", localInt));
		System.out.println(Utils.join("", "localDouble: ", localDouble));
		localDouble = 4.56;
		System.out.println(Utils.join("", "localDouble: ", localDouble));
		System.out.println(Utils.join("", "localString: ", localString));
		localString = "Goodbye";
		System.out.println(Utils.join("", "localString: ", localString));
		localInt = -0x7FFFFFFF;
		System.out.println(Utils.join("", "localInt: ", localInt));
		localInt = -0x80000000;
		System.out.println(Utils.join("", "localInt: ", localInt));
		localInt = ~(-0x80000000);
		System.out.println(Utils.join("", "localInt: ", localInt));
		localInt = -0x1;
		System.out.println(Utils.join("", "localInt: ", localInt));
		localInt = -0x1;
		System.out.println(Utils.join("", "localInt: ", localInt));

		localBool = false;
		System.out.println(Utils.join("", "localBool: ", localBool));
		localDouble = 3.14;
		System.out.println(Utils.join("", "localDouble: ", localDouble));
		localString = "Aloha";
		System.out.println(Utils.join("", "localString: ", localString));
		System.out.println(Utils.join("", "constInt32: ", constInt32));
		System.out.println(Utils.join("", "constInt64: ", constInt64));
		System.out.println(Utils.join("", "constDouble: ", constDouble));
		System.out.println(Utils.join("", "constString: ", constString));
		System.out.println(Utils.join("", "c: ", c));
		System.out.println(Utils.join("", "reggie: ", REGGIE.pattern()));
		System.out.println(Utils.join("", "t: ", t.toString()));

		System.out.println(Utils.join("", "boolList size: ", boolList.size()));
		boolList.add(false);
		boolList.add(true);
		System.out.println(Utils.join("", "boolList size: ", boolList.size()));
		System.out.println(Utils.join("", "boolList: ", Utils.listToString(boolList)));

		System.out.println(Utils.join("", "intList size: ", intList.size()));
		intList.add(4);
		intList.add(5);
		intList.add(6);
		System.out.println(Utils.join("", "intList size: ", intList.size()));
		System.out.println(Utils.join("", "intList: ", Utils.listToString(intList)));

		System.out.println(Utils.join("", "codepointList size: ", codepointList.size()));
		codepointList.add("1".codePointAt(0));
		codepointList.add("2".codePointAt(0));
		codepointList.add("3".codePointAt(0));
		System.out.println(Utils.join("", "codepointList size: ", codepointList.size()));
		System.out.println(Utils.join("", "codepointList: ", Utils.listToString(codepointList)));

		System.out.println(Utils.join("", "stringList size: ", stringList.size()));
		stringList.add("ghi");
		System.out.println(Utils.join("", "stringList size: ", stringList.size()));
		System.out.println(Utils.join("", "stringList: ", Utils.listToString(stringList)));

		System.out.println(Utils.join("", "intMap size: ", intMap.size()));
		intMap.put("red", 1);
		intMap.put("blue", 2);
		intMap.put("blue", 3);
		System.out.println(Utils.join("", "intMap size: ", intMap.size()));
		System.out.println(Utils.join("", "intMap: ", Utils.mapToString(intMap)));

		System.out.println(Utils.tupleToString(twoTuple));
		System.out.println(Utils.tupleToString(threeTuple));
		System.out.println(Utils.tupleToString(listTuple));
		System.out.println(Utils.tupleToString(mapTuple));
		System.out.println(Utils.tupleToString(tupleTuple));
		System.out.println(Utils.tupleToString(fancyTuple));

		System.out.println(Utils.listToString(int2dList));
		System.out.println(Utils.listToString(mapList));
		System.out.println(Utils.listToString(tupleList));
		System.out.println(Utils.mapToString(listMap));
		System.out.println(Utils.mapToString(mapMap));
		System.out.println(Utils.mapToString(tupleMap));

	}
}

