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

	our $privateStaticInt = 2;
	our $privateStaticFinalInt = 4;
	our $protectedStaticInt = 2;
	our $protectedStaticFinalInt = 4;
	our $publicStaticInt = 2;
	our $publicStaticFinalInt = 4;

	our $KELVIN_TO_RANKINE = 1.8;

	sub ratioROverK {
		return $Temperature::KELVIN_TO_RANKINE;
	}

# Constructor
	sub new {
		my $class = shift @_;
		my $self = {};
		my $tempInCelsius = shift @_;

		$self->{'temperatureInCelsius'} = $tempInCelsius;
		$self->{'privateInt'} = 5;
		$self->{'protectedInt'} = 6;
		$self->{'publicInt'} = 7;
		bless $self, $class;
		return $self;
	}

# Celsius getter
	sub getCelsius {
		my ($self) = @_;
		return $self->{'temperatureInCelsius'};
	}

# Celsius setter
	sub setCelsius {
		my ($self, $temperatureInCelsius) = @_;
		$self->{'temperatureInCelsius'} = $temperatureInCelsius;
	}

# Kelvin getter
	sub getKelvin {
		my ($self) = @_;
		return $self->getCelsius() + $Temperature::CELSIUS_TO_KELVIN;
	}

# Kelvin setter
	sub setKelvin {
		my ($self, $k) = @_;
		$self->setCelsius($k - $Temperature::CELSIUS_TO_KELVIN);
	}

# Rankine getter
	sub getRankine {
		my ($self) = @_;
		return $self->getKelvin() * $Temperature::KELVIN_TO_RANKINE;
	}

# Rankine setter
	sub setRankine {
		my ($self, $r) = @_;
		$self->setKelvin($r / Temperature::ratioROverK());
	}

# Fahrenheit getter
	sub getFahrenheit {
		my ($self) = @_;
		return $self->getRankine() - $Temperature::FAHRENHEIT_TO_RANKINE;
	}

# Fahrenheit setter
	sub setFahrenheit {
		my ($self, $f) = @_;
		$self->setRankine($f + $Temperature::FAHRENHEIT_TO_RANKINE);
	}

}

package Stack {
	our $classStack = [];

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

	sub classSize {
		return scalar(@{$Stack::classStack});
	}

	sub setStack {
		my ($self, $i, $v) = @_;
		if (scalar(@{$self->{'stack'}}) > $i) {
			$self->{'stack'}->[$i] = $v;
		}
	}

	sub getStack {
		my ($self, $i) = @_;
		if (scalar(@{$self->{'stack'}}) > $i) {
			return $self->{'stack'}->[$i];
		} else {
			return 0;
		}
	}
}

package Dictionary {
	our $publicDictionary = {};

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
	Private Captain General
);
}

package NameAndRank {
	my $data;
	our $staticData = ["Bubba", Rank::General];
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

	sub getRank {
		my ($self) = @_;
		return $self->{'rank'};
	}

	sub toString {
		my ($self) = @_;
		my $result = "";
		if ($self->{'data'}->[1] == Rank::Private) {
			$result = "Private ";
		} elsif ($self->{'data'}->[1] == Rank::Captain) {
			$result = "Captain ";
		} elsif ($self->{'data'}->[1] == Rank::General) {
			$result = "General ";
		}
		return $result . $self->{'data'}->[0];
	}
}

package Color {
use Class::Enum qw(
	red green blue
);
}

sub passColorFunction {
	my ($c) = @_;
	my $result = "";
	if ($c == Color::red) {
		$result = "red";
	} elsif ($c == Color::green) {
		$result = "green";
	} elsif ($c == Color::blue) {
		$result = "blue";
	}
	return $result;
}

sub returnColorFunction {
	my ($i) = @_;
	my $result;
	if ($i == 10) {
		$result = Color::green;
	} elsif ($i == 20) {
		$result = Color::blue;
	} else {
		$result = Color::red;
	}
	return $result;
}

MAIN:
{
	my $t = new Temperature(0.0);

	$t->setFahrenheit(-40.0);
	print Utils::messageFormat("Celcius: \{0\}", $t->getCelsius()), "\n";
	print Utils::messageFormat("Kelvin: \{0\}", $t->getKelvin()), "\n";
	print Utils::messageFormat("Fahrenheit: \{0\}", $t->getFahrenheit()), "\n";
	print Utils::messageFormat("Rankine: \{0\}", $t->getRankine()), "\n";
	print Utils::messageFormat("KELVIN_TO_RANKINE: \{0\}", $Temperature::KELVIN_TO_RANKINE), "\n";
	print Utils::messageFormat("Rankine/Kelvin: \{0\}", Temperature::ratioROverK()), "\n";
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

	my $nar = new NameAndRank("Rich", Rank::General);
	my $narTuple = $nar->get();
	print $nar->toString(), "\n";

	my $c = Color::red;
	if ($c == Color::red) {
		print "RED\n";
	}

	$c = Color::blue;
	if ($c == Color::red) {
		print "RED\n";
	} elsif ($c == Color::green) {
		print "GREEN\n";
	} elsif ($c == Color::blue) {
		print "BLUE\n";
	}

	print passColorFunction($c), "\n";
	print passColorFunction(Color::green), "\n";
	print Utils::enumToString(returnColorFunction(10)), "\n";
	print Utils::enumToString(returnColorFunction(5)), "\n";
}

