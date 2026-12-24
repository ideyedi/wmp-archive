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
        - "-Xms1024M"
        - "-Xmx1024M"
        - "-XX:NewSize=64m"
        - "-XX:MaxNewSize=128m"
        - "-XX:MetaspaceSize=128m"
        - "-XX:MaxMetaspaceSize=256m"
        - "-XX:+DisableExplicitGC"
        - "-verbose:gc"
        - "-XX:-PrintGC"
        - "-XX:+PrintGCDetails"
        - "-XX:+PrintGCDateStamps"
        - "-XX:+PrintGCTimeStamps"
        - "-Xloggc:/opt/{{ project }}/logs/click-consumer-gc.log"
        - "-XX:+UseG1GC"
