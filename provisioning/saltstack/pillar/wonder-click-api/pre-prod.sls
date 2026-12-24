{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 80 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  wonder-click-api:
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    ssl: on
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms512m"
        - "-Xmx512m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=$CATALINA_BASE/logs"
    conf:
{% if 'dev' in grains['nodename'] %}
      timeout: "SERVICE_START_WAIT_TIME=120"
{% else %}
      timeout: "SERVICE_START_WAIT_TIME=60"
{% endif %}
      Server:
        shutdown_port: -1
      Service:
        Executor:
          name: tomcatThreadPool
          namePrefix: http-nio-exec-
          maxThreads: 2000
          minSpareThreads: 50
          maxIdleTime: 60000
        Connector:
          executor: tomcatThreadPool
          port: {{ base_port }}
          connectionTimeout: 20000
          acceptCount: 50
          maxConnections: 10000
          Host:
            name: localhost
            unpackWARs: "true"
            autoDeploy: "true"
            undeployOldVersions: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve


