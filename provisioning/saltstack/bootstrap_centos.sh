#!/usr/bin/env bash

## this bootstrap shoud be invoked like following
## curl -s mirror-salt.internal.example.com/apt/ubuntu/16.04/amd64/2017.7/bootstrap.sh | bash

#rm -rf /etc/yum.repos.d/*

cat << 'EOF' > /etc/yum.repos.d/saltstack.repo
[saltstack]
name=SaltStack archive/2017.7.5 Release Channel for RHEL/CentOS $releasever
baseurl=http://mirror-salt.internal.example.com/yum/redhat/6/$basearch/archive/2017.7.5/
skip_if_unavailable=True
gpgcheck=1
gpgkey=http://mirror-salt.internal.example.com/yum/redhat/6/$basearch/archive/2017.7.5/SALTSTACK-GPG-KEY.pub
enabled=1
enabled_metadata=1
EOF

yum install salt-minion -y

cat << 'EOF' > /etc/salt/minion
master:
  - salt-master01.internal.example.com
  - salt-master02.internal.example.com
  - salt-master03.internal.example.com
  - salt-master04.internal.example.com
  # test only
  - salt-master.sys.internal.example.org
#master_type: failover
#master_failback: False
random_master: True
auth_tries: 3
random_reauth_delay: 60
#retry_dns: 0
master_alive_interval: 60
sudo_user: root
hash_type: sha256
state_output: mixed
#log_level: debug
EOF
#master: salt-master.sys.internal.example.org
#hash_type: sha256
#state_output: mixed
#sudo_user: root
#EOF

/etc/init.d/salt-minion restart
