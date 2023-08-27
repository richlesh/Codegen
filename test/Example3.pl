#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests tuples.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

use Utils;
use strict;
use warnings;

our $TwoStrings = ["Hello", "Goodbye"];
our $TwoNumbers = [326, 3.14159267];

sub bubbaTupleFunc {
	my ($x) = @_;
	my $t = [$x, $x * $x, $x * $x * $x];
	return $t;
}

sub bubbaPassTupleFunc {
	my ($t) = @_;
	return $t->[0] * $t->[1] * $t->[2];
}

sub bubbaPassTupleFunc3 {
	my ($t) = @_;
	my $newT = [$t->[1], $t->[0]];
	return $newT;
}

# This is main

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	foreach my $arg (@ARGV) {
		utf8::decode($arg);
	}
	my $Threesome = ["Aloha", 1, 123456789];
	my $Foursome = [3.14, "Goodbye", 0, 326];

	print "TwoStrings.first: ", $TwoStrings->[0], "\n";
	print "TwoStrings.second: ", $TwoStrings->[1], "\n";
	print "TwoNumbers.first: ", $TwoNumbers->[0], "\n";
	print "TwoNumbers.second: ", $TwoNumbers->[1], "\n";
	print "Threesome.first: ", $Threesome->[0], "\n";
	print "Threesome.second: ", $Threesome->[1], "\n";
	print "Threesome.third: ", $Threesome->[2], "\n";
	print "Foursome.first: ", $Foursome->[0], "\n";
	print "Foursome.second: ", $Foursome->[1], "\n";
	print "Foursome.third: ", $Foursome->[2], "\n";
	print "Foursome.fourth: ", $Foursome->[3], "\n";
	print "TwoStrings: ", Utils::tupleToString($TwoStrings), "\n";
	print "TwoNumbers: ", Utils::tupleToString($TwoNumbers), "\n";
	print "Threesome: ", Utils::tupleToString($Threesome), "\n";
	print "Foursome: ", Utils::tupleToString($Foursome), "\n";

	my $bubba1 = bubbaTupleFunc(5);
	print "bubbaTupleFunc(5): ", Utils::tupleToString($bubba1), "\n";
	print "bubbaPassTupleFunc(): ", bubbaPassTupleFunc($bubba1), "\n";
	my $bubba2 = ["PI", 3.14159267];
	my $bubba3 = bubbaPassTupleFunc3($bubba2);
	print "bubbaPassTupleFunc3(): ", Utils::tupleToString($bubba2), "\n";

	my ($a, $b, $c) = (undef, undef, undef);
	my $obilisk;
	$obilisk = [1, 4, 9];
	($a, $b, $c) = @$obilisk;
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $a, $b, $c), "\n";
	my ($d, $e, $f) = (1, 2, 3);
	($d, $e, $f) = [3, 4, 5];
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $d, $e, $f), "\n";
	my ($g, $h, $i) = (1, undef, 3);
	($g, $h, $i) = [6, 7, 8];
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $g, $h, $i), "\n";
	my ($j, $k, $l) = (undef, 1, undef);
	($j, $k, $l) = [9, 10, 11];
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $j, $k, $l), "\n";
}

