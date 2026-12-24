{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %} 
projects: ## This is the KEY to get this pillar data from state argument
  promotion-gw:
    lbstatus_file: {{ lbstatus_file }}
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
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/promotion-gw/logs"
        - "-Dsun.java.command=--statusfile=/opt/promotion-gw/run/{{ lbstatus_file }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
