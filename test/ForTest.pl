#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

MAIN:
{
	my $i = 10;
	for ($i = 0; $i <= 10; ++$i) {
		print $i, "\n";
	}
	for (my $j = 0; $j < 10; $j += 2) {
		print $j, "\n";
	}
	for (my $d = 0.0; $d < 10.0; ++$d) {
		print $d, "\n";
	}
	for ($i = 0; $i < 10; ++$i) {
		if ($i == 5) {
			last;
		}
		print $i, "\n";
	}
	for (my $j = 10; $j > 0; --$j) {
		if ($i == 5) {
			next;
		}
		print $j, "\n";
	}
}
