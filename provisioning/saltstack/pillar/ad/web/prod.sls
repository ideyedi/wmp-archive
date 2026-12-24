{% set base_port     = 8080 %}
{% set project       = 'ad-web' %}

ldap:
  wmp:
    - ad-dev
    - pf-dev

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    cluster_multicast_ip: 203.0.113.9
    scp_host: "192.168.0.253"
    scp_port: "2525"
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms6144m"
        - "-Xmx6144m"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dport={{ base_port }}"
        - "-XX:+UseG1GC"
