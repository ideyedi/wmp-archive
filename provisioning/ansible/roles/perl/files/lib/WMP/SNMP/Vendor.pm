package WMP::SNMP::Vendor;

use strict;
use warnings;
use constant
    VENDOR_ID => {
	1872 => 'Alteon', 3375 => 'F5', 1991 => 'Brocade'
    };

use Carp;
use Moo;
extends 'WMP::SNMP';

our $VERSION = '0.01';
## http://www.iana.org/assignments/enterprise-numbers
our $OID_sysObjectID = '.1.3.6.1.2.1.1.2.0';

has vendor => ( is => 'lazy' );

sub _build_vendor {
    my $self = shift;

    my $sys_object_id = $self->net_snmp->get_request(
	varbindlist => [ $OID_sysObjectID ],
    ) or croak $self->_snmp->error, "\n";

    (my $vendor_id) = $sys_object_id->{$OID_sysObjectID} =~ /\.1\.3\.6\.1\.4\.1\.(\d{4})\./;
    my $vendor = VENDOR_ID->{$vendor_id};
    carp "$vendor_id of enterprise nums is not support from this module\n" unless $vendor;

    return $vendor;
}

1;
