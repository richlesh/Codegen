#!/usr/bin/env python3;
###############################################################################
# This program tests classes.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

from enum import Enum, auto
import Utils
import copy

class Temperature :
###############################################################################
# Internal representation for Temperature is in Celsius
###############################################################################
	CELSIUS_TO_KELVIN = 273.15
	FAHRENHEIT_TO_RANKINE = 459.67

	privateStaticInt = 2
	privateStaticFinalInt = 4
	protectedStaticInt = 2
	protectedStaticFinalInt = 4
	publicStaticInt = 2
	publicStaticFinalInt = 4

	KELVIN_TO_RANKINE = 1.8

	def ratioROverK() :
		return Temperature.KELVIN_TO_RANKINE

# Constructor
	def __init__(self, tempInCelsius) :
		self.temperatureInCelsius = tempInCelsius
		self.privateInt = 5
		self.protectedInt = 6
		self.publicInt = 7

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

class Stack :
	stack = []
	classStack = []

	def __init__(self) :
		self.stack = []

	def push(self, i) :
		self.stack.append(i)

	def pop(self) :
		return self.stack.pop()

	def peek(self) :
		return self.stack[-1]

	def size(self) :
		return len(self.stack)

	def classSize() :
		return len(Stack.classStack)

	def setStack(self, i, v) :
		if (len(self.stack) > i) :
			self.stack[i] = v

	def getStack(self, i) :
		if (len(self.stack) > i) :
			return self.stack[i]
		else :
			return 0

class Dictionary :
	dictionary = {}
	publicDictionary = {}

	def __init__(self) :
		self.dictionary = {}

	def add(self, name, phone) :
		self.dictionary[name] = phone

	def find(self, name) :
		return self.dictionary[name]

class Rank(Enum):
	Private = 0
	Captain = auto()
	General = auto()

class NameAndRank :
	staticData = ("Bubba", Rank.General)

	def __init__(self, name, rank) :
		d = Dictionary()
		d.add(name, "555-5555")
		self.data = (name, rank)
		self.rank = rank
		self.dict = d

	def get(self) :
		return copy.deepcopy(self.data)

	def getRank(self) :
		return self.rank

	def toString(self) :
		result = ""
		match self.data[1] :
			case Rank.Private :
				result = "Private "
			case Rank.Captain :
				result = "Captain "
			case Rank.General :
				result = "General "
		return result + self.data[0]

class Color(Enum):
	red = 0
	green = auto()
	blue = auto()

def passColorFunction(c) :
	result = ""
	match c :
		case Color.red :
			result = "red"
		case Color.green :
			result = "green"
		case Color.blue :
			result = "blue"
	return result

def returnColorFunction(i) :
	match i :
		case 10 :
			result = Color.green
		case 20 :
			result = Color.blue
		case _ :
			result = Color.red
	return result

# Begin Main
t = Temperature(0.0)

t.setFahrenheit(-40.0)
print("Celcius: {0}".format(t.getCelsius()))
print("Kelvin: {0}".format(t.getKelvin()))
print("Fahrenheit: {0}".format(t.getFahrenheit()))
print("Rankine: {0}".format(t.getRankine()))
print("KELVIN_TO_RANKINE: {0}".format(Temperature.KELVIN_TO_RANKINE))
print("Rankine/Kelvin: {0}".format(Temperature.ratioROverK()))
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

