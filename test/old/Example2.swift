#!/usr/bin/env swift;
/******************************************************************************
 * This program tests maps.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation
import Utils

let globalStringMap:[String: String] = [
	"first": "ABC",
	"second": "DEF",
	"third": "GHI"
]
let constGlobalInt32Map:[Int: String] = [
	1: "first",
	2: "second",
	3: "third"
]
let globalBoolMap:[String: Bool] = [
	"true": true,
	"false": false
]
let constGlobalInt64Map:[String: Int64] = [
	"small": 1111,
	"medium": 22222222,
	"large": 333333333333
]
let constGlobalDoubleMap:[String: Double] = [
	"pi": 3.1415926535,
	"e": 2.7182818284,
	"root2": 1.4142135623,
	"phi": 1.6180339887,
	"ln2": 0.6931471805
]

func bubbaMapFunc(_ x:Int) -> [Int: String] {
	var map:[Int: String] = [:]
	var s:String = "X"
	for i:Int in 1...x {
		map[i] = s
		s += "X"
	}
	return map
}

func bubbaPassMapFunc(_ map:[String: Double]) -> Int {
	return map.count
}

func bubbaPassMapFunc2(_ map:inout [String: Double]) -> Void {
	let keys:[String] = Array(map.keys)
	for s in keys {
		let y:Double = map[s]! * 2.0
		map[s] = y
	}
}

func bubbaPassMapFunc3(_ map:[String: Double]) -> [String: Double] {
	var newMap:[String: Double] = [:]
	let keys:[String] = Array(map.keys)
	for s in keys {
		let y:Double = map[s]! * 3.0
		newMap[s] = y
	}
	return newMap
}

// This is main

func main() -> Void {
	let intMap:[Int: String] = [:]
	var doubleMap:[String: Double] = [
		"threepointone": 3.1,
		"threepointtwo": 3.2,
		"threepointthree": 3.3
	]
	let constInt64Map:[String: Int64] = [
		"ten": 10,
		"twenty": 20,
		"thirty": 30
	]
	let int32Map:[Int32: String] = [
		10: "ten",
		9: "nine",
		8: "eight"
	]
	let int16Map:[String: Int] = [
		"one": 1,
		"two": 2,
		"three": 3
	]

	var keys:[String] = Array(globalStringMap.keys)
	print("globalStringMap size: " + String(keys.count))
	print("globalStringMap keys: " + Utils.listToString(keys))
	for x in globalStringMap.keys {
		print(x + " => " + globalStringMap[x]!)
	}
	print()

	var keys2:[Int] = Array(constGlobalInt32Map.keys)
	print("constGlobalInt32Map size: " + String(constGlobalInt32Map.count))
	print("constGlobalInt32Map key size: " + String(keys2.count))
	print("constGlobalInt32Map keys: " + Utils.listToString(keys2))
	for x in constGlobalInt32Map.keys {
		print(String(x) + " => " + constGlobalInt32Map[x]!)
	}
	print()

	print("globalBoolMap size: " + String(globalBoolMap.count))
	for x in globalBoolMap.keys {
		print(x + " => " + String(globalBoolMap[x]!))
	}
	print()

	print("constGlobalInt64Map size: " + String(constGlobalInt64Map.count))
	for x in constGlobalInt64Map.keys {
		print(x + " => " + String(constGlobalInt64Map[x]!))
	}
	print()

	print("constGlobalDoubleMap size: " + String(constGlobalDoubleMap.count))
	for x in constGlobalDoubleMap.keys {
		print(x + " => " + String(constGlobalDoubleMap[x]!))
	}
	print()

	print("intMap size: " + String(intMap.count))
	print(Utils.mapToString(intMap))

	print("doubleMap size: " + String(doubleMap.count))
	print(Utils.mapToString(doubleMap))

	print("constInt64Map size: " + String(constInt64Map.count))
	print(Utils.mapToString(constInt64Map))

	print("int32Map size: " + String(int32Map.count))
	print(Utils.mapToString(int32Map))

	print("int16Map size: " + String(int16Map.count))
	print(Utils.mapToString(int16Map))

	var doubleMap2:[String: Double] = doubleMap
	print("doubleMap2 size: " + String(doubleMap2.count))
	print(Utils.mapToString(doubleMap2))

	print("Double everything: ", terminator: "")
	keys = Array(doubleMap2.keys)
	for x in keys {
		var y:Double = doubleMap2[x]! * 2.0
		doubleMap2[x] = y
	}
	print(Utils.mapToString(doubleMap2))
	print("Original: " + Utils.mapToString(doubleMap))
	print()

	print("Before isEmpty: " + String(doubleMap2.isEmpty))
	doubleMap2.removeAll()
	print("After isEmpty: " + String(doubleMap2.isEmpty))

	print("bubbaMapFunc(5)")
	var bubbaMap:[Int: String] = bubbaMapFunc(5)
	print(Utils.mapToString(bubbaMap))

	print("bubbaPassMapFunc")
	doubleMap = constGlobalDoubleMap
	print(String(bubbaPassMapFunc(doubleMap)))

	print("bubbaPassMapFunc2")
	doubleMap = constGlobalDoubleMap
	bubbaPassMapFunc2(&doubleMap)
	var size:Int = doubleMap.count
	print(Utils.mapToString(doubleMap))
	size = doubleMap2.count
	print(Utils.mapToString(doubleMap2))

	print("bubbaPassMapFunc3")
	doubleMap = constGlobalDoubleMap
	doubleMap2 = bubbaPassMapFunc3(doubleMap)
	size = doubleMap.count
	print("doubleMap size: " + String(size))
	print(Utils.mapToString(doubleMap))
	size = doubleMap2.count
	print("doubleMap2 size: " + String(size))
	print(Utils.mapToString(doubleMap2))

	print("Remove pi")
	doubleMap2.removeValue(forKey: "pi")
	print(Utils.mapToString(doubleMap2))
	print("Remove e")
	doubleMap2.removeValue(forKey: "e")
	print(Utils.mapToString(doubleMap2))
	print("Remove bubba")
	doubleMap2.removeValue(forKey: "bubba")
	print(Utils.mapToString(doubleMap2))

	keys = Array(doubleMap2.keys)
	print(Utils.listToString(keys))
	keys = doubleMap2.keys.sorted()
	print(Utils.listToString(keys))
	exit(EXIT_SUCCESS)
}
main()

