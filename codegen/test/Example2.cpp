/******************************************************************************
 * This program tests maps.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <clocale>
#include <codecvt>
#include <iostream>
#include <string>
#include <unordered_map>
#include <vector>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std;

static const unordered_map<wstring, wstring> GLOBAL_STRING_MAP = {
	{L"first", L"ABC"},
	{L"second", L"DEF"},
	{L"third", L"GHI"}
};
static const unordered_map<int, wstring> CONST_GLOBAL_INT32_MAP = {
	{1, L"first"},
	{2, L"second"},
	{3, L"third"}
};
static const unordered_map<wstring, bool> GLOBAL_BOOL_MAP = {
	{L"true", true},
	{L"false", false}
};
static const unordered_map<wstring, long> CONST_GLOBAL_INT64_MAP = {
	{L"small", 1111L},
	{L"medium", 22222222L},
	{L"large", 333333333333L}
};
static const unordered_map<wstring, double> CONST_GLOBAL_DOUBLE_MAP = {
	{L"pi", 3.1415926535},
	{L"e", 2.7182818284},
	{L"root2", 1.4142135623},
	{L"phi", 1.6180339887},
	{L"ln2", 0.6931471805}
};

unordered_map<int, wstring> bubba_map_func(int x) noexcept {
	unordered_map<int, wstring> map = {};
	wstring s = L"X";
	for (int i = 1; i <= x; ++i) {
		map[i] = s;
		s += L"X";
	}
	return map;
}

unsigned int bubba_pass_map_func(const unordered_map<wstring, double> map) noexcept {
	return map.size();
}

void bubba_pass_map_func2(unordered_map<wstring, double> map) noexcept {
	const vector<wstring> keys = Utils::keys(map);
	for (wstring s : keys) {
		double const y = map.at(s) * 2.0;
		map[s] = y;
	}
}

unordered_map<wstring, double> bubba_pass_map_func3(const unordered_map<wstring, double> map) noexcept {
	unordered_map<wstring, double> new_map = {};
	const vector<wstring> keys = Utils::keys(map);
	for (wstring s : keys) {
		double const y = map.at(s) * 3.0;
		new_map[s] = y;
	}
	return new_map;
}

// This is main

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	const unordered_map<int, wstring> int_map = {};
	unordered_map<wstring, double> double_map = {
		{L"threepointone", 3.1},
		{L"threepointtwo", 3.2},
		{L"threepointthree", 3.3}
	};
	const unordered_map<wstring, long> const_int64_map = {
		{L"ten", 10L},
		{L"twenty", 20L},
		{L"thirty", 30L}
	};
	const unordered_map<int, wstring> int32_map = {
		{10, L"ten"},
		{9, L"nine"},
		{8, L"eight"}
	};
	const unordered_map<wstring, int> int16_map = {
		{L"one", 1},
		{L"two", 2},
		{L"three", 3}
	};

	vector<wstring> keys = Utils::keys(GLOBAL_STRING_MAP);
	wcout << L"globalStringMap size: " << keys.size() << endl;
	wcout << L"globalStringMap keys: " << Utils::to_wstring(keys) << endl;
	for (auto x : Utils::keys(GLOBAL_STRING_MAP)) {
		wcout << x << L" => " << GLOBAL_STRING_MAP.at(x) << endl;
	}
	wcout << endl;

	vector<int> keys2 = Utils::keys(CONST_GLOBAL_INT32_MAP);
	wcout << L"constGlobalInt32Map size: " << CONST_GLOBAL_INT32_MAP.size() << endl;
	wcout << L"constGlobalInt32Map key size: " << keys2.size() << endl;
	wcout << L"constGlobalInt32Map keys: " << Utils::to_wstring(keys2) << endl;
	for (auto x : Utils::keys(CONST_GLOBAL_INT32_MAP)) {
		wcout << x << L" => " << CONST_GLOBAL_INT32_MAP.at(x) << endl;
	}
	wcout << endl;

	wcout << L"globalBoolMap size: " << GLOBAL_BOOL_MAP.size() << endl;
	for (auto x : Utils::keys(GLOBAL_BOOL_MAP)) {
		wcout << x << L" => " << GLOBAL_BOOL_MAP.at(x) << endl;
	}
	wcout << endl;

	wcout << L"constGlobalInt64Map size: " << CONST_GLOBAL_INT64_MAP.size() << endl;
	for (auto x : Utils::keys(CONST_GLOBAL_INT64_MAP)) {
		wcout << x << L" => " << CONST_GLOBAL_INT64_MAP.at(x) << endl;
	}
	wcout << endl;

	wcout << L"constGlobalDoubleMap size: " << CONST_GLOBAL_DOUBLE_MAP.size() << endl;
	for (auto x : Utils::keys(CONST_GLOBAL_DOUBLE_MAP)) {
		wcout << x << L" => " << CONST_GLOBAL_DOUBLE_MAP.at(x) << endl;
	}
	wcout << endl;

	wcout << L"intMap size: " << int_map.size() << endl;
	wcout << Utils::to_wstring(int_map) << endl;

	wcout << L"doubleMap size: " << double_map.size() << endl;
	wcout << Utils::to_wstring(double_map) << endl;

	wcout << L"constInt64Map size: " << const_int64_map.size() << endl;
	wcout << Utils::to_wstring(const_int64_map) << endl;

	wcout << L"int32Map size: " << int32_map.size() << endl;
	wcout << Utils::to_wstring(int32_map) << endl;

	wcout << L"int16Map size: " << int16_map.size() << endl;
	wcout << Utils::to_wstring(int16_map) << endl;

	unordered_map<wstring, double> double_map2 = double_map;
	wcout << L"doubleMap2 size: " << double_map2.size() << endl;
	wcout << Utils::to_wstring(double_map2) << endl;

	wcout << L"Double everything: ";
	keys = Utils::keys(double_map2);
	for (auto x : keys) {
		double y = double_map2.at(x) * 2.0;
		double_map2[x] = y;
	}
	wcout << Utils::to_wstring(double_map2) << endl;
	wcout << L"Original: " << Utils::to_wstring(double_map) << endl;
	wcout << endl;

	wcout << L"Before isEmpty: " << double_map2.empty() << endl;
	double_map2.clear();
	wcout << L"After isEmpty: " << double_map2.empty() << endl;

	wcout << L"bubbaMapFunc(5)" << endl;
	unordered_map<int, wstring> bubba_map = bubba_map_func(5);
	wcout << Utils::to_wstring(bubba_map) << endl;

	wcout << L"bubbaPassMapFunc" << endl;
	double_map = CONST_GLOBAL_DOUBLE_MAP;
	wcout << bubba_pass_map_func(double_map) << endl;

	wcout << L"bubbaPassMapFunc2" << endl;
	double_map = CONST_GLOBAL_DOUBLE_MAP;
	bubba_pass_map_func2(double_map);
	unsigned int size = double_map.size();
	wcout << Utils::to_wstring(double_map) << endl;
	size = double_map2.size();
	wcout << Utils::to_wstring(double_map2) << endl;

	wcout << L"bubbaPassMapFunc3" << endl;
	double_map = CONST_GLOBAL_DOUBLE_MAP;
	double_map2 = bubba_pass_map_func3(double_map);
	size = double_map.size();
	wcout << L"doubleMap size: " << size << endl;
	wcout << Utils::to_wstring(double_map) << endl;
	size = double_map2.size();
	wcout << L"doubleMap2 size: " << size << endl;
	wcout << Utils::to_wstring(double_map2) << endl;

	wcout << L"Remove pi" << endl;
	double_map2.erase(L"pi");
	wcout << Utils::to_wstring(double_map2) << endl;
	wcout << L"Remove e" << endl;
	double_map2.erase(L"e");
	wcout << Utils::to_wstring(double_map2) << endl;
	wcout << L"Remove bubba" << endl;
	double_map2.erase(L"bubba");
	wcout << Utils::to_wstring(double_map2) << endl;

	keys = Utils::keys(double_map2);
	wcout << Utils::to_wstring(keys) << endl;
	keys = Utils::sort(Utils::keys(double_map2));
	wcout << Utils::to_wstring(keys) << endl;
	return 0;
}

