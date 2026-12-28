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

our $globalStringMap = {
	"first" => "ABC",
	"second" => "DEF",
	"third" => "GHI"
};
our $constGlobalInt32Map = {
	1 => "first",
	2 => "second",
	3 => "third"
};
our $globalBoolMap = {
	"true" => 1,
	"false" => 0
};
our $constGlobalInt64Map = {
	"small" => 1111,
	"medium" => 22222222,
	"large" => 333333333333
};
our $constGlobalDoubleMap = {
	"pi" => 3.1415926535,
	"e" => 2.7182818284,
	"root2" => 1.4142135623,
	"phi" => 1.6180339887,
	"ln2" => 0.6931471805
};

sub bubbaMapFunc {
	my ($x) = @_;
	my $map = {};
	my $s = "X";
	for (my $i = 1; $i <= $x; ++$i) {
		$map->{$i} = $s;
		$s .= "X";
	}
	return $map;
}

sub bubbaPassMapFunc {
	my ($map) = @_;
	return scalar(keys(%$map));
}

sub bubbaPassMapFunc2 {
	my ($map) = @_;
	my $keys = [keys(%$map)];
	foreach my $s (@$keys) {
		my $y = $map->{$s} * 2.0;
		$map->{$s} = $y;
	}
}

sub bubbaPassMapFunc3 {
	my ($map) = @_;
	my $newMap = {};
	my $keys = [keys(%$map)];
	foreach my $s (@$keys) {
		my $y = $map->{$s} * 3.0;
		$newMap->{$s} = $y;
	}
	return $newMap;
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
	my $intMap = {};
	my $doubleMap = {
		"threepointone" => 3.1,
		"threepointtwo" => 3.2,
		"threepointthree" => 3.3
	};
	my $constInt64Map = {
		"ten" => 10,
		"twenty" => 20,
		"thirty" => 30
	};
	my $int32Map = {
		10 => "ten",
		9 => "nine",
		8 => "eight"
	};
	my $int16Map = {
		"one" => 1,
		"two" => 2,
		"three" => 3
	};

	my $keys = [keys(%$globalStringMap)];
	print "globalStringMap size: ", scalar(@{$keys}), "\n";
	print "globalStringMap keys: ", Utils::listToString($keys), "\n";
	foreach my $x (keys(%$globalStringMap)) {
		print $x, " => ", $globalStringMap->{$x}, "\n";
	}
	print "\n";

	my $keys2 = [keys(%$constGlobalInt32Map)];
	print "constGlobalInt32Map size: ", scalar(keys(%$constGlobalInt32Map)), "\n";
	print "constGlobalInt32Map key size: ", scalar(@{$keys2}), "\n";
	print "constGlobalInt32Map keys: ", Utils::listToString($keys2), "\n";
	foreach my $x (keys(%$constGlobalInt32Map)) {
		print $x, " => ", $constGlobalInt32Map->{$x}, "\n";
	}
	print "\n";

	print "globalBoolMap size: ", scalar(keys(%$globalBoolMap)), "\n";
	foreach my $x (keys(%$globalBoolMap)) {
		print $x, " => ", $globalBoolMap->{$x}, "\n";
	}
	print "\n";

	print "constGlobalInt64Map size: ", scalar(keys(%$constGlobalInt64Map)), "\n";
	foreach my $x (keys(%$constGlobalInt64Map)) {
		print $x, " => ", $constGlobalInt64Map->{$x}, "\n";
	}
	print "\n";

	print "constGlobalDoubleMap size: ", scalar(keys(%$constGlobalDoubleMap)), "\n";
	foreach my $x (keys(%$constGlobalDoubleMap)) {
		print $x, " => ", $constGlobalDoubleMap->{$x}, "\n";
	}
	print "\n";

	print "intMap size: ", scalar(keys(%$intMap)), "\n";
	print Utils::mapToString($intMap), "\n";

	print "doubleMap size: ", scalar(keys(%$doubleMap)), "\n";
	print Utils::mapToString($doubleMap), "\n";

	print "constInt64Map size: ", scalar(keys(%$constInt64Map)), "\n";
	print Utils::mapToString($constInt64Map), "\n";

	print "int32Map size: ", scalar(keys(%$int32Map)), "\n";
	print Utils::mapToString($int32Map), "\n";

	print "int16Map size: ", scalar(keys(%$int16Map)), "\n";
	print Utils::mapToString($int16Map), "\n";

	my $doubleMap2 = Clone::clone($doubleMap);
	print "doubleMap2 size: ", scalar(keys(%$doubleMap2)), "\n";
	print Utils::mapToString($doubleMap2), "\n";

	print "Double everything: ";
	$keys = [keys(%$doubleMap2)];
	foreach my $x (@$keys) {
		my $y = $doubleMap2->{$x} * 2.0;
		$doubleMap2->{$x} = $y;
	}
	print Utils::mapToString($doubleMap2), "\n";
	print "Original: ", Utils::mapToString($doubleMap), "\n";
	print "\n";

	print "Before isEmpty: ", !scalar(%$doubleMap2), "\n";
	$doubleMap2 = {};
	print "After isEmpty: ", !scalar(%$doubleMap2), "\n";

	print "bubbaMapFunc(5)\n";
	my $bubbaMap = bubbaMapFunc(5);
	print Utils::mapToString($bubbaMap), "\n";

	print "bubbaPassMapFunc\n";
	$doubleMap = Clone::clone($constGlobalDoubleMap);
	print bubbaPassMapFunc($doubleMap), "\n";

	print "bubbaPassMapFunc2\n";
	$doubleMap = Clone::clone($constGlobalDoubleMap);
	bubbaPassMapFunc2($doubleMap);
	my $size = scalar(keys(%$doubleMap));
	print Utils::mapToString($doubleMap), "\n";
	$size = scalar(keys(%$doubleMap2));
	print Utils::mapToString($doubleMap2), "\n";

	print "bubbaPassMapFunc3\n";
	$doubleMap = Clone::clone($constGlobalDoubleMap);
	$doubleMap2 = bubbaPassMapFunc3($doubleMap);
	$size = scalar(keys(%$doubleMap));
	print "doubleMap size: ", $size, "\n";
	print Utils::mapToString($doubleMap), "\n";
	$size = scalar(keys(%$doubleMap2));
	print "doubleMap2 size: ", $size, "\n";
	print Utils::mapToString($doubleMap2), "\n";

	print "Remove pi\n";
	delete($doubleMap2->{"pi"});
	print Utils::mapToString($doubleMap2), "\n";
	print "Remove e\n";
	delete($doubleMap2->{"e"});
	print Utils::mapToString($doubleMap2), "\n";
	print "Remove bubba\n";
	delete($doubleMap2->{"bubba"});
	print Utils::mapToString($doubleMap2), "\n";

	$keys = [keys(%$doubleMap2)];
	print Utils::listToString($keys), "\n";
	$keys = [sort keys(%{$doubleMap2})];
	print Utils::listToString($keys), "\n";
}

