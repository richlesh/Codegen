#!/usr/bin/env python3;
import Utils

# Begin Main
i = 10
c = "A"
s = "Hello"
match i :
	case 1 :
		i += 1
	case 2 :
		i += 2
match c :
	case "A","B","C" :
		i += 1
	case "D","E","F" :
		i += 2
	case _ :
		i += 3
match s :
	case "Hello" :
		i += 1
	case "Goodbye","Adios" :
		i += 2
	case _ :
		i += 3
