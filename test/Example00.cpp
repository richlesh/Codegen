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

static bool globalBool;
static unsigned char globalByte;
static wchar_t globalChar;
static short globalShort;
static short globalInt16;
static int globalInt;
static int globalInt32;
static long globalLong;
static long globalInt64;
static double globalDouble;
static wstring globalString;
static unsigned char globalGetByte_T;
static int globalCodePoint_T;
static bool const globalBoolConst = false;
static unsigned char const globalByteConst = 0x7F;
static wchar_t const globalCharConst = L'a';
static short const globalShortConst = 32767;
static short const globalInt16Const = 0x7FFF;
static int const globalIntConst = 2147483647;
static int const globalInt32Const = 0x7FFFFFFF;
static long const globalLongConst = 9223372036854775807L;
static long const globalInt64Const = 0x7FFFFFFF;
static double const globalDoubleConst = 3.141593;
static wstring const globalStringConst = L"Hello, World";
static unsigned char const globalGetByte_TConst = 65;
static int const globalCodePoint_TConst = 65;

enum class Color {
	red,
	green,
	blue
};

class Temperature {
private:
	double temperatureInCelsius = 0.0;

public:
	Temperature(double tempInCelsius) noexcept {
		temperatureInCelsius = tempInCelsius;
	}
};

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
	Color c = Color::red;
	shared_ptr<Temperature> t(new Temperature(0.));
	vector<vector<int>> int2DList = {};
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

	wcout << L"localBool: " << localBool << endl;
	wcout << L"localDouble: " << localDouble << endl;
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

