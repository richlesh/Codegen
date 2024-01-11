#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

MAIN:
{
	my $i = 10;
	my $c = "A";
	my $s = "Hello";
	if ($i == 1) {
		++$i;
	} elsif ($i == 2) {
		$i += 2;
	}
	if ($c eq "A" || $c eq "B" || $c eq "C") {
		++$i;
	} elsif ($c eq "D" || $c eq "E" || $c eq "F") {
		$i += 2;
	} else {
		$i += 3;
	}
	if ($s eq "Hello") {
		++$i;
	} elsif ($s eq "Goodbye" || $s eq "Adios") {
		$i += 2;
	} else {
		$i += 3;
	}
}
