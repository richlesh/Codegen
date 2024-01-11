#!/usr/bin/env swift;
import Foundation
import Utils

func testfunc(_ i:Double) throws -> Double {
	if i < 0 {
		throw BaseError("message")
	}
	return sqrt(i)
}

func main() -> Void {
	var i:Double = 3
	do {
		try i = testfunc(i)
		print(String(i))
	} catch _ as RuntimeError {
		print("Runtime Exception")
	} catch _ as BaseError {
		print("Basic Exception")
	} catch {
		print("... Exception")
	}
	exit(EXIT_SUCCESS)
}
main()
