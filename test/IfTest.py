#!/usr/bin/env python3;
def Func1(f) :
	if (f < 64.0) :
		print("Less")
	if (f < 64.0) :
		print("Less")
	else :
		print("Equal or More")
	if (f < 64.0) :
		print("Less")
	elif (f > 64.0) :
		print("More")
	else :
		print("Equal")

# Begin Main
f = 32.0
Func1(f)
f = 64.0
Func1(f)
f = 65.0
Func1(f)
