#!/usr/bin/env swift;
import Foundation
import Utils

let AN_INT_CONST:Int = 3
func func1AndFunc2(_ anInt:Int, _ aBool:Bool) -> Int {
	return aBool ? anInt : 0
}
enum ColorRedGreenBlue : Int {
	case redGreen
	case greenBlue
	case blueGreen
	case red = 10
	case green
	case blue
}
class ClassOneTwo {
	public var aStringMember:String
	private var anIntMember:Int
	private static let aClassMember:Int = 326
	public init(_ xArg:Int, _ sArg:String) {
		anIntMember = xArg
		self.aStringMember = sArg
	}
	public func getInt() -> Int {
		return anIntMember
	}
	public func getString() -> String {
		return aStringMember
	}
}

func main() -> Void {
	var abcDef:Int = func1AndFunc2(326, true)
	print(String(abcDef))
	abcDef = func1AndFunc2(326, false)
	print(String(abcDef))
	abcDef = AN_INT_CONST
	print(String(abcDef))
	let anObject:ClassOneTwo = ClassOneTwo(3, "Hello")
	let anInt:Int = anObject.getInt()
	let aString:String = anObject.getString()
	let colorRedGreenBlue:ColorRedGreenBlue = ColorRedGreenBlue.greenBlue
	print(String(abcDef))
	print(String(anInt))
	print(aString)
	print(String(describing: colorRedGreenBlue))
	print(String(ColorRedGreenBlue.blue.rawValue))
	exit(EXIT_SUCCESS)
}
main()
