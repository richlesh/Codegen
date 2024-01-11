#!/usr/bin/env python3;
import math

def testfunc(i) :
	assert i >= 0.0, "Sqrt arg must be non-negative!"
	j = math.sqrt(i)
	assert j >= 0.0, "Sqrt result must be non-negative!"
	return j

# Begin Main
i = 3.0
assert i == 3.0, "i == 3.0"
i = testfunc(i)
assert i <= 3.0, "i <= 3.0"
print(str(i))
