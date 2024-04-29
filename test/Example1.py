#!/usr/bin/env python3;
###############################################################################
# This program tests lists.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils
import copy
import numpy

GLOBAL_STRING_LIST = ["ABC", "DEF", "GHI"]
CONST_GLOBAL_INT16_LIST = [1, 2, 3]
GLOBAL_BOOL_LIST = [True, False]
CONST_GLOBAL_INT64_LIST = [1, 2, 3]
CONST_GLOBAL_DOUBLE_LIST = [1.1, 2.2, 3.3, 4.4]

def bubba_list_func(x) :
	list = []
	for i in range(1, x + 1) :
		list.append(i)
	return list

def bubba_pass_list_func(list) :
	return len(list)

def bubba_pass_list_func2(list) :
	SIZE = len(list)
	for x in range(0, SIZE) :
		list[x] *= 2.0

def bubba_pass_list_func3(list) :
	SIZE = len(list)
	new_list = [None] * SIZE
	for x in range(0, SIZE) :
		new_list[x] = list[x] * 3.0
	return new_list

def recursive_func(list, which) :
	SIZE = len(list)
	if (which < SIZE) :
		print(str(list[which]))
		recursive_func(list, which + 1)

def bubba_test_macros(double_list) :
	print(Utils.listToString(double_list))
	print("Contains 1.1: " + str(1.1 in double_list))
	print("Contains 2.2: " + str(2.2 in double_list))

	print("Push/Pop")
	print("Before isEmpty: " + str(not double_list))
	print("First: " + str(double_list[0]))
	print("Last: " + str(double_list[-1]))
	double_list.clear()
	print("After isEmpty: " + str(not double_list))

	for x in numpy.arange(0.0, 10.0) :
		double_list.append(x)
	size = len(double_list)
	print(Utils.listToString(double_list))
	for i in range(0, size) :
		print(" " + str(double_list.pop()), end="")
	print()

	print("Shift/Unshift")
	double_list.clear()
	for x in numpy.arange(0.0, 10.0) :
		double_list.insert(0,x)
	size = len(double_list)
	print(Utils.listToString(double_list))
	for i in range(0, size) :
		print(" " + str(double_list.pop(0)), end="")
	print()

# This is main

# Begin Main
int_list = [None] * 5
double_list = [3.1, 3.2, 3.3]
const_int64_list = [10, 11, 12]
int32_list = [10, 9, 8]
int16_list = [1, 2, 3]

print("globalStringList size: " + str(len(GLOBAL_STRING_LIST)))
for x in GLOBAL_STRING_LIST :
	print(" " + x, end="")
print()

print("constGlobalInt16List size: " + str(len(CONST_GLOBAL_INT16_LIST)))
for x in CONST_GLOBAL_INT16_LIST :
	print(" " + str(x), end="")
print()

print("globalBoolList size: " + str(len(GLOBAL_BOOL_LIST)))
for x in GLOBAL_BOOL_LIST :
	print(" " + str(x), end="")
print()

print("constGlobalInt64List size: " + str(len(CONST_GLOBAL_INT64_LIST)))
for x in CONST_GLOBAL_INT64_LIST :
	print(" " + str(x), end="")
print()

print("intList size: " + str(len(int_list)))
print(Utils.listToString(int_list))

print("doubleList size: " + str(len(double_list)))
print(Utils.listToString(double_list))

print("constInt64List size: " + str(len(const_int64_list)))
print(Utils.listToString(const_int64_list))

print("int32List size: " + str(len(int32_list)))
print(Utils.listToString(int32_list))

print("int16List size: " + str(len(int16_list)))
print(Utils.listToString(int16_list))

double_list2 = [1.1, 2.2, 3.3]
double_list = double_list2
print("doubleList size: " + str(len(double_list)))
print(Utils.listToString(double_list))
print()

print("Double everything")
for x in range(0, len(double_list)) :
	double_list[x] *= 2.0
print(Utils.listToString(double_list))
print()

print("Contains 1.1: " + str(1.1 in double_list))
print("Contains 2.2: " + str(2.2 in double_list))

print("Push/Pop")
print("Before isEmpty: " + str(not double_list))
print("First: " + str(double_list[0]))
print("Last: " + str(double_list[-1]))
double_list.clear()
print("After isEmpty: " + str(not double_list))

for x in numpy.arange(0.0, 10.0) :
	double_list.append(x)
size = len(double_list)
print(Utils.listToString(double_list))
for i in range(0, size) :
	print(" " + str(double_list.pop()), end="")
print()

print("Shift/Unshift")
double_list.clear()
for x in numpy.arange(0.0, 10.0) :
	double_list.insert(0,x)
size = len(double_list)
print(Utils.listToString(double_list))
for i in range(0, size) :
	print(" " + str(double_list.pop(0)), end="")
print()

print("Typecast list")
int32_list = [1, 4, 9]
print("int32List size: " + str(len(int32_list)))
print(Utils.listToString(int32_list))

print("bubbaListFunc(5)")
bubba_list = bubba_list_func(5)
print(Utils.listToString(bubba_list))

recursive_func(bubba_list, 0)

print("bubbaPassListFunc")
double_list = copy.deepcopy(CONST_GLOBAL_DOUBLE_LIST)
print(str(bubba_pass_list_func(double_list)))

print("bubbaPassListFunc2")
double_list = copy.deepcopy(CONST_GLOBAL_DOUBLE_LIST)
bubba_pass_list_func2(double_list)
size = len(double_list)
print(Utils.listToString(double_list))

print("bubbaPassListFunc3")
double_list = copy.deepcopy(CONST_GLOBAL_DOUBLE_LIST)
double_list2 = bubba_pass_list_func3(double_list)
size = len(double_list)
print(Utils.listToString(double_list))
size = len(double_list2)
print(Utils.listToString(double_list2))

print("bubbaTestMacros")
macro_list = [1.0, 1.1, 2.0, 3.0]
bubba_test_macros(macro_list)
print(Utils.listToString(macro_list))

