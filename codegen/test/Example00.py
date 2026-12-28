#!/usr/bin/env python3;
###############################################################################
# This program tests basic type declarations.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

from enum import Enum, auto
import Utils
import copy
import re

GLOBAL_BOOL_CONST = False
GLOBAL_BYTE_CONST = 0x7f
GLOBAL_CHAR_CONST = "a"
GLOBAL_SHORT_CONST = 32767
GLOBAL_INT16_CONST = 0x7fff
GLOBAL_INT_CONST = 2147483647
GLOBAL_INT32_CONST = 0x7fffffff
GLOBAL_LONG_CONST = 9223372036854775807
GLOBAL_INT64_CONST = 0x7fffffff
GLOBAL_DOUBLE_CONST = 3.141593
GLOBAL_STRING_CONST = "Hello, World"
GLOBAL_GET_BYTE_CONST = 65
GLOBAL_CODEPOINT_CONST = 65

class Color(Enum):
	RED = 0
	GREEN = auto()
	BLUE = auto()

class Days(Enum):
	MON = 1
	TUE = 2
	WED = 3

class Temperature :
	count = 0

	def __init__(self, temp_in_celsius) :
		Temperature.incr_count()
		self.temperature_in_celsius = temp_in_celsius

	def get_celsius(self) :
		return self.temperature_in_celsius

	def get_fahrenheit(self) :
		return self.temperature_in_celsius * 9.0 / 5.0 + 32.0

	def set_celsius(self, c) :
		self.temperature_in_celsius = c

	def set_fahrenheit(self, f) :
		self.temperature_in_celsius = (f - 32.0) * 5.0 / 9.0

	def get_count() :
		return Temperature.count

	def incr_count() :
		Temperature.count = Temperature.count + 1

	def to_string(self) :
		s = "Temperature(" + str(self.temperature_in_celsius) + ")"
		return s

# Begin Main
local_bool = True
local_int = 0
local_double = 1.23
local_string = "Hello"
const_int32 = 326
const_int64 = 3261963
const_double = 3.1415926
const_string = "Goodbye"
bool_list = [True, False]
int_list = [1, 2, 3]
codepoint_list = [100, 200, 300]
string_list = ["abc", "def"]
int_map = {
	"Hello": 326,
	"Goodbye": 623
}
two_tuple = (326, "Chao")
three_tuple = ("Hello", 3.1415, 326)
REGGIE = re.compile(r'^.*x$', re.IGNORECASE)
c = Color.RED
t = Temperature(0.0)
print("Temperature Count: " + str(Temperature.get_count()))
int_2d_list = []
map_list = []
tuple_list = []
list_map = {}
map_map = {}
tuple_map = {}
list_tuple = (326, copy.deepcopy(int_list))
map_tuple = (326, copy.deepcopy(int_map))
tuple_tuple = (326, copy.deepcopy(two_tuple))
fancy_tuple = (copy.deepcopy(int_list), copy.deepcopy(string_list), copy.deepcopy(int_map), ("Goodbye", 1963, 3.1415926))

print("localBool: " + str(local_bool))
local_bool = False
print("localBool: " + str(local_bool))
print("localInt: " + str(local_int))
local_int = 0x7fffffff
print("localInt: " + str(local_int))
print("localDouble: " + str(local_double))
local_double = 4.56
print("localDouble: " + str(local_double))
print("localString: " + local_string)
local_string = "Goodbye"
print("localString: " + local_string)
local_int = -0x7fffffff
print("localInt: " + str(local_int))
local_int = Utils.convertToSigned32(0x80000000)
print("localInt: " + str(local_int))
local_int = Utils.complement32((Utils.convertToSigned32(0x80000000)))
print("localInt: " + str(local_int))
local_int = Utils.convertToSigned32(0xffffffff)
print("localInt: " + str(local_int))
local_int = -0x1
print("localInt: " + str(local_int))

local_bool = False
print("localBool: " + str(local_bool))
local_double = 3.14
print("localDouble: " + str(local_double))
local_string = "Aloha"
print("localString: " + local_string)
print("constInt32: " + str(const_int32))
print("constInt64: " + str(const_int64))
print("constDouble: " + str(const_double))
print("constString: " + const_string)
print("c: " + str(c))
print("reggie: " + REGGIE.pattern)
print("t: " + t.to_string())

print("boolList size: " + str(len(bool_list)))
bool_list.append(False)
bool_list.append(True)
print("boolList size: " + str(len(bool_list)))
print("boolList: " + Utils.listToString(bool_list))

print("intList size: " + str(len(int_list)))
int_list.append(4)
int_list.append(5)
int_list.append(6)
print("intList size: " + str(len(int_list)))
print("intList: " + Utils.listToString(int_list))

print("codepointList size: " + str(len(codepoint_list)))
codepoint_list.append(ord("1"[0]))
codepoint_list.append(ord("2"[0]))
codepoint_list.append(ord("3"[0]))
print("codepointList size: " + str(len(codepoint_list)))
print("codepointList: " + Utils.listToString(codepoint_list))

print("stringList size: " + str(len(string_list)))
string_list.append("ghi")
print("stringList size: " + str(len(string_list)))
print("stringList: " + Utils.listToString(string_list))

print("intMap size: " + str(len(int_map)))
int_map["red"] = 1
int_map["blue"] = 2
int_map["blue"] = 3
print("intMap size: " + str(len(int_map)))
print("intMap: " + Utils.mapToString(int_map))

print(Utils.tupleToString(two_tuple))
print(Utils.tupleToString(three_tuple))
print(Utils.tupleToString(list_tuple))
print(Utils.tupleToString(map_tuple))
print(Utils.tupleToString(tuple_tuple))
print(Utils.tupleToString(fancy_tuple))

print(Utils.listToString(int_2d_list))
print(Utils.listToString(map_list))
print(Utils.listToString(tuple_list))
print(Utils.mapToString(list_map))
print(Utils.mapToString(map_map))
print(Utils.mapToString(tuple_map))


