#!/usr/bin/env swift;
import Foundation
import Utils

var c = (1, 3.1415, "hello")
var d = (1, 3.1415, "hello")

class Class1 {
	public var c = (1, 3.1415, "hello")
	public var d = (326, 1.618, "goodbye")
}

func main() -> Void {
	let c = (1, 3.1415, "hello")
	let d = (326, 1.618, "goodbye")
	var a:Int
	var b:Double
	var s:String
	print(c)
	(a, b, s) = c
	print(String(a) + " " + String(b) + " " + s)
	print(d)
	(a, b, s) = d
	print(String(a) + " " + String(b) + " " + s)
	exit(EXIT_SUCCESS)
}
main()
