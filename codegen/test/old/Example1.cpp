/******************************************************************************
 * This program tests lists.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <algorithm>
#include <clocale>
#include <codecvt>
#include <iostream>
#include <string>
#include <vector>

std::locale utf8loc(std::locale(), new std::codecvt_utf8<wchar_t>);
using namespace Utils;
using namespace std;

static const vector<wstring> globalStringList = {L"ABC", L"DEF", L"GHI"};
static const vector<short> constGlobalInt16List = {1, 2, 3};
static const vector<bool> globalBoolList = {true, false};
static const vector<long> constGlobalInt64List = {1, 2, 3};
static const vector<double> constGlobalDoubleList = {1.1, 2.2, 3.3, 4.4};

vector<int> bubbaListFunc(int x) noexcept {
	vector<int> list = {};
	for (int i = 1; i <= x; ++i) {
		Utils::push(list, i);
	}
	return list;
}

unsigned int bubbaPassListFunc(const vector<double> &list) noexcept {
	return list.size();
}

void bubbaPassListFunc2(vector<double> &list) noexcept {
	unsigned int const size = list.size();
	for (unsigned int x = 0; x < size; ++x) {
		list[x] *= 2.0;
	}
}

vector<double> bubbaPassListFunc3(const vector<double> &list) noexcept {
	unsigned int const size = list.size();
	vector<double> newList(size);
	for (unsigned int x = 0; x < size; ++x) {
		newList[x] = list[x] * 3.0;
	}
	return newList;
}

void recursiveFunc(const vector<int> &list, unsigned int which) noexcept {
	unsigned int const size = list.size();
	if (which < size) {
		wcout << list[which] << endl;
		recursiveFunc(list, which + 1);
	}
}

void bubbaTestMacros(vector<double> &doubleList) noexcept {
	wcout << Utils::to_wstring(doubleList) << endl;
	wcout << L"Contains 1.1: " << count(doubleList.begin(), doubleList.end(), 1.1) << endl;
	wcout << L"Contains 2.2: " << count(doubleList.begin(), doubleList.end(), 2.2) << endl;

	wcout << L"Push/Pop" << endl;
	wcout << L"Before isEmpty: " << doubleList.empty() << endl;
	wcout << L"First: " << doubleList.front() << endl;
	wcout << L"Last: " << doubleList.back() << endl;
	doubleList.clear();
	wcout << L"After isEmpty: " << doubleList.empty() << endl;

	for (double x = 0.0; x < 10.0; ++x) {
		Utils::push(doubleList, x);
	}
	unsigned int size = doubleList.size();
	wcout << Utils::to_wstring(doubleList) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::pop(doubleList);
	}
	wcout << endl;

	wcout << L"Shift/Unshift" << endl;
	doubleList.clear();
	for (double x = 0.0; x < 10.0; ++x) {
		Utils::unshift(doubleList, x);
	}
	size = doubleList.size();
	wcout << Utils::to_wstring(doubleList) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::shift(doubleList);
	}
	wcout << endl;

}

// This is main

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	vector<int> intList(5);
	vector<double> doubleList = {3.1, 3.2, 3.3};
	vector<long> constInt64List = {10, 11, 12};
	vector<int> int32List = {10, 9, 8};
	vector<short> int16List = {1, 2, 3};

	wcout << L"globalStringList size: " << globalStringList.size() << endl;
	for (auto x : globalStringList) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"constGlobalInt16List size: " << constGlobalInt16List.size() << endl;
	for (auto x : constGlobalInt16List) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"globalBoolList size: " << globalBoolList.size() << endl;
	for (auto x : globalBoolList) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"constGlobalInt64List size: " << constGlobalInt64List.size() << endl;
	for (auto x : constGlobalInt64List) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"intList size: " << intList.size() << endl;
	wcout << Utils::to_wstring(intList) << endl;

	wcout << L"doubleList size: " << doubleList.size() << endl;
	wcout << Utils::to_wstring(doubleList) << endl;

	wcout << L"constInt64List size: " << constInt64List.size() << endl;
	wcout << Utils::to_wstring(constInt64List) << endl;

	wcout << L"int32List size: " << int32List.size() << endl;
	wcout << Utils::to_wstring(int32List) << endl;

	wcout << L"int16List size: " << int16List.size() << endl;
	wcout << Utils::to_wstring(int16List) << endl;

	vector<double> doubleList2 = {1.1, 2.2, 3.3};
	doubleList = doubleList2;
	wcout << L"doubleList size: " << doubleList.size() << endl;
	wcout << Utils::to_wstring(doubleList) << endl;
	wcout << endl;

	wcout << L"Double everything" << endl;
	for (unsigned int x = 0; x < doubleList.size(); ++x) {
		doubleList[x] *= 2.0;
	}
	wcout << Utils::to_wstring(doubleList) << endl;
	wcout << endl;

	wcout << L"Contains 1.1: " << count(doubleList.begin(), doubleList.end(), 1.1) << endl;
	wcout << L"Contains 2.2: " << count(doubleList.begin(), doubleList.end(), 2.2) << endl;

	wcout << L"Push/Pop" << endl;
	wcout << L"Before isEmpty: " << doubleList.empty() << endl;
	wcout << L"First: " << doubleList.front() << endl;
	wcout << L"Last: " << doubleList.back() << endl;
	doubleList.clear();
	wcout << L"After isEmpty: " << doubleList.empty() << endl;

	for (double x = 0.0; x < 10.0; ++x) {
		Utils::push(doubleList, x);
	}
	unsigned int size = doubleList.size();
	wcout << Utils::to_wstring(doubleList) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::pop(doubleList);
	}
	wcout << endl;

	wcout << L"Shift/Unshift" << endl;
	doubleList.clear();
	for (double x = 0.0; x < 10.0; ++x) {
		Utils::unshift(doubleList, x);
	}
	size = doubleList.size();
	wcout << Utils::to_wstring(doubleList) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::shift(doubleList);
	}
	wcout << endl;

	wcout << L"Typecast list" << endl;
	int32List = {1, 4, 9};
	wcout << L"int32List size: " << int32List.size() << endl;
	wcout << Utils::to_wstring(int32List) << endl;

	wcout << L"bubbaListFunc(5)" << endl;
	vector<int> bubbaList = bubbaListFunc(5);
	wcout << Utils::to_wstring(bubbaList) << endl;

	recursiveFunc(bubbaList, 0);

	wcout << L"bubbaPassListFunc" << endl;
	doubleList = constGlobalDoubleList;
	wcout << bubbaPassListFunc(doubleList) << endl;

	wcout << L"bubbaPassListFunc2" << endl;
	doubleList = constGlobalDoubleList;
	bubbaPassListFunc2(doubleList);
	size = doubleList.size();
	wcout << Utils::to_wstring(doubleList) << endl;

	wcout << L"bubbaPassListFunc3" << endl;
	doubleList = constGlobalDoubleList;
	doubleList2 = bubbaPassListFunc3(doubleList);
	size = doubleList.size();
	wcout << Utils::to_wstring(doubleList) << endl;
	size = doubleList2.size();
	wcout << Utils::to_wstring(doubleList2) << endl;

	wcout << L"bubbaTestMacros" << endl;
	vector<double> macroList = {1.0, 1.1, 2.0, 3.0};
	bubbaTestMacros(macroList);
	wcout << Utils::to_wstring(macroList) << endl;
	return 0;
}

