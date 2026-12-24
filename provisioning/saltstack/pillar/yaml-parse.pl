#!/usr/bin/env perl

use v5.22;

use utf8;
use strict;
use warnings;

use YAML qw( LoadFile );

my $file = 'top.sls';

my $top = LoadFile $file;
my $qa  = $top->{qa};

for my $tgt (keys %$qa) {
    say $tgt if $tgt =~ /nd/;
}
