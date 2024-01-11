#!/usr/bin/env python3;
import Utils

c = (1, 3.1415, "hello")
d = (1, 3.1415, "hello")

class Class1 :
	c = (1, 3.1415, "hello")
	d = (326, 1.618, "goodbye")

# Begin Main
c = (1, 3.1415, "hello")
d = (326, 1.618, "goodbye")
print(str(c))
(a, b, s) = c
print(str(a) + " " + str(b) + " " + s)
print(str(d))
(a, b, s) = d
print(str(a) + " " + str(b) + " " + s)
