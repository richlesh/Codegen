/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#include "Utils.hpp"
#include <clocale>
#include <codecvt>
#include <iostream>
#include <memory>
#include <regex>
#include <string>
#include <tuple>
#include <unordered_map>
#include <vector>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace std::regex_constants;
using namespace std;

static bool GLOBAL_BOOL;
static unsigned char GLOBAL_BYTE;
static wchar_t GLOBAL_CHAR;
static short GLOBAL_SHORT;
static short GLOBAL_INT16;
static int GLOBAL_INT;
static int GLOBAL_INT32;
static long GLOBAL_LONG;
static long GLOBAL_INT64;
static double GLOBAL_DOUBLE;
static wstring GLOBAL_STRING;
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

enum class Days {
	MON = 1,
	TUE = 2,
	WED = 3
};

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
	int localInt;
	double localDouble = 1.23;
	wstring localString = L"Hello";
	exception localException;
	int const constInt32 = 326;
	long const constInt64 = 3261963L;
	double const constDouble = 3.1415926;
	wstring const constString = L"Goodbye";
	vector<bool> boolList = {};
	vector<int> intList = {};
	vector<int> codepointList = {};
	vector<exception> exceptionList = {};
	unordered_map<wstring, int> intMap = {};
	unordered_map<wstring, exception> exceptionMap = {};
	tuple<int, wstring> twoTuple;
	tuple<wstring, double, exception> threeTuple;
	wregex reggie(L"^.*x$", ECMAScript | icase);
	Color c = Color::RED;
	shared_ptr<Temperature> t(new Temperature(0.0));
	wcout << L"Temperature Count: " << Temperature::getCount() << endl;
	vector<vector<int>> int2dList = {};
	vector<unordered_map<wstring, Color>> mapList = {};
	vector<tuple<wstring, int, double>> tupleList = {};
	unordered_map<wstring, vector<int>> listMap = {};
	unordered_map<wstring, unordered_map<wstring, double>> mapMap = {};
	unordered_map<wstring, tuple<wstring, int>> tupleMap = {};
	tuple<vector<int>, unordered_map<wstring, shared_ptr<Temperature>>, tuple<wstring, int, double>> fancyTuple;

	localInt = 0x7FFFFFFF;
	wcout << L"localInt: " << localInt << endl;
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
	wcout << L"boolList: " << boolList.size() << endl;
	wcout << L"intList: " << intList.size() << endl;
	wcout << L"codepointList: " << codepointList.size() << endl;
	wcout << L"exceptionList: " << exceptionList.size() << endl;
	wcout << L"intMap: " << intMap.size() << endl;
	wcout << L"exceptionMap: " << exceptionMap.size() << endl;
	return 0;
}

