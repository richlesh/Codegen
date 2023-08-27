#!/usr/bin/env python3;
###############################################################################
# This program tests classes.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

from enum import Enum, auto
import Utils

class Temperature:
###############################################################################
# Internal representation for Temperature is in Celsius
###############################################################################
	CELSIUS_TO_KELVIN = 273.15
	FAHRENHEIT_TO_RANKINE = 459.67

	KELVIN_TO_RANKINE = 1.8

	def ratioROverK() :
		return Temperature.KELVIN_TO_RANKINE

# Constructor
	def __init__(self, tempInCelsius) :
		self.temperatureInCelsius = tempInCelsius

# Celsius getter
	def getCelsius(self) :
		return self.temperatureInCelsius

# Celsius setter
	def setCelsius(self, temperatureInCelsius) :
		self.temperatureInCelsius = temperatureInCelsius

# Kelvin getter
	def getKelvin(self) :
		return self.getCelsius() + Temperature.CELSIUS_TO_KELVIN

# Kelvin setter
	def setKelvin(self, k) :
		self.setCelsius(k - Temperature.CELSIUS_TO_KELVIN)

# Rankine getter
	def getRankine(self) :
		return self.getKelvin() * Temperature.KELVIN_TO_RANKINE

# Rankine setter
	def setRankine(self, r) :
		self.setKelvin(r / Temperature.ratioROverK())

# Fahrenheit getter
	def getFahrenheit(self) :
		return self.getRankine() - Temperature.FAHRENHEIT_TO_RANKINE

# Fahrenheit setter
	def setFahrenheit(self, f) :
		self.setRankine(f + Temperature.FAHRENHEIT_TO_RANKINE)

	privateStaticInt = 2
	privateStaticFinalInt = 4
	protectedStaticInt = 2
	protectedStaticFinalInt = 4
	publicStaticInt = 2
	publicStaticFinalInt = 4

class Stack:
	stack = []
	classStack = []

	def __init__(self) :
		self.stack = []

	def push(self, i) :
		self.stack.append(i)
		Stack.classStack.append(i)

	def pop(self) :
		Stack.classStack.pop()
		return self.stack.pop()

	def size(self) :
		return len(self.stack)

	def classSize() :
		return len(Stack.classStack)

	def setStack(self, i, v) :
		if ((len(self.stack) > i)) :
			self.stack[i] = v

	def getStack(self, i) :
		if ((len(self.stack) > i)) :
			return self.stack[i]
		else :
			return 0

class Dictionary:
	dictionary = {}
	publicDictionary = {}

	def __init__(self) :
		self.dictionary = {}

	def add(self, name, phone) :
		self.dictionary[name] = phone

	def find(self, name) :
		return self.dictionary[name]

class Rank(Enum):
	Private = auto()
	Captain = auto()
	General = auto()

class NameAndRank:

	def __init__(self, name, rank) :
		self.data = [name, rank]
		NameAndRank.staticData = self.data
		self.rank = rank
		self.dict = Dictionary()
		self.dict.add(name, "555-5555")

	def get(self) :
		return self.data

	def getRank(self) :
		return self.rank

	def toString(self) :
		result = ""
		for case in Utils.switch (self.data[1]) :
			if case(Rank.Private) :
				result = "Private "
				break
			if case(Rank.Captain) :
				result = "Captain "
				break
			if case(Rank.General) :
				result = "General "
				break
		return result + self.data[0]

class Color(Enum):
	red = auto()
	green = auto()
	blue = auto()

def passColorFunction(c) :
	result = ""
	for case in Utils.switch (c) :
		if case(Color.red) :
			result = "red"
			break
		if case(Color.green) :
			result = "green"
			break
		if case(Color.blue) :
			result = "blue"
			break
	return result

def returnColorFunction(i) :
	for case in Utils.switch (i) :
		if case(10) :
			result = Color.green
			break
		if case(20) :
			result = Color.blue
			break
		if case() :
			result = Color.red
			break
	return result

# Begin Main
t = Temperature(0.)

t.setFahrenheit(-40.)
print("Celcius: {0:.2f}".format(t.getCelsius()))
print("Kelvin: {0:.2f}".format(t.getKelvin()))
print("Fahrenheit: {0:.2f}".format(t.getFahrenheit()))
print("Rankine: {0:.2f}".format(t.getRankine()))
print("KELVIN_TO_RANKINE: {0:.2f}".format(Temperature.KELVIN_TO_RANKINE))
print("Rankine/Kelvin: {0:.2f}".format(Temperature.ratioROverK()))
print()

stack = Stack()
stack.push(1)
stack.push(2)
stack.push(3)
print(str(stack.pop()))
print(str(stack.pop()))
print(str(stack.pop()))

dict = Dictionary()
dict.add("Rich", "555-5555")
print(dict.find("Rich"))

nar = NameAndRank("Rich", Rank.General)
narTuple = nar.get()
print(nar.toString())

c = Color.red
if (c == Color.red) :
	print("RED")

c = Color.blue
if (c == Color.red) :
	print("RED")
elif (c == Color.green) :
	print("GREEN")
elif (c == Color.blue) :
	print("BLUE")

print(passColorFunction(c))
print(passColorFunction(Color.green))
print(str(returnColorFunction(10)))
print(str(returnColorFunction(5)))

