#!/usr/bin/env perl
use utf8;
use Utils;
use strict;
use warnings;

our $a = {};
our $b = {};
our $c = {};
our $d = {};
our $e = {};

package Class1 {
	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'a'} = {
			"a" => 1,
			"b" => 2,
			"c" => 3};
		$self->{'b'} = $self->{'a'};
		$self->{'c'} = {
			"a" => 1,
			"b" => 5,
			"c" => 9};
		$self->{'d'} = {};
		$self->{'e'} = {};
		bless $self, $class;
		return $self;
	}
}

MAIN:
{
	my $ma = {};
	my $mb = $ma;
	my $mc = {
		"a" => 1,
		"b" => 2,
		"c" => 3
	};
	my $md = {
		"a" => 1,
		"b" => 5,
		"c" => 9
	};
	print $ma, "\n";
	print $mb, "\n";
	print $mc, "\n";
	print $md, "\n";
}
