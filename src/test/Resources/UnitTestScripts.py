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
<<<<<<<<<<<<<<<<<<<<
