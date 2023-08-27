#!/usr/bin/env python3;
###############################################################################
# This program tests basic type declarations.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

from enum import Enum, auto
import Utils
import re

globalBoolConst = False
globalByteConst = 0x7f
globalCharConst = "a"
globalShortConst = 32767
globalInt16Const = 0x7fff
globalIntConst = 2147483647
globalInt32Const = 0x7fffffff
globalLongConst = 9223372036854775807
globalInt64Const = 0x7fffffff
globalDoubleConst = 3.141593
globalStringConst = "Hello, World"
globalGetByte_TConst = 65
globalCodePoint_TConst = 65

class Color(Enum):
	red = auto()
	green = auto()
	blue = auto()

class Temperature:

	def __init__(self, tempInCelsius) :
		self.temperatureInCelsius = tempInCelsius

# Begin Main
localBool = True
localDouble = 1.23
localString = "Hello"
constInt32 = 326
constInt64 = 3261963
constDouble = 3.1415926
constString = "Goodbye"
boolList = []
intList = []
codepointList = []
exceptionList = []
intMap = {}
exceptionMap = {}
reggie = re.compile(r'^.*x$', re.IGNORECASE)
c = Color.red
t = Temperature(0.)
int2DList = []
mapList = []
tupleList = []
listMap = {}
mapMap = {}
tupleMap = {}

localInt = 0x7fffffff
print("localInt: " + str(localInt))
localInt = -0x7fffffff
print("localInt: " + str(localInt))
localInt = Utils.convertToSigned32(0x80000000)
print("localInt: " + str(localInt))
localInt = Utils.complement32((Utils.convertToSigned32(0x80000000)))
print("localInt: " + str(localInt))
localInt = Utils.convertToSigned32(0xffffffff)
print("localInt: " + str(localInt))
localInt = -0x1
print("localInt: " + str(localInt))

print("localBool: " + str(localBool))
print("localDouble: " + str(localDouble))
print("localString: " + localString)
print("constInt32: " + str(constInt32))
print("constInt64: " + str(constInt64))
print("constDouble: " + str(constDouble))
print("constString: " + constString)
print("boolList: " + str(len(boolList)))
print("intList: " + str(len(intList)))
print("codepointList: " + str(len(codepointList)))
print("exceptionList: " + str(len(exceptionList)))
print("intMap: " + str(len(intMap)))
print("exceptionMap: " + str(len(exceptionMap)))

