#!/usr/bin/env swift;
/******************************************************************************
 * This program tests lists.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation
import Utils

let globalStringList:[String] = ["ABC", "DEF", "GHI"]
let constGlobalInt16List:[Int16] = [1, 2, 3]
let globalBoolList:[Bool] = [true, false]
let constGlobalInt64List:[Int64] = [1, 2, 3]
let constGlobalDoubleList:[Double] = [1.1, 2.2, 3.3, 4.4]

func bubbaListFunc(_ x:Int) -> [Int] {
	var list:[Int] = []
	for i:Int in 1...x {
		list.append(i)
	}
	return list
}

func bubbaPassListFunc(_ list:[Double]) -> Int {
	return list.count
}

func bubbaPassListFunc2(_ list:inout [Double]) -> Void {
	let SIZE:Int = list.count
	for x:Int in 0..<SIZE {
		list[x] *= 2.0
	}
}

func bubbaPassListFunc3(_ list:[Double]) -> [Double] {
	let SIZE:Int = list.count
	var newList:[Double] = Array(repeating: 0, count: SIZE)
	for x:Int in 0..<SIZE {
		newList[x] = list[x] * 3.0
	}
	return newList
}

func recursiveFunc(_ list:[Int], _ which:Int) -> Void {
	let SIZE:Int = list.count
	if which < SIZE {
		print(String(list[which]))
		recursiveFunc(list, which + 1)
	}
}

func bubbaTestMacros(_ doubleList:inout [Double]) -> Void {
	print(Utils.listToString(doubleList))
	print("Contains 1.1: " + String(doubleList.contains(1.1)))
	print("Contains 2.2: " + String(doubleList.contains(2.2)))

	print("Push/Pop")
	print("Before isEmpty: " + String(doubleList.isEmpty))
	print("First: " + String(doubleList.first!))
	print("Last: " + String(doubleList.last!))
	doubleList.removeAll()
	print("After isEmpty: " + String(doubleList.isEmpty))

	for x:Double in stride(from: 0.0, to: 10.0, by: 1) {
		doubleList.append(x)
	}
	var size:Int = doubleList.count
	print(Utils.listToString(doubleList))
	for _:Int in 0..<size {
		print(" " + String(doubleList.removeLast()), terminator: "")
	}
	print()

	print("Shift/Unshift")
	doubleList.removeAll()
	for x:Double in stride(from: 0.0, to: 10.0, by: 1) {
		doubleList.insert(x, at: 0)
	}
	size = doubleList.count
	print(Utils.listToString(doubleList))
	for _:Int in 0..<size {
		print(" " + String(doubleList.removeFirst()), terminator: "")
	}
	print()

}

// This is main

func main() -> Void {
	var intList:[Int] = Array(repeating: 0, count: 5)
	var doubleList:[Double] = [3.1, 3.2, 3.3]
	var constInt64List:[Int64] = [10, 11, 12]
	var int32List:[Int32] = [10, 9, 8]
	var int16List:[Int16] = [1, 2, 3]

	print("globalStringList size: " + String(globalStringList.count))
	for x in globalStringList {
		print(" " + x, terminator: "")
	}
	print()

	print("constGlobalInt16List size: " + String(constGlobalInt16List.count))
	for x in constGlobalInt16List {
		print(" " + String(x), terminator: "")
	}
	print()

	print("globalBoolList size: " + String(globalBoolList.count))
	for x in globalBoolList {
		print(" " + String(x), terminator: "")
	}
	print()

	print("constGlobalInt64List size: " + String(constGlobalInt64List.count))
	for x in constGlobalInt64List {
		print(" " + String(x), terminator: "")
	}
	print()

	print("intList size: " + String(intList.count))
	print(Utils.listToString(intList))

	print("doubleList size: " + String(doubleList.count))
	print(Utils.listToString(doubleList))

	print("constInt64List size: " + String(constInt64List.count))
	print(Utils.listToString(constInt64List))

	print("int32List size: " + String(int32List.count))
	print(Utils.listToString(int32List))

	print("int16List size: " + String(int16List.count))
	print(Utils.listToString(int16List))

	var doubleList2:[Double] = [1.1, 2.2, 3.3]
	doubleList = doubleList2
	print("doubleList size: " + String(doubleList.count))
	print(Utils.listToString(doubleList))
	print()

	print("Double everything")
	for x:Int in 0..<doubleList.count {
		doubleList[x] *= 2.0
	}
	print(Utils.listToString(doubleList))
	print()

	print("Contains 1.1: " + String(doubleList.contains(1.1)))
	print("Contains 2.2: " + String(doubleList.contains(2.2)))

	print("Push/Pop")
	print("Before isEmpty: " + String(doubleList.isEmpty))
	print("First: " + String(doubleList.first!))
	print("Last: " + String(doubleList.last!))
	doubleList.removeAll()
	print("After isEmpty: " + String(doubleList.isEmpty))

	for x:Double in stride(from: 0.0, to: 10.0, by: 1) {
		doubleList.append(x)
	}
	var size:Int = doubleList.count
	print(Utils.listToString(doubleList))
	for _:Int in 0..<size {
		print(" " + String(doubleList.removeLast()), terminator: "")
	}
	print()

	print("Shift/Unshift")
	doubleList.removeAll()
	for x:Double in stride(from: 0.0, to: 10.0, by: 1) {
		doubleList.insert(x, at: 0)
	}
	size = doubleList.count
	print(Utils.listToString(doubleList))
	for _:Int in 0..<size {
		print(" " + String(doubleList.removeFirst()), terminator: "")
	}
	print()

	print("Typecast list")
	int32List = [1, 4, 9]
	print("int32List size: " + String(int32List.count))
	print(Utils.listToString(int32List))

	print("bubbaListFunc(5)")
	var bubbaList:[Int] = bubbaListFunc(5)
	print(Utils.listToString(bubbaList))

	recursiveFunc(bubbaList, 0)

	print("bubbaPassListFunc")
	doubleList = constGlobalDoubleList
	print(String(bubbaPassListFunc(doubleList)))

	print("bubbaPassListFunc2")
	doubleList = constGlobalDoubleList
	bubbaPassListFunc2(&doubleList)
	size = doubleList.count
	print(Utils.listToString(doubleList))

	print("bubbaPassListFunc3")
	doubleList = constGlobalDoubleList
	doubleList2 = bubbaPassListFunc3(doubleList)
	size = doubleList.count
	print(Utils.listToString(doubleList))
	size = doubleList2.count
	print(Utils.listToString(doubleList2))

	print("bubbaTestMacros")
	var macroList:[Double] = [1.0, 1.1, 2.0, 3.0]
	bubbaTestMacros(&macroList)
	print(Utils.listToString(macroList))
	exit(EXIT_SUCCESS)
}
main()

