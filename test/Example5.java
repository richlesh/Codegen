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
		final String first = "First";
		final String middle = "Middle";
		final String lastname = "Last";
		final String left = "Left";
		final String center = "Center";
		final String right = "Right";
		final String favorite = "kerfuffle";
		final long i1 = 3261963;
		final int i2 = -42;
		final double fp1 = 3.1415926;
		final double fp2 = 2.99792458e9;
		final double fp3 = -1.234e-4;
		int x = 500;
		List<Integer> testArray = Utils.listFromIntegers(new int[]{100, 200, 300});

		String s = Utils.format("{2}, {0} {1}", first, middle, lastname);
		System.out.println(s);
		s = Utils.format("{0} {1} {2}", left, center, right);
		System.out.println(s);
		System.out.println(Utils.format("Favorite number is {0}", i1));

		for (x = 0; x <= 1500; x += 500) {
			if (x > 1000) {
				System.out.println(String.valueOf(x) + " Greater than 1000");
			} else if (x > 100) {
				System.out.println(String.valueOf(x) + " Greater than 100 but less than or equal to 1000");
			} else {
				System.out.println(String.valueOf(x) + " Less than or equal to 100");
			}
		}

		System.out.println(Utils.format("Favorite FP is {0}", fp1));

		while (x < 505) {
			System.out.println(String.valueOf(x));
			++x;
		}

		for (int i = 1; i < 5; ++i) {
			System.out.println(String.valueOf(i));
		}

		for (int i = 5; i > 1; --i) {
			System.out.println(String.valueOf(i));
		}

		for (int i = 1; i <= 5; ++i) {
			System.out.println(String.valueOf(i));
		}

		for (int i = 2; i <= 8; i += 2) {
			System.out.println(String.valueOf(i));
		}

		x = 10;
		do {
			System.out.println(String.valueOf(x));
			x -= 2;
		} while (x > 0);

		for (int i : testArray) {
			System.out.println(String.valueOf(i));
		}

		for (x = 500; x <= 506; ++x) {
			switch (x) {
				case 500:
				case 501:
				case 502:
					System.out.println("500 - 502");
					break;
				case 503:
					System.out.println(String.valueOf(503));
					break;
				case 506:
					System.out.println(String.valueOf(506));
					break;
				default:
					System.out.println("Default");
					break;
			}
		}

		System.out.println(Utils.format("Favorite s is {0:s}", favorite));
		System.out.println(Utils.format("Favorite .2s is {0:.2s}", favorite));
		System.out.println(Utils.format("Favorite 11s is     |{0:11s}|", favorite));
		System.out.println(Utils.format("Favorite 11.2s is   |{0:11.2s}|", favorite));
		System.out.println(Utils.format("Favorite 11.2s is  |{0:<11.2s}|", favorite));
		System.out.println(Utils.format("Favorite ^11.2s is  |{0:^11.2s}|", favorite));
		System.out.println(Utils.format("Favorite >11.2s is  |{0:>11.2s}|", favorite));
		System.out.println(Utils.format("Favorite .11.2s is |{0:.<11.2s}|", favorite));
		System.out.println(Utils.format("Favorite *^11.2s is |{0:*^11.2s}|", favorite));
		System.out.println(Utils.format("Favorite ->11.2s is |{0:->11.2s}|", favorite));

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

		System.out.println(Utils.format("Favorite f is {0:f}", fp1));
		System.out.println(Utils.format("Another f is {0:f}", fp2));
		System.out.println(Utils.format("One more f is {0:f}", fp3));
		System.out.println(Utils.format("Favorite e is {0:e}", fp1));
		System.out.println(Utils.format("Another e is {0:e}", fp2));
		System.out.println(Utils.format("One more e is {0:e}", fp3));
		System.out.println(Utils.format("Favorite g is {0:g}", fp1));
		System.out.println(Utils.format("Another g is {0:g}", fp2));
		System.out.println(Utils.format("One more g is {0:g}", fp3));
		System.out.println(Utils.format("Favorite .2f is {0:.2f}", fp1));
		System.out.println(Utils.format("Another .2f is {0:.2f}", fp2));
		System.out.println(Utils.format("One more .2f is {0:.2f}", fp3));
		System.out.println(Utils.format("Favorite .2e is {0:.2e}", fp1));
		System.out.println(Utils.format("Another .2e is {0:.2e}", fp2));
		System.out.println(Utils.format("One more .2e is {0:.2e}", fp3));
		System.out.println(Utils.format("Favorite .2g is {0:.2g}", fp1));
		System.out.println(Utils.format("Another .2g is {0:.2g}", fp2));
		System.out.println(Utils.format("One more .2g is {0:.2g}", fp3));
		System.out.println(Utils.format("Favorite 15.2f is |{0:15.2f}|", fp1));
		System.out.println(Utils.format("Another 15.2e is  |{0:15.2e}|", fp2));
		System.out.println(Utils.format("One more 15.2g is |{0:15.2g}|", fp3));
	}
}

