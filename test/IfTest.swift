#!/usr/bin/env swift;
import Foundation

func Func1(_ f:Double) -> Void {
	if f < 64.0 {
		print("Less")
	}
	if f < 64.0 {
		print("Less")
	} else {
		print("Equal or More")
	}
	if f < 64.0 {
		print("Less")
	} else if f > 64.0 {
		print("More")
	} else {
		print("Equal")
	}
}

func main() -> Void {
	var f:Double = 32.0
	Func1(f)
	f = 64.0
	Func1(f)
	f = 65.0
	Func1(f)
	exit(EXIT_SUCCESS)
}
main()
