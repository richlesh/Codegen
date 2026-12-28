#!/usr/bin/env perl
use utf8;
###############################################################################
# This program converts text to Morse code.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

use strict;
use warnings;

our $MORSE_CODE = [
	"   ",									# 
	"−·−·−−",								# !
	"·−··−·",								# "
	"",										# #
	"···−··−",								# $
	"",										# %
	"·−···",								# &
	"·−−−−·",								# '
	"−·−−·",								# (
	"−·−−·−",								# )
	"",										# *
	"·−·−·",								# +
	"−−··−−",								# ,
	"−····−",								# -
	"·−·−·−",								# .
	"−··−·",								# /
	"−−−−−",								# 0
	"·−−−−",								# 1
	"··−−−",								# 2
	"···−−",								# 3
	"····−",								# 4
	"·····",								# 5
	"−····",								# 6
	"−−···",								# 7
	"−−−··",								# 8
	"−−−−·",								# 9
	"−−−···",								# :
	"−·−·−·",								# ;
	"",										# <
	"−···−",								# =
	"",										# >
	"··−−··",								# ?
	"·−−·−·",								# @
	"· −",									# A
	"−···",									# B
	"−·−·",									# C
	"−··",									# D
	"·",									# E
	"··−·",									# F
	"−−·",									# G
	"····",									# H
	"··",									# I
	"·−−−",									# J
	"−·−",									# K
	"·−··",									# L
	"−−",									# M
	"−·",									# N
	"−−−",									# O
	"·−−·",									# P
	"−−·−",									# Q
	"·−·",									# R
	"···",									# S
	"−",									# T
	"··−",									# U
	"···−",									# V
	"·−−",									# W
	"−··−",									# X
	"−·−−",									# Y
	"−−··",									# Z
	"",										# [
	"",										# \
	"",										# ]
	"",										# ^
	"··−−·−"								# _
];

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	foreach my $arg (@ARGV) {
		utf8::decode($arg);
	}
	if (scalar(@ARGV) == 0) {
		print "Syntax: ", "MorseCode", " \{message\}\n";
		exit 1;
	}

	for (my $m = 1; $m <= scalar(@ARGV); ++$m) {
		if ($m != 1) {
			print "   ";
		}
		my $first = 1;
		foreach my $c (split('', $ARGV[$m - 1])) {
			my $cp = ord($c);
			if ($cp < 32 || $cp >= 128) {
				next;
			}
			if ($cp >= 96) {
				$cp -= 32;
			}
			if (!$first) {
				print " ";
			}
			print $MORSE_CODE->[$cp - 32];
			$first = 0;
		}
	}
	print "\n";
}

