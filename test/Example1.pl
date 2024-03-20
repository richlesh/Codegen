#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests lists.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

use Clone;
use Utils;
use strict;
use warnings;

our $globalStringList = ["ABC", "DEF", "GHI"];
our $constGlobalInt16List = [1, 2, 3];
our $globalBoolList = [1, 0];
our $constGlobalInt64List = [1, 2, 3];
our $constGlobalDoubleList = [1.1, 2.2, 3.3, 4.4];

sub bubbaListFunc {
	my ($x) = @_;
	my $list = [];
	for (my $i = 1; $i <= $x; ++$i) {
		push(@{$list}, $i);
	}
	return $list;
}

sub bubbaPassListFunc {
	my ($list) = @_;
	return scalar(@{$list});
}

sub bubbaPassListFunc2 {
	my ($list) = @_;
	my $size = scalar(@{$list});
	for (my $x = 0; $x < $size; ++$x) {
		$list->[$x] *= 2.0;
	}
}

sub bubbaPassListFunc3 {
	my ($list) = @_;
	my $size = scalar(@{$list});
	my $newList = [(undef) x $size];
	for (my $x = 0; $x < $size; ++$x) {
		$newList->[$x] = $list->[$x] * 3.0;
	}
	return $newList;
}

sub recursiveFunc {
	my ($list, $which) = @_;
	my $size = scalar(@{$list});
	if ($which < $size) {
		print $list->[$which], "\n";
		recursiveFunc($list, $which + 1);
	}
}

sub bubbaTestMacros {
	my ($doubleList) = @_;
	print Utils::listToString($doubleList), "\n";
	print "Contains 1.1: ", 1.1 ~~ @$doubleList, "\n";
	print "Contains 2.2: ", 2.2 ~~ @$doubleList, "\n";

	print "Push/Pop\n";
	print "Before isEmpty: ", (scalar(@$doubleList) == 0), "\n";
	print "First: ", $doubleList->[0], "\n";
	print "Last: ", $doubleList->[-1], "\n";
	splice (@$doubleList);
	print "After isEmpty: ", (scalar(@$doubleList) == 0), "\n";

	for (my $x = 0.0; $x < 10.0; ++$x) {
		push(@{$doubleList}, $x);
	}
	my $size = scalar(@{$doubleList});
	print Utils::listToString($doubleList), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", pop(@{$doubleList});
	}
	print "\n";

	print "Shift/Unshift\n";
	splice (@$doubleList);
	for (my $x = 0.0; $x < 10.0; ++$x) {
		unshift(@$doubleList, $x);
	}
	$size = scalar(@{$doubleList});
	print Utils::listToString($doubleList), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", shift(@$doubleList);
	}
	print "\n";

}

# This is main

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	my $intList = [(undef) x 5];
	my $doubleList = [3.1, 3.2, 3.3];
	my $constInt64List = [10, 11, 12];
	my $int32List = [10, 9, 8];
	my $int16List = [1, 2, 3];

	print "globalStringList size: ", scalar(@{$globalStringList}), "\n";
	foreach my $x (@$globalStringList) {
		print " ", $x;
	}
	print "\n";

	print "constGlobalInt16List size: ", scalar(@{$constGlobalInt16List}), "\n";
	foreach my $x (@$constGlobalInt16List) {
		print " ", $x;
	}
	print "\n";

	print "globalBoolList size: ", scalar(@{$globalBoolList}), "\n";
	foreach my $x (@$globalBoolList) {
		print " ", $x;
	}
	print "\n";

	print "constGlobalInt64List size: ", scalar(@{$constGlobalInt64List}), "\n";
	foreach my $x (@$constGlobalInt64List) {
		print " ", $x;
	}
	print "\n";

	print "intList size: ", scalar(@{$intList}), "\n";
	print Utils::listToString($intList), "\n";

	print "doubleList size: ", scalar(@{$doubleList}), "\n";
	print Utils::listToString($doubleList), "\n";

	print "constInt64List size: ", scalar(@{$constInt64List}), "\n";
	print Utils::listToString($constInt64List), "\n";

	print "int32List size: ", scalar(@{$int32List}), "\n";
	print Utils::listToString($int32List), "\n";

	print "int16List size: ", scalar(@{$int16List}), "\n";
	print Utils::listToString($int16List), "\n";

	my $doubleList2 = [1.1, 2.2, 3.3];
	$doubleList = $doubleList2;
	print "doubleList size: ", scalar(@{$doubleList}), "\n";
	print Utils::listToString($doubleList), "\n";
	print "\n";

	print "Double everything\n";
	for (my $x = 0; $x < scalar(@{$doubleList}); ++$x) {
		$doubleList->[$x] *= 2.0;
	}
	print Utils::listToString($doubleList), "\n";
	print "\n";

	print "Contains 1.1: ", 1.1 ~~ @$doubleList, "\n";
	print "Contains 2.2: ", 2.2 ~~ @$doubleList, "\n";

	print "Push/Pop\n";
	print "Before isEmpty: ", (scalar(@$doubleList) == 0), "\n";
	print "First: ", $doubleList->[0], "\n";
	print "Last: ", $doubleList->[-1], "\n";
	splice (@$doubleList);
	print "After isEmpty: ", (scalar(@$doubleList) == 0), "\n";

	for (my $x = 0.0; $x < 10.0; ++$x) {
		push(@{$doubleList}, $x);
	}
	my $size = scalar(@{$doubleList});
	print Utils::listToString($doubleList), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", pop(@{$doubleList});
	}
	print "\n";

	print "Shift/Unshift\n";
	splice (@$doubleList);
	for (my $x = 0.0; $x < 10.0; ++$x) {
		unshift(@$doubleList, $x);
	}
	$size = scalar(@{$doubleList});
	print Utils::listToString($doubleList), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", shift(@$doubleList);
	}
	print "\n";

	print "Typecast list\n";
	$int32List = [1, 4, 9];
	print "int32List size: ", scalar(@{$int32List}), "\n";
	print Utils::listToString($int32List), "\n";

	print "bubbaListFunc(5)\n";
	my $bubbaList = bubbaListFunc(5);
	print Utils::listToString($bubbaList), "\n";

	recursiveFunc($bubbaList, 0);

	print "bubbaPassListFunc\n";
	$doubleList = Clone::clone($constGlobalDoubleList);
	print bubbaPassListFunc($doubleList), "\n";

	print "bubbaPassListFunc2\n";
	$doubleList = Clone::clone($constGlobalDoubleList);
	bubbaPassListFunc2($doubleList);
	$size = scalar(@{$doubleList});
	print Utils::listToString($doubleList), "\n";

	print "bubbaPassListFunc3\n";
	$doubleList = Clone::clone($constGlobalDoubleList);
	$doubleList2 = bubbaPassListFunc3($doubleList);
	$size = scalar(@{$doubleList});
	print Utils::listToString($doubleList), "\n";
	$size = scalar(@{$doubleList2});
	print Utils::listToString($doubleList2), "\n";

	print "bubbaTestMacros\n";
	my $macroList = [1.0, 1.1, 2.0, 3.0];
	bubbaTestMacros($macroList);
	print Utils::listToString($macroList), "\n";
}

