#!/usr/bin/env python3;
from enum import Enum, auto
import Utils

AN_INT_CONST = 3
def func1_and_func2(an_int, a_bool) :
	return an_int if a_bool else 0
class ColorRedGreenBlue(Enum):
	RED_GREEN = 0
	GREEN_BLUE = auto()
	BLUE_GREEN = auto()
	RED = 10
	GREEN = auto()
	BLUE = auto()
class ClassOneTwo :
	a_class_member = 326
	def __init__(self, x_arg, s_arg) :
		self.an_int_member = x_arg
		self.a_string_member = s_arg
	def get_int(self) :
		return self.an_int_member
	def get_string(self) :
		return self.a_string_member

# Begin Main
abc_def = func1_and_func2(326, True)
print(str(abc_def))
abc_def = func1_and_func2(326, False)
print(str(abc_def))
abc_def = AN_INT_CONST
print(str(abc_def))
an_object = ClassOneTwo(3, "Hello")
an_int = an_object.get_int()
a_string = an_object.get_string()
color_red_green_blue = ColorRedGreenBlue.GREEN_BLUE
print(str(abc_def))
print(str(an_int))
print(a_string)
print(str(color_red_green_blue))
print(str(ColorRedGreenBlue.BLUE.value))
