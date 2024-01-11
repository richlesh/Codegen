#!/usr/bin/env python3;
import Utils

a = {}
b = {}
c = {}
d = {}
e = {}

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
		self.b = self.a
		self.c = {
			"a": 1,
			"b": 5,
			"c": 9}
		self.d = {}
		self.e = {}

# Begin Main
ma = {}
mb = ma
mc = {
	"a": 1,
	"b": 2,
	"c": 3
}
md = {
	"a": 1,
	"b": 5,
	"c": 9
}
print(str(ma))
print(str(mb))
print(str(mc))
print(str(md))
