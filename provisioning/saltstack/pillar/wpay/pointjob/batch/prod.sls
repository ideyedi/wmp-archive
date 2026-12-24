{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project      = slspath.split('/') | join('-') %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}

projects:
  ## This is the KEY to get this pillar data from state argument   
  {{ project }}:
    deploy_dir: /opt/deploy
    excute_dir: /opt/{{ project }}
    excute_jar: {{ project }}.jar
    user: daemon
    group: daemon

    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Dnd.hostname={{ hostname }}"
        - "-server"
        - "-Dlogging.path=/opt/wpay-pointjob-batch/logs"
        - "-Djava.awt.headless=true"
        - "-Djava.net.preferIPv4Stack=true"
        - "-Xms4096M"
        - "-Xmx4096M"
        - "-XX:NewSize=64m"
        - "-XX:MaxNewSize=128m"
        - "-XX:MetaspaceSize=64m"
        - "-XX:MaxMetaspaceSize=256m"
        - "-Dfile.path.lbstatus=/opt/wpay-pointjob-batch/run/lbStatusCheck.txt"
        - "-XX:+HeapDumpOnOutOfMemoryError"
        - "-XX:HeapDumpPath=/opt/wpay-pointjob-batch/logs"
        - "-XX:ErrorFile=/opt/wpay-pointjob-batch/logs/hs_err_pid%p.log"
        - "-XX:+DisableExplicitGC"
        - "-XX:+UseParallelGC"



