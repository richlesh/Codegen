#!/usr/bin/env perl
use utf8;
###############################################################################
# This program demonstrates output formatting using format().
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

use Utils;
use strict;
use warnings;

MAIN:
{
	my $FIRST = "First";
	my $MIDDLE = "Middle";
	my $LASTNAME = "Last";
	my $LEFT = "Left";
	my $CENTER = "Center";
	my $RIGHT = "Right";
	my $FAVORITE = "kerfuffle";
	my $i1 = 3261963;
	my $i2 = -42;
	my $FP1 = 3.1415926;
	my $FP2 = 2.99792458e9;
	my $FP3 = -1.234e-4;
	my $x = 500;
	my $test_array = [100, 200, 300];

	my $s = Utils::messageFormat("\{2\}, \{0\} \{1\}", $FIRST, $MIDDLE, $LASTNAME);
	print $s, "\n";
	$s = Utils::messageFormat("\{0\} \{1\} \{2\}", $LEFT, $CENTER, $RIGHT);
	print $s, "\n";
	print Utils::messageFormat("Favorite number is \{0\}", $i1), "\n";

	for (my $i = 0; $i <= 1500; $i += 500) {
		if ($i > 1000) {
			print $i, " Greater than 1000\n";
		} elsif ($i > 100) {
			print $i, " Greater than 100 but less than or equal to 1000\n";
		} else {
			print $i, " Less than or equal to 100\n";
		}
	}

	print Utils::messageFormat("Favorite FP is \{0\}", $FP1), "\n";

	while ($x < 505) {
		print $x, "\n";
		++$x;
	}

	for (my $i = 1; $i < 5; ++$i) {
		print $i, "\n";
	}

	for (my $i = 5; $i > 1; --$i) {
		print $i, "\n";
	}

	for (my $i = 1; $i <= 5; ++$i) {
		print $i, "\n";
	}

	for (my $i = 2; $i <= 8; $i += 2) {
		print $i, "\n";
	}

	$x = 10;
	do {
		print $x, "\n";
		$x -= 2;
	} while ($x > 0);

	foreach my $i (@$test_array) {
		print $i, "\n";
	}

	for ($x = 500; $x <= 506; ++$x) {
		if ($x == 500 || $x == 501 || $x == 502) {
			print "500 - 502\n";
		} elsif ($x == 503) {
			print 503, "\n";
		} elsif ($x == 506) {
			print 506, "\n";
		} else {
			print "Default\n";
		}
	}

	print Utils::messageFormat("Favorite s is \{0:s\}", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite .2s is \{0:.2s\}", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite 11s is     |\{0:11s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite 11.2s is   |\{0:11.2s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite 11.2s is  |\{0:<11.2s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite ^11.2s is  |\{0:^11.2s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite >11.2s is  |\{0:>11.2s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite .11.2s is |\{0:.<11.2s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite *^11.2s is |\{0:*^11.2s\}|", $FAVORITE), "\n";
	print Utils::messageFormat("Favorite ->11.2s is |\{0:->11.2s\}|", $FAVORITE), "\n";

	print Utils::messageFormat("Favorite d is \{0:d\}", $i1), "\n";
	print Utils::messageFormat("Another d is \{0:d\}", $i2), "\n";
	print Utils::messageFormat("Favorite b is \{0:b\}", $i1), "\n";
	print Utils::messageFormat("Another B is \{0:b\}", $i2), "\n";
	print Utils::messageFormat("Favorite o is \{0:o\}", $i1), "\n";
	print Utils::messageFormat("Another o is \{0:o\}", $i2), "\n";
	print Utils::messageFormat("Favorite x is \{0:x\}", $i1), "\n";
	print Utils::messageFormat("Another X is \{0:X\}", $i2), "\n";
	print Utils::messageFormat("Favorite #b is \{0:#b\}", $i1), "\n";
	print Utils::messageFormat("Another #B is \{0:#b\}", $i2), "\n";
	print Utils::messageFormat("Favorite #o is \{0:#o\}", $i1), "\n";
	print Utils::messageFormat("Another #o is \{0:#o\}", $i2), "\n";
	print Utils::messageFormat("Favorite #x is \{0:#x\}", $i1), "\n";
	print Utils::messageFormat("Another #X is \{0:#X\}", $i2), "\n";
	print Utils::messageFormat("Favorite 11d is   |\{0:11d\}|", $i1), "\n";
	print Utils::messageFormat("Favorite +11d is  |\{0:+11d\}|", $i1), "\n";
	print Utils::messageFormat("Favorite 011d is  |\{0:011d\}|", $i1), "\n";
	print Utils::messageFormat("Favorite 011x is  |\{0:011x\}|", $i1), "\n";
	print Utils::messageFormat("Favorite #011x is |\{0:#011x\}|", $i1), "\n";

	print Utils::messageFormat("Favorite f is \{0:f\}", $FP1), "\n";
	print Utils::messageFormat("Another f is \{0:f\}", $FP2), "\n";
	print Utils::messageFormat("One more f is \{0:f\}", $FP3), "\n";
	print Utils::messageFormat("Favorite e is \{0:e\}", $FP1), "\n";
	print Utils::messageFormat("Another e is \{0:e\}", $FP2), "\n";
	print Utils::messageFormat("One more e is \{0:e\}", $FP3), "\n";
	print Utils::messageFormat("Favorite g is \{0:g\}", $FP1), "\n";
	print Utils::messageFormat("Another g is \{0:g\}", $FP2), "\n";
	print Utils::messageFormat("One more g is \{0:g\}", $FP3), "\n";
	print Utils::messageFormat("Favorite .2f is \{0:.2f\}", $FP1), "\n";
	print Utils::messageFormat("Another .2f is \{0:.2f\}", $FP2), "\n";
	print Utils::messageFormat("One more .2f is \{0:.2f\}", $FP3), "\n";
	print Utils::messageFormat("Favorite .2e is \{0:.2e\}", $FP1), "\n";
	print Utils::messageFormat("Another .2e is \{0:.2e\}", $FP2), "\n";
	print Utils::messageFormat("One more .2e is \{0:.2e\}", $FP3), "\n";
	print Utils::messageFormat("Favorite .2g is \{0:.2g\}", $FP1), "\n";
	print Utils::messageFormat("Another .2g is \{0:.2g\}", $FP2), "\n";
	print Utils::messageFormat("One more .2g is \{0:.2g\}", $FP3), "\n";
	print Utils::messageFormat("Favorite 15.2f is |\{0:15.2f\}|", $FP1), "\n";
	print Utils::messageFormat("Another 15.2e is  |\{0:15.2e\}|", $FP2), "\n";
	print Utils::messageFormat("One more 15.2g is |\{0:15.2g\}|", $FP3), "\n";
}

