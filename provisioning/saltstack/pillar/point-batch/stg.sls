{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project   = 'point-batch' %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    domain:  point-batch.internal.example.com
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
        - "-Dlogging.path=/opt/{{ project }}"
