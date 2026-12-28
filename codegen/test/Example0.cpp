/******************************************************************************
 * This program tests basic language features.
 * 
 * Supply a command line argument of "assertion", "invariant", "precondition"
 * or "postcondition" to test assertions with messages.  Use "assert" to test
 * assertion without message.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <clocale>
#include <cmath>
#include <codecvt>
#include <iostream>
#include <string>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std;

static bool const global_bool_const_k = true;
static unsigned char const global_byte_const_k = 0x7F;
static wchar_t const global_char_const_k = L'a';
static short const global_short_const_k = 32767;
static short const global_int16_const_k = 0x7FFF;
static int const global_int_const_k = 2147483647;
static int const global_int32_const_k = 0x7FFFFFFF;
static long const global_long_const_k = 9223372036854775807L;
static long const global_int64_const_k = 0x7FFFFFFF;
static double const global_double_const_k = 3.141593;
static const wchar_t* const global_string_const_k = L"Hello, World!";
static unsigned char const global_getbyte_t_const_k = 65;
static int const global_codepoint_t_const_k = 65536;

wstring bubba_func(wstring a, wstring b, double c, int d) noexcept {
	return a + b + to_wstring(c) + to_wstring(d);
}

void thrower1() {
	throw invalid_argument(Utils::wchar_to_UTF8(L"Test Throw 1"));
}

void thrower2() {
	throw runtime_error(Utils::wchar_to_UTF8(L"Test Throw 2"));
}

// One line comment
int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	wcout << L"Debug Test" << endl;
	debug(global_bool_const_k, wstring(L"Should see this debug statement."));
	debug(!global_bool_const_k, wstring(L"Should not see this debug statement."));
	debug(true, wstring(L"Should see this debug statement also."));
	debug(true, to_wstring(123) + to_wstring(456) + to_wstring(768) + wstring(L" Concat debug."));

	wcout << L"UseUnicode Test" << endl;
	wcout << L"Unicode" << endl;

	wcout << L"Utils Test" << endl;
	wcout << L"Utils" << endl;

	wcout << L"Language Pragma eq Test" << endl;
	const wchar_t* const SOURCE_LANG = L"Source Language: ";
	wcout << SOURCE_LANG << L"cpp" << endl;

	wcout << L"Language Pragma Regex Test" << endl;
	wcout << SOURCE_LANG << L"cpp or java" << endl;

	wcout << L"UseCmdArgs Integer Test" << endl;
	wcout << L"UseCmdArgs == 1" << endl;

	wcout << L"UseCmdArgs Test" << endl;
	wcout << L"Program: " << Utils::UTF8_to_wstring(argv[0]) << endl;
	wcout << L"ARGC: " << (argc - 1) << endl;

	if (argc >= 2) {
		wcout << L"Command Arg 1: " << Utils::UTF8_to_wstring(argv[1]) << endl;
		assertion(Utils::UTF8_to_wstring(argv[1]) != L"assertion", L"Assertion bummer");
		invariant(Utils::UTF8_to_wstring(argv[1]) != L"invariant", L"Invariant bummer");
		precondition(Utils::UTF8_to_wstring(argv[1]) != L"precondition", L"Precondition bummer");
		postcondition(Utils::UTF8_to_wstring(argv[1]) != L"postcondition", L"Postcondition bummer");
		assertion(Utils::UTF8_to_wstring(argv[1]) != L"assert", "Utils::UTF8_to_wstring(argv[1]) != L\"assert\"");
	}

	if (argc >= 3) {
		wcout << L"Command Arg 2: " << Utils::UTF8_to_wstring(argv[2]) << endl;
	}

	wstring a = L"C-3PO";
	int b = 32;
	double c = 3.1415;
	bool d = true;
	wchar_t e = L'e';

	wcout << global_bool_const_k << endl;
	wcout << global_byte_const_k << endl;
	wcout << global_char_const_k << endl;
	wcout << global_short_const_k << endl;
	wcout << global_int16_const_k << endl;
	wcout << global_int_const_k << endl;
	wcout << global_int32_const_k << endl;
	wcout << global_long_const_k << endl;
	wcout << global_int64_const_k << endl;
	wcout << global_double_const_k << endl;
	wcout << global_string_const_k << endl;
	wcout << global_getbyte_t_const_k << endl;
	wcout << global_codepoint_t_const_k << endl;

	wcout << a << endl;
	wcout << b << endl;
	wcout << c << endl;
	wcout << d << endl;
	wcout << e << endl;

	a = L"Goodbye";
	b = 128;
	c = 1.23;
	d = false;
	e = L'f';

	wcout << a << endl;
	wcout << b << endl;
	wcout << c << endl;
	wcout << d << endl;
	wcout << e << endl;

	wcout << L"Hello, world " << a;
	wcout << L'-';
	wcout << b << endl;
	b = 326;
	wcout << L"Hello, world " << a << L'-' << b << endl;
	wcout << L"Hello, \x52\u00ed\u00E7\u0125 \u263A😎 \U0001F648\U0001F649\U0001F64a" << endl;
	wcout << L'"' << L'\t' << L'\'' << L'\n';
	wcout << L"'\t\"\t$fred[$x]\t@barney\t$wilma{$x}\t%betty\n";

	int const FOUR = 4;
	b = 2 + Utils::ipow(b, 3) * FOUR;
	wcout << b << endl;
	assertion(b == 138583906, "b == 138583906");
	wcout << Utils::lpow(2L, 50) << endl;
	assertion(Utils::lpow(2L, 50) == 1125899906842624L, "Utils::lpow(2L, 50) == 1125899906842624L");
	c = pow((2.0 / 5.0), 4.0);
	wcout << int(c * 10000.0) << endl;
	assertion(int(c * 10000.0) == 256, "int(c * 10000.0) == 256");
	d = a == L"C-3PO" ? false : true;
	assertion(d, "d");
	a = a + wstring(L" R2-D2 ") + to_wstring(42);
	wcout << a << endl;
	assertion(a == L"Goodbye R2-D2 42", "a == L\"Goodbye R2-D2 42\"");
	d = a == L"R2-D2" ? true : false;
	assertion(!d, "!d");
	d = !d;
	assertion(d, "d");
	wcout << L"b: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	b = ~b;
	wcout << L"~b: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -138583907, "b == -138583907");
	b = ~b;
	wcout << L"~~b: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 138583906, "b == 138583906");
	b = -b;
	c = -c;
	assertion(int(c * 10000.0) == -256, "int(c * 10000.0) == -256");
	assertion(!(b > 16), "!(b > 16)");
	assertion(b < 16, "b < 16");
	assertion(!(b >= 16), "!(b >= 16)");
	assertion(b <= 16, "b <= 16");
	assertion(!(b == 16), "!(b == 16)");
	assertion(b != 16, "b != 16");
	assertion(!(a > L"abc"), "!(a > L\"abc\")");
	assertion(a < L"abc", "a < L\"abc\"");
	assertion(!(a >= L"abc"), "!(a >= L\"abc\")");
	assertion(a <= L"abc", "a <= L\"abc\"");
	assertion(!(a == L"abc"), "!(a == L\"abc\")");
	assertion((a != L"abc"), "(a != L\"abc\")");
	assertion(e < L'g', "e < L'g'");
	assertion(L'h' > e, "L'h' > e");
	assertion(e == L'f', "e == L'f'");

	wcout << L"Test Hex Constants" << endl;
	b = 0x12345678;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 305419896, "b == 305419896");
	b = -(0x12345678);
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -305419896, "b == -305419896");
	b = -0x1234568;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -19088744, "b == -19088744");
	b = -(-0x1234568);
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 19088744, "b == 19088744");
	b = 0xFFFFFFF;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 268435455, "b == 268435455");
	b = -(0xFFFFFFF);
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -268435455, "b == -268435455");
	b = -0x80000000;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -2147483648, "b == -2147483648");
	b = -0x1;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -1, "b == -1");
	b = -(-0x1);
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 1, "b == 1");

	wcout << L"Test Bit Shift Operators" << endl;
	int const INITIAL = 0x12345678;
	b = INITIAL;
	wcout << L"Initial: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	b = b << 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 591751040, "b == 591751040");
	b = INITIAL;
	b = b >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 19088743, "b == 19088743");
	b = INITIAL;
	b = (unsigned int)(b) >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 19088743, "b == 19088743");

	b = -INITIAL;
	wcout << L"Initial: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	b = b << 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -591751040, "b == -591751040");
	b = -INITIAL;
	b = b >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -19088744, "b == -19088744");
	b = -INITIAL;
	b = (unsigned int)(b) >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 249346712, "b == 249346712");

	b = 0xA123456;
	wcout << L"Initial: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	b = b << 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -1591524000, "b == -1591524000");
	b = 0xA123456;
	b = b >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 10560325, "b == 10560325");
	b = 0xA123456;
	b = (unsigned int)(b) >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 10560325, "b == 10560325");

	wcout << L"Test Bit Shift Assignment Operators" << endl;
	b = INITIAL;
	wcout << L"Initial: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	b <<= 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 0x23456780, "b == 0x23456780");
	b = INITIAL;
	b >>= 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 0x1234567, "b == 0x1234567");
	b = INITIAL;
	b = (unsigned int)(b) >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 0x1234567, "b == 0x1234567");

	b = -INITIAL;
	wcout << L"Initial: " << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	b <<= 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -0x23456780, "b == -0x23456780");
	b = -INITIAL;
	b >>= 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -19088744, "b == -19088744");
	b = -INITIAL;
	b = (unsigned int)(b) >> 4;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 0xEDCBA98, "b == 0xEDCBA98");

	wcout << L"Bitwise AND" << endl;
	b = INITIAL;
	b = b & -0x5555AAAB;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 35673168, "b == 35673168");
	wcout << L"Bitwise OR" << endl;
	b = INITIAL;
	b = b | -0x5555AAAB;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -0x4541A883, "b == -0x4541A883");
	wcout << L"Bitwise XOR" << endl;
	b = INITIAL;
	b = b ^ -0x5555AAAB;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == -0x4761FCD3, "b == -0x4761FCD3");
	b = -1431677611 ^ -0x5555AAAB;
	wcout << b << L" = 0x" << Utils::toHex<wchar_t>(b) << endl;
	assertion(b == 0, "b == 0");

	wcout << L"Arithmetic and Logic Test" << endl;
	b = 16846864;
	wcout << L"b: " << b << endl;
	wcout << L"c: " << c << endl;
	wcout << L"d: " << d << endl;
	d = c > 3.0 && b > 16;
	wcout << d << endl;
	assertion(!d, "!d");
	d = c > 3.0 || b > 16;
	wcout << d << endl;
	assertion(d, "d");
	wcout << 3.0 + int(7.0 / 5.0) << endl;
	assertion(3.0 + int(7.0 / 5.0) == 4.0, "3.0 + int(7.0 / 5.0) == 4.0");
	wcout << 3.0 + b / 5 << endl;
	assertion(3.0 + b / 5 == 3369375.0, "3.0 + b / 5 == 3369375.0");
	wcout << 2 / double(5) << endl;
	assertion(2 / double(5) == 0.4, "2 / double(5) == 0.4");
	wcout << b / double(32) << endl;
	assertion(b / double(32) == 526464.5, "b / double(32) == 526464.5");
	wcout << int(c / 0.0001) << endl;
	assertion(int(c / 0.0001) == -256, "int(c / 0.0001) == -256");
	wcout << int(1.0 / c * 10000.0 - 0.5) << endl;
	assertion(int(1.0 / c * 10000.0 - 0.5) == -390625, "int(1.0 / c * 10000.0 - 0.5) == -390625");

	wcout << L"If Statement Test" << endl;
	b = 42;
	int result;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	wcout << result << endl;
	assertion(result == 1, "result == 1");

	b = 5;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	wcout << result << endl;
	assertion(result == 2, "result == 2");

	b = -5;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	wcout << result << endl;
	assertion(result == 3, "result == 3");

	b = -15;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	wcout << result << endl;
	assertion(result == 4, "result == 4");

	result = 0;
	c = 0.0;
	d = false;
	if (c >= 0.0) {
		result = 1;
		if (d) {
			++result;
		}
	} else {
		result = -1;
	}
	wcout << result << endl;
	assertion(result == 1, "result == 1");

	result = 0;
	c = 0.0;
	d = true;
	if (c >= 0.0) {
		result = 1;
		if (d) {
			++result;
		}
	} else {
		result = -1;
	}
	wcout << result << endl;
	assertion(result == 2, "result == 2");

	result = 0;
	c = -1.0;
	d = false;
	if (c >= 0.0) {
		result = 1;
		if (d) {
			++result;
		}
	} else {
		result = -1;
	}
	wcout << result << endl;
	assertion(result == -1, "result == -1");

	wcout << L"While Statement Test" << endl;
	b = 0;
	while (b < 10) {
		wcout << b << endl;
		if (b % 2 == 1) {
			wcout << L"odd" << endl;
		}
		++b;
	}
	assertion(b == 10, "b == 10");

	do {
		wcout << b << endl;
		--b;
	} while (b > 0);
	assertion(b == 0, "b == 0");

	wcout << L"For Statement Test" << endl;
	int last_value = 0;
	for (b = 1; b <= 5; ++b) {
		wcout << b << endl;
		last_value = b;
	}
	assertion(last_value == 5, "last_value == 5");

	last_value = 0;
	for (b = 1; b < 5; ++b) {
		wcout << b << endl;
		last_value = b;
	}
	assertion(last_value == 4, "last_value == 4");

	for (int i = 5; i >= 1; --i) {
		wcout << i << endl;
		last_value = i;
	}
	assertion(last_value == 1, "last_value == 1");

	for (int i = 5; i > 1; --i) {
		wcout << i << endl;
		last_value = i;
	}
	assertion(last_value == 2, "last_value == 2");

	for (auto i = 1; i <= 5; i += 2) {
		wcout << i << endl;
		last_value = i;
	}
	assertion(last_value == 5, "last_value == 5");

	for (auto i = 1; i < 9; i += 2) {
		wcout << i << endl;
		last_value = i;
	}
	assertion(last_value == 7, "last_value == 7");

	double last_double = 0.0;
	for (c = 1.0; c < 5.0; ++c) {
		wcout << c << endl;
		last_double = c;
	}
	assertion(last_double == 4.0, "last_double == 4.0");

	for (c = 1.0; c < 7.0; c += 2.0) {
		wcout << c << endl;
		last_double = c;
	}
	assertion(last_double == 5.0, "last_double == 5.0");

	for (double x = 5.0; x > 2.0; x -= 1.0) {
		wcout << x << endl;
		last_double = x;
	}
	assertion(last_double == 3.0, "last_double == 3.0");

	for (auto x = 5.0; x > 0.0; x -= 2.0) {
		wcout << x << endl;
		last_double = x;
	}
	assertion(last_double == 1.0, "last_double == 1.0");

	wcout << L"Old-Style For Statement Test" << endl;
	for (int b3 = 0; b3 < 10; ++b3) {
		if (b3 % 2 != 1) {
			wcout << b3 << endl;
			last_value = b3;
		}
	}
	assertion(last_value == 8, "last_value == 8");

	for (auto i = 0; i < 7; i += 2) {
		if (i == 3) {
			break;
		}
		if (i == 4) {
			break;
		}
		wcout << i << endl;
		last_value = i;
	}
	assertion(last_value == 2, "last_value == 2");

	wcout << L"ForEach Statement Test" << endl;
	wstring loop_str = L"Hello";
	wchar_t last_char = L' ';
	for (auto ch : loop_str) {
		wcout << ch << endl;
		last_char = ch;
	}
	wcout << L"lastChar: ";
	wcout << last_char << endl;
	assertion(last_char == L'o', "last_char == L'o'");

	loop_str = L"Hello, wørld! 🥰🇺🇸";
	for (auto ch : loop_str) {
		wcout << ch << endl;
	}

	for (auto ch : loop_str) {
		wcout << ch << endl;
	}

	wcout << L"Test Result: Hello, \x52\u00ed\u00E7\u01253.141593326" << endl;
	a = L"Hello, ";
	wcout << bubba_func(a, L"\x52\u00ed\u00E7\u0125", global_double_const_k, 326) << endl;

	wcout << L"Test Result: Same as above but one letter per row." << endl;
	loop_str = bubba_func(a, L"\x52\u00ed\u00E7\u0125", global_double_const_k, 326);
	for (auto ch : loop_str) {
		wcout << ch << endl;
	}

	wcout << L"Test Result: Alphabet one letter per row." << endl;
	for (auto ch : L"abcdefghijklmnopqrstuvwxyz") {
		if (ch == '\0') {
			break;
		}
		wcout << ch << endl;
	}

	wcout << L"Switch Statement Test" << endl;
	int f;
	f = 1;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 1, "result == 1");

	f = 2;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 2, "result == 2");

	f = 3;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 2, "result == 2");

	f = 4;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 4, "result == 4");

	f = 5;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 4, "result == 4");

	f = 6;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 4, "result == 4");

	f = 7;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 0, "result == 0");

	wchar_t ch = L'b';
	switch (ch) {
		case L'a':
			result = 1;
			break;
		case L'b':
		case L'c':
			result = 2;
			break;
		case L'd':
		case L'e':
		case L'f':
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 2, "result == 2");

	ch = L'f';
	switch (ch) {
		case L'a':
			result = 1;
			break;
		case L'b':
		case L'c':
			result = 2;
			break;
		case L'd':
		case L'e':
		case L'f':
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	wcout << result << endl;
	assertion(result == 4, "result == 4");

	wstring const s = L"bubba";
	if (s == L"not bubba") {
		result = 1;
	} else if (s == L"mamma" || s == L"daddy") {
		result = 2;
	} else if (s == L"bro" || s == L"sis" || s == L"bubba") {
		result = 3;
	} else {
		result = 0;
	}
	wcout << result << endl;
	assertion(result == 3, "result == 3");

	wcout << L"Passthrough Statement Test" << endl;
	cout << "Passthrough code" << endl;

	wcout << L"Exec Expression Test" << endl;
	wstring exec_value = Utils::UTF8_to_wstring(Utils::exec("date -u"));
	wcout << L"Date: " << exec_value << endl;
	exec_value = Utils::UTF8_to_wstring(Utils::exec("pwd"));
	wcout << L"pwd: " << exec_value << endl;
	exec_value = Utils::UTF8_to_wstring(Utils::exec("./test.sh"));
	wcout << L"Script: " << exec_value << endl;

	try {
		wcout << L"Try 1" << endl;
		thrower1();
	} catch (invalid_argument ex1) {
		wcout << L"Caught " << Utils::exceptionMessage<wchar_t>(ex1) << endl;
	} catch (...) {
		wcout << L"Catch..." << endl;
	}
	wcout << L"End Try 1" << endl;

	try {
		wcout << L"Try 2" << endl;
		thrower2();
	} catch (runtime_error ex3) {
		wcout << L"Caught " << Utils::exceptionMessage<wchar_t>(ex3) << endl;
	} catch (...) {
		wcout << L"Catch..." << endl;
	}
	wcout << L"End Try 2" << endl;

	try {
		wcout << L"Try 3" << endl;
		thrower2();
	} catch (runtime_error ex5) {
		wcout << L"Caught " << Utils::exceptionMessage<wchar_t>(ex5) << endl;
	} catch (...) {
		wcout << L"Catch..." << endl;
	}
	// C++ doesn't support true finally blocks
	{
		wcout << L"This is not universally supported." << endl;
	}
	wcout << L"End Try 3" << endl;

	return 0;
}

