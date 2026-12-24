{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 38080 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com' %}
{% set maxPostSize = 51200000 %}
{% set conn_timeout = 300 %}
{% set read_timeout = 300 %}
{% set send_timeout = 300 %}


projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    domain: localhost
    ssl: off
    nginx_ssl_DN: internal.example.com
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
        - "-XX:+UseG1GC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Denv.type=dev"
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
      port: {{ base_port + 20000 }} ## = instance_port +  20000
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
      Server:
        shutdown_port: -1
      Service:
        Executor:
          name: tomcatThreadPool
          namePrefix: http-nio-exec-
          minSpareThreads: 50
          maxIdleTime: 60000
          maxThreads: 100
          maxQueueSize: 1000
        Connector:
          executor: tomcatThreadPool
          port: {{ base_port }}
          maxParameterCount: 40000
          maxPostSize: {{ maxPostSize }}
          maxHttpHeaderSize: 65536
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
