#!/usr/bin/env perl
use utf8;
use Utils;
use strict;
use warnings;

package ColorRedGreenBlue {
use Class::Enum (
	"RED_GREEN",
	"GREEN_BLUE",
	"BLUE_GREEN",
	"RED" => { ordinal => 10 },
	"GREEN",
	"BLUE"
);
}

package DaysOfWeek {
use Class::Enum qw(
	MONDAY TUESDAY WEDNESDAY THURSDAY FRIDAY SATURDAY SUNDAY
);
}

MAIN:
{
	print ColorRedGreenBlue::GREEN_BLUE, "\n";
	print Utils::enumToString(ColorRedGreenBlue::GREEN_BLUE), "\n";
	print ColorRedGreenBlue::GREEN_BLUE->ordinal, "\n";
	print ColorRedGreenBlue::BLUE, "\n";
	print Utils::enumToString(ColorRedGreenBlue::BLUE), "\n";
	print ColorRedGreenBlue::BLUE->ordinal, "\n";
	print DaysOfWeek::TUESDAY, "\n";
	print Utils::enumToString(DaysOfWeek::THURSDAY), "\n";
}
