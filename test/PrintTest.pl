#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our $i = 32;
our $j = -64;
MAIN:
{
	my $b = 1;
	my $B = 0;
	my $f = 32.0;
	my $h = -128.0;
	my $s = "Hello";
	print(($b ? "TRUE" : "FALSE"), " ", ($B ? "TRUE" : "FALSE"), "\n");
	print $i, " ", $j;
	print $f, " ", $h, "\n";
	print $s, "\n";
	print $i, " ", $s, " ", $f;
	print "\n";
	print $s, " ", $h, " ", $j;
	print "\n";
	print $i, " ", $j, " ", "Goodbye\n";
	print "Goodbye", " ", $h, " ", $f, "\n";
}
