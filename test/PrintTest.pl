#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our ($i, $j) = (32, -64);
MAIN:
{
	my ($f, $h) = (32.0, -128.0);
	my $s = "Hello";
	print $i, $j;
	print $f, $h, "\n";
	print $s, "\n";
	print $i, $s, $f;
	print "\n";
	print $s, $h, $j;
	print "\n";
	$i = 64;
	$j = 128;
	print $i, $j, "Goodbye\n";
	print "Goodbye", $h, $f, "\n";
}
