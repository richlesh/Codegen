<<<<<<<<<<<<<<<<<<<< File
#!/usr/bin/env python3;
<<<<<<<<<<<<<<<<<<<< Comments
#!/usr/bin/env python3;
# This is a comment
###############################################################################
# This is a
# multi-line
# comment
###############################################################################
<<<<<<<<<<<<<<<<<<<< ScalarDecl
#!/usr/bin/env python3;
i, j = 32, -64
class Class1 :
	t, u = "hello", "bye"

# Begin Main
f, h = 32.0, -128.0
<<<<<<<<<<<<<<<<<<<< ListDecl
#!/usr/bin/env python3;
a = [None] * 32
b = a
c = [1, 2, 3, 4]
d = [1, 5, 9]
e = []

class Class1 :
	a = [None] * 32
	b = self.a
	c = [1, 2, 3, 4]
	d = [1, 5, 9]
	e = []

# Begin Main
a = [None] * 32
b = a
c = [1, 2, 3, 4]
d = [1, 5, 9]
e = []
<<<<<<<<<<<<<<<<<<<< MapDecl
#!/usr/bin/env python3;
a = {}
b = a
c = {
	"a": 1,
	"b": 2,
	"c": 3
}
d = {
	"a": 1,
	"b": 5,
	"c": 9
}

class Class1 :
	a = {}
	b = self.a
	c = {
		"a": 1,
		"b": 2,
		"c": 3
	}
	d = {
		"a": 1,
		"b": 5,
		"c": 9
	}

# Begin Main
a = {}
b = a
c = {
	"a": 1,
	"b": 2,
	"c": 3
}
d = {
	"a": 1,
	"b": 5,
	"c": 9
}
<<<<<<<<<<<<<<<<<<<< TupleDecl
#!/usr/bin/env python3;
c = (1, 3.1415, "hello")
d = (1, 3.1415, "hello")

class Class1 :
	c = (1, 3.1415, "hello")
	d = (1, 3.1415, "hello")

# Begin Main
c = (1, 3.1415, "hello")
d = (1, 3.1415, "hello")
(a, b, s) = c
<<<<<<<<<<<<<<<<<<<< ClassDecl
#!/usr/bin/env python3;
from enum import Enum, auto

class Class1 :
	class Color(Enum):
		RED = auto()
		GREEN = auto()
		BLUE = auto()
# comment 1
###############################################################################
# 		line 1
# 		line 2
# 		line 3
###############################################################################
	def __init__(self, x, s) :
		self.i = x
		self.s = s
	def getInt(self) :
		return self.i
	def getString(self) :
		return self.s

# Begin Main
o = Class1(3, "Hello")
a = o.getInt()
s = o.getString()
<<<<<<<<<<<<<<<<<<<< FuncDecl
#!/usr/bin/env python3;
def Func1(a, b) :
	return a if b else 0

# Begin Main
a = Func1(326, True)
a = Func1(326, False)
<<<<<<<<<<<<<<<<<<<< Case
#!/usr/bin/env python3;
from enum import Enum, auto

AN_INT_CONST = 3
def func1_and_func2(an_int, a_bool) :
	return an_int if a_bool else 0
class ColorRedGreenBlue(Enum):
	RED_GREEN = auto()
	GREEN_BLUE = auto()
	BLUE_GREEN = auto()
class ClassOneTwo :
	def __init__(self, x_arg, s_arg) :
		self.an_int_member = x_arg
		self.s = s_arg
	def get_int(self) :
		return self.an_int_member
	def get_string(self) :
		return self.a_string_member

# Begin Main
abc_def = func1_and_func2(326, True)
abc_def = func1_and_func2(326, False)
abc_def = AN_INT_CONST
an_object = ClassOneTwo(3, "Hello")
an_int = an_object.get_int()
a_string = an_object.get_string()
color_red_green_blue = ColorRedGreenBlue.GREEN_BLUE
<<<<<<<<<<<<<<<<<<<< Print
#!/usr/bin/env python3;
i, j = 32, -64

# Begin Main
f, h = 32.0, -128.0
s = "Hello"
print(str(i) + str(j), end="")
print(str(f) + str(h))
print(s)
print(str(i) + s + str(f), end="")
print()
print(s + str(h) + str(j), end="")
print()
i = 64
j = 128
print(str(i) + str(j) + "Goodbye")
print("Goodbye" + str(h) + str(f))
<<<<<<<<<<<<<<<<<<<< If
#!/usr/bin/env python3;
# Begin Main
f = 32.0
if (f < 64) :
	print("Less")
if (f < 64) :
	print("Less")
else :
	print("Equal or More")
if (f < 64) :
	print("Less")
elif (f > 64) :
	print("More")
else :
	print("Equal")
<<<<<<<<<<<<<<<<<<<< Eval
#!/usr/bin/env python3;
# Begin Main
print("True")
print("2")
print("2")
print("!2")
print("3")
<<<<<<<<<<<<<<<<<<<< While
#!/usr/bin/env python3;
# Begin Main
i = 10
while (i > 0) :
	print(str(i))
	i -= 1
while True :
	print(str(i))
	i += 1
	if not(i < 10) : break
<<<<<<<<<<<<<<<<<<<< For
#!/usr/bin/env python3;
import numpy

# Begin Main
i = 10
for i in range(0, 10 + 1) :
	print(str(i))
for j in range(0, 10, 2) :
	print(str(j))
for d in numpy.arange(0.0, 10.0) :
	print(str(d))
i = 0
while i < 10 :
	print(str(i))
	if (i == 5) :
		break
	i += 1
j = 10
while j > 0 :
	print(str(j))
	if (i == 5) :
		continue
	j -= 1
<<<<<<<<<<<<<<<<<<<< ForEach
#!/usr/bin/env python3;
# Begin Main
i = 10
v = [1, 2, 3, 4]
s = "Hello"
for i in v :
	print(str(i))
for i in v :
	print(str(i))
for c in s :
	print(str(c))
<<<<<<<<<<<<<<<<<<<< Switch
#!/usr/bin/env python3;
import Utils

# Begin Main
i = 10
c = "A"
s = "Hello"
for case in Utils.switch (i) :
	if case(1) :
		i += 1
		break
	if case(2) :
		i += 2
		break
for case in Utils.switch (c) :
	if case("A") : pass
	if case("B") : pass
	if case("C") :
		i += 1
		break
	if case("D") : pass
	if case("E") : pass
	if case("F") :
		i += 2
		break
	if case() :
		i += 3
		break
for case in Utils.switch (s) :
	if case("Hello") :
		i += 1
		break
	if case("Goodbye") : pass
	if case("Adios") :
		i += 2
		break
	if case() :
		i += 3
		break
<<<<<<<<<<<<<<<<<<<< TryCatch
#!/usr/bin/env python3;
import math

def func(i) :
	if (i < 0) :
		raise Exception("message")
	return math.sqrt(i)

# Begin Main
i = 3
try :
	i = func(i)
	print(str(i))
except RuntimeError as ex :
	print("Runtime Exception")
except Exception as ex :
	print("Runtime Exception")
<<<<<<<<<<<<<<<<<<<< Asssertions
#!/usr/bin/env python3;
import math

def func(i) :
	assert i >= 0, "Sqrt arg must be non-negative!"
	j = math.sqrt(i)
	assert j >= 0, "Sqrt result must be non-negative!"
	return j

# Begin Main
i = 3
assert i == 3, "i == 3"
i = func(i)
assert i <= 3, "i <= 3"
print(str(i))
<<<<<<<<<<<<<<<<<<<<
