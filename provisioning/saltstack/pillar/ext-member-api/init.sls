{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %} 
projects: ## This is the KEY to get this pillar data from state argument
  ext-member-api:
    post_hooks:
      - sleep 30

    test_cases:
      - uri:    http://localhost:{{ base_port }}/health
        code:   200
      - uri:    http://localhost:{{ base_port }}/lbStatusCheck
        code:   200
      
    lbstatus_file: {{ lbstatus_file }}
    domain: internal.example.com
    ssl: off
    cluster: on
    cluster_multicast_ip: 203.0.113.4
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
{% if 'dev' not in grains['nodename'] %}
        - "-Xms6144m"
        - "-Xmx6144m"
{% else %}
        - "-Xms512m"
        - "-Xmx1024m"
{% endif %}
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
        - "-Dfile.path.lbstatus=/opt/ext-member-api/run/lbStatusCheck.txt"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/ext-member-api/logs"
        #- "-Dsun.java.command=--statusfile=/opt/ext-member-api/run/{{ lbstatus_file }}"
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
      port: 3{{ base_port }} ## = instance_port + 30000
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
      timeout: "SERVICE_START_WAIT_TIME=30"
{% endif %}
      cookie: <CookieProcessor className="org.apache.tomcat.util.http.LegacyCookieProcessor" />
      Server:
        shutdown_port: -1
      Service:
        Executor:
          name: tomcatThreadPool
          namePrefix: http-nio-exec-
          maxThreads: 10000
          minSpareThreads: 50
          maxIdleTime: 60000
        Connector:
          executor: tomcatThreadPool
          port: {{ base_port }}
          connectionTimeout: 60000
          acceptCount: 50
          compression: "on"                                                                                                                                                     
          compressableMimeType: "application/json"
          maxConnections: 10000
          Host:
            name: localhost
            unpackWARs: "true"
            autoDeploy: "false"
            undeployOldVersions: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve
