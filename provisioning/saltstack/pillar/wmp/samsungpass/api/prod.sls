{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    ssl: off
    network: public
    lb:
      host: lb01.internal.example.org
    third_party:
      filebeat:
        tomcat: true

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
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }} /logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
        - "-DLOG_PATH=$CATALINA_BASE/logs"  

    java:
      opts:
        - "-Dsun.java.command=--statusfile=/opt/{{ project }}/run/{{ lbstatus_file }}"
    
