#!/usr/bin/env swift;
import Foundation
import Utils

let sa:[String: Int] = [:]
let sb:[String: Int] = [:]
let sc:[String: Int] = [:]
let sd:[String: Int] = [:]
let se:[String: Int] = [:]

class Class1 {
	private var a:[String: Int] = [:]
	private var b:[String: Int] = [:]
	private var c:[String: Int] = [:]
	private var d:[String: Int] = [:]
	private var e:[String: Int] = [:]
	public init() {
		a = [
			"a": 1,
			"b": 2,
			"c": 3]
		b = [
			"d": 1,
			"e": 2,
			"f": 3]
		c = [
			"g": 1,
			"h": 5,
			"i": 9]
		d = [:]
		e = [:]
	}
}

func main() -> Void {
	var ma:[String: Int] = [:]
	ma["red"] = 1
	ma["blue"] = 2
	var mb:[String: Int] = ma
	mb["yellow"] = 3
	let mc:[String: Int] = [
		"g": 1,
		"h": 2,
		"i": 3
	]
	let md:[String: Int] = [
		"j": 1,
		"k": 5,
		"l": 9
	]
	print(Utils.mapToString(ma))
	print(Utils.mapToString(mb))
	print(Utils.mapToString(mc))
	print(Utils.mapToString(md))
	print(String(mb["blue"]!))
	print((mb.keys.contains("green") ? "TRUE" : "FALSE"))
	exit(EXIT_SUCCESS)
}
main()
