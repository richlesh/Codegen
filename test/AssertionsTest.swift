#!/usr/bin/env swift;
import Foundation

func testfunc(_ i:Double) -> Double {
	let j:Double = sqrt(i)
	return j
}

func main() -> Void {
	var i:Double = 3.0
	i = testfunc(i)
	print(String(i))
	assert(i > 0.0, "i > 0.0")
	assert(i > 0.0, "i > 0.0")
	assert(i > 0.0, "i > 0.0")
	assert(i > 0.0, "i > 0.0")
	assert(i < 0.0, "i must be negative!")
	exit(EXIT_SUCCESS)
}
main()
