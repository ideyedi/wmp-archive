#!/usr/bin/env perl

use utf8;
use strict;
use warnings;
use autodie;

use Getopt::Long;
use XML::Simple;

my $timeout = 60 * 3;

die "environment variable of TOMCAT_MANAGER_USER requires\n"
    unless $ENV{TOMCAT_MANAGER_USER};
die "environment variable of TOMCAT_MANAGER_PASS requires\n"
    unless $ENV{TOMCAT_MANAGER_PASS};
die "environment variable of TOMCAT_MANAGER_PORT requires\n"
    unless $ENV{TOMCAT_MANAGER_PORT};
die "environment variable of TOMCAT_MANAGER_HOST requires\n"
    unless $ENV{TOMCAT_MANAGER_HOST};

my $i = 0;
while ( $i < $timeout ) {
	my $status_xml = qx(
        curl -s -u '$ENV{TOMCAT_MANAGER_USER}:$ENV{TOMCAT_MANAGER_PASS}'
        '$ENV{TOMCAT_MANAGER_HOST}:$ENV{TOMCAT_MANAGER_PORT}/manager/status?XML=true'
    );
	my $status_ref = XMLin $status_xml;

	my $workers = $status_ref->{connector}{workers}{worker};
	for my $worker ( @$workers) {
        ## if there is a worker processing request
        my $num_workers_in_progress;
		unless ( $worker->{currentUri} =~ m{^(?: \? | /manager | /lbStatusCheck )}x ) {
            warn "$worker->{currentUri}\n";
            $num_workers_in_progress++;
        };

        if ($num_workers_in_progress) {;
            warn "Total: [$num_workers_in_progress] workers are running now\n";
            last;
        }

        ## there is no active connections
		exit 0;
	}

	sleep 1;
	$i++;
}

## there are still active connections
exit 1;
