#!/usr/bin/env python3;
###############################################################################
# This program tests lists.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils
import copy
import numpy

globalStringList = ["ABC", "DEF", "GHI"]
constGlobalInt16List = [1, 2, 3]
globalBoolList = [True, False]
constGlobalInt64List = [1, 2, 3]
constGlobalDoubleList = [1.1, 2.2, 3.3, 4.4]

def bubbaListFunc(x) :
	list = []
	for i in range(1, x + 1) :
		list.append(i)
	return list

def bubbaPassListFunc(list) :
	return len(list)

def bubbaPassListFunc2(list) :
	size = len(list)
	for x in range(0, size) :
		list[x] *= 2.0

def bubbaPassListFunc3(list) :
	size = len(list)
	newList = [None] * size
	for x in range(0, size) :
		newList[x] = list[x] * 3.0
	return newList

def recursiveFunc(list, which) :
	size = len(list)
	if (which < size) :
		print(str(list[which]))
		recursiveFunc(list, which + 1)

def bubbaTestMacros(doubleList) :
	print(Utils.listToString(doubleList))
	print("Contains 1.1: " + str(1.1 in doubleList))
	print("Contains 2.2: " + str(2.2 in doubleList))

	print("Push/Pop")
	print("Before isEmpty: " + str(not doubleList))
	print("First: " + str(doubleList[0]))
	print("Last: " + str(doubleList[-1]))
	doubleList.clear()
	print("After isEmpty: " + str(not doubleList))

	for x in numpy.arange(0.0, 10.0) :
		doubleList.append(x)
	size = len(doubleList)
	print(Utils.listToString(doubleList))
	for i in range(0, size) :
		print(" " + str(doubleList.pop()), end="")
	print()

	print("Shift/Unshift")
	doubleList.clear()
	for x in numpy.arange(0.0, 10.0) :
		doubleList.insert(0,x)
	size = len(doubleList)
	print(Utils.listToString(doubleList))
	for i in range(0, size) :
		print(" " + str(doubleList.pop(0)), end="")
	print()

# This is main

# Begin Main
intList = [None] * 5
doubleList = [3.1, 3.2, 3.3]
constInt64List = [10, 11, 12]
int32List = [10, 9, 8]
int16List = [1, 2, 3]

print("globalStringList size: " + str(len(globalStringList)))
for x in globalStringList :
	print(" " + x, end="")
print()

print("constGlobalInt16List size: " + str(len(constGlobalInt16List)))
for x in constGlobalInt16List :
	print(" " + str(x), end="")
print()

print("globalBoolList size: " + str(len(globalBoolList)))
for x in globalBoolList :
	print(" " + str(x), end="")
print()

print("constGlobalInt64List size: " + str(len(constGlobalInt64List)))
for x in constGlobalInt64List :
	print(" " + str(x), end="")
print()

print("intList size: " + str(len(intList)))
print(Utils.listToString(intList))

print("doubleList size: " + str(len(doubleList)))
print(Utils.listToString(doubleList))

print("constInt64List size: " + str(len(constInt64List)))
print(Utils.listToString(constInt64List))

print("int32List size: " + str(len(int32List)))
print(Utils.listToString(int32List))

print("int16List size: " + str(len(int16List)))
print(Utils.listToString(int16List))

doubleList2 = [1.1, 2.2, 3.3]
doubleList = doubleList2
print("doubleList size: " + str(len(doubleList)))
print(Utils.listToString(doubleList))
print()

print("Double everything")
for x in range(0, len(doubleList)) :
	doubleList[x] *= 2.0
print(Utils.listToString(doubleList))
print()

print("Contains 1.1: " + str(1.1 in doubleList))
print("Contains 2.2: " + str(2.2 in doubleList))

print("Push/Pop")
print("Before isEmpty: " + str(not doubleList))
print("First: " + str(doubleList[0]))
print("Last: " + str(doubleList[-1]))
doubleList.clear()
print("After isEmpty: " + str(not doubleList))

for x in numpy.arange(0.0, 10.0) :
	doubleList.append(x)
size = len(doubleList)
print(Utils.listToString(doubleList))
for i in range(0, size) :
	print(" " + str(doubleList.pop()), end="")
print()

print("Shift/Unshift")
doubleList.clear()
for x in numpy.arange(0.0, 10.0) :
	doubleList.insert(0,x)
size = len(doubleList)
print(Utils.listToString(doubleList))
for i in range(0, size) :
	print(" " + str(doubleList.pop(0)), end="")
print()

print("Typecast list")
int32List = [1, 4, 9]
print("int32List size: " + str(len(int32List)))
print(Utils.listToString(int32List))

print("bubbaListFunc(5)")
bubbaList = bubbaListFunc(5)
print(Utils.listToString(bubbaList))

recursiveFunc(bubbaList, 0)

print("bubbaPassListFunc")
doubleList = copy.deepcopy(constGlobalDoubleList)
print(str(bubbaPassListFunc(doubleList)))

print("bubbaPassListFunc2")
doubleList = copy.deepcopy(constGlobalDoubleList)
bubbaPassListFunc2(doubleList)
size = len(doubleList)
print(Utils.listToString(doubleList))

print("bubbaPassListFunc3")
doubleList = copy.deepcopy(constGlobalDoubleList)
doubleList2 = bubbaPassListFunc3(doubleList)
size = len(doubleList)
print(Utils.listToString(doubleList))
size = len(doubleList2)
print(Utils.listToString(doubleList2))

print("bubbaTestMacros")
macroList = [1.0, 1.1, 2.0, 3.0]
bubbaTestMacros(macroList)
print(Utils.listToString(macroList))

