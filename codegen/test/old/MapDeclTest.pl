#!/usr/bin/env perl
use utf8;
use Clone;
use Utils;
use strict;
use warnings;

our $sa = {};
our $sb = {};
our $sc = {};
our $sd = {};
our $se = {};

package Class1 {
	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'a'} = {
			"a" => 1,
			"b" => 2,
			"c" => 3};
		$self->{'b'} = {
			"d" => 1,
			"e" => 2,
			"f" => 3};
		$self->{'c'} = {
			"g" => 1,
			"h" => 5,
			"i" => 9};
		$self->{'d'} = {};
		$self->{'e'} = {};
		bless $self, $class;
		return $self;
	}
}

MAIN:
{
	my $ma = {};
	$ma->{"red"} = 1;
	$ma->{"blue"} = 2;
	my $mb = Clone::clone($ma);
	$mb->{"yellow"} = 3;
	my $mc = {
		"g" => 1,
		"h" => 2,
		"i" => 3
	};
	my $md = {
		"j" => 1,
		"k" => 5,
		"l" => 9
	};
	print Utils::mapToString($ma), "\n";
	print Utils::mapToString($mb), "\n";
	print Utils::mapToString($mc), "\n";
	print Utils::mapToString($md), "\n";
	print $mb->{"blue"}, "\n";
	print((exists $mb->{"green"} ? "TRUE" : "FALSE"), "\n");
}
