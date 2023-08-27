/******************************************************************************
 * This program tests tuples.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class Example3 {

	static Tuple.T2<String, String> TwoStrings = Tuple.makeTuple("Hello", "Goodbye");
	static Tuple.T2<Integer, Double> TwoNumbers = Tuple.makeTuple(326, 3.14159267);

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
		Tuple.T3<String, Boolean, Long> Threesome = Tuple.makeTuple("Aloha", true, 123456789L);
		Tuple.T4<Double, String, Boolean, Integer> Foursome = Tuple.makeTuple(3.14, "Goodbye", false, 326);

		System.out.println("TwoStrings.first: " + TwoStrings.first());
		System.out.println("TwoStrings.second: " + TwoStrings.second());
		System.out.println("TwoNumbers.first: " + String.valueOf(TwoNumbers.first()));
		System.out.println("TwoNumbers.second: " + String.valueOf(TwoNumbers.second()));
		System.out.println("Threesome.first: " + Threesome.first());
		System.out.println("Threesome.second: " + String.valueOf(Threesome.second()));
		System.out.println("Threesome.third: " + String.valueOf(Threesome.third()));
		System.out.println("Foursome.first: " + String.valueOf(Foursome.first()));
		System.out.println("Foursome.second: " + Foursome.second());
		System.out.println("Foursome.third: " + String.valueOf(Foursome.third()));
		System.out.println("Foursome.fourth: " + String.valueOf(Foursome.fourth()));
		System.out.println("TwoStrings: " + Utils.tupleToString(TwoStrings));
		System.out.println("TwoNumbers: " + Utils.tupleToString(TwoNumbers));
		System.out.println("Threesome: " + Utils.tupleToString(Threesome));
		System.out.println("Foursome: " + Utils.tupleToString(Foursome));

		Tuple.T3<Integer, Integer, Integer> bubba1 = bubbaTupleFunc(5);
		System.out.println("bubbaTupleFunc(5): " + Utils.tupleToString(bubba1));
		System.out.println("bubbaPassTupleFunc(): " + String.valueOf(bubbaPassTupleFunc(bubba1)));
		Tuple.T2<String, Double> bubba2 = Tuple.makeTuple("PI", 3.14159267);
		Tuple.T2<Double, String> bubba3 = bubbaPassTupleFunc3(bubba2);
		System.out.println("bubbaPassTupleFunc3(): " + Utils.tupleToString(bubba2));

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

