{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
projects:
  ## This is the KEY to get this pillar data from state argument
  sitemanage-api:

    test_cases:
      - uri:    http://localhost:{{ base_port }}/health
        code:   200
      - uri:    http://localhost:{{ base_port }}/serviceBootCheck
        code:   200
        expect: "Yes"

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
{% if 'dev' not in grains['nodename'] %}
        - "-Xms3072m"
        - "-Xmx3072m"
        - "-Xss2048k"
{% else %}
        - "-Xms2048m"
        - "-Xmx2048m"
{% endif %}
        - "-Dlogging.path=$CATALINA_BASE/logs"
        - "-Dport={{ base_port }}"
    conf:
      Service:
        Connector:
          port: {{ base_port }}
