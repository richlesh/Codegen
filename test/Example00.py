#!/usr/bin/env python3;
###############################################################################
# This program tests basic type declarations.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

from enum import Enum, auto
import Utils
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
	RED = auto()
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

# Begin Main
local_bool = True
local_double = 1.23
local_string = "Hello"
const_int32 = 326
const_int64 = 3261963
const_double = 3.1415926
const_string = "Goodbye"
bool_list = []
int_list = []
codepoint_list = []
exception_list = []
int_map = {}
exception_map = {}
reggie = re.compile(r'^.*x$', re.IGNORECASE)
c = Color.RED
t = Temperature(0.0)
print("Temperature Count: " + str(Temperature.get_count()))
int_2d_list = []
map_list = []
tuple_list = []
list_map = {}
map_map = {}
tuple_map = {}

local_int = 0x7fffffff
print("localInt: " + str(local_int))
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
print("boolList: " + str(len(bool_list)))
print("intList: " + str(len(int_list)))
print("codepointList: " + str(len(codepoint_list)))
print("exceptionList: " + str(len(exception_list)))
print("intMap: " + str(len(int_map)))
print("exceptionMap: " + str(len(exception_map)))

