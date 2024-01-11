#!/usr/bin/env swift;
import Foundation

func main() -> Void {
	var i:Int = 10
	let c:String = "A"
	let s:String = "Hello"
	switch i {
		case 1:
			i += 1
		case 2:
			i += 2
		default:
			break
	}
	switch c {
		case "A", "B", "C":
			i += 1
		case "D", "E", "F":
			i += 2
		default:
			i += 3
	}
	if (s == "Hello") {
		i += 1
	} else if (s == "Goodbye" || s == "Adios") {
		i += 2
	} else {
		i += 3
	}
	exit(EXIT_SUCCESS)
}
main()
