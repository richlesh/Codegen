#!/usr/bin/env python3;
import Utils

a = [1, 2, 3]
b = a
c = []
d = []
e = []

class Class1 :
	a = []
	b = []
	c = []
	d = []
	e = []
	def __init__(self) :
		self.a = []
		self.b = self.a
		self.c = [1, 2, 3, 4]
		self.d = [1, 5, 9]
		self.e = []

# Begin Main
ma = [None] * 32
mb = ma
mc = [1, 2, 3, 4]
md = [1, 5, 9]
me = []
print(str(ma))
print(str(mb))
print(str(mc))
print(str(md))
print(str(me))
