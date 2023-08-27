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
var globalChar:Character
var globalShort:Int16
var globalInt16:Int16
var globalInt:Int
var globalInt32:Int32
var globalLong:Int64
var globalInt64:Int64
var globalDouble:Double
var globalString:String
var globalGetByte_T:UInt8
var globalCodePoint_T:Int
let globalBoolConst:Bool = false
let globalByteConst:UInt8 = 0x7F
let globalCharConst:Character = "a"
let globalShortConst:Int16 = 32767
let globalInt16Const:Int16 = 0x7FFF
let globalIntConst:Int = 2147483647
let globalInt32Const:Int32 = 0x7FFFFFFF
let globalLongConst:Int64 = 9223372036854775807
let globalInt64Const:Int64 = 0x7FFFFFFF
let globalDoubleConst:Double = 3.141593
let globalStringConst:String = "Hello, World"
let globalGetByte_TConst:UInt8 = 65
let globalCodePoint_TConst:Int = 65

enum Color : Int {
	case red
	case green
	case blue
}

class Temperature {
	private var temperatureInCelsius:Double = 0.0

	public init(_ tempInCelsius:Double) {
		temperatureInCelsius = tempInCelsius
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
var int2DList:[[Int]] = []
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

print("localBool: " + String(localBool))
print("localDouble: " + String(localDouble))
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

