/******************************************************************************
 * This program demonstrates output formatting using format().
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.pureprogrammer.Utils;

public class Example5 {

	public static void main(String[] args) {
		final String FIRST = "First";
		final String MIDDLE = "Middle";
		final String LASTNAME = "Last";
		final String LEFT = "Left";
		final String CENTER = "Center";
		final String RIGHT = "Right";
		final String FAVORITE = "kerfuffle";
		final long i1 = 3261963;
		final int i2 = -42;
		final double FP1 = 3.1415926;
		final double FP2 = 2.99792458e9;
		final double FP3 = -1.234e-4;
		int x = 500;
		final List<Integer> testArray = Utils.listFromIntegers(new int[]{100, 200, 300});

		String s = Utils.format("{2}, {0} {1}", FIRST, MIDDLE, LASTNAME);
		System.out.println(s);
		s = Utils.format("{0} {1} {2}", LEFT, CENTER, RIGHT);
		System.out.println(s);
		System.out.println(Utils.format("Favorite number is {0}", i1));

		for (int i = 0; i <= 1500; i += 500) {
			if (i > 1000) {
				System.out.println(Utils.join("", i, " Greater than 1000"));
			} else if (i > 100) {
				System.out.println(Utils.join("", i, " Greater than 100 but less than or equal to 1000"));
			} else {
				System.out.println(Utils.join("", i, " Less than or equal to 100"));
			}
		}

		System.out.println(Utils.format("Favorite FP is {0}", FP1));

		while (x < 505) {
			System.out.println(x);
			++x;
		}

		for (int i = 1; i < 5; ++i) {
			System.out.println(i);
		}

		for (int i = 5; i > 1; --i) {
			System.out.println(i);
		}

		for (int i = 1; i <= 5; ++i) {
			System.out.println(i);
		}

		for (int i = 2; i <= 8; i += 2) {
			System.out.println(i);
		}

		x = 10;
		do {
			System.out.println(x);
			x -= 2;
		} while (x > 0);

		for (int i : testArray) {
			System.out.println(i);
		}

		for (x = 500; x <= 506; ++x) {
			switch (x) {
				case 500:
				case 501:
				case 502:
					System.out.println("500 - 502");
					break;
				case 503:
					System.out.println(503);
					break;
				case 506:
					System.out.println(506);
					break;
				default:
					System.out.println("Default");
					break;
			}
		}

		System.out.println(Utils.format("Favorite s is {0:s}", FAVORITE));
		System.out.println(Utils.format("Favorite .2s is {0:.2s}", FAVORITE));
		System.out.println(Utils.format("Favorite 11s is     |{0:11s}|", FAVORITE));
		System.out.println(Utils.format("Favorite 11.2s is   |{0:11.2s}|", FAVORITE));
		System.out.println(Utils.format("Favorite 11.2s is  |{0:<11.2s}|", FAVORITE));
		System.out.println(Utils.format("Favorite ^11.2s is  |{0:^11.2s}|", FAVORITE));
		System.out.println(Utils.format("Favorite >11.2s is  |{0:>11.2s}|", FAVORITE));
		System.out.println(Utils.format("Favorite .11.2s is |{0:.<11.2s}|", FAVORITE));
		System.out.println(Utils.format("Favorite *^11.2s is |{0:*^11.2s}|", FAVORITE));
		System.out.println(Utils.format("Favorite ->11.2s is |{0:->11.2s}|", FAVORITE));

		System.out.println(Utils.format("Favorite d is {0:d}", i1));
		System.out.println(Utils.format("Another d is {0:d}", i2));
		System.out.println(Utils.format("Favorite b is {0:b}", i1));
		System.out.println(Utils.format("Another B is {0:b}", i2));
		System.out.println(Utils.format("Favorite o is {0:o}", i1));
		System.out.println(Utils.format("Another o is {0:o}", i2));
		System.out.println(Utils.format("Favorite x is {0:x}", i1));
		System.out.println(Utils.format("Another X is {0:X}", i2));
		System.out.println(Utils.format("Favorite #b is {0:#b}", i1));
		System.out.println(Utils.format("Another #B is {0:#b}", i2));
		System.out.println(Utils.format("Favorite #o is {0:#o}", i1));
		System.out.println(Utils.format("Another #o is {0:#o}", i2));
		System.out.println(Utils.format("Favorite #x is {0:#x}", i1));
		System.out.println(Utils.format("Another #X is {0:#X}", i2));
		System.out.println(Utils.format("Favorite 11d is   |{0:11d}|", i1));
		System.out.println(Utils.format("Favorite +11d is  |{0:+11d}|", i1));
		System.out.println(Utils.format("Favorite 011d is  |{0:011d}|", i1));
		System.out.println(Utils.format("Favorite 011x is  |{0:011x}|", i1));
		System.out.println(Utils.format("Favorite #011x is |{0:#011x}|", i1));

		System.out.println(Utils.format("Favorite f is {0:f}", FP1));
		System.out.println(Utils.format("Another f is {0:f}", FP2));
		System.out.println(Utils.format("One more f is {0:f}", FP3));
		System.out.println(Utils.format("Favorite e is {0:e}", FP1));
		System.out.println(Utils.format("Another e is {0:e}", FP2));
		System.out.println(Utils.format("One more e is {0:e}", FP3));
		System.out.println(Utils.format("Favorite g is {0:g}", FP1));
		System.out.println(Utils.format("Another g is {0:g}", FP2));
		System.out.println(Utils.format("One more g is {0:g}", FP3));
		System.out.println(Utils.format("Favorite .2f is {0:.2f}", FP1));
		System.out.println(Utils.format("Another .2f is {0:.2f}", FP2));
		System.out.println(Utils.format("One more .2f is {0:.2f}", FP3));
		System.out.println(Utils.format("Favorite .2e is {0:.2e}", FP1));
		System.out.println(Utils.format("Another .2e is {0:.2e}", FP2));
		System.out.println(Utils.format("One more .2e is {0:.2e}", FP3));
		System.out.println(Utils.format("Favorite .2g is {0:.2g}", FP1));
		System.out.println(Utils.format("Another .2g is {0:.2g}", FP2));
		System.out.println(Utils.format("One more .2g is {0:.2g}", FP3));
		System.out.println(Utils.format("Favorite 15.2f is |{0:15.2f}|", FP1));
		System.out.println(Utils.format("Another 15.2e is  |{0:15.2e}|", FP2));
		System.out.println(Utils.format("One more 15.2g is |{0:15.2g}|", FP3));
	}
}

