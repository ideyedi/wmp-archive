{% set pub_ip    = salt.network.ip_addrs(type='public')[0] %}
{% set prv_ip    = salt.network.ip_addrs(type='private')[0] %}

projects:
  ## This is the KEY to get this pillar data from state argument
  mgw-receive-api:
    domain:  internal.example.com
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
        - "-Dport=8080"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/mgw-receive-api/logs"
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
        GlobalNamingResources:
          Resource:
            jdbc/MysqlMasterDS: #name
              url: jdbc:mysql://192.168.0.223/wmp_mms_api?characterEncoding=utf8
              username: app_mms_api
              password: "<REDACTED>"
              auth: Container
              defaultAutoCommit: "true"
              initialSize: 5
              maxActive: 20
              minIdle: 5
              maxIdle: 10
              maxWait: 3000
              driverClass: com.mysql.jdbc.Driver
              driverClassName: com.mysql.jdbc.Driver
              type: javax.sql.DataSource
              factory: org.apache.tomcat.jdbc.pool.DataSourceFactory
              testWhileIdle: "true"
              timeBetweenEvictionRunsMills: 1800000
              validationQuery: SELECT 1
            jdbc/MysqlSlaveDS:
              url: jdbc:mysql://192.168.0.224/wmp_mms_api?characterEncoding=utf8
              username: app_mms_api
              password: "<REDACTED>"
              auth: Container
              defaultAutoCommit: "true"
              initialSize: 5
              maxActive: 20
              minIdle: 5
              maxIdle: 10
              maxWait: 3000
              driverClass: com.mysql.jdbc.Driver
              driverClassName: com.mysql.jdbc.Driver
              type: javax.sql.DataSource
              factory: org.apache.tomcat.jdbc.pool.DataSourceFactory
              testWhileIdle: "true"
              timeBetweenEvictionRunsMills: 1800000
              validationQuery: SELECT 1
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
            autoDeploy: "false"
            undeployOldVersions: "false"
            deployOnStartup: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve
