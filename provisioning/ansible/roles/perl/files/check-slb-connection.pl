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

my $max_die_cnt = 10;
my $failed_cnt  = 0;
my $die_msg;

for my $i (1..$max_die_cnt) {
    eval {
        my $real = WMP::SLB::CheckMember->new(
            lb_host => $lb_host,
            ip      => $member,
            port    => $port,
        );

        for my $try (0..$timeout) {
            my $cur_conn = $real->cur_connection;

            print "active connection: $cur_conn\n";
            if ( $cur_conn == 0 ) {
                exit 0;
            }

            else {
                sleep 1;
                $try++;
                next;
            }
        }
    };

    if ($@) {
        $die_msg = $@;
        $failed_cnt++;
    }

    else {
        exit 1;
    }
}

die "$die_msg [$failed_cnt/$max_die_cnt]";

__END__
=head1 NAME

check-slb-connection.pl - to get the current connection of member

=head1 SYNOPSIS

check-slb-connection.pl [options]

  Options:
    --help         print this message
    --lb-host      ip address of load balancer, this options is required
    --member       ip address of member server, this option is required
    --skip         this is flag arg to skip process of this script
    -p, --port     port number of member server, this option is required
    -t, --timeout  time to wait for expected state, 120sec by default

  return code
    0: there is no current connection for this member.
    1: the current connection of this member is greater than zero.
    255: wrong arguments or cound't found proper given information from Alteon.

Report bugs to user@example.com or system@internal.example.com
