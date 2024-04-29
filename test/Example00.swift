#!/usr/bin/env swift;
/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation
import Utils

var globalBool:Bool
var globalByte:UInt8
var globalShort:Int16
var globalInt16:Int16
var globalInt:Int
var globalInt32:Int32
var globalLong:Int64
var globalInt64:Int64
var globalGetByte:UInt8
var globalCodepoint:Int
let GLOBAL_BOOL_CONST:Bool = false
let GLOBAL_BYTE_CONST:UInt8 = 0x7F
let GLOBAL_CHAR_CONST:Character = "a"
let GLOBAL_SHORT_CONST:Int16 = 32767
let GLOBAL_INT16_CONST:Int16 = 0x7FFF
let GLOBAL_INT_CONST:Int = 2147483647
let GLOBAL_INT32_CONST:Int32 = 0x7FFFFFFF
let GLOBAL_LONG_CONST:Int64 = 9223372036854775807
let GLOBAL_INT64_CONST:Int64 = 0x7FFFFFFF
let GLOBAL_DOUBLE_CONST:Double = 3.141593
let GLOBAL_STRING_CONST:String = "Hello, World"
let GLOBAL_GET_BYTE_CONST:UInt8 = 65
let GLOBAL_CODEPOINT_CONST:Int = 65

enum Color : Int {
	case Red
	case Green
	case Blue
}

enum Days : Int {
	case Mon = 1
	case Tue = 2
	case Wed = 3
}

class Temperature {
	private var temperatureInCelsius:Double
	private static var count:Int = 0

	public init(_ tempInCelsius:Double) {
		Temperature.incrCount()
		temperatureInCelsius = tempInCelsius
	}

	public func getCelsius() -> Double {
		return temperatureInCelsius
	}

	public func getFahrenheit() -> Double {
		return temperatureInCelsius * 9.0 / 5.0 + 32.0
	}

	public func setCelsius(_ c:Double) -> Void {
		temperatureInCelsius = c
	}

	public func setFahrenheit(_ f:Double) -> Void {
		temperatureInCelsius = (f - 32.0) * 5.0 / 9.0
	}

	public static func getCount() -> Int {
		return Temperature.count
	}

	public static func incrCount() -> Void {
		Temperature.count = Temperature.count + 1
	}

	public func toString() -> String {
		let s:String = String("Temperature(") + String(temperatureInCelsius) + ")"
		return s
	}
}

func main() -> Void {
	var localBool:Bool = true
	var localInt:Int32 = 0
	var localDouble:Double = 1.23
	var localString:String = "Hello"
	let constInt32:Int32 = 326
	let constInt64:Int64 = 3261963
	let constDouble:Double = 3.1415926
	let constString:String = "Goodbye"
	var boolList:[Bool] = [true, false]
	var intList:[Int] = [1, 2, 3]
	var codepointList:[Int] = [100, 200, 300]
	var stringList:[String] = ["abc", "def"]
	var intMap:[String: Int] = [
		"Hello": 326,
		"Goodbye": 623
	]
	let twoTuple = (326, "Chao")
	let threeTuple = ("Hello", 3.1415, 326)
	let _:NSRegularExpression = NSRegularExpression(##"^.*x$"##, options: [.caseInsensitive])
	let c:Color = Color.Red
	var t:Temperature = Temperature(0.0)
	print("Temperature Count: " + String(Temperature.getCount()))
	let int2dList:[[Int]] = []
	let mapList:[[String: Color]] = []
	let tupleList:[(String, Int, Double)] = []
	let listMap:[String: [Int]] = [:]
	let mapMap:[String: [String: Double]] = [:]
	let tupleMap:[String: (String, Int)] = [:]
	let listTuple = (326, intList)
	let mapTuple = (326, intMap)
	let tupleTuple = (326, twoTuple)
	let fancyTuple = (intList, stringList, intMap, ("Goodbye", 1963, 3.1415926))

	print("localBool: " + String(localBool))
	localBool = false
	print("localBool: " + String(localBool))
	print("localInt: " + String(localInt))
	localInt = 0x7FFFFFFF
	print("localInt: " + String(localInt))
	print("localDouble: " + String(localDouble))
	localDouble = 4.56
	print("localDouble: " + String(localDouble))
	print("localString: " + localString)
	localString = "Goodbye"
	print("localString: " + localString)
	localInt = -0x7FFFFFFF
	print("localInt: " + String(localInt))
	localInt = -0x80000000
	print("localInt: " + String(localInt))
	localInt = ~(-0x80000000)
	print("localInt: " + String(localInt))
	localInt = -0x1
	print("localInt: " + String(localInt))
	localInt = -0x1
	print("localInt: " + String(localInt))

	localBool = false
	print("localBool: " + String(localBool))
	localDouble = 3.14
	print("localDouble: " + String(localDouble))
	localString = "Aloha"
	print("localString: " + localString)
	print("constInt32: " + String(constInt32))
	print("constInt64: " + String(constInt64))
	print("constDouble: " + String(constDouble))
	print("constString: " + constString)
	print("c: " + String(describing: c))
	print("reggie: " + "regex")
	print("t: " + t.toString())

	print("boolList size: " + String(boolList.count))
	boolList.append(false)
	boolList.append(true)
	print("boolList size: " + String(boolList.count))
	print("boolList: " + Utils.listToString(boolList))

	print("intList size: " + String(intList.count))
	intList.append(4)
	intList.append(5)
	intList.append(6)
	print("intList size: " + String(intList.count))
	print("intList: " + Utils.listToString(intList))

	print("codepointList size: " + String(codepointList.count))
	codepointList.append(Utils.ord("1"))
	codepointList.append(Utils.ord("2"))
	codepointList.append(Utils.ord("3"))
	print("codepointList size: " + String(codepointList.count))
	print("codepointList: " + Utils.listToString(codepointList))

	print("stringList size: " + String(stringList.count))
	stringList.append("ghi")
	print("stringList size: " + String(stringList.count))
	print("stringList: " + Utils.listToString(stringList))

	print("intMap size: " + String(intMap.count))
	intMap["red"] = 1
	intMap["blue"] = 2
	intMap["blue"] = 3
	print("intMap size: " + String(intMap.count))
	print("intMap: " + Utils.mapToString(intMap))

	print(Utils.tupleToString(twoTuple))
	print(Utils.tupleToString(threeTuple))
	print(Utils.tupleToString(listTuple))
	print(Utils.tupleToString(mapTuple))
	print(Utils.tupleToString(tupleTuple))
	print(Utils.tupleToString(fancyTuple))

	print(Utils.listToString(int2dList))
	print(Utils.listToString(mapList))
	print(Utils.listToString(tupleList))
	print(Utils.mapToString(listMap))
	print(Utils.mapToString(mapMap))
	print(Utils.mapToString(tupleMap))

	exit(EXIT_SUCCESS)
}
main()

