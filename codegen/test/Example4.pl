#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests classes.
# 
# Copyright © 2021 Richard Lesh.  All rights reserved.
###############################################################################

use Clone;
use Utils;
use strict;
use warnings;

package Temperature {
###############################################################################
# Internal representation for Temperature is in Celsius
###############################################################################
	our $CELSIUS_TO_KELVIN = 273.15;
	our $FAHRENHEIT_TO_RANKINE = 459.67;

	our $PRIVATE_STATIC_INT = 2;
	our $PRIVATE_STATIC_FINAL_INT = 4;
	our $PROTECTED_STATIC_INT = 2;
	our $PROTECTED_STATIC_FINAL_INT = 4;
	our $PUBLIC_STATIC_INT = 2;
	our $PUBLIC_STATIC_FINAL_INT = 4;

	our $KELVIN_TO_RANKINE = 1.8;

	sub ratio_rankine_over_kelvin {
		return $Temperature::KELVIN_TO_RANKINE;
	}

# Constructor
	sub new {
		my $class = shift @_;
		my $self = {};
		my $temp_in_celsius = shift @_;

		$self->{'temperature_in_celsius'} = $temp_in_celsius;
		$self->{'private_int'} = 5;
		$self->{'protected_int'} = 6;
		$self->{'public_int'} = 7;
		bless $self, $class;
		return $self;
	}

# Celsius getter
	sub get_celsius {
		my ($self) = @_;
		return $self->{'temperature_in_celsius'};
	}

# Celsius setter
	sub set_celsius {
		my ($self, $temperature_in_celsius) = @_;
		$self->{'temperature_in_celsius'} = $temperature_in_celsius;
	}

# Kelvin getter
	sub get_kelvin {
		my ($self) = @_;
		return $self->get_celsius() + $Temperature::CELSIUS_TO_KELVIN;
	}

# Kelvin setter
	sub set_kelvin {
		my ($self, $k) = @_;
		$self->set_celsius($k - $Temperature::CELSIUS_TO_KELVIN);
	}

# Rankine getter
	sub get_rankine {
		my ($self) = @_;
		return $self->get_kelvin() * $Temperature::KELVIN_TO_RANKINE;
	}

# Rankine setter
	sub set_rankine {
		my ($self, $r) = @_;
		$self->set_kelvin($r / Temperature::ratio_rankine_over_kelvin());
	}

# Fahrenheit getter
	sub get_fahrenheit {
		my ($self) = @_;
		return $self->get_rankine() - $Temperature::FAHRENHEIT_TO_RANKINE;
	}

# Fahrenheit setter
	sub set_fahrenheit {
		my ($self, $f) = @_;
		$self->set_rankine($f + $Temperature::FAHRENHEIT_TO_RANKINE);
	}

}

package Stack {
	our $CLASS_STACK = [];

	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'stack'} = [];
		bless $self, $class;
		return $self;
	}

	sub push {
		my ($self, $i) = @_;
		push(@{$self->{'stack'}}, $i);
	}

	sub pop {
		my ($self) = @_;
		return pop(@{$self->{'stack'}});
	}

	sub peek {
		my ($self) = @_;
		return $self->{'stack'}->[-1];
	}

	sub size {
		my ($self) = @_;
		return scalar(@{$self->{'stack'}});
	}

	sub class_size {
		return scalar(@{$Stack::CLASS_STACK});
	}

	sub set_stack {
		my ($self, $i, $v) = @_;
		if (scalar(@{$self->{'stack'}}) > $i) {
			$self->{'stack'}[$i] = $v;
		}
	}

	sub get_stack {
		my ($self, $i) = @_;
		if (scalar(@{$self->{'stack'}}) > $i) {
			return $self->{'stack'}[$i];
		} else {
			return 0;
		}
	}
}

package Dictionary {
	our $PUBLIC_DICTIONARY = {};

	sub new {
		my $class = shift @_;
		my $self = {};
		$self->{'dictionary'} = {};
		bless $self, $class;
		return $self;
	}

	sub add {
		my ($self, $name, $phone) = @_;
		$self->{'dictionary'}->{$name} = $phone;
	}

	sub find {
		my ($self, $name) = @_;
		return $self->{'dictionary'}->{$name};
	}
}

package Rank {
use Class::Enum qw(
	PRIVATE CAPTAIN GENERAL
);
}

package NameAndRank {
	my $data;
	our $STATIC_DATA = ["Bubba", Rank::GENERAL];
	my $rank;
	my $dict;

	sub new {
		my $class = shift @_;
		my $self = {};
		my $name = shift @_;
		my $rank = shift @_;

		my $d = new Dictionary();
		$d->add($name, "555-5555");
		$self->{'data'} = [$name, $rank];
		$self->{'rank'} = $rank;
		$self->{'dict'} = $d;
		bless $self, $class;
		return $self;
	}

	sub get {
		my ($self) = @_;
		return Clone::clone($self->{'data'});
	}

	sub get_rank {
		my ($self) = @_;
		return $self->{'rank'};
	}

	sub to_string {
		my ($self) = @_;
		my $result = "";
		if ($self->{'data'}->[1] == Rank::PRIVATE) {
			$result = "Private ";
		} elsif ($self->{'data'}->[1] == Rank::CAPTAIN) {
			$result = "Captain ";
		} elsif ($self->{'data'}->[1] == Rank::GENERAL) {
			$result = "General ";
		}
		return $result . $self->{'data'}->[0];
	}
}

package Color {
use Class::Enum qw(
	RED GREEN BLUE
);
}

sub pass_color_function {
	my ($c) = @_;
	my $result = "";
	if ($c == Color::RED) {
		$result = "red";
	} elsif ($c == Color::GREEN) {
		$result = "green";
	} elsif ($c == Color::BLUE) {
		$result = "blue";
	}
	return $result;
}

sub return_color_function {
	my ($i) = @_;
	my $result;
	if ($i == 10) {
		$result = Color::GREEN;
	} elsif ($i == 20) {
		$result = Color::BLUE;
	} else {
		$result = Color::RED;
	}
	return $result;
}

MAIN:
{
	my $t = new Temperature(0.0);

	$t->set_fahrenheit(-40.0);
	print Utils::messageFormat("Celcius: \{0\}", $t->get_celsius()), "\n";
	print Utils::messageFormat("Kelvin: \{0\}", $t->get_kelvin()), "\n";
	print Utils::messageFormat("Fahrenheit: \{0\}", $t->get_fahrenheit()), "\n";
	print Utils::messageFormat("Rankine: \{0\}", $t->get_rankine()), "\n";
	print Utils::messageFormat("KELVIN_TO_RANKINE: \{0\}", $Temperature::KELVIN_TO_RANKINE), "\n";
	print Utils::messageFormat("Rankine/Kelvin: \{0\}", Temperature::ratio_rankine_over_kelvin()), "\n";
	print "\n";

	my $stack = new Stack();
	$stack->push(1);
	$stack->push(2);
	$stack->push(3);
	print $stack->pop(), "\n";
	print $stack->pop(), "\n";
	print $stack->pop(), "\n";

	my $dict = new Dictionary();
	$dict->add("Rich", "555-5555");
	print $dict->find("Rich"), "\n";

	my $nar = new NameAndRank("Rich", Rank::GENERAL);
	my $nar_tuple = $nar->get();
	print $nar->to_string(), "\n";

	my $c = Color::RED;
	if ($c == Color::RED) {
		print "RED\n";
	}

	$c = Color::BLUE;
	if ($c == Color::RED) {
		print "RED\n";
	} elsif ($c == Color::GREEN) {
		print "GREEN\n";
	} elsif ($c == Color::BLUE) {
		print "BLUE\n";
	}

	print pass_color_function($c), "\n";
	print pass_color_function(Color::GREEN), "\n";
	print Utils::enumToString(return_color_function(10)), "\n";
	print Utils::enumToString(return_color_function(5)), "\n";
}

