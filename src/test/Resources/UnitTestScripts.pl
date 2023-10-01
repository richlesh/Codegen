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
#!/usr/bin/env node;
const AN_INT_CONST = 3;
function func1AndFunc2(anInt, aBool) {
	return aBool ? anInt : 0;
}
const ColorRedGreenBlue = Object.freeze({
	RED_GREEN: 0,
	GREEN_BLUE: 1,
	BLUE_GREEN: 2
});
class ClassOneTwo {
	aStringMember;
	#anIntMember = 326;
	constructor(xArg, sArg) {
		this.#anIntMember = xArg;
		this.s = sArg;
	}
	getInt() {
		return this.#anIntMember;
	}
	getString() {
		return this.aStringMember;
	}
}
const main = async () => {
	let abcDef = func1AndFunc2(326, true);
	abcDef = func1AndFunc2(326, false);
	abcDef = AN_INT_CONST;
	let anObject = new ClassOneTwo(3, "Hello");
	let anInt = anObject.#getInt();
	let aString = anObject.#getString();
	let colorRedGreenBlue = ColorRedGreenBlue.GREEN_BLUE;
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<<
