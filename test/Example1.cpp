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

static const vector<wstring> GLOBAL_STRING_LIST = {L"ABC", L"DEF", L"GHI"};
static const vector<short> CONST_GLOBAL_INT16_LIST = {1, 2, 3};
static const vector<bool> GLOBAL_BOOL_LIST = {true, false};
static const vector<long> CONST_GLOBAL_INT64_LIST = {1, 2, 3};
static const vector<double> CONST_GLOBAL_DOUBLE_LIST = {1.1, 2.2, 3.3, 4.4};

vector<int> bubba_list_func(int x) noexcept {
	vector<int> list = {};
	for (int i = 1; i <= x; ++i) {
		Utils::push(list, i);
	}
	return list;
}

unsigned int bubba_pass_list_func(const vector<double> list) noexcept {
	return list.size();
}

void bubba_pass_list_func2(vector<double> list) noexcept {
	unsigned int const SIZE = list.size();
	for (unsigned int x = 0; x < SIZE; ++x) {
		list[x] *= 2.0;
	}
}

vector<double> bubba_pass_list_func3(const vector<double> list) noexcept {
	unsigned int const SIZE = list.size();
	vector<double> new_list(SIZE);
	for (unsigned int x = 0; x < SIZE; ++x) {
		new_list[x] = list[x] * 3.0;
	}
	return new_list;
}

void recursive_func(const vector<int> list, unsigned int which) noexcept {
	unsigned int const SIZE = list.size();
	if (which < SIZE) {
		wcout << list[which] << endl;
		recursive_func(list, which + 1);
	}
}

void bubba_test_macros(vector<double> double_list) noexcept {
	wcout << Utils::to_wstring(double_list) << endl;
	wcout << L"Contains 1.1: " << count(double_list.begin(), double_list.end(), 1.1) << endl;
	wcout << L"Contains 2.2: " << count(double_list.begin(), double_list.end(), 2.2) << endl;

	wcout << L"Push/Pop" << endl;
	wcout << L"Before isEmpty: " << double_list.empty() << endl;
	wcout << L"First: " << double_list.front() << endl;
	wcout << L"Last: " << double_list.back() << endl;
	double_list.clear();
	wcout << L"After isEmpty: " << double_list.empty() << endl;

	for (double x = 0.0; x < 10.0; ++x) {
		Utils::push(double_list, x);
	}
	unsigned int size = double_list.size();
	wcout << Utils::to_wstring(double_list) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::pop(double_list);
	}
	wcout << endl;

	wcout << L"Shift/Unshift" << endl;
	double_list.clear();
	for (double x = 0.0; x < 10.0; ++x) {
		Utils::unshift(double_list, x);
	}
	size = double_list.size();
	wcout << Utils::to_wstring(double_list) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::shift(double_list);
	}
	wcout << endl;

}

// This is main

int main(int argc, char **argv) {
	setlocale(LC_ALL, "en_US.UTF-8");
	wcout.imbue(utf8loc);
	wcin.imbue(utf8loc);

	vector<int> int_list(5);
	vector<double> double_list = {3.1, 3.2, 3.3};
	vector<long> const_int64_list = {10, 11, 12};
	vector<int> int32_list = {10, 9, 8};
	vector<short> int16_list = {1, 2, 3};

	wcout << L"globalStringList size: " << GLOBAL_STRING_LIST.size() << endl;
	for (auto x : GLOBAL_STRING_LIST) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"constGlobalInt16List size: " << CONST_GLOBAL_INT16_LIST.size() << endl;
	for (auto x : CONST_GLOBAL_INT16_LIST) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"globalBoolList size: " << GLOBAL_BOOL_LIST.size() << endl;
	for (auto x : GLOBAL_BOOL_LIST) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"constGlobalInt64List size: " << CONST_GLOBAL_INT64_LIST.size() << endl;
	for (auto x : CONST_GLOBAL_INT64_LIST) {
		wcout << L" " << x;
	}
	wcout << endl;

	wcout << L"intList size: " << int_list.size() << endl;
	wcout << Utils::to_wstring(int_list) << endl;

	wcout << L"doubleList size: " << double_list.size() << endl;
	wcout << Utils::to_wstring(double_list) << endl;

	wcout << L"constInt64List size: " << const_int64_list.size() << endl;
	wcout << Utils::to_wstring(const_int64_list) << endl;

	wcout << L"int32List size: " << int32_list.size() << endl;
	wcout << Utils::to_wstring(int32_list) << endl;

	wcout << L"int16List size: " << int16_list.size() << endl;
	wcout << Utils::to_wstring(int16_list) << endl;

	vector<double> double_list2 = {1.1, 2.2, 3.3};
	double_list = double_list2;
	wcout << L"doubleList size: " << double_list.size() << endl;
	wcout << Utils::to_wstring(double_list) << endl;
	wcout << endl;

	wcout << L"Double everything" << endl;
	for (unsigned int x = 0; x < double_list.size(); ++x) {
		double_list[x] *= 2.0;
	}
	wcout << Utils::to_wstring(double_list) << endl;
	wcout << endl;

	wcout << L"Contains 1.1: " << count(double_list.begin(), double_list.end(), 1.1) << endl;
	wcout << L"Contains 2.2: " << count(double_list.begin(), double_list.end(), 2.2) << endl;

	wcout << L"Push/Pop" << endl;
	wcout << L"Before isEmpty: " << double_list.empty() << endl;
	wcout << L"First: " << double_list.front() << endl;
	wcout << L"Last: " << double_list.back() << endl;
	double_list.clear();
	wcout << L"After isEmpty: " << double_list.empty() << endl;

	for (double x = 0.0; x < 10.0; ++x) {
		Utils::push(double_list, x);
	}
	unsigned int size = double_list.size();
	wcout << Utils::to_wstring(double_list) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::pop(double_list);
	}
	wcout << endl;

	wcout << L"Shift/Unshift" << endl;
	double_list.clear();
	for (double x = 0.0; x < 10.0; ++x) {
		Utils::unshift(double_list, x);
	}
	size = double_list.size();
	wcout << Utils::to_wstring(double_list) << endl;
	for (unsigned int i = 0; i < size; ++i) {
		wcout << L" " << Utils::shift(double_list);
	}
	wcout << endl;

	wcout << L"Typecast list" << endl;
	int32_list = {1, 4, 9};
	wcout << L"int32List size: " << int32_list.size() << endl;
	wcout << Utils::to_wstring(int32_list) << endl;

	wcout << L"bubbaListFunc(5)" << endl;
	vector<int> bubba_list = bubba_list_func(5);
	wcout << Utils::to_wstring(bubba_list) << endl;

	recursive_func(bubba_list, 0);

	wcout << L"bubbaPassListFunc" << endl;
	double_list = CONST_GLOBAL_DOUBLE_LIST;
	wcout << bubba_pass_list_func(double_list) << endl;

	wcout << L"bubbaPassListFunc2" << endl;
	double_list = CONST_GLOBAL_DOUBLE_LIST;
	bubba_pass_list_func2(double_list);
	size = double_list.size();
	wcout << Utils::to_wstring(double_list) << endl;

	wcout << L"bubbaPassListFunc3" << endl;
	double_list = CONST_GLOBAL_DOUBLE_LIST;
	double_list2 = bubba_pass_list_func3(double_list);
	size = double_list.size();
	wcout << Utils::to_wstring(double_list) << endl;
	size = double_list2.size();
	wcout << Utils::to_wstring(double_list2) << endl;

	wcout << L"bubbaTestMacros" << endl;
	vector<double> macro_list = {1.0, 1.1, 2.0, 3.0};
	bubba_test_macros(macro_list);
	wcout << Utils::to_wstring(macro_list) << endl;
	return 0;
}

