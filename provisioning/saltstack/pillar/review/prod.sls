{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project   = 'review-api' %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    domain:  internal.example.com
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.216
        port: 5012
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
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dsun.java.command=--statusfile=/opt/{{ project }}/run/{{ lbstatus_file }}"
