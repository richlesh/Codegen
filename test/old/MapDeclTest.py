#!/usr/bin/env python3;
import Utils
import copy

sa = {}
sb = {}
sc = {}
sd = {}
se = {}

class Class1 :
	a = {}
	b = {}
	c = {}
	d = {}
	e = {}
	def __init__(self) :
		self.a = {
			"a": 1,
			"b": 2,
			"c": 3}
		self.b = {
			"d": 1,
			"e": 2,
			"f": 3}
		self.c = {
			"g": 1,
			"h": 5,
			"i": 9}
		self.d = {}
		self.e = {}

# Begin Main
ma = {}
ma["red"] = 1
ma["blue"] = 2
mb = copy.deepcopy(ma)
mb["yellow"] = 3
mc = {
	"g": 1,
	"h": 2,
	"i": 3
}
md = {
	"j": 1,
	"k": 5,
	"l": 9
}
print(Utils.mapToString(ma))
print(Utils.mapToString(mb))
print(Utils.mapToString(mc))
print(Utils.mapToString(md))
print(str(mb["blue"]))
print(("TRUE" if ("green" in mb.keys()) else "FALSE"))
