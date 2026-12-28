#!/usr/bin/env perl
use utf8;
use File::pushd;

our $src_path = "src/test/resources/";
our $dest_path = "test/";

MAIN: 
{
	print "Processing UnitTestScripts.", $ARGV[0],"...\n";
	open(my $ifile, "<", $src_path . "UnitTestScripts." . $ARGV[0] . ".msrc");
	binmode($ifile, ":utf8");
	my $ofile;
	my $filename;
	my $newfilename;
	while (my $line = <$ifile>) {
		if ($line =~ m/<<<<+\s*(\w*)/) {
			$newfilename = $1;
			if (defined $filename) {
				print "=" x 79, "\n";
				print $filename . "...\n";
				print "=" x 79, "\n";
				close($ofile) if (defined $ofile);
				undef $ofile;
				run($ARGV[0], $filename);
			}
			last if ($newfilename eq "finis");
			open($ofile, ">", $dest_path . $newfilename . "." . $ARGV[0]);
			binmode($ofile, ":utf8");
			$filename = $newfilename;
		} else {
			print $ofile $line;
		}
	}
	close($ofile) if (defined $ofile);
	close($ifile);
}

sub run() {
	my ($language, $filename) = @_;
	system("./compile_and_run.sh $filename $language");
}