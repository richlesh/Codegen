#!/usr/bin/env perl
use utf8;
use Devel::Assert 'on';
use strict;
use warnings;

sub testfunc {
	my ($i) = @_;
	my $j = sqrt($i);
	return $j;
}
MAIN:
{
	my $i = 3.0;
	$i = testfunc($i);
	print $i, "\n";
	::assert($i > 0.0);
	::assert($i > 0.0);
	::assert($i > 0.0);
	::assert($i > 0.0);
	::assert($i < 0.0);
}
