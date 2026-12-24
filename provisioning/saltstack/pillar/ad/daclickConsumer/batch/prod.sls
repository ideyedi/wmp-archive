{% set project = slspath.split('/') | join('-') %}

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
        - "-server"
        - "-Djava.awt.headless=true"         
        - "-Djava.net.preferIPv4Stack=true"
        - "-Xms2048M"
        - "-Xmx2048M"
        - "-XX:NewSize=128m"
        - "-XX:MaxNewSize=256m"
        - "-XX:MetaspaceSize=256m"
        - "-XX:MaxMetaspaceSize=512m"
        - "-XX:+DisableExplicitGC"
        - "-verbose:gc"
        - "-XX:-PrintGC"
        - "-XX:+PrintGCDetails"
        - "-XX:+PrintGCDateStamps"
        - "-XX:+PrintGCTimeStamps"
        - "-Xloggc:/opt/{{ project }}/logs/click-consumer-gc.log"
        - "-XX:+UseG1GC"
