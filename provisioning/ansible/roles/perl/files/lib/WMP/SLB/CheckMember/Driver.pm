package WMP::SLB::CheckMember::Driver;

use strict;
use warnings;

use Carp;
use Moo;

sub is_enabled {
    my $self  = shift;
    my $class = ref $self;
    Carp::croak("Driver Error: $class does not implement the 'is_disabled' constructor");
}

1;
