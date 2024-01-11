#!/usr/bin/env python3;
import math

def testfunc(i) :
	if (i < 0) :
		raise Exception("message")
	return math.sqrt(i)

# Begin Main
i = 3
try :
	i = testfunc(i)
	print(str(i))
except RuntimeError as ex :
	print("Runtime Exception")
except Exception as ex :
	print("Basic Exception")
except Exception as ex :
	print("... Exception")
