#!/usr/bin/env swift;
/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation
import Utils

class Temperature {
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	private var temperatureInCelsius:Double
	private static let celsiusToKelvin:Double = 273.15
	private static let fahrenheitToRankine:Double = 459.67

	private var privateInt:Int
	private static var privateStaticInt:Int = 2
	private static let privateStaticFinalInt:Int = 4
	var protectedInt:Int
	static var protectedStaticInt:Int = 2
	static let protectedStaticFinalInt:Int = 4
	public var publicInt:Int
	public static var publicStaticInt:Int = 2
	public static let publicStaticFinalInt:Int = 4

	public static let kelvinToRankine:Double = 1.8

	public static func ratioRankineOverKelvin() -> Double {
		return Temperature.kelvinToRankine
	}

// Constructor
	public init(_ tempInCelsius:Double) {
		self.temperatureInCelsius = tempInCelsius
		privateInt = 5
		protectedInt = 6
		publicInt = 7
	}

// Celsius getter
	public func getCelsius() -> Double {
		return self.temperatureInCelsius
	}

// Celsius setter
	public func setCelsius(_ temperatureInCelsius:Double) -> Void {
		self.temperatureInCelsius = temperatureInCelsius
	}

// Kelvin getter
	public func getKelvin() -> Double {
		return getCelsius() + Temperature.celsiusToKelvin
	}

// Kelvin setter
	public func setKelvin(_ k:Double) -> Void {
		setCelsius(k - Temperature.celsiusToKelvin)
	}

// Rankine getter
	public func getRankine() -> Double {
		return self.getKelvin() * Temperature.kelvinToRankine
	}

// Rankine setter
	public func setRankine(_ r:Double) -> Void {
		setKelvin(r / Temperature.ratioRankineOverKelvin())
	}

// Fahrenheit getter
	public func getFahrenheit() -> Double {
		return self.getRankine() - Temperature.fahrenheitToRankine
	}

// Fahrenheit setter
	public func setFahrenheit(_ f:Double) -> Void {
		setRankine(f + Temperature.fahrenheitToRankine)
	}

}

class Stack {
	private var stack:[Int] = []
	private static let classStack:[Int] = []

	public init() {
		stack = []
	}

	public func push(_ i:Int) -> Void {
		stack.append(i)
	}

	public func pop() -> Int {
		return stack.removeLast()
	}

	public func peek() -> Int {
		return stack.last!
	}

	public func size() -> Int {
		return stack.count
	}

	public static func classSize() -> Int {
		return Stack.classStack.count
	}

	public func setStack(_ i:Int, _ v:Int) -> Void {
		if stack.count > i {
			stack[i] = v
		}
	}

	public func getStack(_ i:Int) -> Int {
		if stack.count > i {
			return stack[i]
		} else {
			return 0
		}
	}
}

class Dictionary {
	private var dictionary:[String: String] = [:]
	private static let publicDictionary:[String: String] = [:]

	public init() {
		dictionary = [:]
	}

	public func add(_ name:String, _ phone:String) -> Void {
		dictionary[name] = phone
	}

	public func find(_ name:String) -> String {
		return dictionary[name]!
	}
}

enum Rank : Int {
	case Private
	case Captain
	case General
}

class NameAndRank {
	private var data:(String, Rank)!
	private static let staticData = ("Bubba", Rank.General)
	private var rank:Rank
	private var dict:Dictionary

	public init(_ name:String, _ rank:Rank) {
		var d:Dictionary = Dictionary()
		d.add(name, "555-5555")
		data = (name, rank)
		self.rank = rank
		dict = d
	}

	public func get() -> (String, Rank) {
		return data
	}

	public func getRank() -> Rank {
		return rank
	}

	public func toString() -> String {
		var result:String = ""
		switch data.1 {
			case Rank.Private:
				result = "Private "
			case Rank.Captain:
				result = "Captain "
			case Rank.General:
				result = "General "
		}
		return result + data.0
	}
}

enum Color : Int {
	case Red
	case Green
	case Blue
}

func passColorFunction(_ c:Color) -> String {
	var result:String = ""
	switch c {
		case Color.Red:
			result = "red"
		case Color.Green:
			result = "green"
		case Color.Blue:
			result = "blue"
	}
	return result
}

func returnColorFunction(_ i:Int) -> Color {
	var result:Color
	switch i {
		case 10:
			result = Color.Green
		case 20:
			result = Color.Blue
		default:
			result = Color.Red
	}
	return result
}

func main() -> Void {
	var t:Temperature = Temperature(0.0)

	t.setFahrenheit(-40.0)
	print(Utils.format("Celcius: {0}", t.getCelsius()))
	print(Utils.format("Kelvin: {0}", t.getKelvin()))
	print(Utils.format("Fahrenheit: {0}", t.getFahrenheit()))
	print(Utils.format("Rankine: {0}", t.getRankine()))
	print(Utils.format("KELVIN_TO_RANKINE: {0}", Temperature.kelvinToRankine))
	print(Utils.format("Rankine/Kelvin: {0}", Temperature.ratioRankineOverKelvin()))
	print()

	var stack:Stack = Stack()
	stack.push(1)
	stack.push(2)
	stack.push(3)
	print(String(stack.pop()))
	print(String(stack.pop()))
	print(String(stack.pop()))

	var dict:Dictionary = Dictionary()
	dict.add("Rich", "555-5555")
	print(dict.find("Rich"))

	var nar:NameAndRank = NameAndRank("Rich", Rank.General)
	var narTuple = nar.get()
	print(nar.toString())

	var c:Color = Color.Red
	if c == Color.Red {
		print("RED")
	}

	c = Color.Blue
	if c == Color.Red {
		print("RED")
	} else if c == Color.Green {
		print("GREEN")
	} else if c == Color.Blue {
		print("BLUE")
	}

	print(passColorFunction(c))
	print(passColorFunction(Color.Green))
	print(String(describing: returnColorFunction(10)))
	print(String(describing: returnColorFunction(5)))
	exit(EXIT_SUCCESS)
}
main()

