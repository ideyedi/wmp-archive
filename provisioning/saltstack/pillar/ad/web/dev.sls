{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port     = 8080 %}
{% set project       = 'ad-web' %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    ssl: on
    cluster: on
    cluster_multicast_ip: 203.0.113.7
    module:
      crypto:
      sap: "/opt/{{ project }}/sap"
      scp: "/opt/{{ project }}/scp"
    scp_host: "10.0.0.18"
    scp_port: "2525"
    umask: "0022"
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-XX:+UseG1GC"
        - "-server"
        - "-Xms1024m"
        - "-Xmx1024m"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dscpdb.ini.path=/opt/{{ project }}/scp/scpdb_agent.ini"
        - "-Djava.library.path=/usr/local/apr/lib:/opt/{{ project }}/scp:/opt/{{ project }}/sap"
        - "-Dproject=ad-web"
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
          maxIdleTime: 3600000
        Connector:
          executor: tomcatThreadPool
          port: {{ base_port }}
          connectionTimeout: 20000
          acceptCount: 50
          maxConnections: 10000
          compression: "on"
          compressionMinSize: 1024
          noCompressionUserAgents: gozilla, traviata
          compressableMimeType: application/json,application/xml,text/html,text/xml,text/plain,application/javascript,text/css
          Host:
            name: localhost
            unpackWARs: "true"
            autoDeploy: "false"
            undeployOldVersions: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve


