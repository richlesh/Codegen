#!/usr/bin/env perl
use utf8;
###############################################################################
# This program tests basic language features.
# 
# Supply a command line argument of "assertion", "invariant", "precondition"
# or "postcondition" to test assertions with messages.  Use "assert" to test
# assertion without message.
# 
# Copyright © 2020 Richard Lesh.  All rights reserved.
###############################################################################

use Devel::Assert 'on';
use Error::Simple;
use Nice::Try;
use Utils;
use strict;
use warnings;

our $global_bool_const_k = 1;
our $global_byte_const_k = 0x7f;
our $global_char_const_k = "a";
our $global_short_const_k = 32767;
our $global_int16_const_k = 0x7fff;
our $global_int_const_k = 2147483647;
our $global_int32_const_k = 0x7fffffff;
our $global_long_const_k = 9223372036854775807;
our $global_int64_const_k = 0x7fffffff;
our $global_double_const_k = 3.141593;
our $global_string_const_k = "Hello, World!";
our $global_getbyte_t_const_k = 65;
our $global_codepoint_t_const_k = 65536;

sub bubba_func {
	my ($a, $b, $c, $d) = @_;
	return $a . $b . $c . $d;
}

sub thrower1 {
	die Error::NumberFormatException->new("Test Throw 1");
}

sub thrower2 {
	die Error::RuntimeException->new("Test Throw 2");
}

# One line comment
MAIN:
{
	binmode(STDOUT, ":utf8");
	binmode(STDERR, ":utf8");
	binmode(STDIN, ":utf8");
	foreach my $arg (@ARGV) {
		utf8::decode($arg);
	}
	print "Debug Test\n";
	Utils::debug($global_bool_const_k, "Should see this debug statement.");
	Utils::debug(!$global_bool_const_k, "Should not see this debug statement.");
	Utils::debug(1, "Should see this debug statement also.");
	Utils::debug(1, 123 . 456 . 768 . " Concat debug.");

	print "UseUnicode Test\n";
	print "Unicode\n";

	print "Utils Test\n";
	print "Utils\n";

	print "Language Pragma eq Test\n";
	my $SOURCE_LANG = "Source Language: ";
	print $SOURCE_LANG, "pl\n";

	print "Language Pragma Regex Test\n";
	print $SOURCE_LANG, "js or pl\n";

	print "UseCmdArgs Integer Test\n";
	print "UseCmdArgs == 1\n";

	print "UseCmdArgs Test\n";
	print "Program: ", "Example0\n";
	print "ARGC: ", scalar(@ARGV), "\n";

	if (scalar(@ARGV) >= 1) {
		print "Command Arg 1: ", $ARGV[0], "\n";
		::assert($ARGV[0] ne "assertion");
		::assert($ARGV[0] ne "invariant");
		::assert($ARGV[0] ne "precondition");
		::assert($ARGV[0] ne "postcondition");
		::assert($ARGV[0] ne "assert");
	}

	if (scalar(@ARGV) >= 2) {
		print "Command Arg 2: ", $ARGV[1], "\n";
	}

	my $a = "C-3PO";
	my $b = 32;
	my $c = 3.1415;
	my $d = 1;
	my $e = "e";

	print $global_bool_const_k, "\n";
	print $global_byte_const_k, "\n";
	print $global_char_const_k, "\n";
	print $global_short_const_k, "\n";
	print $global_int16_const_k, "\n";
	print $global_int_const_k, "\n";
	print $global_int32_const_k, "\n";
	print $global_long_const_k, "\n";
	print $global_int64_const_k, "\n";
	print $global_double_const_k, "\n";
	print $global_string_const_k, "\n";
	print $global_getbyte_t_const_k, "\n";
	print $global_codepoint_t_const_k, "\n";

	print $a, "\n";
	print $b, "\n";
	print $c, "\n";
	print $d, "\n";
	print $e, "\n";

	$a = "Goodbye";
	$b = 128;
	$c = 1.23;
	$d = 0;
	$e = "f";

	print $a, "\n";
	print $b, "\n";
	print $c, "\n";
	print $d, "\n";
	print $e, "\n";

	print "Hello, world ", $a;
	print "-";
	print $b, "\n";
	$b = 326;
	print "Hello, world ", $a, "-", $b, "\n";
	print "Hello, \x52\x{ed}\x{E7}\x{125} \x{263A}😎 \x{1F648}\x{1F649}\x{1F64a}\n";
	print "\"", "\t", "'", "\n";
	print "'\t\"\t\$fred\[\$x\]\t\@barney\t\$wilma\{\$x\}\t\%betty\n";

	my $FOUR = 4;
	$b = 2 + $b ** 3 * $FOUR;
	print $b, "\n";
	::assert($b == 138583906);
	print 2 ** 50, "\n";
	::assert(2 ** 50 == 1125899906842624);
	$c = (2.0 / 5.0) ** 4.0;
	print int($c * 10000.0), "\n";
	::assert(int($c * 10000.0) == 256);
	$d = $a eq "C-3PO" ? 0 : 1;
	::assert($d);
	$a = $a . " R2-D2 " . 42;
	print $a, "\n";
	::assert($a eq "Goodbye R2-D2 42");
	$d = $a eq "R2-D2" ? 1 : 0;
	::assert(!$d);
	$d = !$d;
	::assert($d);
	print "b: ", $b, " = 0x", Utils::toHex($b), "\n";
	$b = Utils::complement32($b);
	print "~b: ", $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -138583907);
	$b = Utils::complement32($b);
	print "~~b: ", $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 138583906);
	$b = -$b;
	$c = -$c;
	::assert(int($c * 10000.0) == -256);
	::assert(!($b > 16));
	::assert($b < 16);
	::assert(!($b >= 16));
	::assert($b <= 16);
	::assert(!($b == 16));
	::assert($b != 16);
	::assert(!($a gt "abc"));
	::assert($a lt "abc");
	::assert(!($a ge "abc"));
	::assert($a le "abc");
	::assert(!($a eq "abc"));
	::assert(($a ne "abc"));
	::assert($e lt "g");
	::assert("h" gt $e);
	::assert($e eq "f");

	print "Test Hex Constants\n";
	$b = 0x12345678;
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 305419896);
	$b = -(0x12345678);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -305419896);
	$b = Utils::convertToSigned32(0xFEDCBA98);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -19088744);
	$b = -(Utils::convertToSigned32(0xFEDCBA98));
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 19088744);
	$b = 0xFFFFFFF;
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 268435455);
	$b = -(0xFFFFFFF);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -268435455);
	$b = Utils::convertToSigned32(0x80000000);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -2147483648);
	$b = Utils::convertToSigned32(0xFFFFFFFF);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -1);
	$b = -(Utils::convertToSigned32(0xFFFFFFFF));
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 1);

	print "Test Bit Shift Operators\n";
	my $INITIAL = 0x12345678;
	$b = $INITIAL;
	print "Initial: ", $b, " = 0x", Utils::toHex($b), "\n";
	$b = Utils::lshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 591751040);
	$b = $INITIAL;
	$b = Utils::arshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 19088743);
	$b = $INITIAL;
	$b = Utils::rshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 19088743);

	$b = -$INITIAL;
	print "Initial: ", $b, " = 0x", Utils::toHex($b), "\n";
	$b = Utils::lshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -591751040);
	$b = -$INITIAL;
	$b = Utils::arshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -19088744);
	$b = -$INITIAL;
	$b = Utils::rshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 249346712);

	$b = 0xA123456;
	print "Initial: ", $b, " = 0x", Utils::toHex($b), "\n";
	$b = Utils::lshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -1591524000);
	$b = 0xA123456;
	$b = Utils::arshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 10560325);
	$b = 0xA123456;
	$b = Utils::rshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 10560325);

	print "Test Bit Shift Assignment Operators\n";
	$b = $INITIAL;
	print "Initial: ", $b, " = 0x", Utils::toHex($b), "\n";
	$b = Utils::lshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 0x23456780);
	$b = $INITIAL;
	$b = Utils::arshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 0x01234567);
	$b = $INITIAL;
	$b = Utils::rshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 0x01234567);

	$b = -$INITIAL;
	print "Initial: ", $b, " = 0x", Utils::toHex($b), "\n";
	$b = Utils::lshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == Utils::convertToSigned32(0xDCBA9880));
	$b = -$INITIAL;
	$b = Utils::arshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == -19088744);
	$b = -$INITIAL;
	$b = Utils::rshift32($b, 4);
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 0xEDCBA98);

	print "Bitwise AND\n";
	$b = $INITIAL;
	$b = Utils::bitwiseAnd32($b, Utils::convertToSigned32(0xAAAA5555));
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 35673168);
	print "Bitwise OR\n";
	$b = $INITIAL;
	$b = Utils::bitwiseOr32($b, Utils::convertToSigned32(0xAAAA5555));
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == Utils::convertToSigned32(0xBABE577D));
	print "Bitwise XOR\n";
	$b = $INITIAL;
	$b = Utils::bitwiseXOr32($b, Utils::convertToSigned32(0xAAAA5555));
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == Utils::convertToSigned32(0xB89E032D));
	$b = Utils::bitwiseXOr32(-1431677611, Utils::convertToSigned32(0xAAAA5555));
	print $b, " = 0x", Utils::toHex($b), "\n";
	::assert($b == 0);

	print "Arithmetic and Logic Test\n";
	$b = 16846864;
	print "b: ", $b, "\n";
	print "c: ", $c, "\n";
	print "d: ", $d, "\n";
	$d = $c > 3.0 && $b > 16;
	print $d, "\n";
	::assert(!$d);
	$d = $c > 3.0 || $b > 16;
	print $d, "\n";
	::assert($d);
	print 3.0 + int(7.0 / 5.0), "\n";
	::assert(3.0 + int(7.0 / 5.0) == 4.0);
	print 3.0 + int($b / 5), "\n";
	::assert(3.0 + int($b / 5) == 3369375.0);
	print 2 / 5, "\n";
	::assert(2 / 5 == 0.4);
	print $b / 32, "\n";
	::assert($b / 32 == 526464.5);
	print int($c / 0.0001), "\n";
	::assert(int($c / 0.0001) == -256);
	print int(1.0 / $c * 10000.0 - 0.5), "\n";
	::assert(int(1.0 / $c * 10000.0 - 0.5) == -390625);

	print "If Statement Test\n";
	$b = 42;
	my $result;
	if ($b > 10) {
		$result = 1;
	} elsif ($b > 0) {
		$result = 2;
	} elsif ($b > -10) {
		$result = 3;
	} else {
		$result = 4;
	}
	print $result, "\n";
	::assert($result == 1);

	$b = 5;
	if ($b > 10) {
		$result = 1;
	} elsif ($b > 0) {
		$result = 2;
	} elsif ($b > -10) {
		$result = 3;
	} else {
		$result = 4;
	}
	print $result, "\n";
	::assert($result == 2);

	$b = -5;
	if ($b > 10) {
		$result = 1;
	} elsif ($b > 0) {
		$result = 2;
	} elsif ($b > -10) {
		$result = 3;
	} else {
		$result = 4;
	}
	print $result, "\n";
	::assert($result == 3);

	$b = -15;
	if ($b > 10) {
		$result = 1;
	} elsif ($b > 0) {
		$result = 2;
	} elsif ($b > -10) {
		$result = 3;
	} else {
		$result = 4;
	}
	print $result, "\n";
	::assert($result == 4);

	$result = 0;
	$c = 0.0;
	$d = 0;
	if ($c >= 0.0) {
		$result = 1;
		if ($d) {
			++$result;
		}
	} else {
		$result = -1;
	}
	print $result, "\n";
	::assert($result == 1);

	$result = 0;
	$c = 0.0;
	$d = 1;
	if ($c >= 0.0) {
		$result = 1;
		if ($d) {
			++$result;
		}
	} else {
		$result = -1;
	}
	print $result, "\n";
	::assert($result == 2);

	$result = 0;
	$c = -1.0;
	$d = 0;
	if ($c >= 0.0) {
		$result = 1;
		if ($d) {
			++$result;
		}
	} else {
		$result = -1;
	}
	print $result, "\n";
	::assert($result == -1);

	print "While Statement Test\n";
	$b = 0;
	while ($b < 10) {
		print $b, "\n";
		if ($b % 2 == 1) {
			print "odd\n";
		}
		++$b;
	}
	::assert($b == 10);

	do {
		print $b, "\n";
		--$b;
	} while ($b > 0);
	::assert($b == 0);

	print "For Statement Test\n";
	my $last_value = 0;
	for ($b = 1; $b <= 5; ++$b) {
		print $b, "\n";
		$last_value = $b;
	}
	::assert($last_value == 5);

	$last_value = 0;
	for ($b = 1; $b < 5; ++$b) {
		print $b, "\n";
		$last_value = $b;
	}
	::assert($last_value == 4);

	for (my $i = 5; $i >= 1; --$i) {
		print $i, "\n";
		$last_value = $i;
	}
	::assert($last_value == 1);

	for (my $i = 5; $i > 1; --$i) {
		print $i, "\n";
		$last_value = $i;
	}
	::assert($last_value == 2);

	for (my $i = 1; $i <= 5; $i += 2) {
		print $i, "\n";
		$last_value = $i;
	}
	::assert($last_value == 5);

	for (my $i = 1; $i < 9; $i += 2) {
		print $i, "\n";
		$last_value = $i;
	}
	::assert($last_value == 7);

	my $last_double = 0.0;
	for ($c = 1.0; $c < 5.0; ++$c) {
		print $c, "\n";
		$last_double = $c;
	}
	::assert($last_double == 4.0);

	for ($c = 1.0; $c < 7.0; $c += 2.0) {
		print $c, "\n";
		$last_double = $c;
	}
	::assert($last_double == 5.0);

	for (my $x = 5.0; $x > 2.0; $x -= 1.0) {
		print $x, "\n";
		$last_double = $x;
	}
	::assert($last_double == 3.0);

	for (my $x = 5.0; $x > 0.0; $x -= 2.0) {
		print $x, "\n";
		$last_double = $x;
	}
	::assert($last_double == 1.0);

	print "Old-Style For Statement Test\n";
	for (my $b3 = 0; $b3 < 10; ++$b3) {
		if ($b3 % 2 != 1) {
			print $b3, "\n";
			$last_value = $b3;
		}
	}
	::assert($last_value == 8);

	for (my $i = 0; $i < 7; $i += 2) {
		if ($i == 3) {
			last;
		}
		if ($i == 4) {
			last;
		}
		print $i, "\n";
		$last_value = $i;
	}
	::assert($last_value == 2);

	print "ForEach Statement Test\n";
	my $loop_str = "Hello";
	my $last_char = " ";
	foreach my $ch (split('', $loop_str)) {
		print $ch, "\n";
		$last_char = $ch;
	}
	print "lastChar: ";
	print $last_char, "\n";
	::assert($last_char eq "o");

	$loop_str = "Hello, wørld! 🥰🇺🇸";
	foreach my $ch (split('', $loop_str)) {
		print $ch, "\n";
	}

	foreach my $ch (split('', $loop_str)) {
		print $ch, "\n";
	}

	print "Test Result: Hello, \x52\x{ed}\x{E7}\x{125}3.141593326\n";
	$a = "Hello, ";
	print bubba_func($a, "\x52\x{ed}\x{E7}\x{125}", $global_double_const_k, 326), "\n";

	print "Test Result: Same as above but one letter per row.\n";
	$loop_str = bubba_func($a, "\x52\x{ed}\x{E7}\x{125}", $global_double_const_k, 326);
	foreach my $ch (split('', $loop_str)) {
		print $ch, "\n";
	}

	print "Test Result: Alphabet one letter per row.\n";
	foreach my $ch (split('', "abcdefghijklmnopqrstuvwxyz")) {
		print $ch, "\n";
	}

	print "Switch Statement Test\n";
	my $f;
	$f = 1;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 1);

	$f = 2;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 2);

	$f = 3;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 2);

	$f = 4;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 4);

	$f = 5;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 4);

	$f = 6;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 4);

	$f = 7;
	if ($f == 1) {
		$result = 1;
	} elsif ($f == 2 || $f == 3) {
		$result = 2;
	} elsif ($f == 4 || $f == 5 || $f == 6) {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 0);

	my $ch = "b";
	if ($ch eq "a") {
		$result = 1;
	} elsif ($ch eq "b" || $ch eq "c") {
		$result = 2;
	} elsif ($ch eq "d" || $ch eq "e" || $ch eq "f") {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 2);

	$ch = "f";
	if ($ch eq "a") {
		$result = 1;
	} elsif ($ch eq "b" || $ch eq "c") {
		$result = 2;
	} elsif ($ch eq "d" || $ch eq "e" || $ch eq "f") {
		$result = 4;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 4);

	my $s = "bubba";
	if ($s eq "not bubba") {
		$result = 1;
	} elsif ($s eq "mamma" || $s eq "daddy") {
		$result = 2;
	} elsif ($s eq "bro" || $s eq "sis" || $s eq "bubba") {
		$result = 3;
	} else {
		$result = 0;
	}
	print $result, "\n";
	::assert($result == 3);

	print "Passthrough Statement Test\n";
	print "Passthrough code\n";

	print "Exec Expression Test\n";
	my $exec_value = `date -u`;
	print "Date: ", $exec_value, "\n";
	$exec_value = `pwd`;
	print "pwd: ", $exec_value, "\n";
	$exec_value = `./test.sh`;
	print "Script: ", $exec_value, "\n";

	try {
		print "Try 1\n";
		thrower1();
	} catch (Error::NumberFormatException $ex1) {
		print "Caught ", $ex1, "\n";
	} catch (Error::Simple $ex) {
		print "Catch...", $ex, "\n";
	}
	print "End Try 1\n";

	try {
		print "Try 2\n";
		thrower2();
	} catch (Error::RuntimeException $ex3) {
		print "Caught ", $ex3, "\n";
	} catch (Error::Simple $ex) {
		print "Catch...", $ex, "\n";
	}
	print "End Try 2\n";

	try {
		print "Try 3\n";
		thrower2();
	} catch (Error::RuntimeException $ex5) {
		print "Caught ", $ex5, "\n";
	} catch (Error::Simple $ex) {
		print "Catch...", $ex, "\n";
	}
	# Perl doesn't support true finally blocks
	{
		print "This is not universally supported.\n";
	}
	print "End Try 3\n";

}

