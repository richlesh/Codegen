#!/usr/bin/env swift;
import Foundation

func main() -> Void {
	var i:Int = 10
	while i > 0 {
		print(String(i))
		i -= 1
	}
	repeat {
		print(String(i))
		i += 1
	} while (i < 10)
	exit(EXIT_SUCCESS)
}
main()
