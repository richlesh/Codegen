#!/usr/bin/env swift;
import Foundation

func testfunc(_ i:Double) -> Double {
	assert(i >= 0.0, "Sqrt arg must be non-negative!")
	var j:Double
	j = sqrt(i)
	assert(j >= 0.0, "Sqrt result must be non-negative!")
	return j
}

func main() -> Void {
	var i:Double = 3.0
	assert(i == 3.0, "i == 3.0")
	i = testfunc(i)
	assert(i <= 3.0, "i <= 3.0")
	print(String(i))
	exit(EXIT_SUCCESS)
}
main()
