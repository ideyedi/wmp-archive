projects:
  ## This is the KEY to get this pillar data from state argument
  admin-web:
    domain:  internal.example.com
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
{% if 'dev' not in grains['nodename'] %}
        - "-Xms1024m"
        - "-Xmx2024m"
{% else %}
        - "-Xms512m"
        - "-Xmx1024m"
{% endif %}
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport=8080"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/admin-web/logs"
        - "-Dscpdb.ini.path=/opt/admin-web/scp/scpdb_agent.ini"
        - "-Djava.library.path=/opt/admin-web/scp"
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
      port: 38080  ## = instance_port + 30000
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
{% if 'dev' in grains['nodename'] %}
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
          port: 8080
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
