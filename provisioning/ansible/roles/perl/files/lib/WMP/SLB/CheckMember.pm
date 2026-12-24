package WMP::SLB::CheckMember;

use strict;
use warnings;

use Carp;
use Module::Pluggable
    require     => 0,
    inner       => 0,
    search_path => [ 'WMP::SLB::CheckMember' ],
    except      => [ 'WMP::SLB::CheckMember::Driver' ],
    sub_name    => '_installed_drivers'
;

use Params::Util;
use WMP::SLB::CheckMember::Driver;
use WMP::SNMP::Vendor;
use Data::Validate::IP qw( is_public_ipv4 is_private_ipv4 );

sub new {
    my $class  = shift;

    my @params = Params::Util::_HASH0($_[0]) ? %{$_[0]} : @_;
    my %params = @params;
    my $wmp_snmp  = WMP::SNMP::Vendor->new( host => $params{lb_host} );
    my $lb_vendor = $wmp_snmp->vendor;

    my $driver = $class->_DRIVER($lb_vendor);
    #my @params = Params::Util::_HASH0($_[0]) ? %{$_[0]} : @_;

    # Create the driver and verify
    my $object = $driver->new(@params);
    unless ( Params::Util::_INSTANCE($object, 'WMP::SLB::CheckMember::Driver') ) {
        Carp::croak("Driver Error: $driver->new did not return a driver object");
    }

    # Hand off to create our object

    return $object;
}

sub _DRIVER {
    my $class = shift;

    # The driver should be a string (other than 'Driver')
    my $name = $_[0];
    my $package = __PACKAGE__;
    unless ( defined $name and ! ref $name and length $name ) {
        croak("Did not provide a $package driver name");
    }

    # Clean up the driver name
    my $driver = "${package}::$name";
    unless ( Params::Util::_CLASS($driver) ) {
        Carp::croak("Not a valid $package driver name");
    }

    # Load the driver
    eval "require $driver;";
    if ( $@ and $@ =~ /^Can't locate / ) {
        # Driver does not exist
        Carp::croak("$package driver $_[0] does not exist, or is not installed");
    } elsif ( $@ ) {
        # Fatal error within the driver itself
        # Pass on without change
        Carp::croak( $@ );
    }

    # Verify that the class is actually a driver
    unless ( $driver->isa("${package}::Driver") and $driver ne "${package}::Driver" ) {
        Carp::croak("$driver is not a subclass of $package");
    }
    return $driver;
}

sub _PRIVATE {
    my $class  = ref $_[0] ? ref shift : shift;
    my @input  = @_;
    my @output = ();
    while ( @input ) {
        my $key   = shift @input;
        my $value = shift @input;
        if ( _STRING($key) and $key =~ /^_/ ) {
            push @output, $key, $value;
        }
    }
    return @output;         
}

sub _STRING {
    !! (defined $_[0] and ! ref $_[0] and length $_[0]);
}

1;

