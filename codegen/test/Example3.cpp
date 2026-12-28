/******************************************************************************
 * This program tests tuples.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <clocale>
#include <codecvt>
#include <iostream>
#include <string>
#include <tuple>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std;

static const tuple<wstring, wstring> TWO_STRINGS = make_tuple(L"Hello", L"Goodbye");
static const tuple<int, double> TWO_NUMBERS = make_tuple(326, 3.14159267);

tuple<int, int, int> bubba_tuple_func(int x) noexcept {
	const tuple<int, int, int> t = make_tuple(x, x * x, x * x * x);
	return t;
}

int bubba_pass_tuple_func(const tuple<int, int, int> t) noexcept {
	return std::get<0>(t) * std::get<1>(t) * std::get<2>(t);
}

tuple<double, wstring> bubba_pass_tuple_func3(const tuple<wstring, double> t) noexcept {
	const tuple<double, wstring> new_t = make_tuple(std::get<1>(t), std::get<0>(t));
	return new_t;
}

// This is main

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	tuple<wstring, bool, long> threesome = make_tuple(L"Aloha", true, 123456789L);
	tuple<double, wstring, bool, int> foursome = make_tuple(3.14, L"Goodbye", false, 326);

	wcout << L"TwoStrings.first: " << std::get<0>(TWO_STRINGS) << endl;
	wcout << L"TwoStrings.second: " << std::get<1>(TWO_STRINGS) << endl;
	wcout << L"TwoNumbers.first: " << std::get<0>(TWO_NUMBERS) << endl;
	wcout << L"TwoNumbers.second: " << std::get<1>(TWO_NUMBERS) << endl;
	wcout << L"Threesome.first: " << std::get<0>(threesome) << endl;
	wcout << L"Threesome.second: " << std::get<1>(threesome) << endl;
	wcout << L"Threesome.third: " << std::get<2>(threesome) << endl;
	wcout << L"Foursome.first: " << std::get<0>(foursome) << endl;
	wcout << L"Foursome.second: " << std::get<1>(foursome) << endl;
	wcout << L"Foursome.third: " << std::get<2>(foursome) << endl;
	wcout << L"Foursome.fourth: " << std::get<3>(foursome) << endl;
	wcout << L"TwoStrings: " << Utils::to_wstring(TWO_STRINGS) << endl;
	wcout << L"TwoNumbers: " << Utils::to_wstring(TWO_NUMBERS) << endl;
	wcout << L"Threesome: " << Utils::to_wstring(threesome) << endl;
	wcout << L"Foursome: " << Utils::to_wstring(foursome) << endl;

	tuple<int, int, int> bubba1 = bubba_tuple_func(5);
	wcout << L"bubbaTupleFunc(5): " << Utils::to_wstring(bubba1) << endl;
	wcout << L"bubbaPassTupleFunc(): " << bubba_pass_tuple_func(bubba1) << endl;
	tuple<wstring, double> bubba2 = make_tuple(L"PI", 3.14159267);
	tuple<double, wstring> bubba3 = bubba_pass_tuple_func3(bubba2);
	wcout << L"bubbaPassTupleFunc3(): " << Utils::to_wstring(bubba2) << endl;

	int a, b, c;
	tuple<int, int, int> obilisk;
	obilisk = make_tuple(1, 4, 9);
	tie(a, b, c) = obilisk;
	wcout << Utils::simpleMessageFormat(L"{0}, {1}, {2}", a, b, c) << endl;
	int d = 1, e = 2, f = 3;
	tie(d, e, f) = make_tuple(3, 4, 5);
	wcout << Utils::simpleMessageFormat(L"{0}, {1}, {2}", d, e, f) << endl;
	int g = 1, h, i = 3;
	tie(g, h, i) = make_tuple(6, 7, 8);
	wcout << Utils::simpleMessageFormat(L"{0}, {1}, {2}", g, h, i) << endl;
	int j, k = 1, l;
	tie(j, k, l) = make_tuple(9, 10, 11);
	wcout << Utils::simpleMessageFormat(L"{0}, {1}, {2}", j, k, l) << endl;
	return 0;
}

