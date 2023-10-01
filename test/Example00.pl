#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests basic type declarations.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

use Error::Simple;
use Utils;
use strict;
use warnings;

our $GLOBAL_BOOL;
our $GLOBAL_BYTE;
our $GLOBAL_CHAR;
our $GLOBAL_SHORT;
our $GLOBAL_INT16;
our $GLOBAL_INT;
our $GLOBAL_INT32;
our $GLOBAL_LONG;
our $GLOBAL_INT64;
our $GLOBAL_DOUBLE;
our $GLOBAL_STRING;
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
	MON => { ordinal => 1 },
	TUE => { ordinal => 2 },
	WED => { ordinal => 3 }
);
}

package Temperature;
	our $count = 0;

	sub new {
		my $class = shift @_;
		my $self = {};
		my $temp_in_celsius = shift @_;

		Temperature::incr_count();
		$self->{temperature_in_celsius} = $temp_in_celsius;
		bless $self, $class;
		return $self;
	}

	sub get_celsius {
		my ($self) = @_;
		return $self->{temperature_in_celsius};
	}

	sub get_fahrenheit {
		my ($self) = @_;
		return $self->{temperature_in_celsius} * 9.0 / 5.0 + 32.0;
	}

	sub set_celsius {
		my ($self, $c) = @_;
		$self->{temperature_in_celsius} = $c;
	}

	sub set_fahrenheit {
		my ($self, $f) = @_;
		$self->{temperature_in_celsius} = ($f - 32.0) * 5.0 / 9.0;
	}

	sub get_count {
		return $Temperature::count;
	}

	sub incr_count {
		$Temperature::count = $Temperature::count + 1;
	}

package main;

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	foreach my $arg (@ARGV) {
		utf8::decode($arg);
	}
	my $local_bool = 1;
	my $local_int;
	my $local_double = 1.23;
	my $local_string = "Hello";
	my $local_exception;
	my $const_int32 = 326;
	my $const_int64 = 3261963;
	my $const_double = 3.1415926;
	my $const_string = "Goodbye";
	my $bool_list = [];
	my $int_list = [];
	my $codepoint_list = [];
	my $exception_list = [];
	my $int_map = {};
	my $exception_map = {};
	my $two_tuple;
	my $three_tuple;
	my $reggie = qr/^.*x$/i;
	my $c = Color::RED;
	my $t = new Temperature(0.0);
	print "Temperature Count: ", Temperature::get_count(), "\n";
	my $int_2d_list = [];
	my $map_list = [];
	my $tuple_list = [];
	my $list_map = {};
	my $map_map = {};
	my $tuple_map = {};
	my $fancy_tuple;

	$local_int = 0x7fffffff;
	print "localInt: ", $local_int, "\n";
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
	print "boolList: ", scalar(@{$bool_list}), "\n";
	print "intList: ", scalar(@{$int_list}), "\n";
	print "codepointList: ", scalar(@{$codepoint_list}), "\n";
	print "exceptionList: ", scalar(@{$exception_list}), "\n";
	print "intMap: ", scalar(keys(%$int_map)), "\n";
	print "exceptionMap: ", scalar(keys(%$exception_map)), "\n";
}

