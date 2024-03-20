#!/usr/bin/env python3;
import Utils
import copy

SA = [1, 2, 3]
SB = SA[:]
SC = [1, 4, 9]
SD = [None] * 10
SE = []

class Class1 :
	ma = []
	mb = []
	mc = []
	def __init__(self) :
		self.ma = []
		self.mb = [1, 2, 3, 4]
		self.mc = [1, 5, 9]

# Begin Main
a = [None] * 16
a.append(10)
a.append(20)
a.append(30)
a.pop()
b = copy.deepcopy(a)
c = [1, 2, 3, 4]
d = [1, 4, 9, 16]
e = []
f = a[:]

b[0] = 1
b[1] = 2
f[0] = 3
print(Utils.listToString(SA))
print(Utils.listToString(SB))
print(Utils.listToString(SC))
print(Utils.listToString(SD))
print(Utils.listToString(SE))

print(Utils.listToString(a))
print(Utils.listToString(b))
print(Utils.listToString(c))
print(Utils.listToString(d))
print(Utils.listToString(e))
print(Utils.listToString(f))
