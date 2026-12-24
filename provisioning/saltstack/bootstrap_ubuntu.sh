#!/usr/bin/env bash

## this bootstrap shoud be invoked like following
## curl -s mirror-salt.internal.example.com/apt/ubuntu/16.04/amd64/2017.7/bootstrap.sh | bash

mirror_salt=mirror-salt.internal.example.com

wget -O - http://$mirror_salt/apt/ubuntu/16.04/amd64/archive/2017.7.5/SALTSTACK-GPG-KEY.pub | sudo apt-key add -
echo "deb http://$mirror_salt/apt/ubuntu/16.04/amd64/archive/2017.7.5 xenial main" | sudo tee /etc/apt/sources.list.d/saltstack.list

apt update
apt install salt-minion -y

cat << 'EOF' > /etc/salt/minion
master:
  - salt-master01.internal.example.com
  - salt-master02.internal.example.com
  - salt-master03.internal.example.com
  - salt-master04.internal.example.com
  # test only
  - salt-master.sys.common.internal.example.org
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
#master: salt-master.sys.common.internal.example.org
#hash_type: sha256
#state_output: mixed
#sudo_user: root
#EOF

systemctl restart salt-minion
