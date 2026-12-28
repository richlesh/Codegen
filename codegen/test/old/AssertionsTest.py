#!/usr/bin/env python3;
import math

def testfunc(i) :
	j = math.sqrt(i)
	return j

# Begin Main
i = 3.0
i = testfunc(i)
print(str(i))
assert i > 0.0, "i > 0.0"
assert i > 0.0, "i > 0.0"
assert i > 0.0, "i > 0.0"
assert i > 0.0, "i > 0.0"
assert i < 0.0, "i must be negative!"
