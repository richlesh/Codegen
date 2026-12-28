#!/usr/bin/env python3;
###############################################################################
# This program tests tuples.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils

TWO_STRINGS = ("Hello", "Goodbye")
TWO_NUMBERS = (326, 3.14159267)

def bubba_tuple_func(x) :
	t = (x, x * x, x * x * x)
	return t

def bubba_pass_tuple_func(t) :
	return t[0] * t[1] * t[2]

def bubba_pass_tuple_func3(t) :
	new_t = (t[1], t[0])
	return new_t

# This is main

# Begin Main
threesome = ("Aloha", True, 123456789)
foursome = (3.14, "Goodbye", False, 326)

print("TwoStrings.first: " + TWO_STRINGS[0])
print("TwoStrings.second: " + TWO_STRINGS[1])
print("TwoNumbers.first: " + str(TWO_NUMBERS[0]))
print("TwoNumbers.second: " + str(TWO_NUMBERS[1]))
print("Threesome.first: " + threesome[0])
print("Threesome.second: " + str(threesome[1]))
print("Threesome.third: " + str(threesome[2]))
print("Foursome.first: " + str(foursome[0]))
print("Foursome.second: " + foursome[1])
print("Foursome.third: " + str(foursome[2]))
print("Foursome.fourth: " + str(foursome[3]))
print("TwoStrings: " + Utils.tupleToString(TWO_STRINGS))
print("TwoNumbers: " + Utils.tupleToString(TWO_NUMBERS))
print("Threesome: " + Utils.tupleToString(threesome))
print("Foursome: " + Utils.tupleToString(foursome))

bubba1 = bubba_tuple_func(5)
print("bubbaTupleFunc(5): " + Utils.tupleToString(bubba1))
print("bubbaPassTupleFunc(): " + str(bubba_pass_tuple_func(bubba1)))
bubba2 = ("PI", 3.14159267)
bubba3 = bubba_pass_tuple_func3(bubba2)
print("bubbaPassTupleFunc3(): " + Utils.tupleToString(bubba2))

obilisk = (1, 4, 9)
(a, b, c) = obilisk
print(Utils.simpleMessageFormat("{0}, {1}, {2}", a, b, c))
d, e, f = 1, 2, 3
(d, e, f) = (3, 4, 5)
print(Utils.simpleMessageFormat("{0}, {1}, {2}", d, e, f))
g, i = 1, 3
(g, h, i) = (6, 7, 8)
print(Utils.simpleMessageFormat("{0}, {1}, {2}", g, h, i))
k = 1
(j, k, l) = (9, 10, 11)
print(Utils.simpleMessageFormat("{0}, {1}, {2}", j, k, l))

