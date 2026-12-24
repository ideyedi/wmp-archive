{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.220
        port: 3260
      filebeat:
        tomcat_nd: true

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms4096m"
        - "-Xmx4096m"
        - "-XX:+UseG1GC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
    conf:
      Service:
        Executor:
          maxThreads: 40
          maxQueueSize: 80
