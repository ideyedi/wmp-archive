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
my $expect = 'up';
my $timeout = 45;

GetOptions(
    'lb-host=s' => \$lb_host,
    'member=s'  => \$member,
    'port=i'    => \$port,
    'timeout=i' => \$timeout,
    'expect=s'  => \$expect,
    'help'      => sub { pod2usage(1) },
) or pod2usage(2);

my $real = WMP::SLB::CheckMember->new(
    lb_host => $lb_host,
    ip      => $member,
    port    => $port,
);

my $max_die_cnt = 10;
my $failed_cnt  = 0;
my $nodename;
my $die_msg;
for my $cnt (1..$max_die_cnt) {
    $nodename = eval { $real->nodename };

    if ($@) {
        $die_msg = $@;
    }

    else {
        $die_msg = '';
        last;
    }
}

die "$die_msg [$failed_cnt/$max_die_cnt]\n" if $die_msg;
die "Can't find node by $member from F5\n" unless $nodename;

my $try = 0;
while ( $try < $timeout ) {
    my $state = $real->state;
    say $state;
    exit 0 if $state =~ /^disabled/;
    exit 0 if $state =~ /^$expect/;
    sleep 1;
    $try++;
}

exit 1;

__END__
=head1 NAME

check-slb-member-stats.pl - to check state of given member server

=head1 SYNOPSIS

check-slb-member-stats.pl [options]

  Options:
    --help         print this message
    --lb-host      ip address of load balancer, this options is required
    --member       ip address of member server, this option is required
    -p, --port     port number of member server, this option is required
    -e, --expect   expected state it must be one of running, failed or disabled
                   this option is required
    -t, --timeout  time to wait for expected state, 60sec by default

  return code
    0: if the member server's state becomes to expected state
    1: if the member server's state didn't become to expected state
    255: wrong arguments or cound't found proper given information from Alteon

Report bugs to user@example.com or system@internal.example.com
    
