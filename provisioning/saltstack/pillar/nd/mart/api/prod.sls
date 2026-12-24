{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project      = slspath.split('/') | join('-') %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    network: private
    lb:
      host: lb11.internal.example.org
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Xmx4096m"
        - "-Xms4096m"
        - "-XX:MaxMetaspaceSize=512m"
        - "-XX:+UseG1GC"
        - "-Dcom.sun.management.jmxremote"
        - "-Dcom.sun.management.jmxremote.port=38080"
        - "-Dcom.sun.management.jmxremote.rmi.port=38080"
        - "-Dcom.sun.management.jmxremote.ssl=false"
        - "-Dcom.sun.management.jmxremote.authenticate=false"
        - "-XX:+HeapDumpOnOutOfMemoryError"
        - "-Djava.security.egd=file:/dev/.urandom"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dnd.hostname={{ hostname }}"
