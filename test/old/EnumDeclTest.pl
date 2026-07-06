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
use Class::Enum (
	"MONDAY" => { ordinal => 0 },
	"TUESDAY",
	"WEDNESDAY",
	"THURSDAY",
	"FRIDAY",
	"SATURDAY",
	"SUNDAY"
);
}

MAIN:
{
	print Utils::enumToString(ColorRedGreenBlue::GREEN_BLUE), "\n";
	my $value = ColorRedGreenBlue::GREEN_BLUE->ordinal;
	print $value, "\n";
	print Utils::enumToString(ColorRedGreenBlue::BLUE), "\n";
	$value = ColorRedGreenBlue::BLUE->ordinal;
	print $value, "\n";
	print Utils::enumToString(DaysOfWeek::TUESDAY), "\n";
	$value = DaysOfWeek::THURSDAY->ordinal;
	print $value, "\n";
	my $dow = DaysOfWeek::WEDNESDAY;
	print Utils::enumToString($dow), "\n";
	$value = $dow->ordinal;
	print $value, "\n";
	my $color = ColorRedGreenBlue->from_ordinal(12);
	print Utils::enumToString($color), "\n";
	$value = $color->ordinal;
	print $value, "\n";
	my $dow2 = DaysOfWeek->from_ordinal(3);
	print Utils::enumToString($dow2), "\n";
	$value = $dow2->ordinal;
	print $value, "\n";
	my $b = $dow == $dow2;
	print(($b ? "TRUE" : "FALSE"), "\n");
	$b = $dow == DaysOfWeek::WEDNESDAY;
	print(($b ? "TRUE" : "FALSE"), "\n");
}
