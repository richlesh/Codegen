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

our $GLOBAL_STRING_LIST = ["ABC", "DEF", "GHI"];
our $CONST_GLOBAL_INT16_LIST = [1, 2, 3];
our $GLOBAL_BOOL_LIST = [1, 0];
our $CONST_GLOBAL_INT64_LIST = [1, 2, 3];
our $CONST_GLOBAL_DOUBLE_LIST = [1.1, 2.2, 3.3, 4.4];

sub bubba_list_func {
	my ($x) = @_;
	my $list = [];
	for (my $i = 1; $i <= $x; ++$i) {
		push(@{$list}, $i);
	}
	return $list;
}

sub bubba_pass_list_func {
	my ($list) = @_;
	return scalar(@{$list});
}

sub bubba_pass_list_func2 {
	my ($list) = @_;
	my $SIZE = scalar(@{$list});
	for (my $x = 0; $x < $SIZE; ++$x) {
		$list[$x] *= 2.0;
	}
}

sub bubba_pass_list_func3 {
	my ($list) = @_;
	my $SIZE = scalar(@{$list});
	my $new_list = [(undef) x $SIZE];
	for (my $x = 0; $x < $SIZE; ++$x) {
		$new_list[$x] = $list[$x] * 3.0;
	}
	return $new_list;
}

sub recursive_func {
	my ($list, $which) = @_;
	my $SIZE = scalar(@{$list});
	if ($which < $SIZE) {
		print $list[$which], "\n";
		recursive_func($list, $which + 1);
	}
}

sub bubba_test_macros {
	my ($double_list) = @_;
	print Utils::listToString($double_list), "\n";
	print "Contains 1.1: ", 1.1 ~~ @$double_list, "\n";
	print "Contains 2.2: ", 2.2 ~~ @$double_list, "\n";

	print "Push/Pop\n";
	print "Before isEmpty: ", (scalar(@$double_list) == 0), "\n";
	print "First: ", $double_list->[0], "\n";
	print "Last: ", $double_list->[-1], "\n";
	splice (@$double_list);
	print "After isEmpty: ", (scalar(@$double_list) == 0), "\n";

	for (my $x = 0.0; $x < 10.0; ++$x) {
		push(@{$double_list}, $x);
	}
	my $size = scalar(@{$double_list});
	print Utils::listToString($double_list), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", pop(@{$double_list});
	}
	print "\n";

	print "Shift/Unshift\n";
	splice (@$double_list);
	for (my $x = 0.0; $x < 10.0; ++$x) {
		unshift(@$double_list, $x);
	}
	$size = scalar(@{$double_list});
	print Utils::listToString($double_list), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", shift(@$double_list);
	}
	print "\n";

}

# This is main

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	my $int_list = [(undef) x 5];
	my $double_list = [3.1, 3.2, 3.3];
	my $const_int64_list = [10, 11, 12];
	my $int32_list = [10, 9, 8];
	my $int16_list = [1, 2, 3];

	print "globalStringList size: ", scalar(@{$GLOBAL_STRING_LIST}), "\n";
	foreach my $x (@$GLOBAL_STRING_LIST) {
		print " ", $x;
	}
	print "\n";

	print "constGlobalInt16List size: ", scalar(@{$CONST_GLOBAL_INT16_LIST}), "\n";
	foreach my $x (@$CONST_GLOBAL_INT16_LIST) {
		print " ", $x;
	}
	print "\n";

	print "globalBoolList size: ", scalar(@{$GLOBAL_BOOL_LIST}), "\n";
	foreach my $x (@$GLOBAL_BOOL_LIST) {
		print " ", $x;
	}
	print "\n";

	print "constGlobalInt64List size: ", scalar(@{$CONST_GLOBAL_INT64_LIST}), "\n";
	foreach my $x (@$CONST_GLOBAL_INT64_LIST) {
		print " ", $x;
	}
	print "\n";

	print "intList size: ", scalar(@{$int_list}), "\n";
	print Utils::listToString($int_list), "\n";

	print "doubleList size: ", scalar(@{$double_list}), "\n";
	print Utils::listToString($double_list), "\n";

	print "constInt64List size: ", scalar(@{$const_int64_list}), "\n";
	print Utils::listToString($const_int64_list), "\n";

	print "int32List size: ", scalar(@{$int32_list}), "\n";
	print Utils::listToString($int32_list), "\n";

	print "int16List size: ", scalar(@{$int16_list}), "\n";
	print Utils::listToString($int16_list), "\n";

	my $double_list2 = [1.1, 2.2, 3.3];
	$double_list = $double_list2;
	print "doubleList size: ", scalar(@{$double_list}), "\n";
	print Utils::listToString($double_list), "\n";
	print "\n";

	print "Double everything\n";
	for (my $x = 0; $x < scalar(@{$double_list}); ++$x) {
		$double_list[$x] *= 2.0;
	}
	print Utils::listToString($double_list), "\n";
	print "\n";

	print "Contains 1.1: ", 1.1 ~~ @$double_list, "\n";
	print "Contains 2.2: ", 2.2 ~~ @$double_list, "\n";

	print "Push/Pop\n";
	print "Before isEmpty: ", (scalar(@$double_list) == 0), "\n";
	print "First: ", $double_list->[0], "\n";
	print "Last: ", $double_list->[-1], "\n";
	splice (@$double_list);
	print "After isEmpty: ", (scalar(@$double_list) == 0), "\n";

	for (my $x = 0.0; $x < 10.0; ++$x) {
		push(@{$double_list}, $x);
	}
	my $size = scalar(@{$double_list});
	print Utils::listToString($double_list), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", pop(@{$double_list});
	}
	print "\n";

	print "Shift/Unshift\n";
	splice (@$double_list);
	for (my $x = 0.0; $x < 10.0; ++$x) {
		unshift(@$double_list, $x);
	}
	$size = scalar(@{$double_list});
	print Utils::listToString($double_list), "\n";
	for (my $i = 0; $i < $size; ++$i) {
		print " ", shift(@$double_list);
	}
	print "\n";

	print "Typecast list\n";
	$int32_list = [1, 4, 9];
	print "int32List size: ", scalar(@{$int32_list}), "\n";
	print Utils::listToString($int32_list), "\n";

	print "bubbaListFunc(5)\n";
	my $bubba_list = bubba_list_func(5);
	print Utils::listToString($bubba_list), "\n";

	recursive_func($bubba_list, 0);

	print "bubbaPassListFunc\n";
	$double_list = Clone::clone($CONST_GLOBAL_DOUBLE_LIST);
	print bubba_pass_list_func($double_list), "\n";

	print "bubbaPassListFunc2\n";
	$double_list = Clone::clone($CONST_GLOBAL_DOUBLE_LIST);
	bubba_pass_list_func2($double_list);
	$size = scalar(@{$double_list});
	print Utils::listToString($double_list), "\n";

	print "bubbaPassListFunc3\n";
	$double_list = Clone::clone($CONST_GLOBAL_DOUBLE_LIST);
	$double_list2 = bubba_pass_list_func3($double_list);
	$size = scalar(@{$double_list});
	print Utils::listToString($double_list), "\n";
	$size = scalar(@{$double_list2});
	print Utils::listToString($double_list2), "\n";

	print "bubbaTestMacros\n";
	my $macro_list = [1.0, 1.1, 2.0, 3.0];
	bubba_test_macros($macro_list);
	print Utils::listToString($macro_list), "\n";
}

