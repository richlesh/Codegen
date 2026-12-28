#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

sub Func1 {
	my ($f) = @_;
	if ($f < 64.0) {
		print "Less\n";
	}
	if ($f < 64.0) {
		print "Less\n";
	} else {
		print "Equal or More\n";
	}
	if ($f < 64.0) {
		print "Less\n";
	} elsif ($f > 64.0) {
		print "More\n";
	} else {
		print "Equal\n";
	}
}
MAIN:
{
	my $f = 32.0;
	Func1($f);
	$f = 64.0;
	Func1($f);
	$f = 65.0;
	Func1($f);
}
