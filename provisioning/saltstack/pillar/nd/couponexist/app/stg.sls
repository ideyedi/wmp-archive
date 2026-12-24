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
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dspring.profiles.active=stg"
