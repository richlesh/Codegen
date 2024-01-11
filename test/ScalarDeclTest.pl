#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our ($i, $j, $k) = (32, -64, undef);
package Class1 {
	our $s = "";
	our $t = "hello";
	our $u = "bye";
}

MAIN:
{
	my ($f, $g, $h) = (32.0, 0, -128.0);
	print $f, " ", $g, " ", $h, "\n";
}
