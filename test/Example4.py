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

	PRIVATE_STATIC_INT = 2
	PRIVATE_STATIC_FINAL_INT = 4
	PROTECTED_STATIC_INT = 2
	PROTECTED_STATIC_FINAL_INT = 4
	PUBLIC_STATIC_INT = 2
	PUBLIC_STATIC_FINAL_INT = 4

	KELVIN_TO_RANKINE = 1.8

	def ratio_rankine_over_kelvin() :
		return Temperature.KELVIN_TO_RANKINE

# Constructor
	def __init__(self, temp_in_celsius) :
		self.temperature_in_celsius = temp_in_celsius
		self.private_int = 5
		self.protected_int = 6
		self.public_int = 7

# Celsius getter
	def get_celsius(self) :
		return self.temperature_in_celsius

# Celsius setter
	def set_celsius(self, temperature_in_celsius) :
		self.temperature_in_celsius = temperature_in_celsius

# Kelvin getter
	def get_kelvin(self) :
		return self.get_celsius() + Temperature.CELSIUS_TO_KELVIN

# Kelvin setter
	def set_kelvin(self, k) :
		self.set_celsius(k - Temperature.CELSIUS_TO_KELVIN)

# Rankine getter
	def get_rankine(self) :
		return self.get_kelvin() * Temperature.KELVIN_TO_RANKINE

# Rankine setter
	def set_rankine(self, r) :
		self.set_kelvin(r / Temperature.ratio_rankine_over_kelvin())

# Fahrenheit getter
	def get_fahrenheit(self) :
		return self.get_rankine() - Temperature.FAHRENHEIT_TO_RANKINE

# Fahrenheit setter
	def set_fahrenheit(self, f) :
		self.set_rankine(f + Temperature.FAHRENHEIT_TO_RANKINE)

class Stack :
	stack = []
	CLASS_STACK = []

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

	def class_size() :
		return len(Stack.CLASS_STACK)

	def set_stack(self, i, v) :
		if (len(self.stack) > i) :
			self.stack[i] = v

	def get_stack(self, i) :
		if (len(self.stack) > i) :
			return self.stack[i]
		else :
			return 0

class Dictionary :
	dictionary = {}
	PUBLIC_DICTIONARY = {}

	def __init__(self) :
		self.dictionary = {}

	def add(self, name, phone) :
		self.dictionary[name] = phone

	def find(self, name) :
		return self.dictionary[name]

class Rank(Enum):
	PRIVATE = 0
	CAPTAIN = auto()
	GENERAL = auto()

class NameAndRank :
	STATIC_DATA = ("Bubba", Rank.GENERAL)

	def __init__(self, name, rank) :
		d = Dictionary()
		d.add(name, "555-5555")
		self.data = (name, rank)
		self.rank = rank
		self.dict = d

	def get(self) :
		return copy.deepcopy(self.data)

	def get_rank(self) :
		return self.rank

	def to_string(self) :
		result = ""
		match self.data[1] :
			case Rank.PRIVATE :
				result = "Private "
			case Rank.CAPTAIN :
				result = "Captain "
			case Rank.GENERAL :
				result = "General "
		return result + self.data[0]

class Color(Enum):
	RED = 0
	GREEN = auto()
	BLUE = auto()

def pass_color_function(c) :
	result = ""
	match c :
		case Color.RED :
			result = "red"
		case Color.GREEN :
			result = "green"
		case Color.BLUE :
			result = "blue"
	return result

def return_color_function(i) :
	match i :
		case 10 :
			result = Color.GREEN
		case 20 :
			result = Color.BLUE
		case _ :
			result = Color.RED
	return result

# Begin Main
t = Temperature(0.0)

t.set_fahrenheit(-40.0)
print("Celcius: {0}".format(t.get_celsius()))
print("Kelvin: {0}".format(t.get_kelvin()))
print("Fahrenheit: {0}".format(t.get_fahrenheit()))
print("Rankine: {0}".format(t.get_rankine()))
print("KELVIN_TO_RANKINE: {0}".format(Temperature.KELVIN_TO_RANKINE))
print("Rankine/Kelvin: {0}".format(Temperature.ratio_rankine_over_kelvin()))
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

nar = NameAndRank("Rich", Rank.GENERAL)
nar_tuple = nar.get()
print(nar.to_string())

c = Color.RED
if (c == Color.RED) :
	print("RED")

c = Color.BLUE
if (c == Color.RED) :
	print("RED")
elif (c == Color.GREEN) :
	print("GREEN")
elif (c == Color.BLUE) :
	print("BLUE")

print(pass_color_function(c))
print(pass_color_function(Color.GREEN))
print(str(return_color_function(10)))
print(str(return_color_function(5)))

