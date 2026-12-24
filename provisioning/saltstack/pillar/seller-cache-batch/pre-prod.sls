{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 80 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  seller-cache-batch:
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
{% if 'dev' not in grains['nodename'] %}
        - "-Xms10240m"
        - "-Xmx10240m"
{% else %}
        - "-Xms1024m"
        - "-Xmx1024m"
{% endif %}
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
