#!/usr/bin/env swift;
import Foundation

func Func1(_ a:Int, _ b:Bool) -> Int {
	return b ? a : 0
}
func Func2(_ s:String) -> String {
	return s + "!"
}

func main() -> Void {
	var a:Int = Func1(326, true)
	print(String(a))
	a = Func1(326, false)
	print(String(a))
	let s:String = "Hello"
	let s2:String = Func2(s)
	let s3:String = Func2("Goodbye")
	print(s2)
	print(s3)
	exit(EXIT_SUCCESS)
}
main()
