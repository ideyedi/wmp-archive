{% set project = slspath.split('/') | join('-') %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    deploy_dir: /data/search_java/war/
    deploy_jar: {{ project }}.war
    user: wildfly
    group: wildfly
