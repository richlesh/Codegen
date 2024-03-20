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
static wstring const GLOBAL_STRING_CONST = L"Hello, World";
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
	double temperatureInCelsius;
	static int count;

public:
	Temperature(double tempInCelsius) noexcept {
		Temperature::incrCount();
		temperatureInCelsius = tempInCelsius;
	}

	double getCelsius() noexcept {
		return temperatureInCelsius;
	}

	double getFahrenheit() noexcept {
		return temperatureInCelsius * 9.0 / 5.0 + 32.0;
	}

	void setCelsius(double c) noexcept {
		temperatureInCelsius = c;
	}

	void setFahrenheit(double f) noexcept {
		temperatureInCelsius = (f - 32.0) * 5.0 / 9.0;
	}

	static int getCount() noexcept {
		return count;
	}

	static void incrCount() noexcept {
		count = count + 1;
	}
};
int Temperature::count = 0;

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	bool localBool = true;
	int localInt = 0;
	double localDouble = 1.23;
	wstring localString = L"Hello";
	int const constInt32 = 326;
	long const constInt64 = 3261963L;
	double const constDouble = 3.1415926;
	wstring const constString = L"Goodbye";
	vector<bool> boolList = {true, false};
	vector<int> intList = {1, 2, 3};
	vector<int> codepointList = {100, 200, 300};
	vector<wstring> stringList = {L"abc", L"def"};
	unordered_map<wstring, int> intMap = {
		{L"Hello", 326},
		{L"Goodbye", 623}
	};
	const tuple<int, wstring> twoTuple = make_tuple(326, L"Chao");
	const tuple<wstring, double, int> threeTuple = make_tuple(L"Hello", 3.1415, 326);
	wregex const reggie = wregex(L"^.*x$", ECMAScript | icase);
	Color const c = Color::RED;
	shared_ptr<Temperature> const t(new Temperature(0.0));
	wcout << L"Temperature Count: " << Temperature::getCount() << endl;
	const vector<vector<int>> int2dList = {};
	const vector<unordered_map<wstring, Color>> mapList = {};
	const vector<tuple<wstring, int, double>> tupleList = {};
	const unordered_map<wstring, vector<int>> listMap = {};
	const unordered_map<wstring, unordered_map<wstring, double>> mapMap = {};
	const unordered_map<wstring, tuple<wstring, int>> tupleMap = {};
	const tuple<int, vector<int>> listTuple = make_tuple(326, intList);
	const tuple<int, unordered_map<wstring, int>> mapTuple = make_tuple(326, intMap);
	const tuple<int, tuple<int, wstring>> tupleTuple = make_tuple(326, twoTuple);
	const tuple<vector<int>, vector<wstring>, unordered_map<wstring, int>, tuple<wstring, int, double>> fancyTuple = make_tuple(intList, stringList, intMap, make_tuple(L"Goodbye", 1963, 3.1415926));

	wcout << L"localBool: " << localBool << endl;
	localBool = false;
	wcout << L"localBool: " << localBool << endl;
	wcout << L"localInt: " << localInt << endl;
	localInt = 0x7FFFFFFF;
	wcout << L"localInt: " << localInt << endl;
	wcout << L"localDouble: " << localDouble << endl;
	localDouble = 4.56;
	wcout << L"localDouble: " << localDouble << endl;
	wcout << L"localString: " << localString << endl;
	localString = L"Goodbye";
	wcout << L"localString: " << localString << endl;
	localInt = -0x7FFFFFFF;
	wcout << L"localInt: " << localInt << endl;
	localInt = -0x80000000;
	wcout << L"localInt: " << localInt << endl;
	localInt = ~(-0x80000000);
	wcout << L"localInt: " << localInt << endl;
	localInt = -0x1;
	wcout << L"localInt: " << localInt << endl;
	localInt = -0x1;
	wcout << L"localInt: " << localInt << endl;

	localBool = false;
	wcout << L"localBool: " << localBool << endl;
	localDouble = 3.14;
	wcout << L"localDouble: " << localDouble << endl;
	localString = L"Aloha";
	wcout << L"localString: " << localString << endl;
	wcout << L"constInt32: " << constInt32 << endl;
	wcout << L"constInt64: " << constInt64 << endl;
	wcout << L"constDouble: " << constDouble << endl;
	wcout << L"constString: " << constString << endl;

	wcout << L"boolList size: " << boolList.size() << endl;
	Utils::push(boolList, false);
	Utils::push(boolList, true);
	wcout << L"boolList size: " << boolList.size() << endl;
	wcout << L"boolList: " << Utils::to_wstring(boolList) << endl;

	wcout << L"intList size: " << intList.size() << endl;
	Utils::push(intList, 4);
	Utils::push(intList, 5);
	Utils::push(intList, 6);
	wcout << L"intList size: " << intList.size() << endl;
	wcout << L"intList: " << Utils::to_wstring(intList) << endl;

	wcout << L"codepointList size: " << codepointList.size() << endl;
	Utils::push(codepointList, int(L'1'));
	Utils::push(codepointList, int(L'2'));
	Utils::push(codepointList, int(L'3'));
	wcout << L"codepointList size: " << codepointList.size() << endl;
	wcout << L"codepointList: " << Utils::to_wstring(codepointList) << endl;

	wcout << L"stringList size: " << stringList.size() << endl;
	Utils::push(stringList, wstring(L"ghi"));
	wcout << L"stringList size: " << stringList.size() << endl;
	wcout << L"stringList: " << Utils::to_wstring(stringList) << endl;

	wcout << L"intMap size: " << intMap.size() << endl;
	intMap[L"red"] = 1;
	intMap[L"blue"] = 2;
	intMap[L"blue"] = 3;
	wcout << L"intMap size: " << intMap.size() << endl;
	wcout << L"intMap: " << Utils::to_wstring(intMap) << endl;

	wcout << Utils::to_wstring(twoTuple) << endl;
	wcout << Utils::to_wstring(threeTuple) << endl;
	wcout << Utils::to_wstring(listTuple) << endl;
	wcout << Utils::to_wstring(mapTuple) << endl;
	wcout << Utils::to_wstring(tupleTuple) << endl;

	wcout << Utils::to_wstring(fancyTuple) << endl;

	return 0;
}

