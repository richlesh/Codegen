#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests basic type declarations.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

use Clone;
use Utils;
use strict;
use warnings;

our $GLOBAL_BOOL;
our $GLOBAL_BYTE;
our $GLOBAL_SHORT;
our $GLOBAL_INT16;
our $GLOBAL_INT;
our $GLOBAL_INT32;
our $GLOBAL_LONG;
our $GLOBAL_INT64;
our $GLOBAL_GET_BYTE;
our $GLOBAL_CODEPOINT;
our $GLOBAL_BOOL_CONST = 0;
our $GLOBAL_BYTE_CONST = 0x7f;
our $GLOBAL_CHAR_CONST = "a";
our $GLOBAL_SHORT_CONST = 32767;
our $GLOBAL_INT16_CONST = 0x7fff;
our $GLOBAL_INT_CONST = 2147483647;
our $GLOBAL_INT32_CONST = 0x7fffffff;
our $GLOBAL_LONG_CONST = 9223372036854775807;
our $GLOBAL_INT64_CONST = 0x7fffffff;
our $GLOBAL_DOUBLE_CONST = 3.141593;
our $GLOBAL_STRING_CONST = "Hello, World";
our $GLOBAL_GET_BYTE_CONST = 65;
our $GLOBAL_CODEPOINT_CONST = 65;

package Color {
use Class::Enum qw(
	RED GREEN BLUE
);
}

package Days {
use Class::Enum (
	"MON" => { ordinal => 1 },
	"TUE" => { ordinal => 2 },
	"WED" => { ordinal => 3 }
);
}

package Temperature {
	our $count = 0;

	sub new {
		my $class = shift @_;
		my $self = {};
		my $temp_in_celsius = shift @_;

		Temperature::incr_count();
		$self->{'temperature_in_celsius'} = $temp_in_celsius;
		bless $self, $class;
		return $self;
	}

	sub get_celsius {
		my ($self) = @_;
		return $self->{'temperature_in_celsius'};
	}

	sub get_fahrenheit {
		my ($self) = @_;
		return $self->{'temperature_in_celsius'} * 9.0 / 5.0 + 32.0;
	}

	sub set_celsius {
		my ($self, $c) = @_;
		$self->{'temperature_in_celsius'} = $c;
	}

	sub set_fahrenheit {
		my ($self, $f) = @_;
		$self->{'temperature_in_celsius'} = ($f - 32.0) * 5.0 / 9.0;
	}

	sub get_count {
		return $Temperature::count;
	}

	sub incr_count {
		$Temperature::count = $Temperature::count + 1;
	}

	sub to_string {
		my ($self) = @_;
		my $s = "Temperature(" . $self->{'temperature_in_celsius'} . ")";
		return $s;
	}
}

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	foreach my $arg (@ARGV) {
		utf8::decode($arg);
	}
	my $local_bool = 1;
	my $local_int = 0;
	my $local_double = 1.23;
	my $local_string = "Hello";
	my $const_int32 = 326;
	my $const_int64 = 3261963;
	my $const_double = 3.1415926;
	my $const_string = "Goodbye";
	my $bool_list = [1, 0];
	my $int_list = [1, 2, 3];
	my $codepoint_list = [100, 200, 300];
	my $string_list = ["abc", "def"];
	my $int_map = {
		"Hello" => 326,
		"Goodbye" => 623
	};
	my $two_tuple = [326, "Chao"];
	my $three_tuple = ["Hello", 3.1415, 326];
	my $REGGIE = qr/^.*x$/i;
	my $c = Color::RED;
	my $t = new Temperature(0.0);
	print "Temperature Count: ", Temperature::get_count(), "\n";
	my $int_2d_list = [];
	my $map_list = [];
	my $tuple_list = [];
	my $list_map = {};
	my $map_map = {};
	my $tuple_map = {};
	my $list_tuple = [326, Clone::clone($int_list)];
	my $map_tuple = [326, Clone::clone($int_map)];
	my $tuple_tuple = [326, Clone::clone($two_tuple)];
	my $fancy_tuple = [Clone::clone($int_list), Clone::clone($string_list), Clone::clone($int_map), ("Goodbye", 1963, 3.1415926)];

	print "localBool: ", $local_bool, "\n";
	$local_bool = 0;
	print "localBool: ", $local_bool, "\n";
	print "localInt: ", $local_int, "\n";
	$local_int = 0x7fffffff;
	print "localInt: ", $local_int, "\n";
	print "localDouble: ", $local_double, "\n";
	$local_double = 4.56;
	print "localDouble: ", $local_double, "\n";
	print "localString: ", $local_string, "\n";
	$local_string = "Goodbye";
	print "localString: ", $local_string, "\n";
	$local_int = -0x7fffffff;
	print "localInt: ", $local_int, "\n";
	$local_int = Utils::convertToSigned32(0x80000000);
	print "localInt: ", $local_int, "\n";
	$local_int = Utils::complement32((Utils::convertToSigned32(0x80000000)));
	print "localInt: ", $local_int, "\n";
	$local_int = Utils::convertToSigned32(0xffffffff);
	print "localInt: ", $local_int, "\n";
	$local_int = -0x1;
	print "localInt: ", $local_int, "\n";

	$local_bool = 0;
	print "localBool: ", $local_bool, "\n";
	$local_double = 3.14;
	print "localDouble: ", $local_double, "\n";
	$local_string = "Aloha";
	print "localString: ", $local_string, "\n";
	print "constInt32: ", $const_int32, "\n";
	print "constInt64: ", $const_int64, "\n";
	print "constDouble: ", $const_double, "\n";
	print "constString: ", $const_string, "\n";
	print "c: ", Utils::enumToString($c), "\n";
	print "reggie: ", $REGGIE, "\n";
	print "t: ", $t->to_string(), "\n";

	print "boolList size: ", scalar(@{$bool_list}), "\n";
	push(@{$bool_list}, 0);
	push(@{$bool_list}, 1);
	print "boolList size: ", scalar(@{$bool_list}), "\n";
	print "boolList: ", Utils::listToString($bool_list), "\n";

	print "intList size: ", scalar(@{$int_list}), "\n";
	push(@{$int_list}, 4);
	push(@{$int_list}, 5);
	push(@{$int_list}, 6);
	print "intList size: ", scalar(@{$int_list}), "\n";
	print "intList: ", Utils::listToString($int_list), "\n";

	print "codepointList size: ", scalar(@{$codepoint_list}), "\n";
	push(@{$codepoint_list}, ord("1"));
	push(@{$codepoint_list}, ord("2"));
	push(@{$codepoint_list}, ord("3"));
	print "codepointList size: ", scalar(@{$codepoint_list}), "\n";
	print "codepointList: ", Utils::listToString($codepoint_list), "\n";

	print "stringList size: ", scalar(@{$string_list}), "\n";
	push(@{$string_list}, "ghi");
	print "stringList size: ", scalar(@{$string_list}), "\n";
	print "stringList: ", Utils::listToString($string_list), "\n";

	print "intMap size: ", scalar(keys(%$int_map)), "\n";
	$int_map->{"red"} = 1;
	$int_map->{"blue"} = 2;
	$int_map->{"blue"} = 3;
	print "intMap size: ", scalar(keys(%$int_map)), "\n";
	print "intMap: ", Utils::mapToString($int_map), "\n";

	print Utils::tupleToString($two_tuple), "\n";
	print Utils::tupleToString($three_tuple), "\n";
	print Utils::tupleToString($list_tuple), "\n";
	print Utils::tupleToString($map_tuple), "\n";
	print Utils::tupleToString($tuple_tuple), "\n";
	print Utils::tupleToString($fancy_tuple), "\n";

	print Utils::listToString($int_2d_list), "\n";
	print Utils::listToString($map_list), "\n";
	print Utils::listToString($tuple_list), "\n";
	print Utils::mapToString($list_map), "\n";
	print Utils::mapToString($map_map), "\n";
	print Utils::mapToString($tuple_map), "\n";

}

