#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

MAIN:
{
	my $i = 10;
	while ($i > 0) {
		print $i, "\n";
		--$i;
	}
	do {
		print $i, "\n";
		++$i;
	} while ($i < 10);
}
