<<<<<<<<<<<<<<<<<<<< File
#!/usr/bin/env swift;
import Foundation

<<<<<<<<<<<<<<<<<<<< Comments
#!/usr/bin/env swift;
import Foundation

// This is a comment
/******************************************************************************
 * This is a
 * multi-line
 * comment
 *****************************************************************************/
<<<<<<<<<<<<<<<<<<<< ScalarDecl
#!/usr/bin/env swift;
import Foundation

var i:Int = 32, j:Int = -64, k:Int
class Class1 {
	static var s:String, t:String = "hello", u:String = "bye"
}

// Begin Main
var f:Double = 32.0, g:Double, h:Double = -128.0

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<< ListDecl
#!/usr/bin/env swift;
import Foundation

var a:[Int] = Array(repeating: 0, count: 32)
var b:[Int] = a
var c:[Int] = [1, 2, 3, 4]
var d:[Int] = [1, 5, 9]
var e:[Int] = []

class Class1 {
	var a:[Int] = Array(repeating: 0, count: 32)
	var b:[Int] = a
	var c:[Int] = [1, 2, 3, 4]
	var d:[Int] = [1, 5, 9]
	var e:[Int] = []
}

// Begin Main
var a:[Int] = Array(repeating: 0, count: 32)
var b:[Int] = a
var c:[Int] = [1, 2, 3, 4]
var d:[Int] = [1, 5, 9]
var e:[Int] = []

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<< MapDecl
#!/usr/bin/env swift;
import Foundation

var a:[String: Int] = [:]
var b:[String: Int] = a
var c:[String: Int] = [
	"a": 1,
	"b": 2,
	"c": 3
]
var d:[String: Int] = [
	"a": 1,
	"b": 5,
	"c": 9
]

class Class1 {
	private var a:[String: Int] = [:]
	private var b:[String: Int] = a
	private var c:[String: Int] = [
		"a": 1,
		"b": 2,
		"c": 3
	]
	private var d:[String: Int] = [
		"a": 1,
		"b": 5,
		"c": 9
	]
}

// Begin Main
var a:[String: Int] = [:]
var b:[String: Int] = a
var c:[String: Int] = [
	"a": 1,
	"b": 2,
	"c": 3
]
var d:[String: Int] = [
	"a": 1,
	"b": 5,
	"c": 9
]

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<< TupleDecl
#!/usr/bin/env swift;
import Foundation

var c = (1, 3.1415, "hello")
var d = (1, 3.1415, "hello")

class Class1 {
	var c = (1, 3.1415, "hello")
	var d = (1, 3.1415, "hello")
}

// Begin Main
var c = (1, 3.1415, "hello")
var d = (1, 3.1415, "hello")
var a:Int
var b:Double
var s:String
(a, b, s) = c

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<< ClassDecl
#!/usr/bin/env swift;
import Foundation

class Class1 {
	enum Color : Int {
		case RED
		case GREEN
		case BLUE
	}
// comment 1
	var s:String
/******************************************************************************
 * 		line 1
 * 		line 2
 * 		line 3
 *****************************************************************************/
	private var i:Int = 326
	private init(_ x:Int, _ s:String) {
		i = x
		self.s = s
	}
	private func getInt() -> Int {
		return i
	}
	private func getString() -> String {
		return s
	}
}

// Begin Main
var o:Class1 = Class1(3, "Hello")
var a:Int = o.getInt()
var s:String = o.getString()

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<< FuncDecl
#!/usr/bin/env swift;
import Foundation

func Func1(_ a:Int, _ b:Bool) -> Int {
	return b ? a : 0
}

// Begin Main
var a:Int = Func1(326, true)
a = Func1(326, false)

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<< Case
#!/usr/bin/env swift;
import Foundation

let AN_INT_CONST:Int = 3
func func1AndFunc2(_ anInt:Int, _ aBool:Bool) -> Int {
	return aBool ? anInt : 0
}
enum ColorRedGreenBlue : Int {
	case redGreen
	case greenBlue
	case blueGreen
}
class ClassOneTwo {
	public var aStringMember:String
	private var anIntMember:Int = 326
	private init(_ xArg:Int, _ sArg:String) {
		anIntMember = xArg
		self.s = sArg
	}
	private func getInt() -> Int {
		return anIntMember
	}
	private func getString() -> String {
		return aStringMember
	}
}

// Begin Main
var abcDef:Int = func1AndFunc2(326, true)
abcDef = func1AndFunc2(326, false)
abcDef = AN_INT_CONST
var anObject:ClassOneTwo = ClassOneTwo(3, "Hello")
var anInt:Int = anObject.getInt()
var aString:String = anObject.getString()
var colorRedGreenBlue:ColorRedGreenBlue = ColorRedGreenBlue.greenBlue

exit(EXIT_SUCCESS)
<<<<<<<<<<<<<<<<<<<<
