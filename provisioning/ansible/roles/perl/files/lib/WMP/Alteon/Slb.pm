package WMP::Alteon::Slb;

use utf8;
use strict;
use warnings;

use Net::SNMP;
use Data::Validate::IP qw( is_public_ipv4 is_private_ipv4 );

use Type::Tiny::Class;
use Types::Standard qw( Int Str );
use Moo;

our $VERSION = '0.01';

our $slbRealServerInfoIpAddr   = '1.3.6.1.4.1.1872.2.5.4.3.1.1.2';
our $slbCurCfgRealServRealPort = '1.3.6.1.4.1.1872.2.5.4.1.1.2.5.1.3';
our $slbRealServerInfoState    = '1.3.6.1.4.1.1872.2.5.4.3.1.1.7';

my $Net_SNMP = Type::Tiny::Class->new( class => 'Net::SNMP' );

has lb_host     => ( is => 'ro',   isa => Str, required => 1 );
has ip          => ( is => 'ro',   isa => Str, required => 1 );
has port        => ( is => 'ro',   isa => Int, required => 1 );
has realsvr_num => ( is => 'lazy', isa => Int );
has _snmp       => ( is => 'lazy', isa => $Net_SNMP );


sub _build__snmp {
    my $self = shift;

    my $host;
    my $version;
    my $community;

    my ( $snmp, $error ) = Net::SNMP->session(
        Hostname  => $self->lb_host,
        Version   => 'snmpv2c',
        Community => 'wemape.',
    );

    die "$error\n" if $error;

    return $snmp;
}

sub _build_realsvr_num {
    my $self = shift;

    my @candidates = $self->_candidate_realsvr_num($self->ip);
    die "Can not find ", $self->ip, " from ", $self->_snmp->hostname, "\n"
        unless @candidates;

    for my $realsvr_num (@candidates) {
        return int $realsvr_num if $self->_exists($realsvr_num);
    }

    ## if it didn't return anything from above for loop
    die "Can not find ", $self->ip, ':', $self->port,
        " from ", $self->_snmp->hostname, "\n";
}

sub is_running {
    my $self = shift;

    my $state = $self->_get_state;
    return 1 if $state == 2;
}

sub is_failed {
    my $self = shift;

    my $state = $self->_get_state;
    return 1 if $state == 3;
}

sub is_disabled {
    my $self = shift;

    my $state = $self->_get_state;
    return 1 if $state == 4;
}

sub _get_state {
    my $self = shift;

    my $oid = $slbRealServerInfoState . q{.} . $self->realsvr_num;
    my $realsvr_state = $self->_snmp->get_request(
        varbindlist => [ $oid ],
    ) or die $self->_snmp->error, "\n";

    return $realsvr_state->{$oid};
}

sub _candidate_realsvr_num {
    my $self = shift;

    my $realsvr_table = $self->_snmp->get_table(
        Baseoid => $slbRealServerInfoIpAddr,
    ) or die $self->_snmp->error, "\n";

    my @candidates;
    for my $oid ( keys %$realsvr_table ) {
        if ( $realsvr_table->{$oid} eq $self->ip ) {
            ## very right octet is for the real server number
            ## this operation should be on list context
            my ($realsvr_num) = (split /\./, $oid)[-1];
            push @candidates, $realsvr_num;
        }
    }

    return wantarray ? @candidates : \@candidates;
}

sub _exists {
    my $self        = shift;
    my $realsvr_num = shift;

    ## it is not possible to snmpbulkwalk through $slbCurCfgRealServRealPort
    ## but with $realsvr_num
    my $baseoid = $slbCurCfgRealServRealPort . q{.} . $realsvr_num;
    my $realsvr_to_port = $self->_snmp->get_table( Baseoid => $baseoid );

    ## if it dies after getting snmp table it won't iterate the candidate
    ## so it needs to retrun false
    return unless $realsvr_to_port;

    for my $oid ( keys %$realsvr_to_port ) {
        if ( $realsvr_to_port->{$oid} == $self->port ) {
            return $self->{realsvr_num} = $realsvr_num;
        }
    }
}

sub close {
    my $self = shift;

    $self->close;
}

1;

__END__
slbRealServerInfoState OBJECT-TYPE
    SYNTAX  INTEGER {
        running(2),
        failed(3),
        disabled(4)
        } 
    ACCESS  read-only
    STATUS  mandatory
    DESCRIPTION
        "The state of the real server."
    ::= { slbRealServerInfoEntry 7 }
