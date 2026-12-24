{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% if 'dev' not in grains['nodename'] %}
{% set base_port = 8081 %}
{% else %}
{% set base_port = 8888 %}
{% endif %}
projects:
  ## This is the KEY to get this pillar data from state argument
  promotion-config:
    network: public
    post_hooks:
      - sleep 30

    test_cases:
      - uri:    http://localhost:{{ base_port }}/health
        code:   200
      - uri:    http://localhost:{{ base_port }}/serviceBootCheck
        code:   200
        expect: "Yes"

    lbstatus_file: {{ lbstatus_file }}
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
        - "-Dlogging.path=/opt/promotion-config/logs"
        - "-Dsun.java.command=--statusfile=/opt/promotion-config/run/{{ lbstatus_file }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}

