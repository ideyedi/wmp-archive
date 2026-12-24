{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %}
{% set project   = 'members-web' %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:

    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    ssl: off
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms4096m"
        - "-Xmx4096m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
