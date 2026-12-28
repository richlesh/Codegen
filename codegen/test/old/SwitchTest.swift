#!/usr/bin/env swift;
import Foundation

func Func1(_ i:Int) -> Void {
	switch i {
		case 1:
			print(String(1))
		case 2:
			print(String(2))
		default:
			break
	}
}
func Func2(_ c:String) -> Void {
	switch c {
		case "A", "B", "C":
			print("ABC")
		case "D", "E", "F":
			print("DEF")
		default:
			print("Default")
	}
}
func Func3(_ s:String) -> Void {
	if (s == "Hello") {
		print("Hello")
	} else if (s == "Goodbye" || s == "Adios") {
		print("Chao")
	} else {
		print("Default")
	}
}

func main() -> Void {
	var i:Int = 1
	Func1(i)
	i = 2
	Func1(i)
	var c:String = "A"
	Func2(c)
	c = "B"
	Func2(c)
	c = "C"
	Func2(c)
	Func2("D")
	Func2("E")
	Func2("F")
	Func2("G")
	var s:String = "Hello"
	Func3(s)
	s = "Adios"
	Func3(s)
	Func3("Nothing")
	exit(EXIT_SUCCESS)
}
main()
