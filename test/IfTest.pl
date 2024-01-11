#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

MAIN:
{
	my $f = 32.0;
	if ($f < 64) {
		print "Less\n";
	}
	if ($f < 64) {
		print "Less\n";
	} else {
		print "Equal or More\n";
	}
	if ($f < 64) {
		print "Less\n";
	} elsif ($f > 64) {
		print "More\n";
	} else {
		print "Equal\n";
	}
}
