{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project   = 'point-api' %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    domain:  internal.example.com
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
        - "-Dlogging.path=/opt/{{ project }}"
    conf:
      Service:
        Executor:
          maxThreads: 100
          maxQueueSize: 1000
