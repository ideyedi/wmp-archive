{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  front-cache-api:
    network: private
    lb:
      host: lb11.internal.example.org
#    proxy:
#      port: 80
    post_hooks:
      - sleep 30
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    #third_party:
    #  jennifer:
    #    version: 5.4.0.5
    #    host: 172.16.0.216
    #    port: 3010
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
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/front-cache-api/logs"
        - "-Dsun.java.command=--statusfile=/opt/front-cache-api/run/{{ lbstatus_file }}" 
    jmx:
      user-file: jmx.user
      pass-file: jmx.pass
      users:
        - wmp_jmx:
            pass: "<REDACTED>"
            perm: readonly
        - wmp_jmx_rw:
            pass: "<REDACTED>"
            perm: readwrite
      port: 3{{ base_port }}  ## = instance_port + 30000
    manager:
      users:
        system:
          pass: "<REDACTED>"
          role: manager-gui,admin-gui
        status:
          pass: "<REDACTED>"
          role: manager-status
        deploy:  ## this account is required for parallel deployment
          pass: "<REDACTED>"
          role: manager-script
      allow: 127\.\d+\.\d+\.\d+|10\.102\.\d+\.\d+
    conf:
      timeout: "SERVICE_START_WAIT_TIME=60"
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
          compression: "on"
          compressionMinSize : 1024
          compressableMimeType: text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json
          Host:
            name: localhost
            unpackWARs: "true"
            autoDeploy: "true"
            undeployOldVersions: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve
