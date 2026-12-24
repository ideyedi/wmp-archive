{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com' %}
{% set conn_timeout = 300 %}
{% set read_timeout = 300 %}
{% set send_timeout = 300 %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.216
        port: 4010
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms2048m"
        - "-Xmx2048m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
        - "-Dport={{ base_port }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dsun.java.command=--statusfile=/opt/{{ project }}/run/{{ lbstatus_file }}"
    conf:
      Service:
        Executor:
          maxThreads: 1000
          maxQueueSize: 5000
