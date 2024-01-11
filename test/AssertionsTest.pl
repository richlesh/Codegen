#!/usr/bin/env perl
use utf8;
use Devel::Assert 'on';
use strict;
use warnings;

sub testfunc {
	my ($i) = @_;
	::assert($i >= 0.0);
	my $j;
	$j = sqrt($i);
	::assert($j >= 0.0);
	return $j;
}
MAIN:
{
	my $i = 3.0;
	::assert($i == 3.0);
	$i = testfunc($i);
	::assert($i <= 3.0);
	print $i, "\n";
}
