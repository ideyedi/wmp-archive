{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org
    third_party:
      filebeat:
        tomcat: true
      jennifer:
        ver: jennifer.5.4.0
        ip: 11.11.11.11
        port: 4567
      elasticsearch:
        clustername: test01-dev-yjlim
        master_host_1: 1234
        master_host_2: 1234
        master_host_3: 1234
        http_port: 1122
        transport: 3344
        jvm_min_heap: 2
        jvm_max_heap: 2

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms4096m"
        - "-Xmx4096m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/test02a/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/test02a/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
