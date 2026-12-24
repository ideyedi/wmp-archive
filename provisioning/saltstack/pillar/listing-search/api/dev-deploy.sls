{% set project = "listing-search-api-deploy" %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    deploy_dir: /opt/deploy/
    deploy_file: ROOT.war
    user: daemon
    group: daemon
