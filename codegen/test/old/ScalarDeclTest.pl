#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our $i = 32;
our $j = -64;
our $k = 60 * 60 * 24;
our $m = int(326 / 2);
package Class1 {
	our $pi = 3;
	our $s = 40;
	our $t = 326;
	our $u = 3261963;
}

MAIN:
{
	my $f = 32.0;
	my $g = 0.0;
	my $h = -128.0;
	print $Class1::s, " ", $Class1::t, " ", $Class1::u, "\n";
	print $i, " ", $j, " ", $k, " ", $m, "\n";
	print $f, " ", $g, " ", $h, " ", $Class1::pi, "\n";
}
