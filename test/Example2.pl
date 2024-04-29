#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests maps.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

use Clone;
use Utils;
use strict;
use warnings;

our $GLOBAL_STRING_MAP = {
	"first" => "ABC",
	"second" => "DEF",
	"third" => "GHI"
};
our $CONST_GLOBAL_INT32_MAP = {
	1 => "first",
	2 => "second",
	3 => "third"
};
our $GLOBAL_BOOL_MAP = {
	"true" => 1,
	"false" => 0
};
our $CONST_GLOBAL_INT64_MAP = {
	"small" => 1111,
	"medium" => 22222222,
	"large" => 333333333333
};
our $CONST_GLOBAL_DOUBLE_MAP = {
	"pi" => 3.1415926535,
	"e" => 2.7182818284,
	"root2" => 1.4142135623,
	"phi" => 1.6180339887,
	"ln2" => 0.6931471805
};

sub bubba_map_func {
	my ($x) = @_;
	my $map = {};
	my $s = "X";
	for (my $i = 1; $i <= $x; ++$i) {
		$map->{$i} = $s;
		$s .= "X";
	}
	return $map;
}

sub bubba_pass_map_func {
	my ($map) = @_;
	return scalar(keys(%$map));
}

sub bubba_pass_map_func2 {
	my ($map) = @_;
	my $keys = [keys(%$map)];
	foreach my $s (@$keys) {
		my $y = $map->{$s} * 2.0;
		$map->{$s} = $y;
	}
}

sub bubba_pass_map_func3 {
	my ($map) = @_;
	my $new_map = {};
	my $keys = [keys(%$map)];
	foreach my $s (@$keys) {
		my $y = $map->{$s} * 3.0;
		$new_map->{$s} = $y;
	}
	return $new_map;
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
	my $int_map = {};
	my $double_map = {
		"threepointone" => 3.1,
		"threepointtwo" => 3.2,
		"threepointthree" => 3.3
	};
	my $const_int64_map = {
		"ten" => 10,
		"twenty" => 20,
		"thirty" => 30
	};
	my $int32_map = {
		10 => "ten",
		9 => "nine",
		8 => "eight"
	};
	my $int16_map = {
		"one" => 1,
		"two" => 2,
		"three" => 3
	};

	my $keys = [keys(%$GLOBAL_STRING_MAP)];
	print "globalStringMap size: ", scalar(@{$keys}), "\n";
	print "globalStringMap keys: ", Utils::listToString($keys), "\n";
	foreach my $x (keys(%$GLOBAL_STRING_MAP)) {
		print $x, " => ", $GLOBAL_STRING_MAP->{$x}, "\n";
	}
	print "\n";

	my $keys2 = [keys(%$CONST_GLOBAL_INT32_MAP)];
	print "constGlobalInt32Map size: ", scalar(keys(%$CONST_GLOBAL_INT32_MAP)), "\n";
	print "constGlobalInt32Map key size: ", scalar(@{$keys2}), "\n";
	print "constGlobalInt32Map keys: ", Utils::listToString($keys2), "\n";
	foreach my $x (keys(%$CONST_GLOBAL_INT32_MAP)) {
		print $x, " => ", $CONST_GLOBAL_INT32_MAP->{$x}, "\n";
	}
	print "\n";

	print "globalBoolMap size: ", scalar(keys(%$GLOBAL_BOOL_MAP)), "\n";
	foreach my $x (keys(%$GLOBAL_BOOL_MAP)) {
		print $x, " => ", $GLOBAL_BOOL_MAP->{$x}, "\n";
	}
	print "\n";

	print "constGlobalInt64Map size: ", scalar(keys(%$CONST_GLOBAL_INT64_MAP)), "\n";
	foreach my $x (keys(%$CONST_GLOBAL_INT64_MAP)) {
		print $x, " => ", $CONST_GLOBAL_INT64_MAP->{$x}, "\n";
	}
	print "\n";

	print "constGlobalDoubleMap size: ", scalar(keys(%$CONST_GLOBAL_DOUBLE_MAP)), "\n";
	foreach my $x (keys(%$CONST_GLOBAL_DOUBLE_MAP)) {
		print $x, " => ", $CONST_GLOBAL_DOUBLE_MAP->{$x}, "\n";
	}
	print "\n";

	print "intMap size: ", scalar(keys(%$int_map)), "\n";
	print Utils::mapToString($int_map), "\n";

	print "doubleMap size: ", scalar(keys(%$double_map)), "\n";
	print Utils::mapToString($double_map), "\n";

	print "constInt64Map size: ", scalar(keys(%$const_int64_map)), "\n";
	print Utils::mapToString($const_int64_map), "\n";

	print "int32Map size: ", scalar(keys(%$int32_map)), "\n";
	print Utils::mapToString($int32_map), "\n";

	print "int16Map size: ", scalar(keys(%$int16_map)), "\n";
	print Utils::mapToString($int16_map), "\n";

	my $double_map2 = Clone::clone($double_map);
	print "doubleMap2 size: ", scalar(keys(%$double_map2)), "\n";
	print Utils::mapToString($double_map2), "\n";

	print "Double everything: ";
	$keys = [keys(%$double_map2)];
	foreach my $x (@$keys) {
		my $y = $double_map2->{$x} * 2.0;
		$double_map2->{$x} = $y;
	}
	print Utils::mapToString($double_map2), "\n";
	print "Original: ", Utils::mapToString($double_map), "\n";
	print "\n";

	print "Before isEmpty: ", !scalar(%$double_map2), "\n";
	$double_map2 = {};
	print "After isEmpty: ", !scalar(%$double_map2), "\n";

	print "bubbaMapFunc(5)\n";
	my $bubba_map = bubba_map_func(5);
	print Utils::mapToString($bubba_map), "\n";

	print "bubbaPassMapFunc\n";
	$double_map = Clone::clone($CONST_GLOBAL_DOUBLE_MAP);
	print bubba_pass_map_func($double_map), "\n";

	print "bubbaPassMapFunc2\n";
	$double_map = Clone::clone($CONST_GLOBAL_DOUBLE_MAP);
	bubba_pass_map_func2($double_map);
	my $size = scalar(keys(%$double_map));
	print Utils::mapToString($double_map), "\n";
	$size = scalar(keys(%$double_map2));
	print Utils::mapToString($double_map2), "\n";

	print "bubbaPassMapFunc3\n";
	$double_map = Clone::clone($CONST_GLOBAL_DOUBLE_MAP);
	$double_map2 = bubba_pass_map_func3($double_map);
	$size = scalar(keys(%$double_map));
	print "doubleMap size: ", $size, "\n";
	print Utils::mapToString($double_map), "\n";
	$size = scalar(keys(%$double_map2));
	print "doubleMap2 size: ", $size, "\n";
	print Utils::mapToString($double_map2), "\n";

	print "Remove pi\n";
	delete($double_map2->{"pi"});
	print Utils::mapToString($double_map2), "\n";
	print "Remove e\n";
	delete($double_map2->{"e"});
	print Utils::mapToString($double_map2), "\n";
	print "Remove bubba\n";
	delete($double_map2->{"bubba"});
	print Utils::mapToString($double_map2), "\n";

	$keys = [keys(%$double_map2)];
	print Utils::listToString($keys), "\n";
	$keys = [sort keys(%{$double_map2})];
	print Utils::listToString($keys), "\n";
}

