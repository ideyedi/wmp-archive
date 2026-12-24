#!/usr/bin/env perl

use v5.10;

use utf8;
use strict;
use warnings;

use Getopt::Long;
use Pod::Usage qw( pod2usage );

use FindBin qw( $Bin );
use lib "$Bin/lib";

use WMP::SLB::CheckMember;

my $member;
my $port;
my $lb_host;
my $timeout = 60 * 5;
my $skip;

GetOptions(
    'lb-host=s' => \$lb_host,
    'member=s'  => \$member,
    'port=i'    => \$port,
    'timeout=i' => \$timeout,
    'skip'      => \$skip,
    'help'      => sub { pod2usage(1) },
) or pod2usage(2);

if ($skip) {
    print "skip";
    exit 0;
}

exit 1;

__END__