/******************************************************************************
 * This program tests lists.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.pureprogrammer.Utils;

public class Example1 {

	static final List<String> GLOBAL_STRING_LIST = Utils.listFromStrings(new String[]{"ABC", "DEF", "GHI"});
	static final List<Short> CONST_GLOBAL_INT16_LIST = Utils.listFromShorts(new short[]{1, 2, 3});
	static final List<Boolean> GLOBAL_BOOL_LIST = Utils.listFromBooleans(new boolean[]{true, false});
	static final List<Long> CONST_GLOBAL_INT64_LIST = Utils.listFromLongs(new long[]{1, 2, 3});
	static final List<Double> CONST_GLOBAL_DOUBLE_LIST = Utils.listFromDoubles(new double[]{1.1, 2.2, 3.3, 4.4});

	static List<Integer> bubbaListFunc(int x) {
		List<Integer> list = new ArrayList<>();
		for (int i = 1; i <= x; ++i) {
			list.add(i);
		}
		return list;
	}

	static int bubbaPassListFunc(final List<Double> list) {
		return list.size();
	}

	static void bubbaPassListFunc2(List<Double> list) {
		final int SIZE = list.size();
		for (int x = 0; x < SIZE; ++x) {
			list.set(x, list[x] * 2.0);
		}
	}

	static List<Double> bubbaPassListFunc3(final List<Double> list) {
		final int SIZE = list.size();
		List<Double> newList = new ArrayList<>(Collections.nCopies(SIZE, null));
		for (int x = 0; x < SIZE; ++x) {
			newList.set(x, list[x] * 3.0);
		}
		return newList;
	}

	static void recursiveFunc(final List<Integer> list, int which) {
		final int SIZE = list.size();
		if (which < SIZE) {
			System.out.println(list[which]);
			recursiveFunc(list, which + 1);
		}
	}

	static void bubbaTestMacros(List<Double> doubleList) {
		System.out.println(Utils.listToString(doubleList));
		System.out.println(Utils.join("", "Contains 1.1: ", doubleList.contains(1.1)));
		System.out.println(Utils.join("", "Contains 2.2: ", doubleList.contains(2.2)));

		System.out.println("Push/Pop");
		System.out.println(Utils.join("", "Before isEmpty: ", doubleList.isEmpty()));
		System.out.println(Utils.join("", "First: ", doubleList.get(0)));
		System.out.println(Utils.join("", "Last: ", doubleList.get(doubleList.size() - 1)));
		doubleList.clear();
		System.out.println(Utils.join("", "After isEmpty: ", doubleList.isEmpty()));

		for (double x = 0.0; x < 10.0; ++x) {
			doubleList.add(x);
		}
		int size = doubleList.size();
		System.out.println(Utils.listToString(doubleList));
		for (int i = 0; i < size; ++i) {
			System.out.print(Utils.join("", " ", doubleList.remove(doubleList.size() - 1)));
		}
		System.out.println();

		System.out.println("Shift/Unshift");
		doubleList.clear();
		for (double x = 0.0; x < 10.0; ++x) {
			doubleList.add(0, x);
		}
		size = doubleList.size();
		System.out.println(Utils.listToString(doubleList));
		for (int i = 0; i < size; ++i) {
			System.out.print(Utils.join("", " ", doubleList.remove(0)));
		}
		System.out.println();

	}

// This is main

	public static void main(String[] args) {
		List<Integer> intList = new ArrayList<>(Collections.nCopies(5, null));
		List<Double> doubleList = Utils.listFromDoubles(new double[]{3.1, 3.2, 3.3});
		List<Long> constInt64List = Utils.listFromLongs(new long[]{10, 11, 12});
		List<Integer> int32List = Utils.listFromIntegers(new int[]{10, 9, 8});
		List<Short> int16List = Utils.listFromShorts(new short[]{1, 2, 3});

		System.out.println(Utils.join("", "globalStringList size: ", GLOBAL_STRING_LIST.size()));
		for (String x : GLOBAL_STRING_LIST) {
			System.out.print(Utils.join("", " ", x));
		}
		System.out.println();

		System.out.println(Utils.join("", "constGlobalInt16List size: ", CONST_GLOBAL_INT16_LIST.size()));
		for (short x : CONST_GLOBAL_INT16_LIST) {
			System.out.print(Utils.join("", " ", x));
		}
		System.out.println();

		System.out.println(Utils.join("", "globalBoolList size: ", GLOBAL_BOOL_LIST.size()));
		for (boolean x : GLOBAL_BOOL_LIST) {
			System.out.print(Utils.join("", " ", x));
		}
		System.out.println();

		System.out.println(Utils.join("", "constGlobalInt64List size: ", CONST_GLOBAL_INT64_LIST.size()));
		for (long x : CONST_GLOBAL_INT64_LIST) {
			System.out.print(Utils.join("", " ", x));
		}
		System.out.println();

		System.out.println(Utils.join("", "intList size: ", intList.size()));
		System.out.println(Utils.listToString(intList));

		System.out.println(Utils.join("", "doubleList size: ", doubleList.size()));
		System.out.println(Utils.listToString(doubleList));

		System.out.println(Utils.join("", "constInt64List size: ", constInt64List.size()));
		System.out.println(Utils.listToString(constInt64List));

		System.out.println(Utils.join("", "int32List size: ", int32List.size()));
		System.out.println(Utils.listToString(int32List));

		System.out.println(Utils.join("", "int16List size: ", int16List.size()));
		System.out.println(Utils.listToString(int16List));

		List<Double> doubleList2 = Utils.listFromDoubles(new double[]{1.1, 2.2, 3.3});
		doubleList = doubleList2;
		System.out.println(Utils.join("", "doubleList size: ", doubleList.size()));
		System.out.println(Utils.listToString(doubleList));
		System.out.println();

		System.out.println("Double everything");
		for (int x = 0; x < doubleList.size(); ++x) {
			doubleList.set(x, doubleList[x] * 2.0);
		}
		System.out.println(Utils.listToString(doubleList));
		System.out.println();

		System.out.println(Utils.join("", "Contains 1.1: ", doubleList.contains(1.1)));
		System.out.println(Utils.join("", "Contains 2.2: ", doubleList.contains(2.2)));

		System.out.println("Push/Pop");
		System.out.println(Utils.join("", "Before isEmpty: ", doubleList.isEmpty()));
		System.out.println(Utils.join("", "First: ", doubleList.get(0)));
		System.out.println(Utils.join("", "Last: ", doubleList.get(doubleList.size() - 1)));
		doubleList.clear();
		System.out.println(Utils.join("", "After isEmpty: ", doubleList.isEmpty()));

		for (double x = 0.0; x < 10.0; ++x) {
			doubleList.add(x);
		}
		int size = doubleList.size();
		System.out.println(Utils.listToString(doubleList));
		for (int i = 0; i < size; ++i) {
			System.out.print(Utils.join("", " ", doubleList.remove(doubleList.size() - 1)));
		}
		System.out.println();

		System.out.println("Shift/Unshift");
		doubleList.clear();
		for (double x = 0.0; x < 10.0; ++x) {
			doubleList.add(0, x);
		}
		size = doubleList.size();
		System.out.println(Utils.listToString(doubleList));
		for (int i = 0; i < size; ++i) {
			System.out.print(Utils.join("", " ", doubleList.remove(0)));
		}
		System.out.println();

		System.out.println("Typecast list");
		int32List = Arrays.asList(1, 4, 9);
		System.out.println(Utils.join("", "int32List size: ", int32List.size()));
		System.out.println(Utils.listToString(int32List));

		System.out.println("bubbaListFunc(5)");
		List<Integer> bubbaList = bubbaListFunc(5);
		System.out.println(Utils.listToString(bubbaList));

		recursiveFunc(bubbaList, 0);

		System.out.println("bubbaPassListFunc");
		doubleList = new ArrayList<>(CONST_GLOBAL_DOUBLE_LIST);
		System.out.println(bubbaPassListFunc(doubleList));

		System.out.println("bubbaPassListFunc2");
		doubleList = new ArrayList<>(CONST_GLOBAL_DOUBLE_LIST);
		bubbaPassListFunc2(doubleList);
		size = doubleList.size();
		System.out.println(Utils.listToString(doubleList));

		System.out.println("bubbaPassListFunc3");
		doubleList = new ArrayList<>(CONST_GLOBAL_DOUBLE_LIST);
		doubleList2 = bubbaPassListFunc3(doubleList);
		size = doubleList.size();
		System.out.println(Utils.listToString(doubleList));
		size = doubleList2.size();
		System.out.println(Utils.listToString(doubleList2));

		System.out.println("bubbaTestMacros");
		List<Double> macroList = Utils.listFromDoubles(new double[]{1.0, 1.1, 2.0, 3.0});
		bubbaTestMacros(macroList);
		System.out.println(Utils.listToString(macroList));
	}
}

