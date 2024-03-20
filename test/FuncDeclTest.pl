#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

sub Func1 {
	my ($a, $b) = @_;
	return $b ? $a : 0;
}
sub Func2 {
	my ($s) = @_;
	return $s . "!";
}
MAIN:
{
	my $a = Func1(326, 1);
	print $a, "\n";
	$a = Func1(326, 0);
	print $a, "\n";
	my $s = "Hello";
	my $s2 = Func2($s);
	my $s3 = Func2("Goodbye");
	print $s2, "\n";
	print $s3, "\n";
}
