{% set lbstatus_file = 'lbStatusCheck.txt' %}
#{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  samsung-pass:
    network: private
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
        - "-Xms1024m"
        - "-Xmx1024m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/samsung-pass/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/samsung-pass/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
        - "-DLOG_PATH=$CATALINA_BASE/logs"  #####
        - "-Dport={{ base_port }}"          #####
        - "-Dsun.net.client.defaultConnectTimeout=10000" #####
        - "-Dsun.net.client.defaultReadTimeout=10000"    #####

    java:
      opts:
        - "-Dcom.sun.net.ssl.checkRevocation=false"  #####
        - "-DLOG_PATH=/opt/samsung-pass/logs"    ######
        - "-Dsun.java.command=--statusfile=/opt/samsung-pass/run/{{ lbstatus_file }}"

