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
	static boolean globalBool;
	static byte globalByte;
	static String globalChar;
	static short globalShort;
	static short globalInt16;
	static int globalInt;
	static int globalInt32;
	static long globalLong;
	static long globalInt64;
	static double globalDouble;
	static String globalString;
	static int globalGetByte_T;
	static int globalCodePoint_T;
	static final boolean globalBoolConst = false;
	static final byte globalByteConst = 0x7F;
	static final String globalCharConst = "a";
	static final short globalShortConst = 32767;
	static final short globalInt16Const = 0x7FFF;
	static final int globalIntConst = 2147483647;
	static final int globalInt32Const = 0x7FFFFFFF;
	static final long globalLongConst = 9223372036854775807L;
	static final long globalInt64Const = 0x7FFFFFFF;
	static final double globalDoubleConst = 3.141593;
	static final String globalStringConst = "Hello, World";
	static final int globalGetByte_TConst = 65;
	static final int globalCodePoint_TConst = 65;

	enum Color {
		red, green, blue
	}

	static class Temperature {
		private double temperatureInCelsius = 0.0;

		public Temperature(double tempInCelsius) {
			temperatureInCelsius = tempInCelsius;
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
		Color c = Color.red;
		Temperature t = new Temperature(0.);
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

		System.out.println("localBool: " + String.valueOf(localBool));
		System.out.println("localDouble: " + String.valueOf(localDouble));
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

