{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port     = 8080 %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org
    ssl: on
    cluster: on
    cluster_multicast_ip: 203.0.113.10
    scp_host: "192.168.0.253"
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms4096m"
        - "-Xmx4096m"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dport={{ base_port }}"
