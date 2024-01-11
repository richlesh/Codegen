#!/usr/bin/env perl
use utf8;
use Utils;
use strict;
use warnings;

our $c = [1, 3.1415, "hello"];
our $d = [1, 3.1415, "hello"];

package Class1 {
	my $c = [1, 3.1415, "hello"];
	my $d = [326, 1.618, "goodbye"];
}

MAIN:
{
	my $c = [1, 3.1415, "hello"];
	my $d = [326, 1.618, "goodbye"];
	my $a;
	my $b;
	my $s;
	print $c, "\n";
	($a, $b, $s) = @$c;
	print $a, " ", $b, " ", $s, "\n";
	print $d, "\n";
	($a, $b, $s) = @$d;
	print $a, " ", $b, " ", $s, "\n";
}
