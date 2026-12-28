#!/usr/bin/env python3;
from enum import Enum, auto

class ColorRedGreenBlue(Enum):
	RED_GREEN = 0
	GREEN_BLUE = auto()
	BLUE_GREEN = auto()
	RED = 10
	GREEN = auto()
	BLUE = auto()
class DaysOfWeek(Enum):
	MONDAY = 0
	TUESDAY = auto()
	WEDNESDAY = auto()
	THURSDAY = auto()
	FRIDAY = auto()
	SATURDAY = auto()
	SUNDAY = auto()

# Begin Main
print(str(ColorRedGreenBlue.GREEN_BLUE))
value = ColorRedGreenBlue.GREEN_BLUE.value
print(str(value))
print(str(ColorRedGreenBlue.BLUE))
value = ColorRedGreenBlue.BLUE.value
print(str(value))
print(str(DaysOfWeek.TUESDAY))
value = DaysOfWeek.THURSDAY.value
print(str(value))
dow = DaysOfWeek.WEDNESDAY
print(str(dow))
value = dow.value
print(str(value))
color = ColorRedGreenBlue(12)
print(str(color))
value = color.value
print(str(value))
dow2 = DaysOfWeek(3)
print(str(dow2))
value = dow2.value
print(str(value))
b = dow == dow2
print(("TRUE" if b else "FALSE"))
b = dow == DaysOfWeek.WEDNESDAY
print(("TRUE" if b else "FALSE"))
