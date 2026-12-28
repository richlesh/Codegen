/******************************************************************************
 * This program demonstrates output formatting using format().
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include <fmt/format.h>
#include <iostream>
#include <string>
#include <vector>

using namespace std;

int main(int argc, char **argv) {
	string const first = "First";
	string const middle = "Middle";
	string const lastname = "Last";
	string const left = "Left";
	string const center = "Center";
	string const right = "Right";
	string const favorite = "kerfuffle";
	long const i1 = 3261963;
	int const i2 = -42;
	double const fp1 = 3.1415926;
	double const fp2 = 2.99792458e9;
	double const fp3 = -1.234e-4;
	int x = 500;
	const vector<int> testArray = {100, 200, 300};

	string s = fmt::format("{2}, {0} {1}", first, middle, lastname);
	cout << s << endl;
	s = fmt::format("{0} {1} {2}", left, center, right);
	cout << s << endl;
	cout << fmt::format("Favorite number is {0}", i1) << endl;

	for (int i = 0; i <= 1500; i += 500) {
		if (i > 1000) {
			cout << i << " Greater than 1000" << endl;
		} else if (i > 100) {
			cout << i << " Greater than 100 but less than or equal to 1000" << endl;
		} else {
			cout << i << " Less than or equal to 100" << endl;
		}
	}

	cout << fmt::format("Favorite FP is {0}", fp1) << endl;

	while (x < 505) {
		cout << x << endl;
		++x;
	}

	for (int i = 1; i < 5; ++i) {
		cout << i << endl;
	}

	for (int i = 5; i > 1; --i) {
		cout << i << endl;
	}

	for (int i = 1; i <= 5; ++i) {
		cout << i << endl;
	}

	for (int i = 2; i <= 8; i += 2) {
		cout << i << endl;
	}

	x = 10;
	do {
		cout << x << endl;
		x -= 2;
	} while (x > 0);

	for (auto i : testArray) {
		cout << i << endl;
	}

	for (x = 500; x <= 506; ++x) {
		switch (x) {
			case 500:
			case 501:
			case 502:
				cout << "500 - 502" << endl;
				break;
			case 503:
				cout << 503 << endl;
				break;
			case 506:
				cout << 506 << endl;
				break;
			default:
				cout << "Default" << endl;
				break;
		}
	}

	cout << fmt::format("Favorite s is {0:s}", favorite) << endl;
	cout << fmt::format("Favorite .2s is {0:.2s}", favorite) << endl;
	cout << fmt::format("Favorite 11s is     |{0:11s}|", favorite) << endl;
	cout << fmt::format("Favorite 11.2s is   |{0:11.2s}|", favorite) << endl;
	cout << fmt::format("Favorite 11.2s is  |{0:<11.2s}|", favorite) << endl;
	cout << fmt::format("Favorite ^11.2s is  |{0:^11.2s}|", favorite) << endl;
	cout << fmt::format("Favorite >11.2s is  |{0:>11.2s}|", favorite) << endl;
	cout << fmt::format("Favorite .11.2s is |{0:.<11.2s}|", favorite) << endl;
	cout << fmt::format("Favorite *^11.2s is |{0:*^11.2s}|", favorite) << endl;
	cout << fmt::format("Favorite ->11.2s is |{0:->11.2s}|", favorite) << endl;

	cout << fmt::format("Favorite d is {0:d}", i1) << endl;
	cout << fmt::format("Another d is {0:d}", i2) << endl;
	cout << fmt::format("Favorite b is {0:b}", i1) << endl;
	cout << fmt::format("Another B is {0:b}", i2) << endl;
	cout << fmt::format("Favorite o is {0:o}", i1) << endl;
	cout << fmt::format("Another o is {0:o}", i2) << endl;
	cout << fmt::format("Favorite x is {0:x}", i1) << endl;
	cout << fmt::format("Another X is {0:X}", i2) << endl;
	cout << fmt::format("Favorite #b is {0:#b}", i1) << endl;
	cout << fmt::format("Another #B is {0:#b}", i2) << endl;
	cout << fmt::format("Favorite #o is {0:#o}", i1) << endl;
	cout << fmt::format("Another #o is {0:#o}", i2) << endl;
	cout << fmt::format("Favorite #x is {0:#x}", i1) << endl;
	cout << fmt::format("Another #X is {0:#X}", i2) << endl;
	cout << fmt::format("Favorite 11d is   |{0:11d}|", i1) << endl;
	cout << fmt::format("Favorite +11d is  |{0:+11d}|", i1) << endl;
	cout << fmt::format("Favorite 011d is  |{0:011d}|", i1) << endl;
	cout << fmt::format("Favorite 011x is  |{0:011x}|", i1) << endl;
	cout << fmt::format("Favorite #011x is |{0:#011x}|", i1) << endl;

	cout << fmt::format("Favorite f is {0:f}", fp1) << endl;
	cout << fmt::format("Another f is {0:f}", fp2) << endl;
	cout << fmt::format("One more f is {0:f}", fp3) << endl;
	cout << fmt::format("Favorite e is {0:e}", fp1) << endl;
	cout << fmt::format("Another e is {0:e}", fp2) << endl;
	cout << fmt::format("One more e is {0:e}", fp3) << endl;
	cout << fmt::format("Favorite g is {0:g}", fp1) << endl;
	cout << fmt::format("Another g is {0:g}", fp2) << endl;
	cout << fmt::format("One more g is {0:g}", fp3) << endl;
	cout << fmt::format("Favorite .2f is {0:.2f}", fp1) << endl;
	cout << fmt::format("Another .2f is {0:.2f}", fp2) << endl;
	cout << fmt::format("One more .2f is {0:.2f}", fp3) << endl;
	cout << fmt::format("Favorite .2e is {0:.2e}", fp1) << endl;
	cout << fmt::format("Another .2e is {0:.2e}", fp2) << endl;
	cout << fmt::format("One more .2e is {0:.2e}", fp3) << endl;
	cout << fmt::format("Favorite .2g is {0:.2g}", fp1) << endl;
	cout << fmt::format("Another .2g is {0:.2g}", fp2) << endl;
	cout << fmt::format("One more .2g is {0:.2g}", fp3) << endl;
	cout << fmt::format("Favorite 15.2f is |{0:15.2f}|", fp1) << endl;
	cout << fmt::format("Another 15.2e is  |{0:15.2e}|", fp2) << endl;
	cout << fmt::format("One more 15.2g is |{0:15.2g}|", fp3) << endl;
	return 0;
}

