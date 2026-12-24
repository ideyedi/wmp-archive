{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
{% set project = slspath.split('/') | join('-') %}
#{% set domain  = 'internal.example.com internal.example.com internal.example.com internal.example.com' %}
{% set maxPostSize = 25600000 %}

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
        - ip: 1.1.1.1
        - port: 11111  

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
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
