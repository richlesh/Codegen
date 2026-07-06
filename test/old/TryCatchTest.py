#!/usr/bin/env python3;
import math

def testfunc(i) :
	if (i < 0.0) :
		raise InvalidArgumentError("message")
	return math.sqrt(i)

# Begin Main
i = 3.0
try :
	i = testfunc(i)
	print(str(i))
except InvalidArgumentError as ex :
	print("Invalid Argument Exception")
except RuntimeError as ex :
	print("Runtime Exception")
except Exception as ex :
	print("Basic Exception")
except Exception as ex :
	print("... Exception")
