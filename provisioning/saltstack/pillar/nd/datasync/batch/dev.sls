{% set project = slspath.split('/') | join('-') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    deploy_dir: /opt/azkaban-solo-server/lib/
    deploy_jar: dbSync.jar
