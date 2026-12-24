package WMP::SLB::CheckMember::F5;

use strict;
use warnings;

use Carp;
use Moo;
use WMP::SNMP;
use Mojo::UserAgent;

extends 'WMP::SLB::CheckMember::Driver';

has lb_host   => ( is => 'ro', required => 1 );
has ip        => ( is => 'ro', required => 1 );
has port      => ( is => 'ro', required => 1 );
has user      => ( is => 'ro', default => 'rdonly' );
has pass      => ( is => 'ro', default => 'rdonly' );
has poolname  => ( is => 'lazy' );
has nodename  => ( is => 'lazy' );
has partition => ( is => 'ro' );
has _ua       => ( is => 'lazy' );
has _base_uri => ( is => 'lazy' );
has _self_uri => ( is => 'ro' );

sub cur_connection {
    my $self = shift;

    my $ua = $self->_ua;
    my $poolname  = $self->poolname  || croak "pool name is requires";
    my $nodename  = $self->nodename  || croak "node name is requires";
    my $partition = $self->partition || croak "partition is requires";
    my $port      = $self->port;

    my $member_stats_uri = $self->_base_uri . "/pool/~$partition~$poolname/members/~$partition~$nodename:$port/stats";
    my $member_stats = $ua->get($member_stats_uri)->res->json;
    for my $self_link ( keys %{$member_stats->{entries}} ) {
        for my $attr ( keys %{$member_stats->{entries}{$self_link}{nestedStats}{entries}} ) {
            return $member_stats->{entries}{$self_link}{nestedStats}{entries}{"serverside.curConns"}{value};
        }
    }
}

sub state {
    my $self = shift;

    my $ua        = $self->_ua;
    my $uri       = $self->_base_uri;
    my $port      = $self->port;
    my $nodename  = $self->nodename || croak "node name is requires";

    ## definition for $poolname should be locate before $partition
    ## $self->{partition} will be set when $self->{poolname} is set by lazy
    my $poolname  = $self->poolname;
    my $partition = $self->partition;

    my $member_uri = "$uri/pool/$poolname/members/~$partition~$nodename:$port";
    my $member = $ua->get($member_uri)->res->json;

    my $member_state  = $member->{state};
    my $monitor_state = $member->{session};

    ## user disable
    if ( $member_state eq 'user-down' ) {
        return "disabled(Member Disabled)";
    }

    ## Forced Offine
    elsif ( $monitor_state eq 'user-disabled' ) {
        return "disabled(Member Forced Offline)";
    }

    ## disabled by health checking
    elsif ( $monitor_state eq 'monitor-disabled' ) {
        return "down(Monitor Disabled)";
    }

    ## here, we consider $monitor_state is 'monitor-enabled'
    elsif ( $member_state eq 'up' ) {
        return "up(Enabled)";
    }

    elsif ( $member_state eq 'down' ) {
        return "down(Monitor Failed)";
    }

    else {
        return "unknown($member_state, $monitor_state)";
    }

    ## we found the member but didn't do anything
    return undef;
}

sub _build__ua {
    return Mojo::UserAgent->new(connect_timeout => 1)->insecure(1);
}

sub _build__base_uri {
    my $self = shift;

    my $user    = $self->user;
    my $pass    = $self->pass;
    my $lb_host = $self->lb_host;

    return "https://$user:$pass\@$lb_host/mgmt/tm/ltm";
}

sub _build_nodename {
    my $self = shift;

    my $ua   = $self->_ua;
    my $uri  = $self->_base_uri;
    my $res  = $ua->get( $uri. '/node' )->result;
    my $res_json;

    if ( $res->is_success ) {
        $res_json = $res->json
    }

    else {
        my $err_msg = $res->message;
        my $code    = $res->code;
        die "code: [$code], message: [$err_msg]\n";
    }

    for my $node (@{$res_json->{items}}) {
        next unless $self->ip eq $node->{address};

        return $node->{name};
    }

    return undef;
}

sub _build_poolname {
    my $self = shift;

    my $ua  = $self->_ua;
    my $uri = $self->_base_uri;
    my $res = $ua->get( $uri . '/pool' )->res->json;
    my $nodename = $self->nodename || croak "node name is requires";

    ## 사용자 입력값이 member의 속성인 IP값으로 pool 이름을 알지 못함
    ## 때문에 pool 전체를 순회하여 입력된 IP가 있는 풀을 찾아내야 함
    ## IP는 여러 pool 존재 할 수 있으나 해당 구성은 지양함
    ## test용 pool에 지양되는 위의 구성이 발생 할 수 있음
    ## pool Description에 test 문자열이 있으면 IP 매치를 시도하지 않음

    my @ano_pools;
    for my $pool (@{$res->{items}}) {
        ## description 키는 decription이 내용이 존재하는 경우만 해당 키가 존재함
        if ( exists $pool->{description} ) {
            next if $pool->{description} =~ /test/i;
        }

        my $poolname = $pool->{name};
        my $members  = $ua->get( $self->_base_uri . "/pool/$poolname/members" )->res->json;

        for my $member (@{$members->{items}}) {
            my $member_name = $member->{name};
            next unless $member_name eq $nodename . ":" . $self->port;

            $self->{partition} = $member->{partition};
            push @ano_pools, $poolname;
        }
    }

    croak "found : [@ano_pools]" if @ano_pools > 1;
    return $ano_pools[0];
}

1;
