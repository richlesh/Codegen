#!/usr/bin/env swift;
import Foundation

let i:Int = 32
let j:Int = -64
let k:Int = 60 * 60 * 24
let m:Int = Int(326 / 2)
class Class1 {
	public static var pi:Int = 3
	public static var s:UInt8 = 40
	public static var t:Int16 = 326
	public static var u:Int64 = 3261963
}

func main() -> Void {
	let f:Double = 32.0
	let g:Double = 0.0
	let h:Double = -128.0
	print(String(Class1.s) + " " + String(Class1.t) + " " + String(Class1.u))
	print(String(i) + " " + String(j) + " " + String(k) + " " + String(m))
	print(String(f) + " " + String(g) + " " + String(h) + " " + String(Class1.pi))
	exit(EXIT_SUCCESS)
}
main()
