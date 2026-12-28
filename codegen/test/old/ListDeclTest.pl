#!/usr/bin/env perl
use utf8;
use Clone;
use Utils;
use strict;
use warnings;

our $SA = [1, 2, 3];
our $SB = [@$SA];
our $SC = [1, 4, 9];
our $SD = [(undef) x 10];
our $SE = [];

package Class1 {
	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'ma'} = [];
		$self->{'mb'} = [1, 2, 3, 4];
		$self->{'mc'} = [1, 5, 9];
		bless $self, $class;
		return $self;
	}
}

MAIN:
{
	my $a = [(undef) x 16];
	push(@{$a}, 10);
	push(@{$a}, 20);
	push(@{$a}, 30);
	pop(@{$a});
	my $b = Clone::clone($a);
	my $c = [1, 2, 3, 4];
	my $d = [1, 4, 9, 16];
	my $e = [];
	my $f = [@$a];

	$b->[0] = 1;
	$b->[1] = 2;
	$f->[0] = 3;
	print Utils::listToString($SA), "\n";
	print Utils::listToString($SB), "\n";
	print Utils::listToString($SC), "\n";
	print Utils::listToString($SD), "\n";
	print Utils::listToString($SE), "\n";

	print Utils::listToString($a), "\n";
	print Utils::listToString($b), "\n";
	print Utils::listToString($c), "\n";
	print Utils::listToString($d), "\n";
	print Utils::listToString($e), "\n";
	print Utils::listToString($f), "\n";
}
