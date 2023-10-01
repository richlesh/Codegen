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
var globalChar:String
var globalShort:Int16
var globalInt16:Int16
var globalInt:Int
var globalInt32:Int32
var globalLong:Int64
var globalInt64:Int64
var globalDouble:Double
var globalString:String
var globalGetByte:UInt8
var globalCodepoint:Int
let GLOBAL_BOOL_CONST:Bool = false
let GLOBAL_BYTE_CONST:UInt8 = 0x7F
let GLOBAL_CHAR_CONST:String = "a"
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
	case red
	case green
	case blue
}

enum Days : Int {
	case mon = 1
	case tue = 2
	case wed = 3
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
}

// Begin Main
var localBool:Bool = true
var localInt:Int32
var localDouble:Double = 1.23
var localString:String = "Hello"
var localException:BaseError
let constInt32:Int32 = 326
let constInt64:Int64 = 3261963
let constDouble:Double = 3.1415926
let constString:String = "Goodbye"
var boolList:[Bool] = []
var intList:[Int] = []
var codepointList:[Int] = []
var exceptionList:[BaseError] = []
var intMap:[String: Int] = [:]
var exceptionMap:[String: BaseError] = [:]
var twoTuple:(Int, String)
var threeTuple:(String, Double, BaseError)
var reggie:NSRegularExpression = NSRegularExpression(##"^.*x$"##, options: [.caseInsensitive])
var c:Color = Color.red
var t:Temperature = Temperature(0.0)
print("Temperature Count: " + String(Temperature.getCount()))
var int2dList:[[Int]] = []
var mapList:[[String: Color]] = []
var tupleList:[(String, Int, Double)] = []
var listMap:[String: [Int]] = [:]
var mapMap:[String: [String: Double]] = [:]
var tupleMap:[String: (String, Int)] = [:]
var fancyTuple:([Int], [String: Temperature], (String, Int, Double))

localInt = 0x7FFFFFFF
print("localInt: " + String(localInt))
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
print("boolList: " + String(boolList.count))
print("intList: " + String(intList.count))
print("codepointList: " + String(codepointList.count))
print("exceptionList: " + String(exceptionList.count))
print("intMap: " + String(intMap.count))
print("exceptionMap: " + String(exceptionMap.count))

exit(EXIT_SUCCESS)

