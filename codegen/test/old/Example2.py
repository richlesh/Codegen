#!/usr/bin/env python3;
###############################################################################
# This program tests maps.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils
import copy

globalStringMap = {
	"first": "ABC",
	"second": "DEF",
	"third": "GHI"
}
constGlobalInt32Map = {
	1: "first",
	2: "second",
	3: "third"
}
globalBoolMap = {
	"true": True,
	"false": False
}
constGlobalInt64Map = {
	"small": 1111,
	"medium": 22222222,
	"large": 333333333333
}
constGlobalDoubleMap = {
	"pi": 3.1415926535,
	"e": 2.7182818284,
	"root2": 1.4142135623,
	"phi": 1.6180339887,
	"ln2": 0.6931471805
}

def bubbaMapFunc(x) :
	map = {}
	s = "X"
	for i in range(1, x + 1) :
		map[i] = s
		s += "X"
	return map

def bubbaPassMapFunc(map) :
	return len(map)

def bubbaPassMapFunc2(map) :
	keys = map.keys()
	for s in keys :
		y = map[s] * 2.0
		map[s] = y

def bubbaPassMapFunc3(map) :
	newMap = {}
	keys = map.keys()
	for s in keys :
		y = map[s] * 3.0
		newMap[s] = y
	return newMap

# This is main

# Begin Main
intMap = {}
doubleMap = {
	"threepointone": 3.1,
	"threepointtwo": 3.2,
	"threepointthree": 3.3
}
constInt64Map = {
	"ten": 10,
	"twenty": 20,
	"thirty": 30
}
int32Map = {
	10: "ten",
	9: "nine",
	8: "eight"
}
int16Map = {
	"one": 1,
	"two": 2,
	"three": 3
}

keys = globalStringMap.keys()
print("globalStringMap size: " + str(len(keys)))
print("globalStringMap keys: " + Utils.listToString(keys))
for x in globalStringMap.keys() :
	print(x + " => " + globalStringMap[x])
print()

keys2 = constGlobalInt32Map.keys()
print("constGlobalInt32Map size: " + str(len(constGlobalInt32Map)))
print("constGlobalInt32Map key size: " + str(len(keys2)))
print("constGlobalInt32Map keys: " + Utils.listToString(keys2))
for x in constGlobalInt32Map.keys() :
	print(str(x) + " => " + constGlobalInt32Map[x])
print()

print("globalBoolMap size: " + str(len(globalBoolMap)))
for x in globalBoolMap.keys() :
	print(x + " => " + str(globalBoolMap[x]))
print()

print("constGlobalInt64Map size: " + str(len(constGlobalInt64Map)))
for x in constGlobalInt64Map.keys() :
	print(x + " => " + str(constGlobalInt64Map[x]))
print()

print("constGlobalDoubleMap size: " + str(len(constGlobalDoubleMap)))
for x in constGlobalDoubleMap.keys() :
	print(x + " => " + str(constGlobalDoubleMap[x]))
print()

print("intMap size: " + str(len(intMap)))
print(Utils.mapToString(intMap))

print("doubleMap size: " + str(len(doubleMap)))
print(Utils.mapToString(doubleMap))

print("constInt64Map size: " + str(len(constInt64Map)))
print(Utils.mapToString(constInt64Map))

print("int32Map size: " + str(len(int32Map)))
print(Utils.mapToString(int32Map))

print("int16Map size: " + str(len(int16Map)))
print(Utils.mapToString(int16Map))

doubleMap2 = copy.deepcopy(doubleMap)
print("doubleMap2 size: " + str(len(doubleMap2)))
print(Utils.mapToString(doubleMap2))

print("Double everything: ", end="")
keys = doubleMap2.keys()
for x in keys :
	y = doubleMap2[x] * 2.0
	doubleMap2[x] = y
print(Utils.mapToString(doubleMap2))
print("Original: " + Utils.mapToString(doubleMap))
print()

print("Before isEmpty: " + str(not doubleMap2))
doubleMap2.clear()
print("After isEmpty: " + str(not doubleMap2))

print("bubbaMapFunc(5)")
bubbaMap = bubbaMapFunc(5)
print(Utils.mapToString(bubbaMap))

print("bubbaPassMapFunc")
doubleMap = copy.deepcopy(constGlobalDoubleMap)
print(str(bubbaPassMapFunc(doubleMap)))

print("bubbaPassMapFunc2")
doubleMap = copy.deepcopy(constGlobalDoubleMap)
bubbaPassMapFunc2(doubleMap)
size = len(doubleMap)
print(Utils.mapToString(doubleMap))
size = len(doubleMap2)
print(Utils.mapToString(doubleMap2))

print("bubbaPassMapFunc3")
doubleMap = copy.deepcopy(constGlobalDoubleMap)
doubleMap2 = bubbaPassMapFunc3(doubleMap)
size = len(doubleMap)
print("doubleMap size: " + str(size))
print(Utils.mapToString(doubleMap))
size = len(doubleMap2)
print("doubleMap2 size: " + str(size))
print(Utils.mapToString(doubleMap2))

print("Remove pi")
Utils.mapRemove(doubleMap2, "pi")
print(Utils.mapToString(doubleMap2))
print("Remove e")
Utils.mapRemove(doubleMap2, "e")
print(Utils.mapToString(doubleMap2))
print("Remove bubba")
Utils.mapRemove(doubleMap2, "bubba")
print(Utils.mapToString(doubleMap2))

keys = doubleMap2.keys()
print(Utils.listToString(keys))
keys = sorted(doubleMap2.keys())
print(Utils.listToString(keys))

