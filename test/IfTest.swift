#!/usr/bin/env swift;
import Foundation

func main() -> Void {
	let f:Double = 32.0
	if f < 64 {
		print("Less")
	}
	if f < 64 {
		print("Less")
	} else {
		print("Equal or More")
	}
	if f < 64 {
		print("Less")
	} else if f > 64 {
		print("More")
	} else {
		print("Equal")
	}
	exit(EXIT_SUCCESS)
}
main()
