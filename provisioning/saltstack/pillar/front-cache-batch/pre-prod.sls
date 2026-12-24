{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 80 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  front-cache-batch:
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms6144m"
        - "-Xmx6144m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
