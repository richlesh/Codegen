#!/usr/bin/env swift;
import Foundation

enum ColorRedGreenBlue : Int {
	case redGreen
	case greenBlue
	case blueGreen
	case red = 10
	case green
	case blue
}
enum DaysOfWeek : Int {
	case monday = 0
	case tuesday
	case wednesday
	case thursday
	case friday
	case saturday
	case sunday
}

func main() -> Void {
	print(String(describing: ColorRedGreenBlue.greenBlue))
	var value:Int = ColorRedGreenBlue.greenBlue.rawValue
	print(String(value))
	print(String(describing: ColorRedGreenBlue.blue))
	value = ColorRedGreenBlue.blue.rawValue
	print(String(value))
	print(String(describing: DaysOfWeek.tuesday))
	value = DaysOfWeek.thursday.rawValue
	print(String(value))
	let dow:DaysOfWeek = DaysOfWeek.wednesday
	print(String(describing: dow))
	value = dow.rawValue
	print(String(value))
	let color:ColorRedGreenBlue = ColorRedGreenBlue(rawValue: 12)!
	print(String(describing: color))
	value = color.rawValue
	print(String(value))
	let dow2:DaysOfWeek = DaysOfWeek(rawValue: 3)!
	print(String(describing: dow2))
	value = dow2.rawValue
	print(String(value))
	var b:Bool = dow == dow2
	print((b ? "TRUE" : "FALSE"))
	b = dow == DaysOfWeek.wednesday
	print((b ? "TRUE" : "FALSE"))
	exit(EXIT_SUCCESS)
}
main()
