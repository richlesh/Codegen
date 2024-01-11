#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

sub Func1 {
	my ($a, $b) = @_;
	return $b ? $a : 0;
}
MAIN:
{
	my $a = Func1(326, 1);
	$a = Func1(326, 0);
	print $a, "\n";
}
