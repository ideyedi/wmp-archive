{% set project = slspath.split('/') | join('-') %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    deploy_dir: /data/search_java/jar/
    deploy_jar: {{ project }}.jar
    user: wildfly
    group: wildfly
