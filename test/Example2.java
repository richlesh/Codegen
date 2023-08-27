/******************************************************************************
 * This program tests maps.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.pureprogrammer.Utils;

public class Example2 {

	static Map<String, String> globalStringMap = Utils.map(new Object[][] {
		{"first", "ABC"},
		{"second", "DEF"},
		{"third", "GHI"}
	});
	static final Map<Integer, String> constGlobalInt32Map = Utils.map(new Object[][] {
		{1, "first"},
		{2, "second"},
		{3, "third"}
	});
	static Map<String, Boolean> globalBoolMap = Utils.map(new Object[][] {
		{"true", true},
		{"false", false}
	});
	static final Map<String, Long> constGlobalInt64Map = Utils.map(new Object[][] {
		{"small", 1111L},
		{"medium", 22222222L},
		{"large", 333333333333L}
	});
	static final Map<String, Double> constGlobalDoubleMap = Utils.map(new Object[][] {
		{"pi", 3.1415926535},
		{"e", 2.7182818284},
		{"root2", 1.4142135623},
		{"phi", 1.6180339887},
		{"ln2", 0.6931471805}
	});

	static Map<Integer, String> bubbaMapFunc(int x) {
		Map<Integer, String> map = new HashMap<>();
		String s = "X";
		for (int i = 1; i <= x; ++i) {
			map.put(i, s);
			s += "X";
		}
		return map;
	}

	static int bubbaPassMapFunc(final Map<String, Double> map) {
		return map.size();
	}

	static Map<String, Double> bubbaPassMapFunc2(Map<String, Double> map) {
		for (String s : map.keySet()) {
			map.put(s, map.get(s) * 2);
		}
		return map;
	}

	static Map<String, Double> bubbaPassMapFunc3(final Map<String, Double> map) {
		Map<String, Double> newMap = new HashMap<>();
		for (String s : map.keySet()) {
			newMap.put(s, map.get(s) * 3);
		}
		return newMap;
	}

// This is main

	public static void main(String[] args) {
		Map<Integer, String> intMap = new HashMap<>();
		Map<String, Double> doubleMap = Utils.map(new Object[][] {
			{"threepointone", 3.1},
			{"threepointtwo", 3.2},
			{"threepointthree", 3.3}
		});
		final Map<String, Long> constInt64Map = Utils.map(new Object[][] {
			{"ten", 10L},
			{"twenty", 20L},
			{"thirty", 30L}
		});
		Map<Integer, String> int32Map = Utils.map(new Object[][] {
			{10, "ten"},
			{9, "nine"},
			{8, "eight"}
		});
		Map<String, Integer> int16Map = Utils.map(new Object[][] {
			{"one", 1},
			{"two", 2},
			{"three", 3}
		});

		List<String> keys = List.copyOf(globalStringMap.keySet());
		System.out.println("globalStringMap size: " + String.valueOf(keys.size()));
		System.out.println("globalStringMap keys: " + Utils.listToString(keys));
		for (String x : globalStringMap.keySet()) {
			System.out.println(x + " => " + globalStringMap.get(x));
		}
		System.out.println();

		List<Integer> keys2 = List.copyOf(constGlobalInt32Map.keySet());
		System.out.println("constGlobalInt32Map size: " + String.valueOf(constGlobalInt32Map.size()));
		System.out.println("constGlobalInt32Map key size: " + String.valueOf(keys2.size()));
		System.out.println("constGlobalInt32Map keys: " + Utils.listToString(keys2));
		for (int x : constGlobalInt32Map.keySet()) {
			System.out.println(String.valueOf(x) + " => " + constGlobalInt32Map.get(x));
		}
		System.out.println();

		System.out.println("globalBoolMap size: " + String.valueOf(globalBoolMap.size()));
		for (String x : globalBoolMap.keySet()) {
			System.out.println(x + " => " + String.valueOf(globalBoolMap.get(x)));
		}
		System.out.println();

		System.out.println("constGlobalInt64Map size: " + String.valueOf(constGlobalInt64Map.size()));
		for (String x : constGlobalInt64Map.keySet()) {
			System.out.println(x + " => " + String.valueOf(constGlobalInt64Map.get(x)));
		}
		System.out.println();

		System.out.println("constGlobalDoubleMap size: " + String.valueOf(constGlobalDoubleMap.size()));
		for (String x : constGlobalDoubleMap.keySet()) {
			System.out.println(x + " => " + String.valueOf(constGlobalDoubleMap.get(x)));
		}
		System.out.println();

		System.out.println("intMap size: " + String.valueOf(intMap.size()));
		System.out.println(Utils.mapToString(intMap));

		System.out.println("doubleMap size: " + String.valueOf(doubleMap.size()));
		System.out.println(Utils.mapToString(doubleMap));

		System.out.println("constInt64Map size: " + String.valueOf(constInt64Map.size()));
		System.out.println(Utils.mapToString(constInt64Map));

		System.out.println("int32Map size: " + String.valueOf(int32Map.size()));
		System.out.println(Utils.mapToString(int32Map));

		System.out.println("int16Map size: " + String.valueOf(int16Map.size()));
		System.out.println(Utils.mapToString(int16Map));

		Map<String, Double> doubleMap2 = doubleMap;
		System.out.println("doubleMap2 size: " + String.valueOf(doubleMap2.size()));
		System.out.println(Utils.mapToString(doubleMap2));

		System.out.print("Double everything: ");
		for (String x : doubleMap2.keySet()) {
			doubleMap2.put(x, doubleMap2.get(x) * 2);
		}
		System.out.println(Utils.mapToString(doubleMap2));
		System.out.println("Original: " + Utils.mapToString(doubleMap));
		System.out.println();

		System.out.println("Before isEmpty: " + String.valueOf(doubleMap2.isEmpty()));
		doubleMap2.clear();
		System.out.println("After isEmpty: " + String.valueOf(doubleMap2.isEmpty()));

		System.out.println("bubbaMapFunc(5)");
		Map<Integer, String> bubbaMap = bubbaMapFunc(5);
		System.out.println(Utils.mapToString(bubbaMap));

		System.out.println("bubbaPassMapFunc");
		doubleMap = constGlobalDoubleMap;
		System.out.println(String.valueOf(bubbaPassMapFunc(doubleMap)));

		System.out.println("bubbaPassMapFunc2");
		doubleMap = constGlobalDoubleMap;
		doubleMap2 = bubbaPassMapFunc2(doubleMap);
		int size = doubleMap.size();
		System.out.println(Utils.mapToString(doubleMap));
		size = doubleMap2.size();
		System.out.println(Utils.mapToString(doubleMap2));

		System.out.println("bubbaPassMapFunc3");
		doubleMap = constGlobalDoubleMap;
		doubleMap2 = bubbaPassMapFunc3(doubleMap);
		size = doubleMap.size();
		System.out.println("doubleMap size: " + String.valueOf(size));
		System.out.println(Utils.mapToString(doubleMap));
		size = doubleMap2.size();
		System.out.println("doubleMap2 size: " + String.valueOf(size));
		System.out.println(Utils.mapToString(doubleMap2));

		System.out.println("Remove pi");
		doubleMap2.remove("pi");
		System.out.println(Utils.mapToString(doubleMap2));
		System.out.println("Remove e");
		doubleMap2.remove("e");
		System.out.println(Utils.mapToString(doubleMap2));
		System.out.println("Remove bubba");
		doubleMap2.remove("bubba");
		System.out.println(Utils.mapToString(doubleMap2));

		keys = List.copyOf(doubleMap2.keySet());
		System.out.println(Utils.listToString(keys));
		keys = Utils.sort(List.copyOf(doubleMap2.keySet()));
		System.out.println(Utils.listToString(keys));
	}
}

