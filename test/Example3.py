#!/usr/bin/env python3;
###############################################################################
# This program tests tuples.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils

TwoStrings = ("Hello", "Goodbye")
TwoNumbers = (326, 3.14159267)

def bubbaTupleFunc(x) :
	t = (x, x * x, x * x * x)
	return t

def bubbaPassTupleFunc(t) :
	return t[0] * t[1] * t[2]

def bubbaPassTupleFunc3(t) :
	newT = (t[1], t[0])
	return newT

# This is main

# Begin Main
Threesome = ("Aloha", True, 123456789)
Foursome = (3.14, "Goodbye", False, 326)

print("TwoStrings.first: " + TwoStrings[0])
print("TwoStrings.second: " + TwoStrings[1])
print("TwoNumbers.first: " + str(TwoNumbers[0]))
print("TwoNumbers.second: " + str(TwoNumbers[1]))
print("Threesome.first: " + Threesome[0])
print("Threesome.second: " + str(Threesome[1]))
print("Threesome.third: " + str(Threesome[2]))
print("Foursome.first: " + str(Foursome[0]))
print("Foursome.second: " + Foursome[1])
print("Foursome.third: " + str(Foursome[2]))
print("Foursome.fourth: " + str(Foursome[3]))
print("TwoStrings: " + Utils.tupleToString(TwoStrings))
print("TwoNumbers: " + Utils.tupleToString(TwoNumbers))
print("Threesome: " + Utils.tupleToString(Threesome))
print("Foursome: " + Utils.tupleToString(Foursome))

bubba1 = bubbaTupleFunc(5)
print("bubbaTupleFunc(5): " + Utils.tupleToString(bubba1))
print("bubbaPassTupleFunc(): " + str(bubbaPassTupleFunc(bubba1)))
bubba2 = ("PI", 3.14159267)
bubba3 = bubbaPassTupleFunc3(bubba2)
print("bubbaPassTupleFunc3(): " + Utils.tupleToString(bubba2))

obilisk = [1, 4, 9]
(a, b, c) = obilisk
print(Utils.simpleMessageFormat("{0}, {1}, {2}", a, b, c))
d, e, f = 1, 2, 3
(d, e, f) = [3, 4, 5]
print(Utils.simpleMessageFormat("{0}, {1}, {2}", d, e, f))
g, i = 1, 3
(g, h, i) = [6, 7, 8]
print(Utils.simpleMessageFormat("{0}, {1}, {2}", g, h, i))
k = 1
(j, k, l) = [9, 10, 11]
print(Utils.simpleMessageFormat("{0}, {1}, {2}", j, k, l))

