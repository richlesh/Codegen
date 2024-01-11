#!/usr/bin/env perl
use utf8;
use Utils;
use strict;
use warnings;

our $a = [1, 2, 3];
our $b = $a;
our $c = [];
our $d = [];
our $e = [];

package Class1 {
	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'a'} = [];
		$self->{'b'} = $self->{'a'};
		$self->{'c'} = [1, 2, 3, 4];
		$self->{'d'} = [1, 5, 9];
		$self->{'e'} = [];
		bless $self, $class;
		return $self;
	}
}

MAIN:
{
	my $ma = [];
	my $mb = $ma;
	my $mc = [1, 2, 3, 4];
	my $md = [1, 5, 9];
	my $me = [];
	print $ma, "\n";
	print $mb, "\n";
	print $mc, "\n";
	print $md, "\n";
	print $me, "\n";
}
