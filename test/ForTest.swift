#!/usr/bin/env swift;
import Foundation

func main() -> Void {
	var i:Int = 10
	for i:Int in 0...10 {
		print(String(i))
	}
	for j:Int64 in stride(from: 0, to: 10, by: 2) {
		print(String(j))
	}
	for d:Double in stride(from: 0.0, to: 10.0, by: 1) {
		print(String(d))
	}
i = 0
	while i < 10 {
		if i == 5 {
			break
		}
		print(String(i))
		i += 1
	}
var j:Int64 = 10
	while j > 0 {
		if i == 5 {
			j -= 1
			continue
		}
		print(String(j))
		j -= 1
	}
	exit(EXIT_SUCCESS)
}
main()
