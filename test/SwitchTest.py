#!/usr/bin/env python3;
import Utils

def Func1(i) :
	match i :
		case 1 :
			print(str(1))
		case 2 :
			print(str(2))
def Func2(c) :
	match c :
		case "A"|"B"|"C" :
			print("ABC")
		case "D"|"E"|"F" :
			print("DEF")
		case _ :
			print("Default")
def Func3(s) :
	match s :
		case "Hello" :
			print("Hello")
		case "Goodbye"|"Adios" :
			print("Chao")
		case _ :
			print("Default")

# Begin Main
i = 1
Func1(i)
i = 2
Func1(i)
c = "A"
Func2(c)
c = "B"
Func2(c)
c = "C"
Func2(c)
Func2("D")
Func2("E")
Func2("F")
Func2("G")
s = "Hello"
Func3(s)
s = "Adios"
Func3(s)
Func3("Nothing")
