#!/usr/bin/env swift;
/******************************************************************************
 * This program demonstrates output formatting using format().
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation
import Utils

func main() -> Void {
	let FIRST:String = "First"
	let MIDDLE:String = "Middle"
	let LASTNAME:String = "Last"
	let LEFT:String = "Left"
	let CENTER:String = "Center"
	let RIGHT:String = "Right"
	let FAVORITE:String = "kerfuffle"
	let i1:Int64 = 3261963
	let i2:Int32 = -42
	let FP1:Double = 3.1415926
	let FP2:Double = 2.99792458e9
	let FP3:Double = -1.234e-4
	var x:Int = 500
	let testArray:[Int] = [100, 200, 300]

	var s:String = Utils.format("{2}, {0} {1}", FIRST, MIDDLE, LASTNAME)
	print(s)
	s = Utils.format("{0} {1} {2}", LEFT, CENTER, RIGHT)
	print(s)
	print(Utils.format("Favorite number is {0}", i1))

	for i:Int in stride(from: 0, through: 1500, by: 500) {
		if i > 1000 {
			print(String(i) + " Greater than 1000")
		} else if i > 100 {
			print(String(i) + " Greater than 100 but less than or equal to 1000")
		} else {
			print(String(i) + " Less than or equal to 100")
		}
	}

	print(Utils.format("Favorite FP is {0}", FP1))

	while x < 505 {
		print(String(x))
		x += 1
	}

	for i:Int in 1..<5 {
		print(String(i))
	}

	for i:Int in stride(from: 5, to: 1, by: -1) {
		print(String(i))
	}

	for i:Int in 1...5 {
		print(String(i))
	}

	for i:Int in stride(from: 2, through: 8, by: 2) {
		print(String(i))
	}

	x = 10
	repeat {
		print(String(x))
		x -= 2
	} while (x > 0)

	for i in testArray {
		print(String(i))
	}

	for x:Int in 500...506 {
		switch x {
			case 500, 501, 502:
				print("500 - 502")
			case 503:
				print(String(503))
			case 506:
				print(String(506))
			default:
				print("Default")
		}
	}

	print(Utils.format("Favorite s is {0:s}", FAVORITE))
	print(Utils.format("Favorite .2s is {0:.2s}", FAVORITE))
	print(Utils.format("Favorite 11s is     |{0:11s}|", FAVORITE))
	print(Utils.format("Favorite 11.2s is   |{0:11.2s}|", FAVORITE))
	print(Utils.format("Favorite 11.2s is  |{0:<11.2s}|", FAVORITE))
	print(Utils.format("Favorite ^11.2s is  |{0:^11.2s}|", FAVORITE))
	print(Utils.format("Favorite >11.2s is  |{0:>11.2s}|", FAVORITE))
	print(Utils.format("Favorite .11.2s is |{0:.<11.2s}|", FAVORITE))
	print(Utils.format("Favorite *^11.2s is |{0:*^11.2s}|", FAVORITE))
	print(Utils.format("Favorite ->11.2s is |{0:->11.2s}|", FAVORITE))

	print(Utils.format("Favorite d is {0:d}", i1))
	print(Utils.format("Another d is {0:d}", i2))
	print(Utils.format("Favorite b is {0:b}", i1))
	print(Utils.format("Another B is {0:b}", i2))
	print(Utils.format("Favorite o is {0:o}", i1))
	print(Utils.format("Another o is {0:o}", i2))
	print(Utils.format("Favorite x is {0:x}", i1))
	print(Utils.format("Another X is {0:X}", i2))
	print(Utils.format("Favorite #b is {0:#b}", i1))
	print(Utils.format("Another #B is {0:#b}", i2))
	print(Utils.format("Favorite #o is {0:#o}", i1))
	print(Utils.format("Another #o is {0:#o}", i2))
	print(Utils.format("Favorite #x is {0:#x}", i1))
	print(Utils.format("Another #X is {0:#X}", i2))
	print(Utils.format("Favorite 11d is   |{0:11d}|", i1))
	print(Utils.format("Favorite +11d is  |{0:+11d}|", i1))
	print(Utils.format("Favorite 011d is  |{0:011d}|", i1))
	print(Utils.format("Favorite 011x is  |{0:011x}|", i1))
	print(Utils.format("Favorite #011x is |{0:#011x}|", i1))

	print(Utils.format("Favorite f is {0:f}", FP1))
	print(Utils.format("Another f is {0:f}", FP2))
	print(Utils.format("One more f is {0:f}", FP3))
	print(Utils.format("Favorite e is {0:e}", FP1))
	print(Utils.format("Another e is {0:e}", FP2))
	print(Utils.format("One more e is {0:e}", FP3))
	print(Utils.format("Favorite g is {0:g}", FP1))
	print(Utils.format("Another g is {0:g}", FP2))
	print(Utils.format("One more g is {0:g}", FP3))
	print(Utils.format("Favorite .2f is {0:.2f}", FP1))
	print(Utils.format("Another .2f is {0:.2f}", FP2))
	print(Utils.format("One more .2f is {0:.2f}", FP3))
	print(Utils.format("Favorite .2e is {0:.2e}", FP1))
	print(Utils.format("Another .2e is {0:.2e}", FP2))
	print(Utils.format("One more .2e is {0:.2e}", FP3))
	print(Utils.format("Favorite .2g is {0:.2g}", FP1))
	print(Utils.format("Another .2g is {0:.2g}", FP2))
	print(Utils.format("One more .2g is {0:.2g}", FP3))
	print(Utils.format("Favorite 15.2f is |{0:15.2f}|", FP1))
	print(Utils.format("Another 15.2e is  |{0:15.2e}|", FP2))
	print(Utils.format("One more 15.2g is |{0:15.2g}|", FP3))
	exit(EXIT_SUCCESS)
}
main()

