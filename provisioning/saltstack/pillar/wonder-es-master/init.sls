{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  ad-web:
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    ssl: on
    module:
      crypto:
      sap: "$CATALINA_BASE/sap"
      scp: "$CATALINA_BASE/scp"
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms1024m"
        - "-Xmx2024m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dscpdb.ini.path=$CATALINA_BASE/scp/scpdb_agent.ini"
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
      allow: 127\.\d+\.\d+\.\d+|10\.10[12]\.\d+\.\d+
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


