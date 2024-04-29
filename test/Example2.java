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

	static final Map<String, String> GLOBAL_STRING_MAP = Utils.map(new Object[][] {
		{"first", "ABC"},
		{"second", "DEF"},
		{"third", "GHI"}
	});
	static final Map<Integer, String> CONST_GLOBAL_INT32_MAP = Utils.map(new Object[][] {
		{1, "first"},
		{2, "second"},
		{3, "third"}
	});
	static final Map<String, Boolean> GLOBAL_BOOL_MAP = Utils.map(new Object[][] {
		{"true", true},
		{"false", false}
	});
	static final Map<String, Long> CONST_GLOBAL_INT64_MAP = Utils.map(new Object[][] {
		{"small", 1111L},
		{"medium", 22222222L},
		{"large", 333333333333L}
	});
	static final Map<String, Double> CONST_GLOBAL_DOUBLE_MAP = Utils.map(new Object[][] {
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

	static void bubbaPassMapFunc2(Map<String, Double> map) {
		final List<String> keys = List.copyOf(map.keySet());
		for (String s : keys) {
			final double y = map.get(s) * 2.0;
			map.put(s, y);
		}
	}

	static Map<String, Double> bubbaPassMapFunc3(final Map<String, Double> map) {
		Map<String, Double> newMap = new HashMap<>();
		final List<String> keys = List.copyOf(map.keySet());
		for (String s : keys) {
			final double y = map.get(s) * 3.0;
			newMap.put(s, y);
		}
		return newMap;
	}

// This is main

	public static void main(String[] args) {
		final Map<Integer, String> intMap = new HashMap<>();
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
		final Map<Integer, String> int32Map = Utils.map(new Object[][] {
			{10, "ten"},
			{9, "nine"},
			{8, "eight"}
		});
		final Map<String, Integer> int16Map = Utils.map(new Object[][] {
			{"one", 1},
			{"two", 2},
			{"three", 3}
		});

		List<String> keys = List.copyOf(GLOBAL_STRING_MAP.keySet());
		System.out.println(Utils.join("", "globalStringMap size: ", keys.size()));
		System.out.println(Utils.join("", "globalStringMap keys: ", Utils.listToString(keys)));
		for (String x : GLOBAL_STRING_MAP.keySet()) {
			System.out.println(Utils.join("", x, " => ", GLOBAL_STRING_MAP.get(x)));
		}
		System.out.println();

		List<Integer> keys2 = List.copyOf(CONST_GLOBAL_INT32_MAP.keySet());
		System.out.println(Utils.join("", "constGlobalInt32Map size: ", CONST_GLOBAL_INT32_MAP.size()));
		System.out.println(Utils.join("", "constGlobalInt32Map key size: ", keys2.size()));
		System.out.println(Utils.join("", "constGlobalInt32Map keys: ", Utils.listToString(keys2)));
		for (int x : CONST_GLOBAL_INT32_MAP.keySet()) {
			System.out.println(Utils.join("", x, " => ", CONST_GLOBAL_INT32_MAP.get(x)));
		}
		System.out.println();

		System.out.println(Utils.join("", "globalBoolMap size: ", GLOBAL_BOOL_MAP.size()));
		for (String x : GLOBAL_BOOL_MAP.keySet()) {
			System.out.println(Utils.join("", x, " => ", GLOBAL_BOOL_MAP.get(x)));
		}
		System.out.println();

		System.out.println(Utils.join("", "constGlobalInt64Map size: ", CONST_GLOBAL_INT64_MAP.size()));
		for (String x : CONST_GLOBAL_INT64_MAP.keySet()) {
			System.out.println(Utils.join("", x, " => ", CONST_GLOBAL_INT64_MAP.get(x)));
		}
		System.out.println();

		System.out.println(Utils.join("", "constGlobalDoubleMap size: ", CONST_GLOBAL_DOUBLE_MAP.size()));
		for (String x : CONST_GLOBAL_DOUBLE_MAP.keySet()) {
			System.out.println(Utils.join("", x, " => ", CONST_GLOBAL_DOUBLE_MAP.get(x)));
		}
		System.out.println();

		System.out.println(Utils.join("", "intMap size: ", intMap.size()));
		System.out.println(Utils.mapToString(intMap));

		System.out.println(Utils.join("", "doubleMap size: ", doubleMap.size()));
		System.out.println(Utils.mapToString(doubleMap));

		System.out.println(Utils.join("", "constInt64Map size: ", constInt64Map.size()));
		System.out.println(Utils.mapToString(constInt64Map));

		System.out.println(Utils.join("", "int32Map size: ", int32Map.size()));
		System.out.println(Utils.mapToString(int32Map));

		System.out.println(Utils.join("", "int16Map size: ", int16Map.size()));
		System.out.println(Utils.mapToString(int16Map));

		Map<String, Double> doubleMap2 = new HashMap<>(doubleMap);
		System.out.println(Utils.join("", "doubleMap2 size: ", doubleMap2.size()));
		System.out.println(Utils.mapToString(doubleMap2));

		System.out.print("Double everything: ");
		keys = List.copyOf(doubleMap2.keySet());
		for (String x : keys) {
			double y = doubleMap2.get(x) * 2.0;
			doubleMap2.put(x, y);
		}
		System.out.println(Utils.mapToString(doubleMap2));
		System.out.println(Utils.join("", "Original: ", Utils.mapToString(doubleMap)));
		System.out.println();

		System.out.println(Utils.join("", "Before isEmpty: ", doubleMap2.isEmpty()));
		doubleMap2.clear();
		System.out.println(Utils.join("", "After isEmpty: ", doubleMap2.isEmpty()));

		System.out.println("bubbaMapFunc(5)");
		Map<Integer, String> bubbaMap = bubbaMapFunc(5);
		System.out.println(Utils.mapToString(bubbaMap));

		System.out.println("bubbaPassMapFunc");
		doubleMap = new HashMap<>(CONST_GLOBAL_DOUBLE_MAP);
		System.out.println(bubbaPassMapFunc(doubleMap));

		System.out.println("bubbaPassMapFunc2");
		doubleMap = new HashMap<>(CONST_GLOBAL_DOUBLE_MAP);
		bubbaPassMapFunc2(doubleMap);
		int size = doubleMap.size();
		System.out.println(Utils.mapToString(doubleMap));
		size = doubleMap2.size();
		System.out.println(Utils.mapToString(doubleMap2));

		System.out.println("bubbaPassMapFunc3");
		doubleMap = new HashMap<>(CONST_GLOBAL_DOUBLE_MAP);
		doubleMap2 = bubbaPassMapFunc3(doubleMap);
		size = doubleMap.size();
		System.out.println(Utils.join("", "doubleMap size: ", size));
		System.out.println(Utils.mapToString(doubleMap));
		size = doubleMap2.size();
		System.out.println(Utils.join("", "doubleMap2 size: ", size));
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

