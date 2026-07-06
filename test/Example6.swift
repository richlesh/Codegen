/******************************************************************************
 * This program demonstrates regular expressions.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import Foundation

@main struct App {
	static func main() {
		let s:String = "Four score and seven years ago..."
		var reggie:NSRegularExpression = NSRegularExpression(##"S.*E"##, options: [.caseInsensitive])
		print("Match 1: " + String(s.match(reggie)))
		print("Match 2: " + String(s.match(NSRegularExpression(##"\bs.*e\b"##))))
		print("Match 3: " + String(s.match(NSRegularExpression(##"S...E"##, options: [.caseInsensitive]))))
		print("Match 4: " + String(s.match(NSRegularExpression(##"b.d"##))))

		var subgroups:[String] = []
		reggie = NSRegularExpression(##"(\w+)\s*(\w+)"##)
		subgroups = s.findFirst(reggie)
		print("Find First (with subgroups): " + Utils.listToString(subgroups))
		subgroups = s.findFirst(NSRegularExpression(##"(\w+)\s*(\w+)"##))
		print("Find First (with subgroups): " + Utils.listToString(subgroups))

		var matches:[String] = []
		reggie = NSRegularExpression(##"[ABC]"##, options: [.caseInsensitive])
		matches = s.findAll(reggie)
		print("Find All: (matches only)" + Utils.listToString(matches))
		matches = s.findAll(NSRegularExpression(##"\w+"##))
		print("Find All: (matches only)" + Utils.listToString(matches))

		reggie = NSRegularExpression(##"\."##)
		print("Replace First 1: " + s.replaceFirst(reggie, "!"))
		print("Replace First 2: " + s.replaceFirst(NSRegularExpression(##"\b...\b"##), "???"))
		print("Replace First 3: " + s.replaceFirst(NSRegularExpression(##"A.O"##, options: [.caseInsensitive]), "???"))
		print("Replace First 4: " + s.replaceFirst(NSRegularExpression(##"(\w+) (\w+)"##), "$2 $1"))

		reggie = NSRegularExpression(##"\."##)
		print("Replace All 1: " + s.replaceAll(reggie, "?"))
		print("Replace All 2: " + s.replaceAll(NSRegularExpression(##"(\w+) (\w+)"##), "$2 $1"))

		reggie = NSRegularExpression(##" "##)
		print("Split 1: " + Utils.listToString(s.splitRegex(reggie)))
		print("Split 2: " + Utils.listToString(s.splitRegex(NSRegularExpression(##"[eo]"##))))
		print("Split 3: " + Utils.listToString(s.splitRegex(NSRegularExpression(##"\s"##))))
		print("Split 4: " + Utils.listToString(s.splitRegex(NSRegularExpression(##"\W+"##))))
		exit(EXIT_SUCCESS)
	}
}

