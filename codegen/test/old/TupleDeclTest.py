#!/usr/bin/env python3;
import Utils
import copy

SC = (1, 3.1415, "hello")
SD = (326, 1.618, "goodbye")

class Class1 :
	def __init__(self) :
		self.c = (1, 3.1415, "hello")
		self.d = (326, 1.618, "goodbye")

# Begin Main
c = copy.deepcopy(SC)
d = (326, 1.618, "goodbye")
print(Utils.tupleToString(c))
(a, b, s) = c
print(str(a) + " " + str(b) + " " + s)
print(Utils.tupleToString(d))
(a, b, s) = d
print(str(a) + " " + str(b) + " " + s)
