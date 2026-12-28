/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <clocale>
#include <codecvt>
#include <iostream>
#include <map>
#include <memory>
#include <regex>
#include <string>
#include <tuple>
#include <unordered_map>
#include <vector>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std::regex_constants;
using namespace std;

static bool GLOBAL_BOOL;
static unsigned char GLOBAL_BYTE;
static short GLOBAL_SHORT;
static short GLOBAL_INT16;
static int GLOBAL_INT;
static int GLOBAL_INT32;
static long GLOBAL_LONG;
static long GLOBAL_INT64;
static unsigned char GLOBAL_GET_BYTE;
static int GLOBAL_CODEPOINT;
static bool const GLOBAL_BOOL_CONST = false;
static unsigned char const GLOBAL_BYTE_CONST = 0x7F;
static wchar_t const GLOBAL_CHAR_CONST = L'a';
static short const GLOBAL_SHORT_CONST = 32767;
static short const GLOBAL_INT16_CONST = 0x7FFF;
static int const GLOBAL_INT_CONST = 2147483647;
static int const GLOBAL_INT32_CONST = 0x7FFFFFFF;
static long const GLOBAL_LONG_CONST = 9223372036854775807L;
static long const GLOBAL_INT64_CONST = 0x7FFFFFFF;
static double const GLOBAL_DOUBLE_CONST = 3.141593;
static const wchar_t* const GLOBAL_STRING_CONST = L"Hello, World";
static unsigned char const GLOBAL_GET_BYTE_CONST = 65;
static int const GLOBAL_CODEPOINT_CONST = 65;

enum class Color {
	RED,
	GREEN,
	BLUE
};
wstring to_wstring(Color e ) {
	static const map<int, wstring> m = {
		{0, L"RED"},
		{1, L"GREEN"},
		{2, L"BLUE"}
	};
	return m.at(static_cast<int>(e));
}
wostream &operator<<(wostream& os, Color e ) {
	return os << to_wstring(e);
}

enum class Days {
	MON = 1,
	TUE = 2,
	WED = 3
};
wstring to_wstring(Days e ) {
	static const map<int, wstring> m = {
		{1, L"MON"},
		{2, L"TUE"},
		{3, L"WED"}
	};
	return m.at(static_cast<int>(e));
}
wostream &operator<<(wostream& os, Days e ) {
	return os << to_wstring(e);
}

class Temperature {
private:
	double temperature_in_celsius;
	static int count;

public:
	Temperature(double temp_in_celsius) noexcept {
		Temperature::incr_count();
		temperature_in_celsius = temp_in_celsius;
	}

	double get_celsius() noexcept {
		return temperature_in_celsius;
	}

	double get_fahrenheit() noexcept {
		return temperature_in_celsius * 9.0 / 5.0 + 32.0;
	}

	void set_celsius(double c) noexcept {
		temperature_in_celsius = c;
	}

	void set_fahrenheit(double f) noexcept {
		temperature_in_celsius = (f - 32.0) * 5.0 / 9.0;
	}

	static int get_count() noexcept {
		return count;
	}

	static void incr_count() noexcept {
		count = count + 1;
	}

	wstring to_string() noexcept {
		wstring const s = L"Temperature(" + to_wstring(temperature_in_celsius) + wstring(L")");
		return s;
	}
};
int Temperature::count = 0;

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	bool local_bool = true;
	int local_int = 0;
	double local_double = 1.23;
	wstring local_string = L"Hello";
	int const const_int32 = 326;
	long const const_int64 = 3261963L;
	double const const_double = 3.1415926;
	const wchar_t* const const_string = L"Goodbye";
	vector<bool> bool_list = {true, false};
	vector<int> int_list = {1, 2, 3};
	vector<int> codepoint_list = {100, 200, 300};
	vector<wstring> string_list = {L"abc", L"def"};
	unordered_map<wstring, int> int_map = {
		{L"Hello", 326},
		{L"Goodbye", 623}
	};
	const tuple<int, wstring> two_tuple = make_tuple(326, L"Chao");
	const tuple<wstring, double, int> three_tuple = make_tuple(L"Hello", 3.1415, 326);
	wregex const REGGIE = wregex(L"^.*x$", ECMAScript | icase);
	Color const c = Color::RED;
	shared_ptr<Temperature> t(new Temperature(0.0));
	wcout << L"Temperature Count: " << Temperature::get_count() << endl;
	const vector<vector<int>> int_2d_list = {};
	const vector<unordered_map<wstring, Color>> map_list = {};
	const vector<tuple<wstring, int, double>> tuple_list = {};
	const unordered_map<wstring, vector<int>> list_map = {};
	const unordered_map<wstring, unordered_map<wstring, double>> map_map = {};
	const unordered_map<wstring, tuple<wstring, int>> tuple_map = {};
	const tuple<int, vector<int>> list_tuple = make_tuple(326, int_list);
	const tuple<int, unordered_map<wstring, int>> map_tuple = make_tuple(326, int_map);
	const tuple<int, tuple<int, wstring>> tuple_tuple = make_tuple(326, two_tuple);
	const tuple<vector<int>, vector<wstring>, unordered_map<wstring, int>, tuple<wstring, int, double>> fancy_tuple = make_tuple(int_list, string_list, int_map, make_tuple(L"Goodbye", 1963, 3.1415926));

	wcout << L"localBool: " << local_bool << endl;
	local_bool = false;
	wcout << L"localBool: " << local_bool << endl;
	wcout << L"localInt: " << local_int << endl;
	local_int = 0x7FFFFFFF;
	wcout << L"localInt: " << local_int << endl;
	wcout << L"localDouble: " << local_double << endl;
	local_double = 4.56;
	wcout << L"localDouble: " << local_double << endl;
	wcout << L"localString: " << local_string << endl;
	local_string = L"Goodbye";
	wcout << L"localString: " << local_string << endl;
	local_int = -0x7FFFFFFF;
	wcout << L"localInt: " << local_int << endl;
	local_int = -0x80000000;
	wcout << L"localInt: " << local_int << endl;
	local_int = ~(-0x80000000);
	wcout << L"localInt: " << local_int << endl;
	local_int = -0x1;
	wcout << L"localInt: " << local_int << endl;
	local_int = -0x1;
	wcout << L"localInt: " << local_int << endl;

	local_bool = false;
	wcout << L"localBool: " << local_bool << endl;
	local_double = 3.14;
	wcout << L"localDouble: " << local_double << endl;
	local_string = L"Aloha";
	wcout << L"localString: " << local_string << endl;
	wcout << L"constInt32: " << const_int32 << endl;
	wcout << L"constInt64: " << const_int64 << endl;
	wcout << L"constDouble: " << const_double << endl;
	wcout << L"constString: " << const_string << endl;
	wcout << L"c: " << to_wstring(c) << endl;
	wcout << L"reggie: " << "regex" << endl;
	wcout << L"t: " << t->to_string() << endl;

	wcout << L"boolList size: " << bool_list.size() << endl;
	Utils::push(bool_list, false);
	Utils::push(bool_list, true);
	wcout << L"boolList size: " << bool_list.size() << endl;
	wcout << L"boolList: " << Utils::to_wstring(bool_list) << endl;

	wcout << L"intList size: " << int_list.size() << endl;
	Utils::push(int_list, 4);
	Utils::push(int_list, 5);
	Utils::push(int_list, 6);
	wcout << L"intList size: " << int_list.size() << endl;
	wcout << L"intList: " << Utils::to_wstring(int_list) << endl;

	wcout << L"codepointList size: " << codepoint_list.size() << endl;
	Utils::push(codepoint_list, int(L'1'));
	Utils::push(codepoint_list, int(L'2'));
	Utils::push(codepoint_list, int(L'3'));
	wcout << L"codepointList size: " << codepoint_list.size() << endl;
	wcout << L"codepointList: " << Utils::to_wstring(codepoint_list) << endl;

	wcout << L"stringList size: " << string_list.size() << endl;
	Utils::push(string_list, wstring(L"ghi"));
	wcout << L"stringList size: " << string_list.size() << endl;
	wcout << L"stringList: " << Utils::to_wstring(string_list) << endl;

	wcout << L"intMap size: " << int_map.size() << endl;
	int_map[L"red"] = 1;
	int_map[L"blue"] = 2;
	int_map[L"blue"] = 3;
	wcout << L"intMap size: " << int_map.size() << endl;
	wcout << L"intMap: " << Utils::to_wstring(int_map) << endl;

	wcout << Utils::to_wstring(two_tuple) << endl;
	wcout << Utils::to_wstring(three_tuple) << endl;
	wcout << Utils::to_wstring(list_tuple) << endl;
	wcout << Utils::to_wstring(map_tuple) << endl;
	wcout << Utils::to_wstring(tuple_tuple) << endl;
	wcout << Utils::to_wstring(fancy_tuple) << endl;

	wcout << Utils::to_wstring(int_2d_list) << endl;
	wcout << Utils::to_wstring(map_list) << endl;
	wcout << Utils::to_wstring(tuple_list) << endl;
	wcout << Utils::to_wstring(list_map) << endl;
	wcout << Utils::to_wstring(map_map) << endl;
	wcout << Utils::to_wstring(tuple_map) << endl;

	return 0;
}

