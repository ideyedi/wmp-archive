{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
#{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com' %}

projects:
  ## This is the KEY to get this pillar data from state argument
  samsung-pass:
    lbstatus_file: {{ lbstatus_file }}
    domain: localhost
    ssl: off
    module:
      crypto:
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms1024m"
        - "-Xmx1024m"
        - "-Xss2048k"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/samsung-pass/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/samsung-pass/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
        - "-DLOG_PATH=$CATALINA_BASE/logs"  #####
        - "-Dport={{ base_port }}"          #####   
        - "-Dsun.net.client.defaultConnectTimeout=10000" #####
        - "-Dsun.net.client.defaultReadTimeout=10000"    #####

    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dcom.sun.net.ssl.checkRevocation=false"  #####
        - "-DLOG_PATH=/opt/samsung-pass/logs"    ######
        - "-Dsun.java.command=--statusfile=/opt/samsung-pass/run/{{ lbstatus_file }}" #####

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
      port: {{ base_port + 30000 }} ## = instance_port + 30000
    manager:
      users:
        manager:
          pass: "<REDACTED>"
          role: manager-gui
        system:
          pass: "<REDACTED>"
          role: manager-gui,admin-gui
        status:
          pass: "<REDACTED>"
          role: manager-status
        perf:
          pass: "<REDACTED>"
          role: manager-jmx
      allow: 127\.\d+\.\d+\.\d+|10\.102\.\d+\.\d+
    conf:
      timeout: "SERVICE_START_WATI_TIME=60"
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
          compressionMinSize : 512
          compressableMimeType: text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json
          Host:
            name: localhost
            unpackWARs: "true"
            autoDeploy: "false"
            undeployOldVersions: "false"
            deployOnStartup: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve
