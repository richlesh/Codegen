#!/usr/bin/env swift;
import Foundation
import Utils

var a:[String: Int] = [:]
var b:[String: Int] = [:]
var c:[String: Int] = [:]
var d:[String: Int] = [:]
var e:[String: Int] = [:]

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
		b = a
		c = [
			"a": 1,
			"b": 5,
			"c": 9]
		d = [:]
		e = [:]
	}
}

func main() -> Void {
	let ma:[String: Int] = [:]
	let mb:[String: Int] = ma
	let mc:[String: Int] = [
		"a": 1,
		"b": 2,
		"c": 3
	]
	let md:[String: Int] = [
		"a": 1,
		"b": 5,
		"c": 9
	]
	print(ma)
	print(mb)
	print(mc)
	print(md)
	exit(EXIT_SUCCESS)
}
main()
