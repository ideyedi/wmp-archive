{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 81 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  deal-coupon-batch:
    test_cases:
      - uri:    http://localhost:{{ base_port }}/health
        code:   200
      - uri:    http://localhost:{{ base_port }}/serviceBootCheck
        code:   200
        expect: "Yes"
        wait_for: 420
        request_interval: 5
    post_hooks:
      - sleep 30
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms4096m"
        - "-Xmx4096m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dsun.net.client.defaultConnectTimeout=10000"
        - "-Dsun.net.client.defaultReadTimeout=10000" 
        - "-Dport={{ base_port }}"
    jmx:
      port: 38081  ## = instance_port + 30000
    conf:
      timeout: "SERVICE_START_WAIT_TIME=300"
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
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve
