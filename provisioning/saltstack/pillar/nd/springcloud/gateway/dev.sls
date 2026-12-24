{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project      = slspath.split('/') | join('-') %}
{% set base_port    = 8080 %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}
{% set maxPostSize  = 3072000 %}
{% set conn_timeout = 300 %}
{% set read_timeout = 300 %}
{% set send_timeout = 300 %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    deploy_dir: /opt/deploy
    excute_dir: /opt/{{ project }}
    excute_jar: {{ project }}.jar
    user: daemon
    group: daemon
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Xmx1024m"
        - "-Xms1024m"
        - "-XX:+UseG1GC"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dcom.sun.management.jmxremote"
        - "-Dcom.sun.management.jmxremote.port=38080"
        - "-Dcom.sun.management.jmxremote.rmi.port=38080"
        - "-Dcom.sun.management.jmxremote.ssl=false"
        - "-Dcom.sun.management.jmxremote.authenticate=false"
        - "-XX:+HeapDumpOnOutOfMemoryError"
        - "-XX:HeapDumpPath=/opt/{{ project }}/logs"
        - "-XX:ErrorFile=/opt/{{ project }}/logs/hs_err_pid%p.log"
        - "-Dnd.hostname={{ hostname }}"

    conf:
      port: {{ base_port }}
    jmx:
      port: {{ base_port + 30000 }} ## = instance_port + 30000
