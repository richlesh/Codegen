<<<<<<<<<<<<<<<<<<<< File
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

<<<<<<<<<<<<<<<<<<<< Comments
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

# This is a comment
###############################################################################
# This is a
# multi-line
# comment
###############################################################################
<<<<<<<<<<<<<<<<<<<< ScalarDecl
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our ($i, $j, $k) = (32, -64, undef);
package Class1;
	our ($s, $t, $u) = (undef, "hello", "bye");

package main;
MAIN:
{
	my ($f, $g, $h) = (32.0, undef, -128.0);
}
<<<<<<<<<<<<<<<<<<<< ListDecl
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our $a = [];
our $b = $a;
our $c = [1, 2, 3, 4];
our $d = [1, 5, 9];
our $e = [];

package Class1;
	my $a = [];
	my $b = $self->{a};
	my $c = [1, 2, 3, 4];
	my $d = [1, 5, 9];
	my $e = [];

package main;
MAIN:
{
	my $a = [];
	my $b = $a;
	my $c = [1, 2, 3, 4];
	my $d = [1, 5, 9];
	my $e = [];
}
<<<<<<<<<<<<<<<<<<<< MapDecl
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our $a = {};
our $b = $a;
our $c = {
	"a" => 1,
	"b" => 2,
	"c" => 3
};
our $d = {
	"a" => 1,
	"b" => 5,
	"c" => 9
};

package Class1;
	my $a = {};
	my $b = $self->{a};
	my $c = {
		"a" => 1,
		"b" => 2,
		"c" => 3
	};
	my $d = {
		"a" => 1,
		"b" => 5,
		"c" => 9
	};

package main;
MAIN:
{
	my $a = {};
	my $b = $a;
	my $c = {
		"a" => 1,
		"b" => 2,
		"c" => 3
	};
	my $d = {
		"a" => 1,
		"b" => 5,
		"c" => 9
	};
}
<<<<<<<<<<<<<<<<<<<< TupleDecl
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our $c = [1, 3.1415, "hello"];
our $d = [1, 3.1415, "hello"];

package Class1;
	my $c = [1, 3.1415, "hello"];
	my $d = [1, 3.1415, "hello"];

package main;
MAIN:
{
	my $c = [1, 3.1415, "hello"];
	my $d = [1, 3.1415, "hello"];
	my $a;
	my $b;
	my $s;
	($a, $b, $s) = @$c;
}
<<<<<<<<<<<<<<<<<<<< ClassDecl
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

package Class1;
	package Class1::Color {
	use Class::Enum qw(
		RED GREEN BLUE
	);
	}

# comment 1
###############################################################################
# 		line 1
# 		line 2
# 		line 3
###############################################################################
	sub new {
		my $class = shift @_;
		my $self = {};
		my $x = shift @_;
		my $s = shift @_;

		$self->{i} = $x;
		$self->{s} = $s;
		bless $self, $class;
		return $self;
	}
	sub getInt {
		my ($self) = @_;
		return $self->{i};
	}
	sub getString {
		my ($self) = @_;
		return $self->{s};
	}

package main;
MAIN:
{
	my $o = new Class1(3, "Hello");
	my $a = $o->getInt();
	my $s = $o->getString();
}
<<<<<<<<<<<<<<<<<<<< FuncDecl
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

sub Func1 {
	my ($a, $b) = @_;
	return $b ? $a : 0;
}
MAIN:
{
	my $a = Func1(326, 1);
	$a = Func1(326, 0);
}
<<<<<<<<<<<<<<<<<<<< Case
#!/usr/bin/env perl
use utf8;
use strict;
use warnings;

our $AN_INT_CONST = 3;
sub func1_and_func2 {
	my ($an_int, $a_bool) = @_;
	return $a_bool ? $an_int : 0;
}
package ColorRedGreenBlue {
use Class::Enum qw(
	RED_GREEN GREEN_BLUE BLUE_GREEN
);
}

package ClassOneTwo;
	sub new {
		my $class = shift @_;
		my $self = {};
		my $x_arg = shift @_;
		my $s_arg = shift @_;

		$self->{an_int_member} = $x_arg;
		$self->{s} = $s_arg;
		bless $self, $class;
		return $self;
	}
	sub get_int {
		my ($self) = @_;
		return $self->{an_int_member};
	}
	sub get_string {
		my ($self) = @_;
		return $self->{a_string_member};
	}

package main;
MAIN:
{
	my $abc_def = func1_and_func2(326, 1);
	$abc_def = func1_and_func2(326, 0);
	$abc_def = $AN_INT_CONST;
	my $an_object = new ClassOneTwo(3, "Hello");
	my $an_int = $an_object->get_int();
	my $a_string = $an_object->get_string();
	my $color_red_green_blue = ColorRedGreenBlue->{GREEN_BLUE};
}
<<<<<<<<<<<<<<<<<<<<
