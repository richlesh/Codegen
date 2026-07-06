#!/usr/bin/env python3;
def Func1(a, b) :
	return a if b else 0
def Func2(s) :
	return s + "!"

# Begin Main
a = Func1(326, True)
print(str(a))
a = Func1(326, False)
print(str(a))
s = "Hello"
s2 = Func2(s)
s3 = Func2("Goodbye")
print(s2)
print(s3)
