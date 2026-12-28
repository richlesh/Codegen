#!/usr/bin/env swift;
import Foundation

let i:Int = 32
let j:Int = -64

func main() -> Void {
	let b:Bool = true
	let B:Bool = false
	let f:Double = 32.0
	let h:Double = -128.0
	let s:String = "Hello"
	print((b ? "TRUE" : "FALSE") + " " + (B ? "TRUE" : "FALSE"))
	print(String(i) + " " + String(j), terminator: "")
	print(String(f) + " " + String(h))
	print(s)
	print(String(i) + " " + s + " " + String(f), terminator: "")
	print()
	print(s + " " + String(h) + " " + String(j), terminator: "")
	print()
	print(String(i) + " " + String(j) + " " + "Goodbye")
	print("Goodbye" + " " + String(h) + " " + String(f))
	exit(EXIT_SUCCESS)
}
main()
