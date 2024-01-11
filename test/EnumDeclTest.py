#!/usr/bin/env python3;
from enum import Enum, auto

class ColorRedGreenBlue(Enum):
	RED_GREEN = auto()
	GREEN_BLUE = auto()
	BLUE_GREEN = auto()
	RED = 10
	GREEN = auto()
	BLUE = auto()
class DaysOfWeek(Enum):
	MONDAY = auto()
	TUESDAY = auto()
	WEDNESDAY = auto()
	THURSDAY = auto()
	FRIDAY = auto()
	SATURDAY = auto()
	SUNDAY = auto()

# Begin Main
print(str(ColorRedGreenBlue.GREEN_BLUE))
print(str(ColorRedGreenBlue.GREEN_BLUE))
print(str(ColorRedGreenBlue.GREEN_BLUE.value))
print(str(ColorRedGreenBlue.BLUE))
print(str(ColorRedGreenBlue.BLUE))
print(str(ColorRedGreenBlue.BLUE.value))
print(str(DaysOfWeek.TUESDAY))
print(str(DaysOfWeek.THURSDAY))
