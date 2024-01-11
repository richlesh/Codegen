#!/usr/bin/env python3;
def Func1(a, b) :
	return a if b else 0

# Begin Main
a = Func1(326, True)
a = Func1(326, False)
print(str(a))
