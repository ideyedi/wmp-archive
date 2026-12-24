{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 80 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  promotion-deal-except:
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
    conf:
      timeout: "SERVICE_START_WAIT_TIME=30"
      Service:
        Connector:
          port: {{ base_port }}
