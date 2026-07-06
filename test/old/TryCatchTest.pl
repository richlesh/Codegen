#!/usr/bin/env perl
use utf8;
use Error::Simple;
use Nice::Try;
use strict;
use warnings;

sub testfunc {
	my ($i) = @_;
	if ($i < 0.0) {
		die Error::InvalidArgumentException->new("message");
	}
	return sqrt($i);
}
MAIN:
{
	my $i = 3.0;
	try {
		$i = testfunc($i);
		print $i, "\n";
	} catch (Error::InvalidArgumentException $ex) {
		print "Invalid Argument Exception\n";
	} catch (Error::RuntimeException $ex) {
		print "Runtime Exception\n";
	} catch (Error::Simple $ex) {
		print "Basic Exception\n";
	} catch (Error::Simple $ex) {
		print "... Exception\n";
	}
}
