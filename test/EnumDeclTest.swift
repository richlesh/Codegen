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
	case monday
	case tuesday
	case wednesday
	case thursday
	case friday
	case saturday
	case sunday
}

func main() -> Void {
	print(ColorRedGreenBlue.greenBlue)
	print(String(describing: ColorRedGreenBlue.greenBlue))
	print(String(ColorRedGreenBlue.greenBlue.rawValue))
	print(ColorRedGreenBlue.blue)
	print(String(describing: ColorRedGreenBlue.blue))
	print(String(ColorRedGreenBlue.blue.rawValue))
	print(DaysOfWeek.tuesday)
	print(String(describing: DaysOfWeek.thursday))
	exit(EXIT_SUCCESS)
}
main()
