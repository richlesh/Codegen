#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

sub Func1 {
	my ($i) = @_;
	if ($i == 1) {
		print 1, "\n";
	} elsif ($i == 2) {
		print 2, "\n";
	}
}
sub Func2 {
	my ($c) = @_;
	if ($c eq "A" || $c eq "B" || $c eq "C") {
		print "ABC\n";
	} elsif ($c eq "D" || $c eq "E" || $c eq "F") {
		print "DEF\n";
	} else {
		print "Default\n";
	}
}
sub Func3 {
	my ($s) = @_;
	if ($s eq "Hello") {
		print "Hello\n";
	} elsif ($s eq "Goodbye" || $s eq "Adios") {
		print "Chao\n";
	} else {
		print "Default\n";
	}
}
MAIN:
{
	my $i = 1;
	Func1($i);
	$i = 2;
	Func1($i);
	my $c = "A";
	Func2($c);
	$c = "B";
	Func2($c);
	$c = "C";
	Func2($c);
	Func2("D");
	Func2("E");
	Func2("F");
	Func2("G");
	my $s = "Hello";
	Func3($s);
	$s = "Adios";
	Func3($s);
	Func3("Nothing");
}
