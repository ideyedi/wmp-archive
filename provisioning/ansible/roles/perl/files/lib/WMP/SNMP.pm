package WMP::SNMP;

use strict;
use warnings;

use Net::SNMP;
use Carp;
use Moo;

our $VERSION = '0.01';

has host      => ( is => 'ro', required => 1 );
has version   => ( is => 'ro', default => 'snmpv2'  );
has community => ( is => 'ro', default => 'wemape.' );
has net_snmp  => ( is => 'lazy' );

sub _build_net_snmp {
    my $self = shift;

    my ( $snmp, $error ) = Net::SNMP->session(
	Hostname  => $self->host,
	Version   => $self->version,
	Community => $self->community,
    );

    croak "$error\n" if $error;

    return $snmp;
}

1;
