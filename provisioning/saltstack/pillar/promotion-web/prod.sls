{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %} 
projects: ## This is the KEY to get this pillar data from state argument
  promotion-web:
    network: public
    lb:
      host: lb01.internal.example.org
    lbstatus_file: {{ lbstatus_file }}
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.216
        port: 2010

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms10240m"
        - "-Xmx10240m"
        - "-DLOG_PATH=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-DLOG_PATH=/opt/promotion-web/logs"
        - "-Dsun.java.command=--statusfile=/opt/promotion-web/run/{{ lbstatus_file }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
