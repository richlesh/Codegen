#!/usr/bin/env python3;
###############################################################################
# This program tests maps.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils
import copy

GLOBAL_STRING_MAP = {
	"first": "ABC",
	"second": "DEF",
	"third": "GHI"
}
CONST_GLOBAL_INT32_MAP = {
	1: "first",
	2: "second",
	3: "third"
}
GLOBAL_BOOL_MAP = {
	"true": True,
	"false": False
}
CONST_GLOBAL_INT64_MAP = {
	"small": 1111,
	"medium": 22222222,
	"large": 333333333333
}
CONST_GLOBAL_DOUBLE_MAP = {
	"pi": 3.1415926535,
	"e": 2.7182818284,
	"root2": 1.4142135623,
	"phi": 1.6180339887,
	"ln2": 0.6931471805
}

def bubba_map_func(x) :
	map = {}
	s = "X"
	for i in range(1, x + 1) :
		map[i] = s
		s += "X"
	return map

def bubba_pass_map_func(map) :
	return len(map)

def bubba_pass_map_func2(map) :
	keys = map.keys()
	for s in keys :
		y = map[s] * 2.0
		map[s] = y

def bubba_pass_map_func3(map) :
	new_map = {}
	keys = map.keys()
	for s in keys :
		y = map[s] * 3.0
		new_map[s] = y
	return new_map

# This is main

# Begin Main
int_map = {}
double_map = {
	"threepointone": 3.1,
	"threepointtwo": 3.2,
	"threepointthree": 3.3
}
const_int64_map = {
	"ten": 10,
	"twenty": 20,
	"thirty": 30
}
int32_map = {
	10: "ten",
	9: "nine",
	8: "eight"
}
int16_map = {
	"one": 1,
	"two": 2,
	"three": 3
}

keys = GLOBAL_STRING_MAP.keys()
print("globalStringMap size: " + str(len(keys)))
print("globalStringMap keys: " + Utils.listToString(keys))
for x in GLOBAL_STRING_MAP.keys() :
	print(x + " => " + GLOBAL_STRING_MAP[x])
print()

keys2 = CONST_GLOBAL_INT32_MAP.keys()
print("constGlobalInt32Map size: " + str(len(CONST_GLOBAL_INT32_MAP)))
print("constGlobalInt32Map key size: " + str(len(keys2)))
print("constGlobalInt32Map keys: " + Utils.listToString(keys2))
for x in CONST_GLOBAL_INT32_MAP.keys() :
	print(str(x) + " => " + CONST_GLOBAL_INT32_MAP[x])
print()

print("globalBoolMap size: " + str(len(GLOBAL_BOOL_MAP)))
for x in GLOBAL_BOOL_MAP.keys() :
	print(x + " => " + str(GLOBAL_BOOL_MAP[x]))
print()

print("constGlobalInt64Map size: " + str(len(CONST_GLOBAL_INT64_MAP)))
for x in CONST_GLOBAL_INT64_MAP.keys() :
	print(x + " => " + str(CONST_GLOBAL_INT64_MAP[x]))
print()

print("constGlobalDoubleMap size: " + str(len(CONST_GLOBAL_DOUBLE_MAP)))
for x in CONST_GLOBAL_DOUBLE_MAP.keys() :
	print(x + " => " + str(CONST_GLOBAL_DOUBLE_MAP[x]))
print()

print("intMap size: " + str(len(int_map)))
print(Utils.mapToString(int_map))

print("doubleMap size: " + str(len(double_map)))
print(Utils.mapToString(double_map))

print("constInt64Map size: " + str(len(const_int64_map)))
print(Utils.mapToString(const_int64_map))

print("int32Map size: " + str(len(int32_map)))
print(Utils.mapToString(int32_map))

print("int16Map size: " + str(len(int16_map)))
print(Utils.mapToString(int16_map))

double_map2 = copy.deepcopy(double_map)
print("doubleMap2 size: " + str(len(double_map2)))
print(Utils.mapToString(double_map2))

print("Double everything: ", end="")
keys = double_map2.keys()
for x in keys :
	y = double_map2[x] * 2.0
	double_map2[x] = y
print(Utils.mapToString(double_map2))
print("Original: " + Utils.mapToString(double_map))
print()

print("Before isEmpty: " + str(not double_map2))
double_map2.clear()
print("After isEmpty: " + str(not double_map2))

print("bubbaMapFunc(5)")
bubba_map = bubba_map_func(5)
print(Utils.mapToString(bubba_map))

print("bubbaPassMapFunc")
double_map = copy.deepcopy(CONST_GLOBAL_DOUBLE_MAP)
print(str(bubba_pass_map_func(double_map)))

print("bubbaPassMapFunc2")
double_map = copy.deepcopy(CONST_GLOBAL_DOUBLE_MAP)
bubba_pass_map_func2(double_map)
size = len(double_map)
print(Utils.mapToString(double_map))
size = len(double_map2)
print(Utils.mapToString(double_map2))

print("bubbaPassMapFunc3")
double_map = copy.deepcopy(CONST_GLOBAL_DOUBLE_MAP)
double_map2 = bubba_pass_map_func3(double_map)
size = len(double_map)
print("doubleMap size: " + str(size))
print(Utils.mapToString(double_map))
size = len(double_map2)
print("doubleMap2 size: " + str(size))
print(Utils.mapToString(double_map2))

print("Remove pi")
Utils.mapRemove(double_map2, "pi")
print(Utils.mapToString(double_map2))
print("Remove e")
Utils.mapRemove(double_map2, "e")
print(Utils.mapToString(double_map2))
print("Remove bubba")
Utils.mapRemove(double_map2, "bubba")
print(Utils.mapToString(double_map2))

keys = double_map2.keys()
print(Utils.listToString(keys))
keys = sorted(double_map2.keys())
print(Utils.listToString(keys))

