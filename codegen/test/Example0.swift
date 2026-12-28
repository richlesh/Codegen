#!/usr/bin/env swift;
/******************************************************************************
 * This program tests basic language features.
 * 
 * Supply a command line argument of "assertion", "invariant", "precondition"
 * or "postcondition" to test assertions with messages.  Use "assert" to test
 * assertion without message.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation

let global_bool_const_k:Bool = true
let global_byte_const_k:UInt8 = 0x7F
let global_char_const_k:Character = "a"
let global_short_const_k:Int16 = 32767
let global_int16_const_k:Int16 = 0x7FFF
let global_int_const_k:Int = 2147483647
let global_int32_const_k:Int32 = 0x7FFFFFFF
let global_long_const_k:Int64 = 9223372036854775807
let global_int64_const_k:Int64 = 0x7FFFFFFF
let global_double_const_k:Double = 3.141593
let global_string_const_k:String = "Hello, World!"
let global_getbyte_t_const_k:UInt8 = 65
let global_codepoint_t_const_k:Int = 65536

func bubbaFunc(_ a:String, _ b:String, _ c:Double, _ d:Int) -> String {
	return a + b + String(c) + String(d)
}

func thrower1() throws -> Void {
	throw NumberFormatError("Test Throw 1")
}

func thrower2() throws -> Void {
	throw RuntimeError("Test Throw 2")
}

// One line comment

@main struct App {
	static func main() {
		print("Debug Test")
		Utils.debug(global_bool_const_k, "Should see this debug statement.")
		Utils.debug(!global_bool_const_k, "Should not see this debug statement.")
		Utils.debug(true, "Should see this debug statement also.")
		Utils.debug(true, String(123) + String(456) + String(768) + " Concat debug.")

		print("UseUnicode Test")
		print("Unicode")

		print("Utils Test")
		print("Utils")

		print("Language Pragma eq Test")
		let SOURCE_LANG:String = "Source Language: "
		print(SOURCE_LANG + "swift")

		print("Language Pragma Regex Test")
		print(SOURCE_LANG + "swift")

		print("UseCmdArgs Integer Test")
		print("UseCmdArgs == 1")

		print("UseCmdArgs Test")
		print("Program: " + CommandLine.arguments[0])
		print("ARGC: " + String((CommandLine.arguments.count - 1)))

		if CommandLine.arguments.count >= 2 {
			print("Command Arg 1: " + CommandLine.arguments[1])
			assert(CommandLine.arguments[1] != "assertion", "Assertion bummer")
			assert(CommandLine.arguments[1] != "invariant", "Invariant bummer")
			assert(CommandLine.arguments[1] != "precondition", "Precondition bummer")
			assert(CommandLine.arguments[1] != "postcondition", "Postcondition bummer")
			assert(CommandLine.arguments[1] != "assert", "CommandLine.arguments[1] != \"assert\"")
		}

		if CommandLine.arguments.count >= 3 {
			print("Command Arg 2: " + CommandLine.arguments[2])
		}

		var a:String = String("C-3PO")
		var b:Int32 = 32
		var c:Double = 3.1415
		var d:Bool = true
		var e:Character = "e"

		print(String(global_bool_const_k))
		print(String(global_byte_const_k))
		print(global_char_const_k)
		print(String(global_short_const_k))
		print(String(global_int16_const_k))
		print(String(global_int_const_k))
		print(String(global_int32_const_k))
		print(String(global_long_const_k))
		print(String(global_int64_const_k))
		print(String(global_double_const_k))
		print(global_string_const_k)
		print(String(global_getbyte_t_const_k))
		print(String(global_codepoint_t_const_k))

		print(a)
		print(String(b))
		print(String(c))
		print(String(d))
		print(e)

		a = "Goodbye"
		b = 128
		c = 1.23
		d = false
		e = "f"

		print(a)
		print(String(b))
		print(String(c))
		print(String(d))
		print(e)

		print("Hello, world " + a, terminator: "")
		print("-", terminator: "")
		print(String(b))
		b = 326
		print("Hello, world " + a + "-" + String(b))
		print("Hello, \u{52}\u{ed}\u{E7}\u{125} \u{263A}😎 \u{1F648}\u{1F649}\u{1F64a}")
		print("\"" + "\t" + "'" + "\n", terminator: "")
		print("'\t\"\t$fred[$x]\t@barney\t$wilma{$x}\t%betty\n", terminator: "")

		let FOUR:Int32 = 4
		b = Int32(truncatingIfNeeded: 2 + Utils.ipow(b, 3) * FOUR)
		print(String(b))
		assert(b == 138583906, "b == 138583906")
		print(String(Utils.lpow(2, 50)))
		assert(Utils.lpow(2, 50) == 1125899906842624, "Utils.lpow(2, 50) == 1125899906842624")
		c = pow((2.0 / 5.0), 4.0)
		print(String(Int(c * 10000.0)))
		assert(Int(c * 10000.0) == 256, "Int(c * 10000.0) == 256")
		d = a == "C-3PO" ? false : true
		assert(d, "d")
		a = a + " R2-D2 " + String(42)
		print(a)
		assert(a == "Goodbye R2-D2 42", "a == \"Goodbye R2-D2 42\"")
		d = a == "R2-D2" ? true : false
		assert(!d, "!d")
		d = !d
		assert(d, "d")
		print("b: " + String(b) + " = 0x" + Utils.toHex(b))
		b = ~b
		print("~b: " + String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -138583907, "b == -138583907")
		b = ~b
		print("~~b: " + String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 138583906, "b == 138583906")
		b = -b
		c = -c
		assert(Int(c * 10000.0) == -256, "Int(c * 10000.0) == -256")
		assert(!(b > 16), "!(b > 16)")
		assert(b < 16, "b < 16")
		assert(!(b >= 16), "!(b >= 16)")
		assert(b <= 16, "b <= 16")
		assert(!(b == 16), "!(b == 16)")
		assert(b != 16, "b != 16")
		assert(!(a > "abc"), "!(a > \"abc\")")
		assert(a < "abc", "a < \"abc\"")
		assert(!(a >= "abc"), "!(a >= \"abc\")")
		assert(a <= "abc", "a <= \"abc\"")
		assert(!(a == "abc"), "!(a == \"abc\")")
		assert((a != "abc"), "(a != \"abc\")")
		assert(e < "g", "e < \"g\"")
		assert("h" > e, "\"h\" > e")
		assert(e == "f", "e == \"f\"")

		print("Test Hex Constants")
		b = 0x12345678
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 305419896, "b == 305419896")
		b = -(0x12345678)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -305419896, "b == -305419896")
		b = -0x1234568
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -19088744, "b == -19088744")
		b = -(-0x1234568)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 19088744, "b == 19088744")
		b = 0xFFFFFFF
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 268435455, "b == 268435455")
		b = -(0xFFFFFFF)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -268435455, "b == -268435455")
		b = -0x80000000
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -2147483648, "b == -2147483648")
		b = -0x1
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -1, "b == -1")
		b = -(-0x1)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 1, "b == 1")

		print("Test Bit Shift Operators")
		let INITIAL:Int32 = 0x12345678
		b = INITIAL
		print("Initial: " + String(b) + " = 0x" + Utils.toHex(b))
		b = b << 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 591751040, "b == 591751040")
		b = INITIAL
		b = b >> 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 19088743, "b == 19088743")
		b = INITIAL
		b = Int32(UInt32(bitPattern: Int32(truncatingIfNeeded: b)) >> 4)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 19088743, "b == 19088743")

		b = -INITIAL
		print("Initial: " + String(b) + " = 0x" + Utils.toHex(b))
		b = b << 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -591751040, "b == -591751040")
		b = -INITIAL
		b = b >> 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -19088744, "b == -19088744")
		b = -INITIAL
		b = Int32(UInt32(bitPattern: Int32(truncatingIfNeeded: b)) >> 4)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 249346712, "b == 249346712")

		b = 0xA123456
		print("Initial: " + String(b) + " = 0x" + Utils.toHex(b))
		b = b << 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -1591524000, "b == -1591524000")
		b = 0xA123456
		b = b >> 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 10560325, "b == 10560325")
		b = 0xA123456
		b = Int32(UInt32(bitPattern: Int32(truncatingIfNeeded: b)) >> 4)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 10560325, "b == 10560325")

		print("Test Bit Shift Assignment Operators")
		b = INITIAL
		print("Initial: " + String(b) + " = 0x" + Utils.toHex(b))
		b <<= 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 0x23456780, "b == 0x23456780")
		b = INITIAL
		b >>= 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 0x1234567, "b == 0x1234567")
		b = INITIAL
		b = Int32(UInt32(bitPattern: Int32(b)) >> 4)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 0x1234567, "b == 0x1234567")

		b = -INITIAL
		print("Initial: " + String(b) + " = 0x" + Utils.toHex(b))
		b <<= 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -0x23456780, "b == -0x23456780")
		b = -INITIAL
		b >>= 4
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -19088744, "b == -19088744")
		b = -INITIAL
		b = Int32(UInt32(bitPattern: Int32(b)) >> 4)
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 0xEDCBA98, "b == 0xEDCBA98")

		print("Bitwise AND")
		b = INITIAL
		b = b & -0x5555AAAB
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 35673168, "b == 35673168")
		print("Bitwise OR")
		b = INITIAL
		b = b | -0x5555AAAB
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -0x4541A883, "b == -0x4541A883")
		print("Bitwise XOR")
		b = INITIAL
		b = b ^ -0x5555AAAB
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == -0x4761FCD3, "b == -0x4761FCD3")
		b = -1431677611 ^ -0x5555AAAB
		print(String(b) + " = 0x" + Utils.toHex(b))
		assert(b == 0, "b == 0")

		print("Arithmetic and Logic Test")
		b = 16846864
		print("b: " + String(b))
		print("c: " + String(c))
		print("d: " + String(d))
		d = c > 3.0 && b > 16
		print(String(d))
		assert(!d, "!d")
		d = c > 3.0 || b > 16
		print(String(d))
		assert(d, "d")
		print(String(3.0 + Double(Int(7.0 / 5.0))))
		assert(3.0 + Double(Int(7.0 / 5.0)) == 4.0, "3.0 + Double(Int(7.0 / 5.0)) == 4.0")
		print(String(3.0 + Double(Int(b / 5))))
		assert(3.0 + Double(Int(b / 5)) == 3369375.0, "3.0 + Double(Int(b / 5)) == 3369375.0")
		print(String(Double(2) / Double(5)))
		assert(Double(2) / Double(5) == 0.4, "Double(2) / Double(5) == 0.4")
		print(String(Double(b) / Double(32)))
		assert(Double(b) / Double(32) == 526464.5, "Double(b) / Double(32) == 526464.5")
		print(String(Int(c / 0.0001)))
		assert(Int(c / 0.0001) == -256, "Int(c / 0.0001) == -256")
		print(String(Int(1.0 / c * 10000.0 - 0.5)))
		assert(Int(1.0 / c * 10000.0 - 0.5) == -390625, "Int(1.0 / c * 10000.0 - 0.5) == -390625")

		print("If Statement Test")
		b = 42
		var result:Int
		if b > 10 {
			result = 1
		} else if b > 0 {
			result = 2
		} else if b > -10 {
			result = 3
		} else {
			result = 4
		}
		print(String(result))
		assert(result == 1, "result == 1")

		b = 5
		if b > 10 {
			result = 1
		} else if b > 0 {
			result = 2
		} else if b > -10 {
			result = 3
		} else {
			result = 4
		}
		print(String(result))
		assert(result == 2, "result == 2")

		b = -5
		if b > 10 {
			result = 1
		} else if b > 0 {
			result = 2
		} else if b > -10 {
			result = 3
		} else {
			result = 4
		}
		print(String(result))
		assert(result == 3, "result == 3")

		b = -15
		if b > 10 {
			result = 1
		} else if b > 0 {
			result = 2
		} else if b > -10 {
			result = 3
		} else {
			result = 4
		}
		print(String(result))
		assert(result == 4, "result == 4")

		result = 0
		c = 0.0
		d = false
		if c >= 0.0 {
			result = 1
			if d {
				result += 1
			}
		} else {
			result = -1
		}
		print(String(result))
		assert(result == 1, "result == 1")

		result = 0
		c = 0.0
		d = true
		if c >= 0.0 {
			result = 1
			if d {
				result += 1
			}
		} else {
			result = -1
		}
		print(String(result))
		assert(result == 2, "result == 2")

		result = 0
		c = -1.0
		d = false
		if c >= 0.0 {
			result = 1
			if d {
				result += 1
			}
		} else {
			result = -1
		}
		print(String(result))
		assert(result == -1, "result == -1")

		print("While Statement Test")
		b = 0
		while b < 10 {
			print(String(b))
			if b % 2 == 1 {
				print("odd")
			}
			b += 1
		}
		assert(b == 10, "b == 10")

		repeat {
			print(String(b))
			b -= 1
		} while (b > 0)
		assert(b == 0, "b == 0")

		print("For Statement Test")
		var lastValue:Int32 = 0
		for b:Int in 1...5 {
			print(String(b))
			lastValue = Int32(truncatingIfNeeded: b)
		}
		assert(lastValue == 5, "lastValue == 5")

		lastValue = 0
		for b:Int in 1..<5 {
			print(String(b))
			lastValue = Int32(truncatingIfNeeded: b)
		}
		assert(lastValue == 4, "lastValue == 4")

		for i:Int32 in stride(from: 5, through: 1, by: -1) {
			print(String(i))
			lastValue = i
		}
		assert(lastValue == 1, "lastValue == 1")

		for i:Int32 in stride(from: 5, to: 1, by: -1) {
			print(String(i))
			lastValue = i
		}
		assert(lastValue == 2, "lastValue == 2")

		for i:Int in stride(from: 1, through: 5, by: 2) {
			print(String(i))
			lastValue = Int32(truncatingIfNeeded: i)
		}
		assert(lastValue == 5, "lastValue == 5")

		for i:Int in stride(from: 1, to: 9, by: 2) {
			print(String(i))
			lastValue = Int32(truncatingIfNeeded: i)
		}
		assert(lastValue == 7, "lastValue == 7")

		var lastDouble:Double = 0.0
		for c:Double in stride(from: 1.0, to: 5.0, by: 1) {
			print(String(c))
			lastDouble = c
		}
		assert(lastDouble == 4.0, "lastDouble == 4.0")

		for c:Double in stride(from: 1.0, to: 7.0, by: 2.0) {
			print(String(c))
			lastDouble = c
		}
		assert(lastDouble == 5.0, "lastDouble == 5.0")

		for x:Double in stride(from: 5.0, to: 2.0, by: -1.0) {
			print(String(x))
			lastDouble = x
		}
		assert(lastDouble == 3.0, "lastDouble == 3.0")

		for x:Double in stride(from: 5.0, to: 0.0, by: -2.0) {
			print(String(x))
			lastDouble = x
		}
		assert(lastDouble == 1.0, "lastDouble == 1.0")

		print("ForEach Statement Test")
		var loopStr:String = String("Hello")
		var lastChar:Character = " "
		for ch in loopStr {
			print(ch)
			lastChar = ch
		}
		print("lastChar: ", terminator: "")
		print(lastChar)
		assert(lastChar == "o", "lastChar == \"o\"")

		loopStr = "Hello, wørld! 🥰🇺🇸"
		for ch in loopStr {
			print(ch)
		}

		for ch in loopStr {
			print(ch)
		}

		print("Test Result: Hello, \u{52}\u{ed}\u{E7}\u{125}3.141593326")
		a = "Hello, "
		print(bubbaFunc(a, "\u{52}\u{ed}\u{E7}\u{125}", global_double_const_k, 326))

		print("Test Result: Same as above but one letter per row.")
		loopStr = bubbaFunc(a, "\u{52}\u{ed}\u{E7}\u{125}", global_double_const_k, 326)
		for ch in loopStr {
			print(ch)
		}

		print("Test Result: Alphabet one letter per row.")
		for ch in "abcdefghijklmnopqrstuvwxyz" {
			print(ch)
		}

		print("Switch Statement Test")
		var f:Int
		f = 1
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 1, "result == 1")

		f = 2
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 2, "result == 2")

		f = 3
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 2, "result == 2")

		f = 4
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 4, "result == 4")

		f = 5
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 4, "result == 4")

		f = 6
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 4, "result == 4")

		f = 7
		switch f {
			case 1:
				result = 1
			case 2, 3:
				result = 2
			case 4, 5, 6:
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 0, "result == 0")

		var ch:Character = "b"
		switch ch {
			case "a":
				result = 1
			case "b", "c":
				result = 2
			case "d", "e", "f":
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 2, "result == 2")

		ch = "f"
		switch ch {
			case "a":
				result = 1
			case "b", "c":
				result = 2
			case "d", "e", "f":
				result = 4
			default:
				result = 0
		}
		print(String(result))
		assert(result == 4, "result == 4")

		let s:String = "bubba"
		if (s == "not bubba") {
			result = 1
		} else if (s == "mamma" || s == "daddy") {
			result = 2
		} else if (s == "bro" || s == "sis" || s == "bubba") {
			result = 3
		} else {
			result = 0
		}
		print(String(result))
		assert(result == 3, "result == 3")

		print("Passthrough Statement Test")
		print("Passthrough code")

		print("Exec Expression Test")
		var execValue:String = Utils.exec("date -u")
		print("Date: " + execValue)
		execValue = Utils.exec("pwd")
		print("pwd: " + execValue)
		execValue = Utils.exec("./test.sh")
		print("Script: " + execValue)

		do {
			print("Try 1")
			try thrower1()
		} catch let ex1 as NumberFormatError {
			print("Caught " + ex1.localizedDescription)
		} catch {
			print("Catch...")
		}
		print("End Try 1")

		do {
			print("Try 2")
			try thrower2()
		} catch let ex3 as RuntimeError {
			print("Caught " + ex3.localizedDescription)
		} catch {
			print("Catch...")
		}
		print("End Try 2")

		do {
			defer {
				print("This is not universally supported.")
			}
			print("Try 3")
			try thrower2()
		} catch let ex5 as RuntimeError {
			print("Caught " + ex5.localizedDescription)
		} catch {
			print("Catch...")
		}
		print("End Try 3")

		exit(EXIT_SUCCESS)
	}
}

