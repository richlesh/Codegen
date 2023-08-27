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

our $globalBool;
our $globalByte;
our $globalChar;
our $globalShort;
our $globalInt16;
our $globalInt;
our $globalInt32;
our $globalLong;
our $globalInt64;
our $globalDouble;
our $globalString;
our $globalGetByte_T;
our $globalCodePoint_T;
our $globalBoolConst = 0;
our $globalByteConst = 0x7f;
our $globalCharConst = "a";
our $globalShortConst = 32767;
our $globalInt16Const = 0x7fff;
our $globalIntConst = 2147483647;
our $globalInt32Const = 0x7fffffff;
our $globalLongConst = 9223372036854775807;
our $globalInt64Const = 0x7fffffff;
our $globalDoubleConst = 3.141593;
our $globalStringConst = "Hello, World";
our $globalGetByte_TConst = 65;
our $globalCodePoint_TConst = 65;

package Color {
use Class::Enum qw(
	red green blue
);
}

package Temperature;

	sub new {
		my $class = shift @_;
		my $self = {};
		my $tempInCelsius = shift @_;

		$self->{temperatureInCelsius} = $tempInCelsius;
		bless $self, $class;
		return $self;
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
	my $localBool = 1;
	my $localInt;
	my $localDouble = 1.23;
	my $localString = "Hello";
	my $localException;
	my $constInt32 = 326;
	my $constInt64 = 3261963;
	my $constDouble = 3.1415926;
	my $constString = "Goodbye";
	my $boolList = [];
	my $intList = [];
	my $codepointList = [];
	my $exceptionList = [];
	my $intMap = {};
	my $exceptionMap = {};
	my $twoTuple;
	my $threeTuple;
	my $reggie = qr/^.*x$/i;
	my $c = Color::red;
	my $t = new Temperature(0.);
	my $int2DList = [];
	my $mapList = [];
	my $tupleList = [];
	my $listMap = {};
	my $mapMap = {};
	my $tupleMap = {};
	my $fancyTuple;

	$localInt = 0x7fffffff;
	print "localInt: ", $localInt, "\n";
	$localInt = -0x7fffffff;
	print "localInt: ", $localInt, "\n";
	$localInt = Utils::convertToSigned32(0x80000000);
	print "localInt: ", $localInt, "\n";
	$localInt = Utils::complement32((Utils::convertToSigned32(0x80000000)));
	print "localInt: ", $localInt, "\n";
	$localInt = Utils::convertToSigned32(0xffffffff);
	print "localInt: ", $localInt, "\n";
	$localInt = -0x1;
	print "localInt: ", $localInt, "\n";

	print "localBool: ", $localBool, "\n";
	print "localDouble: ", $localDouble, "\n";
	print "localString: ", $localString, "\n";
	print "constInt32: ", $constInt32, "\n";
	print "constInt64: ", $constInt64, "\n";
	print "constDouble: ", $constDouble, "\n";
	print "constString: ", $constString, "\n";
	print "boolList: ", scalar(@{$boolList}), "\n";
	print "intList: ", scalar(@{$intList}), "\n";
	print "codepointList: ", scalar(@{$codepointList}), "\n";
	print "exceptionList: ", scalar(@{$exceptionList}), "\n";
	print "intMap: ", scalar(keys(%$intMap)), "\n";
	print "exceptionMap: ", scalar(keys(%$exceptionMap)), "\n";
}

