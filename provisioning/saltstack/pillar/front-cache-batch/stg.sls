{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %}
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
        - "-Xms1024m"
        - "-Xmx1024m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
