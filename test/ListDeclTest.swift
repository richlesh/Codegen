#!/usr/bin/env swift;
import Foundation
import Utils

var a:[Int] = [1, 2, 3]
var b:[Int] = a
var c:[Int] = []
var d:[Int] = []
var e:[Int] = []

class Class1 {
	private var a:[Int] = []
	private var b:[Int] = []
	private var c:[Int] = []
	private var d:[Int] = []
	private var e:[Int] = []
	public init() {
		a = []
		b = a
		c = [1, 2, 3, 4]
		d = [1, 5, 9]
		e = []
	}
}

func main() -> Void {
	let ma:[Int] = Array(repeating: 0, count: 32)
	let mb:[Int] = ma
	let mc:[Int] = [1, 2, 3, 4]
	let md:[Int] = [1, 5, 9]
	let me:[Int] = []
	print(ma)
	print(mb)
	print(mc)
	print(md)
	print(me)
	exit(EXIT_SUCCESS)
}
main()
