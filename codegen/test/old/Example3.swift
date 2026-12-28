#!/usr/bin/env swift;
/******************************************************************************
 * This program tests tuples.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation
import Utils

let TwoStrings = ("Hello", "Goodbye")
let TwoNumbers = (326, 3.14159267)

func bubbaTupleFunc(_ x:Int) -> (Int, Int, Int) {
	let t = (x, x * x, x * x * x)
	return t
}

func bubbaPassTupleFunc(_ t:(Int, Int, Int)) -> Int {
	return t.0 * t.1 * t.2
}

func bubbaPassTupleFunc3(_ t:(String, Double)) -> (Double, String) {
	let newT = (t.1, t.0)
	return newT
}

// This is main

func main() -> Void {
	var Threesome = ("Aloha", true, 123456789)
	var Foursome = (3.14, "Goodbye", false, 326)

	print("TwoStrings.first: " + TwoStrings.0)
	print("TwoStrings.second: " + TwoStrings.1)
	print("TwoNumbers.first: " + String(TwoNumbers.0))
	print("TwoNumbers.second: " + String(TwoNumbers.1))
	print("Threesome.first: " + Threesome.0)
	print("Threesome.second: " + String(Threesome.1))
	print("Threesome.third: " + String(Threesome.2))
	print("Foursome.first: " + String(Foursome.0))
	print("Foursome.second: " + Foursome.1)
	print("Foursome.third: " + String(Foursome.2))
	print("Foursome.fourth: " + String(Foursome.3))
	print("TwoStrings: " + Utils.tupleToString(TwoStrings))
	print("TwoNumbers: " + Utils.tupleToString(TwoNumbers))
	print("Threesome: " + Utils.tupleToString(Threesome))
	print("Foursome: " + Utils.tupleToString(Foursome))

	var bubba1 = bubbaTupleFunc(5)
	print("bubbaTupleFunc(5): " + Utils.tupleToString(bubba1))
	print("bubbaPassTupleFunc(): " + String(bubbaPassTupleFunc(bubba1)))
	var bubba2 = ("PI", 3.14159267)
	var bubba3 = bubbaPassTupleFunc3(bubba2)
	print("bubbaPassTupleFunc3(): " + Utils.tupleToString(bubba2))

	var a:Int, b:Int, c:Int
	var obilisk:(Int, Int, Int)
	obilisk = (1, 4, 9)
	(a, b, c) = obilisk
	print(Utils.simpleMessageFormat("{0}, {1}, {2}", a, b, c))
	var d:Int = 1, e:Int = 2, f:Int = 3
	(d, e, f) = (3, 4, 5)
	print(Utils.simpleMessageFormat("{0}, {1}, {2}", d, e, f))
	var g:Int = 1, h:Int, i:Int = 3
	(g, h, i) = (6, 7, 8)
	print(Utils.simpleMessageFormat("{0}, {1}, {2}", g, h, i))
	var j:Int, k:Int = 1, l:Int
	(j, k, l) = (9, 10, 11)
	print(Utils.simpleMessageFormat("{0}, {1}, {2}", j, k, l))
	exit(EXIT_SUCCESS)
}
main()

