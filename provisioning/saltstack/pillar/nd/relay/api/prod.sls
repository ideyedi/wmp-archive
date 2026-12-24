{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project      = slspath.split('/') | join('-') %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org
    user: daemon
    group: daemon
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Xmx8192m"
        - "-Xms8192m"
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
        - "-Dapi.storage.enabled=false"
