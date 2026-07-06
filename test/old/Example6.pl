#!/usr/bin/env perl
use utf8;
###############################################################################
# This program demonstrates regular expressions.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

use English;
use Utils;
use strict;
use warnings;

MAIN:
{
	my $s = "Four score and seven years ago...";
	my $reggie = qr/S.*E/i;
	print "Match 1: ", $s =~ $reggie, "\n";
	print "Match 2: ", $s =~ qr/\bs.*e\b/, "\n";
	print "Match 3: ", $s =~ qr/S...E/i, "\n";
	print "Match 4: ", $s =~ qr/b.d/, "\n";

	my $subgroups = [];
	$reggie = qr/((\w+)\s*(\w+))/;
	$subgroups = [$s =~ $reggie];
	print "Find First (with subgroups): ", Utils::listToString($subgroups), "\n";
	$subgroups = [$s =~ qr/((\w+)\s*(\w+))/];
	print "Find First (with subgroups): ", Utils::listToString($subgroups), "\n";

	my $matches = [];
	$reggie = qr/[ABC]/i;
	$matches = [$s =~ m/$reggie/g];
	print "Find All: (matches only)", Utils::listToString($matches), "\n";
	$matches = [$s =~ m/\w+/g];
	print "Find All: (matches only)", Utils::listToString($matches), "\n";

	$reggie = qr/\./;
	print "Replace First 1: ", $s =~ s/$reggie/!/r, "\n";
	print "Replace First 2: ", $s =~ s/\b...\b/???/r, "\n";
	print "Replace First 3: ", $s =~ s/A.O/???/ir, "\n";
	print "Replace First 4: ", $s =~ s/(\w+) (\w+)/$2 $1/r, "\n";

	$reggie = qr/\./;
	print "Replace All 1: ", $s =~ s/$reggie/?/gr, "\n";
	print "Replace All 2: ", $s =~ s/(\w+) (\w+)/$2 $1/gr, "\n";

	$reggie = qr/ /;
	print "Split 1: ", Utils::listToString([split($reggie, $s)]), "\n";
	print "Split 2: ", Utils::listToString([split(qr/[eo]/, $s)]), "\n";
	print "Split 3: ", Utils::listToString([split(qr/\s/, $s)]), "\n";
	print "Split 4: ", Utils::listToString([split(qr/\W+/, $s)]), "\n";
}

