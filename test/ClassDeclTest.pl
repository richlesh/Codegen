#!/usr/bin/env perl
use utf8;
use Utils;
use strict;
use warnings;

our $AN_INT_CONST = 3;
sub func1_and_func2 {
	my ($an_int, $a_bool) = @_;
	return $a_bool ? $an_int : 0;
}
package ColorRedGreenBlue {
use Class::Enum (
	"RED_GREEN",
	"GREEN_BLUE",
	"BLUE_GREEN",
	"RED" => { ordinal => 10 },
	"GREEN",
	"BLUE"
);
}

package ClassOneTwo {
	our $a_class_member = 326;
	sub new {
		my $class = shift @_;
		my $self = {};
		my $x_arg = shift @_;
		my $s_arg = shift @_;

		$self->{'an_int_member'} = $x_arg;
		$self->{'a_string_member'} = $s_arg;
		bless $self, $class;
		return $self;
	}
	sub get_int {
		my ($self) = @_;
		return $self->{'an_int_member'};
	}
	sub get_string {
		my ($self) = @_;
		return $self->{'a_string_member'};
	}
}

MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	my $abc_def = func1_and_func2(326, 1);
	print $abc_def, "\n";
	$abc_def = func1_and_func2(326, 0);
	print $abc_def, "\n";
	$abc_def = $AN_INT_CONST;
	print $abc_def, "\n";
	my $an_object = new ClassOneTwo(3, "Hello");
	my $an_int = $an_object->get_int();
	my $a_string = $an_object->get_string();
	my $color_red_green_blue = ColorRedGreenBlue::GREEN_BLUE;
	print $abc_def, "\n";
	print $an_int, "\n";
	print $a_string, "\n";
	print Utils::enumToString($color_red_green_blue), "\n";
	print ColorRedGreenBlue::BLUE->ordinal, "\n";
}
