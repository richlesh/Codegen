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

our $TWO_STRINGS = ["Hello", "Goodbye"];
our $TWO_NUMBERS = [326, 3.14159267];

sub bubba_tuple_func {
	my ($x) = @_;
	my $t = [$x, $x * $x, $x * $x * $x];
	return $t;
}

sub bubba_pass_tuple_func {
	my ($t) = @_;
	return $t->[0] * $t->[1] * $t->[2];
}

sub bubba_pass_tuple_func3 {
	my ($t) = @_;
	my $new_t = [$t->[1], $t->[0]];
	return $new_t;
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
	my $threesome = ["Aloha", 1, 123456789];
	my $foursome = [3.14, "Goodbye", 0, 326];

	print "TwoStrings.first: ", $TWO_STRINGS->[0], "\n";
	print "TwoStrings.second: ", $TWO_STRINGS->[1], "\n";
	print "TwoNumbers.first: ", $TWO_NUMBERS->[0], "\n";
	print "TwoNumbers.second: ", $TWO_NUMBERS->[1], "\n";
	print "Threesome.first: ", $threesome->[0], "\n";
	print "Threesome.second: ", $threesome->[1], "\n";
	print "Threesome.third: ", $threesome->[2], "\n";
	print "Foursome.first: ", $foursome->[0], "\n";
	print "Foursome.second: ", $foursome->[1], "\n";
	print "Foursome.third: ", $foursome->[2], "\n";
	print "Foursome.fourth: ", $foursome->[3], "\n";
	print "TwoStrings: ", Utils::tupleToString($TWO_STRINGS), "\n";
	print "TwoNumbers: ", Utils::tupleToString($TWO_NUMBERS), "\n";
	print "Threesome: ", Utils::tupleToString($threesome), "\n";
	print "Foursome: ", Utils::tupleToString($foursome), "\n";

	my $bubba1 = bubba_tuple_func(5);
	print "bubbaTupleFunc(5): ", Utils::tupleToString($bubba1), "\n";
	print "bubbaPassTupleFunc(): ", bubba_pass_tuple_func($bubba1), "\n";
	my $bubba2 = ["PI", 3.14159267];
	my $bubba3 = bubba_pass_tuple_func3($bubba2);
	print "bubbaPassTupleFunc3(): ", Utils::tupleToString($bubba2), "\n";

	my ($a, $b, $c) = (undef, undef, undef);
	my $obilisk;
	$obilisk = [1, 4, 9];
	($a, $b, $c) = @$obilisk;
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $a, $b, $c), "\n";
	my ($d, $e, $f) = (1, 2, 3);
	($d, $e, $f) = (3, 4, 5);
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $d, $e, $f), "\n";
	my ($g, $h, $i) = (1, undef, 3);
	($g, $h, $i) = (6, 7, 8);
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $g, $h, $i), "\n";
	my ($j, $k, $l) = (undef, 1, undef);
	($j, $k, $l) = (9, 10, 11);
	print Utils::simpleMessageFormat("\{0\}, \{1\}, \{2\}", $j, $k, $l), "\n";
}

