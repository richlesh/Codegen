#!/usr/bin/env swift;
import Foundation
import Utils

let sc = (1, 3.1415, "hello")
let sd = (326, 1.618, "goodbye")

class Class1 {
	private var c:(Int, Double, String)
	private var d:(Int, Double, String)
	public init() {
		c = (1, 3.1415, "hello")
		d = (326, 1.618, "goodbye")
	}
}

func main() -> Void {
	let c = sc
	let d = (326, 1.618, "goodbye")
	var a:Int
	var b:Double
	var s:String
	print(Utils.tupleToString(c))
	(a, b, s) = c
	print(String(a) + " " + String(b) + " " + s)
	print(Utils.tupleToString(d))
	(a, b, s) = d
	print(String(a) + " " + String(b) + " " + s)
	exit(EXIT_SUCCESS)
}
main()
