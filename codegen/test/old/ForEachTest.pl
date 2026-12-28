#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

MAIN:
{
	my $v = [1, 2, 3, 4];
	my $s = "Hello";
	foreach my $i (@$v) {
		print $i, "\n";
	}
	foreach my $i (@$v) {
		print $i, "\n";
	}
	foreach my $c (split('', $s)) {
		print $c, "\n";
	}
}
