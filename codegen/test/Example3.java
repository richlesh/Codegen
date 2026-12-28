/******************************************************************************
 * This program tests tuples.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class Example3 {

	static final Tuple.T2<String, String> TWO_STRINGS = Tuple.makeTuple("Hello", "Goodbye");
	static final Tuple.T2<Integer, Double> TWO_NUMBERS = Tuple.makeTuple(326, 3.14159267);

	static Tuple.T3<Integer, Integer, Integer> bubbaTupleFunc(int x) {
		final Tuple.T3<Integer, Integer, Integer> t = Tuple.makeTuple(x, x * x, x * x * x);
		return t;
	}

	static int bubbaPassTupleFunc(final Tuple.T3<Integer, Integer, Integer> t) {
		return t.first() * t.second() * t.third();
	}

	static Tuple.T2<Double, String> bubbaPassTupleFunc3(final Tuple.T2<String, Double> t) {
		final Tuple.T2<Double, String> newT = Tuple.makeTuple(t.second(), t.first());
		return newT;
	}

// This is main

	public static void main(String[] args) {
		Tuple.T3<String, Boolean, Long> threesome = Tuple.makeTuple("Aloha", true, 123456789L);
		Tuple.T4<Double, String, Boolean, Integer> foursome = Tuple.makeTuple(3.14, "Goodbye", false, 326);

		System.out.println(Utils.join("", "TwoStrings.first: ", TWO_STRINGS.first()));
		System.out.println(Utils.join("", "TwoStrings.second: ", TWO_STRINGS.second()));
		System.out.println(Utils.join("", "TwoNumbers.first: ", TWO_NUMBERS.first()));
		System.out.println(Utils.join("", "TwoNumbers.second: ", TWO_NUMBERS.second()));
		System.out.println(Utils.join("", "Threesome.first: ", threesome.first()));
		System.out.println(Utils.join("", "Threesome.second: ", threesome.second()));
		System.out.println(Utils.join("", "Threesome.third: ", threesome.third()));
		System.out.println(Utils.join("", "Foursome.first: ", foursome.first()));
		System.out.println(Utils.join("", "Foursome.second: ", foursome.second()));
		System.out.println(Utils.join("", "Foursome.third: ", foursome.third()));
		System.out.println(Utils.join("", "Foursome.fourth: ", foursome.fourth()));
		System.out.println(Utils.join("", "TwoStrings: ", Utils.tupleToString(TWO_STRINGS)));
		System.out.println(Utils.join("", "TwoNumbers: ", Utils.tupleToString(TWO_NUMBERS)));
		System.out.println(Utils.join("", "Threesome: ", Utils.tupleToString(threesome)));
		System.out.println(Utils.join("", "Foursome: ", Utils.tupleToString(foursome)));

		Tuple.T3<Integer, Integer, Integer> bubba1 = bubbaTupleFunc(5);
		System.out.println(Utils.join("", "bubbaTupleFunc(5): ", Utils.tupleToString(bubba1)));
		System.out.println(Utils.join("", "bubbaPassTupleFunc(): ", bubbaPassTupleFunc(bubba1)));
		Tuple.T2<String, Double> bubba2 = Tuple.makeTuple("PI", 3.14159267);
		Tuple.T2<Double, String> bubba3 = bubbaPassTupleFunc3(bubba2);
		System.out.println(Utils.join("", "bubbaPassTupleFunc3(): ", Utils.tupleToString(bubba2)));

		int a, b, c;
		Tuple.T3<Integer, Integer, Integer> obilisk;
		obilisk = Tuple.makeTuple(1, 4, 9);
		a = obilisk.first();
		b = obilisk.second();
		c = obilisk.third();
		System.out.println(Utils.simpleMessageFormat("{0}, {1}, {2}", a, b, c));
		int d = 1, e = 2, f = 3;
		d = Tuple.makeTuple(3, 4, 5).first();
		e = Tuple.makeTuple(3, 4, 5).second();
		f = Tuple.makeTuple(3, 4, 5).third();
		System.out.println(Utils.simpleMessageFormat("{0}, {1}, {2}", d, e, f));
		int g = 1, h, i = 3;
		g = Tuple.makeTuple(6, 7, 8).first();
		h = Tuple.makeTuple(6, 7, 8).second();
		i = Tuple.makeTuple(6, 7, 8).third();
		System.out.println(Utils.simpleMessageFormat("{0}, {1}, {2}", g, h, i));
		int j, k = 1, l;
		j = Tuple.makeTuple(9, 10, 11).first();
		k = Tuple.makeTuple(9, 10, 11).second();
		l = Tuple.makeTuple(9, 10, 11).third();
		System.out.println(Utils.simpleMessageFormat("{0}, {1}, {2}", j, k, l));
	}
}

