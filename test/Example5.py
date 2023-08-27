#!/usr/bin/env python3;
###############################################################################
# This program demonstrates output formatting using format().
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

import Utils

# Begin Main
first = "First"
middle = "Middle"
lastname = "Last"
left = "Left"
center = "Center"
right = "Right"
favorite = "kerfuffle"
i1 = 3261963
i2 = -42
fp1 = 3.1415926
fp2 = 2.99792458e9
fp3 = -1.234e-4
x = 500
testArray = [100, 200, 300]

s = "{2}, {0} {1}".format(first, middle, lastname)
print(s)
s = "{0} {1} {2}".format(left, center, right)
print(s)
print("Favorite number is {0}".format(i1))

for x in range(0, 1500 + 500, 500) :
	if (x > 1000) :
		print(str(x) + " Greater than 1000")
	elif (x > 100) :
		print(str(x) + " Greater than 100 but less than or equal to 1000")
	else :
		print(str(x) + " Less than or equal to 100")

print("Favorite FP is {0}".format(fp1))

while (x < 505) :
	print(str(x))
	x += 1

for i in range(1, 5) :
	print(str(i))

for i in range(5, 1, -1) :
	print(str(i))

for i in range(1, 5 + 1) :
	print(str(i))

for i in range(2, 8 + 2, 2) :
	print(str(i))

x = 10
while True :
	print(str(x))
	x -= 2
	if not(x > 0) : break

for i in testArray :
	print(str(i))

for x in range(500, 506 + 1) :
	for case in Utils.switch (x) :
		if case(500) : pass
		if case(501) : pass
		if case(502) :
			print("500 - 502")
			break
		if case(503) :
			print(str(503))
			break
		if case(506) :
			print(str(506))
			break
		if case() :
			print("Default")
			break

print("Favorite s is {0:s}".format(favorite))
print("Favorite .2s is {0:.2s}".format(favorite))
print("Favorite 11s is     |{0:11s}|".format(favorite))
print("Favorite 11.2s is   |{0:11.2s}|".format(favorite))
print("Favorite 11.2s is  |{0:<11.2s}|".format(favorite))
print("Favorite ^11.2s is  |{0:^11.2s}|".format(favorite))
print("Favorite >11.2s is  |{0:>11.2s}|".format(favorite))
print("Favorite .11.2s is |{0:.<11.2s}|".format(favorite))
print("Favorite *^11.2s is |{0:*^11.2s}|".format(favorite))
print("Favorite ->11.2s is |{0:->11.2s}|".format(favorite))

print("Favorite d is {0:d}".format(i1))
print("Another d is {0:d}".format(i2))
print("Favorite b is {0:b}".format(i1))
print("Another B is {0:b}".format(i2))
print("Favorite o is {0:o}".format(i1))
print("Another o is {0:o}".format(i2))
print("Favorite x is {0:x}".format(i1))
print("Another X is {0:X}".format(i2))
print("Favorite #b is {0:#b}".format(i1))
print("Another #B is {0:#b}".format(i2))
print("Favorite #o is {0:#o}".format(i1))
print("Another #o is {0:#o}".format(i2))
print("Favorite #x is {0:#x}".format(i1))
print("Another #X is {0:#X}".format(i2))
print("Favorite 11d is   |{0:11d}|".format(i1))
print("Favorite +11d is  |{0:+11d}|".format(i1))
print("Favorite 011d is  |{0:011d}|".format(i1))
print("Favorite 011x is  |{0:011x}|".format(i1))
print("Favorite #011x is |{0:#011x}|".format(i1))

print("Favorite f is {0:f}".format(fp1))
print("Another f is {0:f}".format(fp2))
print("One more f is {0:f}".format(fp3))
print("Favorite e is {0:e}".format(fp1))
print("Another e is {0:e}".format(fp2))
print("One more e is {0:e}".format(fp3))
print("Favorite g is {0:g}".format(fp1))
print("Another g is {0:g}".format(fp2))
print("One more g is {0:g}".format(fp3))
print("Favorite .2f is {0:.2f}".format(fp1))
print("Another .2f is {0:.2f}".format(fp2))
print("One more .2f is {0:.2f}".format(fp3))
print("Favorite .2e is {0:.2e}".format(fp1))
print("Another .2e is {0:.2e}".format(fp2))
print("One more .2e is {0:.2e}".format(fp3))
print("Favorite .2g is {0:.2g}".format(fp1))
print("Another .2g is {0:.2g}".format(fp2))
print("One more .2g is {0:.2g}".format(fp3))
print("Favorite 15.2f is |{0:15.2f}|".format(fp1))
print("Another 15.2e is  |{0:15.2e}|".format(fp2))
print("One more 15.2g is |{0:15.2g}|".format(fp3))

