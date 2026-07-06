#!/usr/bin/env swift;
import Foundation
import Utils

let sa:[Int] = [1, 2, 3]
let sb:[Int] = sa
let sc:[Int] = [1, 4, 9]
let sd:[Int] = Array(repeating: 0, count: 10)
let se:[Int] = []

class Class1 {
	private var ma:[Int] = []
	private var mb:[Int] = []
	private var mc:[Int] = []
	public init() {
		ma = []
		mb = [1, 2, 3, 4]
		mc = [1, 5, 9]
	}
}

func main() -> Void {
	var a:[Int] = Array(repeating: 0, count: 16)
	a.append(10)
	a.append(20)
	a.append(30)
	a.removeLast()
	var b:[Int] = a
	let c:[Int] = [1, 2, 3, 4]
	let d:[Int] = [1, 4, 9, 16]
	let e:[Int] = []
	var f:[Int] = a

	b[0] = 1
	b[1] = 2
	f[0] = 3
	print(Utils.listToString(sa))
	print(Utils.listToString(sb))
	print(Utils.listToString(sc))
	print(Utils.listToString(sd))
	print(Utils.listToString(se))

	print(Utils.listToString(a))
	print(Utils.listToString(b))
	print(Utils.listToString(c))
	print(Utils.listToString(d))
	print(Utils.listToString(e))
	print(Utils.listToString(f))
	exit(EXIT_SUCCESS)
}
main()
