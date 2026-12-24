{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% if 'dev' not in grains['nodename'] %}
{% set base_port = 8081 %}
{% else %}
{% set base_port = 8888 %}
{% endif %}
projects:
  ## This is the KEY to get this pillar data from state argument
  config-api:
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms1024m"
        - "-Xmx2024m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
