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

static const unordered_map<wstring, wstring> globalStringMap = {
	{L"first", L"ABC"},
	{L"second", L"DEF"},
	{L"third", L"GHI"}
};
static const unordered_map<int, wstring> constGlobalInt32Map = {
	{1, L"first"},
	{2, L"second"},
	{3, L"third"}
};
static const unordered_map<wstring, bool> globalBoolMap = {
	{L"true", true},
	{L"false", false}
};
static const unordered_map<wstring, long> constGlobalInt64Map = {
	{L"small", 1111L},
	{L"medium", 22222222L},
	{L"large", 333333333333L}
};
static const unordered_map<wstring, double> constGlobalDoubleMap = {
	{L"pi", 3.1415926535},
	{L"e", 2.7182818284},
	{L"root2", 1.4142135623},
	{L"phi", 1.6180339887},
	{L"ln2", 0.6931471805}
};

unordered_map<int, wstring> bubbaMapFunc(int x) noexcept {
	unordered_map<int, wstring> map = {};
	wstring s = L"X";
	for (int i = 1; i <= x; ++i) {
		map[i] = s;
		s += L"X";
	}
	return map;
}

unsigned int bubbaPassMapFunc(const unordered_map<wstring, double> &map) noexcept {
	return map.size();
}

void bubbaPassMapFunc2(unordered_map<wstring, double> &map) noexcept {
	const vector<wstring> keys = Utils::keys(map);
	for (wstring s : keys) {
		double const y = map.at(s) * 2.0;
		map[s] = y;
	}
}

unordered_map<wstring, double> bubbaPassMapFunc3(const unordered_map<wstring, double> &map) noexcept {
	unordered_map<wstring, double> newMap = {};
	const vector<wstring> keys = Utils::keys(map);
	for (wstring s : keys) {
		double const y = map.at(s) * 3.0;
		newMap[s] = y;
	}
	return newMap;
}

// This is main

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	const unordered_map<int, wstring> intMap = {};
	unordered_map<wstring, double> doubleMap = {
		{L"threepointone", 3.1},
		{L"threepointtwo", 3.2},
		{L"threepointthree", 3.3}
	};
	const unordered_map<wstring, long> constInt64Map = {
		{L"ten", 10L},
		{L"twenty", 20L},
		{L"thirty", 30L}
	};
	const unordered_map<int, wstring> int32Map = {
		{10, L"ten"},
		{9, L"nine"},
		{8, L"eight"}
	};
	const unordered_map<wstring, int> int16Map = {
		{L"one", 1},
		{L"two", 2},
		{L"three", 3}
	};

	vector<wstring> keys = Utils::keys(globalStringMap);
	wcout << L"globalStringMap size: " << keys.size() << endl;
	wcout << L"globalStringMap keys: " << Utils::to_wstring(keys) << endl;
	for (auto x : Utils::keys(globalStringMap)) {
		wcout << x << L" => " << globalStringMap.at(x) << endl;
	}
	wcout << endl;

	vector<int> keys2 = Utils::keys(constGlobalInt32Map);
	wcout << L"constGlobalInt32Map size: " << constGlobalInt32Map.size() << endl;
	wcout << L"constGlobalInt32Map key size: " << keys2.size() << endl;
	wcout << L"constGlobalInt32Map keys: " << Utils::to_wstring(keys2) << endl;
	for (auto x : Utils::keys(constGlobalInt32Map)) {
		wcout << x << L" => " << constGlobalInt32Map.at(x) << endl;
	}
	wcout << endl;

	wcout << L"globalBoolMap size: " << globalBoolMap.size() << endl;
	for (auto x : Utils::keys(globalBoolMap)) {
		wcout << x << L" => " << globalBoolMap.at(x) << endl;
	}
	wcout << endl;

	wcout << L"constGlobalInt64Map size: " << constGlobalInt64Map.size() << endl;
	for (auto x : Utils::keys(constGlobalInt64Map)) {
		wcout << x << L" => " << constGlobalInt64Map.at(x) << endl;
	}
	wcout << endl;

	wcout << L"constGlobalDoubleMap size: " << constGlobalDoubleMap.size() << endl;
	for (auto x : Utils::keys(constGlobalDoubleMap)) {
		wcout << x << L" => " << constGlobalDoubleMap.at(x) << endl;
	}
	wcout << endl;

	wcout << L"intMap size: " << intMap.size() << endl;
	wcout << Utils::to_wstring(intMap) << endl;

	wcout << L"doubleMap size: " << doubleMap.size() << endl;
	wcout << Utils::to_wstring(doubleMap) << endl;

	wcout << L"constInt64Map size: " << constInt64Map.size() << endl;
	wcout << Utils::to_wstring(constInt64Map) << endl;

	wcout << L"int32Map size: " << int32Map.size() << endl;
	wcout << Utils::to_wstring(int32Map) << endl;

	wcout << L"int16Map size: " << int16Map.size() << endl;
	wcout << Utils::to_wstring(int16Map) << endl;

	unordered_map<wstring, double> doubleMap2 = doubleMap;
	wcout << L"doubleMap2 size: " << doubleMap2.size() << endl;
	wcout << Utils::to_wstring(doubleMap2) << endl;

	wcout << L"Double everything: ";
	keys = Utils::keys(doubleMap2);
	for (auto x : keys) {
		double y = doubleMap2.at(x) * 2.0;
		doubleMap2[x] = y;
	}
	wcout << Utils::to_wstring(doubleMap2) << endl;
	wcout << L"Original: " << Utils::to_wstring(doubleMap) << endl;
	wcout << endl;

	wcout << L"Before isEmpty: " << doubleMap2.empty() << endl;
	doubleMap2.clear();
	wcout << L"After isEmpty: " << doubleMap2.empty() << endl;

	wcout << L"bubbaMapFunc(5)" << endl;
	unordered_map<int, wstring> bubbaMap = bubbaMapFunc(5);
	wcout << Utils::to_wstring(bubbaMap) << endl;

	wcout << L"bubbaPassMapFunc" << endl;
	doubleMap = constGlobalDoubleMap;
	wcout << bubbaPassMapFunc(doubleMap) << endl;

	wcout << L"bubbaPassMapFunc2" << endl;
	doubleMap = constGlobalDoubleMap;
	bubbaPassMapFunc2(doubleMap);
	unsigned int size = doubleMap.size();
	wcout << Utils::to_wstring(doubleMap) << endl;
	size = doubleMap2.size();
	wcout << Utils::to_wstring(doubleMap2) << endl;

	wcout << L"bubbaPassMapFunc3" << endl;
	doubleMap = constGlobalDoubleMap;
	doubleMap2 = bubbaPassMapFunc3(doubleMap);
	size = doubleMap.size();
	wcout << L"doubleMap size: " << size << endl;
	wcout << Utils::to_wstring(doubleMap) << endl;
	size = doubleMap2.size();
	wcout << L"doubleMap2 size: " << size << endl;
	wcout << Utils::to_wstring(doubleMap2) << endl;

	wcout << L"Remove pi" << endl;
	doubleMap2.erase(L"pi");
	wcout << Utils::to_wstring(doubleMap2) << endl;
	wcout << L"Remove e" << endl;
	doubleMap2.erase(L"e");
	wcout << Utils::to_wstring(doubleMap2) << endl;
	wcout << L"Remove bubba" << endl;
	doubleMap2.erase(L"bubba");
	wcout << Utils::to_wstring(doubleMap2) << endl;

	keys = Utils::keys(doubleMap2);
	wcout << Utils::to_wstring(keys) << endl;
	keys = Utils::sort(Utils::keys(doubleMap2));
	wcout << Utils::to_wstring(keys) << endl;
	return 0;
}

