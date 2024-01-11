#!/usr/bin/env swift;
import Foundation

var i:Int = 32, j:Int = -64

func main() -> Void {
	let f:Double = 32.0, h:Double = -128.0
	let s:String = "Hello"
	print(String(i) + String(j), terminator: "")
	print(String(f) + String(h))
	print(s)
	print(String(i) + s + String(f), terminator: "")
	print()
	print(s + String(h) + String(j), terminator: "")
	print()
	i = 64
	j = 128
	print(String(i) + String(j) + "Goodbye")
	print("Goodbye" + String(h) + String(f))
	exit(EXIT_SUCCESS)
}
main()
