#!/usr/bin/env swift;
import Foundation

func Func1(_ a:Int, _ b:Bool) -> Int {
	return b ? a : 0
}

func main() -> Void {
	var a:Int = Func1(326, true)
	a = Func1(326, false)
	print(String(a))
	exit(EXIT_SUCCESS)
}
main()
