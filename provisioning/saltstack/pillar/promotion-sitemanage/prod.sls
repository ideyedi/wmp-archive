{% set lbstatus_file = 'lbStatusCheck.txt' %} 
{% set base_port = 8080 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  promotion-sitemanage:
    network: public
    lb:
      host: lb01.internal.example.org
    post_hooks:
      - sleep 30
    test_cases:
      - uri:    http://localhost:{{ base_port }}/health
        code:   200
      - uri:    http://localhost:{{ base_port }}/serviceBootCheck
        code:   200
        expect: "Yes"
    lbstatus_file: {{ lbstatus_file }}
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.216
        port: 2050

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms15360m"
        - "-Xmx15360m"
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/promotion-sitemanage/logs"
        - "-Dsun.java.command=--statusfile=/opt/promotion-sitemanage/run/{{ lbstatus_file }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
