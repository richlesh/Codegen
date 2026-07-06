#!/usr/bin/env perl
use utf8;
use Clone;
use Utils;
use strict;
use warnings;

our $SC = [1, 3.1415, "hello"];
our $SD = [326, 1.618, "goodbye"];

package Class1 {
	my $c;
	my $d;
	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'c'} = [1, 3.1415, "hello"];
		$self->{'d'} = [326, 1.618, "goodbye"];
		bless $self, $class;
		return $self;
	}
}

MAIN:
{
	my $c = Clone::clone($SC);
	my $d = [326, 1.618, "goodbye"];
	my $a;
	my $b;
	my $s;
	print Utils::tupleToString($c), "\n";
	($a, $b, $s) = @$c;
	print $a, " ", $b, " ", $s, "\n";
	print Utils::tupleToString($d), "\n";
	($a, $b, $s) = @$d;
	print $a, " ", $b, " ", $s, "\n";
}
