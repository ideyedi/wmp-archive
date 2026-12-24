{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 80 %}
{% set project   = 'paycenter-gw-api' %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    domain:  paycenter-gw.internal.example.com
    ssl: on
    module:
      crypto:
      sap: "$CATALINA_BASE/sap"
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms1024m"
        - "-Xmx1024m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Djava.library.path=/usr/local/apr/lib:$CATALINA_BASE/scp:$CATALINA_BASE/sap"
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
      host: "{{ salt.grains.get('ip4_interfaces:eno3:0') }}"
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
        deploy:  ## this account is required for parallel deployment
          pass: "<REDACTED>"
          ## deploy account has to have manager-script and manager-status
          role: manager-script,manager-status
        perf:
          pass: "<REDACTED>"
          role: manager-jmx
      allow: 127\.\d+\.\d+\.\d+|10\.102\.\d+\.\d+
    conf:
      timeout: "SERVICE_START_WAIT_TIME=30"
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
            autoDeploy: "false"
            undeployOldVersions: "false"
            deployOnStartup: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve
