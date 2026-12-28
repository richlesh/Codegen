// This is the unit test for the Utils module.
// Copyright © 2020 Richard Lesh.  All rights reserved.

#undef NDEBUG

#include "Utils.hpp"
#include <clocale>
#include <cmath>
#include <codecvt>
#include <format>
#include <iostream>
#include <string>
#include <vector>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std;

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	wstring const FIRST = L"First";
	wstring const MIDDLE = L"Middle";
	wchar_t const INITIAL = MIDDLE[0];
	wstring const LAST = L"Last";
	wstring const LEFT_STR = L"Left";
	wstring const CENTER_STR = L"Center";
	wstring const RIGHT_STR = L"Right";
	wstring const FAVORITE = L"kerfuffle";
	int const i1 = 65;
	int const i2 = 3261963;
	long const i3 = long(pow(2.0, 52.0)) - 1;
	double const FP1 = 3.1415926;
	double const FP2 = 2.99792458e9;
	double const FP3 = 1.234e-4;
	const vector<int> test_ints = {-i2, -i1, 0, i1, i2};
	const vector<long> test_longs = {-i3, -i2, -i1, 0, i1, i2, i3};
	const vector<double> test_floats = {-FP2 * 1e10, -FP1, -FP3, 0.0, FP3, FP1, FP2 * 1e10};

	wcout << Utils::buildHeader(L"isFinite() Tests") << endl;

	double x;
	x = 0.0 / 0.0;
	wcout << boolalpha << L"0./0. isFinite? " << isfinite(x) << endl;
	x = pow(9.0, 9.0);
	wcout << boolalpha << L"9**9 isFinite? " << isfinite(x) << endl;
	x = pow(9.0, x);
	wcout << boolalpha << L"9**9**9 isFinite? " << isfinite(x) << endl;
	wcout << boolalpha << L"-9**9**9 isFinite? " << isfinite(-x) << endl;

	wcout << Utils::buildHeader(L"trim() Tests") << endl;

	wstring s = L"    42    ";
	wcout << L"ltrim(\"" << s << L"\") = |" << Utils::ltrim(s) << L"|" << endl;
	wcout << L"rtrim(\"" << s << L"\") = |" << Utils::rtrim(s) << L"|" << endl;
	wcout << L"trim(\"" << s << L"\") = |" << Utils::trim(s) << L"|" << endl;

	wcout << Utils::buildHeader(L"isEmpty()/isBlank() Tests") << endl;

	wstring s1;

	wcout << boolalpha << L"defined() = " << Utils::defined(s1) << endl;
	if (Utils::defined(s1)) {
		s = s1;
		wcout << boolalpha << L"isEmpty() = " << s.empty() << endl;
		wcout << boolalpha << L"isBlank() = " << Utils::isBlank(s) << endl;
	}
	s1 = L"";
	wcout << boolalpha << L"defined(\"" << s1 << L"\") = " << Utils::defined(s1) << endl;
	s = s1;
	wcout << boolalpha << L"isEmpty(\"" << s << L"\") = " << s.empty() << endl;
	wcout << boolalpha << L"isBlank(\"" << s << L"\") = " << Utils::isBlank(s) << endl;
	s1 = L"\t   \n";
	wcout << boolalpha << L"defined(\"" << s1 << L"\") = " << Utils::defined(s1) << endl;
	s = s1;
	wcout << boolalpha << L"isEmpty(\"" << s << L"\") = " << s.empty() << endl;
	wcout << boolalpha << L"isBlank(\"" << s << L"\") = " << Utils::isBlank(s) << endl;
	s1 = L"  Buffalo  ";
	wcout << boolalpha << L"defined(\"" << s1 << L"\") = " << Utils::defined(s1) << endl;
	s = s1;
	wcout << boolalpha << L"isEmpty(\"" << s << L"\") = " << s.empty() << endl;
	wcout << boolalpha << L"isBlank(\"" << s << L"\") = " << Utils::isBlank(s) << endl;

	wcout << Utils::buildHeader(L"toHex() Tests") << endl;

	for (auto i : test_ints) {
		wcout << L"toHex(" << i << L") = " << Utils::toHex<wchar_t>(i) << endl;
	}
	for (auto i : test_longs) {
		wcout << L"toHex(" << i << L") = " << Utils::toHex<wchar_t>(i) << endl;
	}

	wcout << Utils::buildHeader(L"toBase() Tests") << endl;

	for (unsigned int j = 2; j <= 16; ++j) {
		for (unsigned int i = 0; i < test_ints.size(); ++i) {
			wcout << L"toBase(" << test_ints[i] << L"," << j << L") = " << Utils::toBase<wchar_t>(test_ints[i], j) << endl;
		}
	}

	wcout << Utils::buildHeader(L"padAlign() Tests") << endl;

	for (unsigned int i = 3; i <= 10; ++i) {
		wcout << L"align " << LEFT_STR << L" in " << i << L": |" << Utils::padAlign(LEFT_STR, i) << L"|" << endl;
		wcout << L"align " << CENTER_STR << L" in " << i << L": |" << Utils::padAlign(CENTER_STR, i, Utils::PadAlignType::CENTER) << L"|" << endl;
		wcout << L"align " << RIGHT_STR << L" in " << i << L": |" << Utils::padAlign(RIGHT_STR, i, Utils::PadAlignType::RIGHT) << L"|" << endl;
	}

	wcout << L"align char " << LEFT_STR << L" in 20: |" << Utils::padAlign(LEFT_STR, 20, Utils::PadAlignType::LEFT, L".") << L"|" << endl;
	wcout << L"align char " << CENTER_STR << L" in 20: |" << Utils::padAlign(CENTER_STR, 20, Utils::PadAlignType::CENTER, L"_") << L"|" << endl;
	wcout << L"align char " << RIGHT_STR << L" in 20: |" << Utils::padAlign(RIGHT_STR, 20, Utils::PadAlignType::RIGHT, L"*") << L"|" << endl;

	wcout << L"align prefix " << LEFT_STR << L" in 20: |" << Utils::padAlign(LEFT_STR, 20, Utils::PadAlignType::LEFT, L".", L"pre-") << L"|" << endl;
	wcout << L"align prefix " << CENTER_STR << L" in 20: |" << Utils::padAlign(CENTER_STR, 20, Utils::PadAlignType::CENTER, L"_", L"pre-") << L"|" << endl;
	wcout << L"align prefix " << RIGHT_STR << L" in 20: |" << Utils::padAlign(RIGHT_STR, 20, Utils::PadAlignType::RIGHT, L"*", L"pre-") << L"|" << endl;

	wcout << L"align front " << LEFT_STR << L" in 20: |" << Utils::padAlign(LEFT_STR, 20, Utils::PadAlignType::LEFT, L".", L"", L"b4") << L"|" << endl;
	wcout << L"align front " << CENTER_STR << L" in 20: |" << Utils::padAlign(CENTER_STR, 20, Utils::PadAlignType::CENTER, L"_", L"", L"b4") << L"|" << endl;
	wcout << L"align front " << RIGHT_STR << L" in 20: |" << Utils::padAlign(RIGHT_STR, 20, Utils::PadAlignType::RIGHT, L"*", L"", L"b4") << L"|" << endl;

	wcout << Utils::buildHeader(L"simpleMessageFormat() Tests") << endl;

	wcout << Utils::simpleMessageFormat(L"My name is {0}", L"Rich") << endl;
	wcout << Utils::simpleMessageFormat(L"My favorite ints are {0}, {1}, {2}", -42, 326, 3261963) << endl;
	wcout << Utils::simpleMessageFormat(L"My favorite floats are {0}, {1}", FP1, FP2) << endl;
	wcout << Utils::simpleMessageFormat(L"{2}, {0} {1}", FIRST, MIDDLE, LAST) << endl;
	wcout << Utils::simpleMessageFormat(L"Most important thing in real estate is {0}, {0}, {0}!", L"location") << endl;
	wcout << Utils::simpleMessageFormat(L"Ελλάδα is {0} for {1}", L"Greek", L"Greece") << endl;
	s = L"monkeys";
	wcout << Utils::simpleMessageFormat(L"\U0001F648 \U0001F649 \U0001F64A are {0}", s) << endl;
	wcout << Utils::simpleMessageFormat(L"This is a {bad} placeholder!", L"good") << endl;
	wcout << Utils::buildHeader(L"format() Tests (Built-in C++ 2020)") << endl;

	s = format(L"{2}, {0} {1}", FIRST, MIDDLE, LAST);
	wcout << s << endl;
	wcout << format(L"{0} {1} {2}", LEFT_STR, CENTER_STR, RIGHT_STR) << endl;
	wcout << format(L"Favorite number is {0}", i1) << endl;
	wcout << format(L"Favorite FP is {0}", FP1) << endl;
	wcout << format(L"Favorite character is {0:c}", int32_t(INITIAL)) << endl;
	wcout << format(L"{2}, {0} {1:c}", FIRST, int32_t(INITIAL), LAST) << endl;
	wcout << format(L"Favorite character is {0:c}", L'k') << endl;
	wcout << format(L"Favorite Greek character is {0:c}", L'\u03A3') << endl;
	wcout << format(L"Favorite Greek character is {0:c}", L'Σ') << endl;
	wcout << format(L"Favorite character string is {0:c}", int(L"k"[0])) << endl;
	wcout << format(L"Favorite Greek character string is {0:c}", int(L"\u03A3"[0])) << endl;
	wcout << format(L"Favorite Greek character string is {0:c}", int(L"Σ"[0])) << endl;
	wcout << format(L"Favorite Unicode character string is {0:c}", int(L"\U0001F638"[0])) << endl;
	wcout << format(L"Favorite Unicode character string is {0:c}", int(L"😸"[0])) << endl;
	wcout << format(L"Favorite 11 character is   |{0:11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite <11 character is  |{0:<11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite ^11 character is  |{0:^11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite >11 character is  |{0:>11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite .<11 character is |{0:.<11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite _^11 character is |{0:_^11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite  >11 character is |{0: >11c}|", int(FAVORITE[0])) << endl;
	wcout << format(L"Favorite string is {0:s}", FAVORITE) << endl;
	wcout << format(L"Favorite .2 string is {0:.2s}", FAVORITE) << endl;
	wcout << format(L"Favorite 11 string is      |{0:11s}|", FAVORITE) << endl;
	wcout << format(L"Favorite 11.2 string is    |{0:11.2s}|", FAVORITE) << endl;
	wcout << format(L"Favorite <11.2 string is   |{0:<11.2s}|", FAVORITE) << endl;
	wcout << format(L"Favorite ^11.2 string is   |{0:^11.2s}|", FAVORITE) << endl;
	wcout << format(L"Favorite >11.2 string is   |{0:>11.2s}|", FAVORITE) << endl;
	wcout << format(L"Favorite .<11.2 string is  |{0:.<11.2s}|", FAVORITE) << endl;
	wcout << format(L"Favorite *^11.2 string is  |{0:*^11.2s}|", FAVORITE) << endl;
	wcout << format(L"Favorite ->11.2 string is  |{0:->11.2s}|", FAVORITE) << endl;

	for (unsigned int i = 0; i < test_floats.size(); ++i) {
		wcout << format(L"{0} as f is {0:f}", test_floats[i]) << endl;
		wcout << format(L"{0} as e is {0:e}", test_floats[i]) << endl;
		wcout << format(L"{0} as g is {0:g}", test_floats[i]) << endl;
		wcout << format(L"{0} as +f is {0:+f}", test_floats[i]) << endl;
		wcout << format(L"{0} as +e is {0:+e}", test_floats[i]) << endl;
		wcout << format(L"{0} as +g is {0:+g}", test_floats[i]) << endl;
		wcout << format(L"{0} as .0f is {0:.0f}", test_floats[i]) << endl;
		wcout << format(L"{0} as .0e is {0:.0e}", test_floats[i]) << endl;
		wcout << format(L"{0} as .1g is {0:.1g}", test_floats[i]) << endl;
		wcout << format(L"{0} as .3f is {0:.3f}", test_floats[i]) << endl;
		wcout << format(L"{0} as .3e is {0:.3e}", test_floats[i]) << endl;
		wcout << format(L"{0} as .3g is {0:.3g}", test_floats[i]) << endl;
		wcout << format(L"{0} as 20f is   |{0:20f}|", test_floats[i]) << endl;
		wcout << format(L"{0} as 20e is   |{0:20e}|", test_floats[i]) << endl;
		wcout << format(L"{0} as 20g is   |{0:20g}|", test_floats[i]) << endl;
		wcout << format(L"{0} as 20.2f is |{0:20.2f}|", test_floats[i]) << endl;
		wcout << format(L"{0} as 20.2e is |{0:20.2e}|", test_floats[i]) << endl;
		wcout << format(L"{0} as 20.2g is |{0:20.2g}|", test_floats[i]) << endl;
	}

	for (unsigned int i = 0; i < test_ints.size(); ++i) {
		wcout << format(L"{0} as b is {0:b}", test_ints[i]) << endl;
		wcout << format(L"{0} as o is {0:o}", test_ints[i]) << endl;
		wcout << format(L"{0} as d is {0:d}", test_ints[i]) << endl;
		wcout << format(L"{0} as x is {0:x}", test_ints[i]) << endl;
		wcout << format(L"{0} as +b is {0:+b}", test_ints[i]) << endl;
		wcout << format(L"{0} as +o is {0:+o}", test_ints[i]) << endl;
		wcout << format(L"{0} as +d is {0:+d}", test_ints[i]) << endl;
		wcout << format(L"{0} as +x is {0:+x}", test_ints[i]) << endl;
		wcout << format(L"{0} as -b is {0:-b}", test_ints[i]) << endl;
		wcout << format(L"{0} as -o is {0:-o}", test_ints[i]) << endl;
		wcout << format(L"{0} as -d is {0:-d}", test_ints[i]) << endl;
		wcout << format(L"{0} as -x is {0:-x}", test_ints[i]) << endl;
		wcout << format(L"{0} as #b is {0:#b}", test_ints[i]) << endl;
		wcout << format(L"{0} as #B is {0:#B}", test_ints[i]) << endl;
		wcout << format(L"{0} as #o is {0:#o}", test_ints[i]) << endl;
		wcout << format(L"{0} as #d is {0:#d}", test_ints[i]) << endl;
		wcout << format(L"{0} as #x is {0:#x}", test_ints[i]) << endl;
		wcout << format(L"{0} as #X is {0:#X}", test_ints[i]) << endl;
		wcout << format(L"{0} as +#b is {0:+#b}", test_ints[i]) << endl;
		wcout << format(L"{0} as +#o is {0:+#o}", test_ints[i]) << endl;
		wcout << format(L"{0} as +#d is {0:+#d}", test_ints[i]) << endl;
		wcout << format(L"{0} as +#x is {0:+#x}", test_ints[i]) << endl;
		wcout << format(L"{0} as 5b is |{0:5b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 5o is |{0:5o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 5d is |{0:5d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 5x is |{0:5x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 30b is |{0:30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 30o is |{0:30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 30d is |{0:30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 30x is |{0:30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +30b is |{0:+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +30o is |{0:+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +30d is |{0:+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +30x is |{0:+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as #30b is |{0:#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as #30o is |{0:#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as #30d is |{0:#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as #30x is |{0:#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 030b is |{0:030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 030o is |{0:030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 030d is |{0:030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as 030x is |{0:030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#30b is |{0:+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#30o is |{0:+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#30d is |{0:+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#30x is |{0:+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +030b is |{0:+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +030o is |{0:+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +030d is |{0:+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +030x is |{0:+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#030b is |{0:+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#030o is |{0:+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#030d is |{0:+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as +#030x is |{0:+#030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <30b is |{0:<30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <30o is |{0:<30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <30d is |{0:<30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <30x is |{0:<30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^30b is |{0:^30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^30o is |{0:^30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^30d is |{0:^30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^30x is |{0:^30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >30b is |{0:>30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >30o is |{0:>30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >30d is |{0:>30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >30x is |{0:>30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+30b is |{0:<+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+30o is |{0:<+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+30d is |{0:<+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+30x is |{0:<+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <#30b is |{0:<#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <#30o is |{0:<#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <#30d is |{0:<#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <#30x is |{0:<#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <030b is |{0:<030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <030o is |{0:<030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <030d is |{0:<030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <030x is |{0:<030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#30b is |{0:<+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#30o is |{0:<+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#30d is |{0:<+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#30x is |{0:<+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+030b is |{0:<+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+030o is |{0:<+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+030d is |{0:<+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+030x is |{0:<+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#030b is |{0:<+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#030o is |{0:<+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#030d is |{0:<+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as <+#030x is |{0:<+#030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+30b is |{0:^+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+30o is |{0:^+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+30d is |{0:^+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+30x is |{0:^+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^#30b is |{0:^#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^#30o is |{0:^#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^#30d is |{0:^#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^#30x is |{0:^#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^030b is |{0:^030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^030o is |{0:^030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^030d is |{0:^030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^030x is |{0:^030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#30b is |{0:^+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#30o is |{0:^+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#30d is |{0:^+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#30x is |{0:^+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+030b is |{0:^+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+030o is |{0:^+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+030d is |{0:^+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+030x is |{0:^+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#030b is |{0:^+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#030o is |{0:^+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#030d is |{0:^+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as ^+#030x is |{0:^+#030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+30b is |{0:>+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+30o is |{0:>+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+30d is |{0:>+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+30x is |{0:>+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >#30b is |{0:>#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >#30o is |{0:>#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >#30d is |{0:>#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >#30x is |{0:>#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >030b is |{0:>030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >030o is |{0:>030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >030d is |{0:>030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >030x is |{0:>030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#30b is |{0:>+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#30o is |{0:>+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#30d is |{0:>+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#30x is |{0:>+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+030b is |{0:>+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+030o is |{0:>+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+030d is |{0:>+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+030x is |{0:>+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#030b is |{0:>+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#030o is |{0:>+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#030d is |{0:>+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as >+#030x is |{0:>+#030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+30b is |{0:*<+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+30o is |{0:*<+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+30d is |{0:*<+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+30x is |{0:*<+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<#30b is |{0:*<#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<#30o is |{0:*<#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<#30d is |{0:*<#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<#30x is |{0:*<#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<030b is |{0:*<030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<030o is |{0:*<030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<030d is |{0:*<030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<030x is |{0:*<030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#30b is |{0:*<+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#30o is |{0:*<+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#30d is |{0:*<+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#30x is |{0:*<+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+030b is |{0:*<+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+030o is |{0:*<+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+030d is |{0:*<+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+030x is |{0:*<+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#030b is |{0:*<+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#030o is |{0:*<+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#030d is |{0:*<+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *<+#030x is |{0:*<+#030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+30b is |{0:*^+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+30o is |{0:*^+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+30d is |{0:*^+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+30x is |{0:*^+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^#30b is |{0:*^#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^#30o is |{0:*^#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^#30d is |{0:*^#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^#30x is |{0:*^#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^030b is |{0:*^030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^030o is |{0:*^030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^030d is |{0:*^030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^030x is |{0:*^030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#30b is |{0:*^+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#30o is |{0:*^+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#30d is |{0:*^+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#30x is |{0:*^+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+030b is |{0:*^+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+030o is |{0:*^+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+030d is |{0:*^+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+030x is |{0:*^+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#030b is |{0:*^+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#030o is |{0:*^+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#030d is |{0:*^+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *^+#030x is |{0:*^+#030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+30b is |{0:*>+30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+30o is |{0:*>+30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+30d is |{0:*>+30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+30x is |{0:*>+30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>#30b is |{0:*>#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>#30o is |{0:*>#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>#30d is |{0:*>#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>#30x is |{0:*>#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>030b is |{0:*>030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>030o is |{0:*>030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>030d is |{0:*>030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>030x is |{0:*>030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#30b is |{0:*>+#30b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#30o is |{0:*>+#30o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#30d is |{0:*>+#30d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#30x is |{0:*>+#30x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+030b is |{0:*>+030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+030o is |{0:*>+030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+030d is |{0:*>+030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+030x is |{0:*>+030x}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#030b is |{0:*>+#030b}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#030o is |{0:*>+#030o}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#030d is |{0:*>+#030d}|", test_ints[i]) << endl;
		wcout << format(L"{0} as *>+#030x is |{0:*>+#030x}|", test_ints[i]) << endl;
	}
	return 0;
}

