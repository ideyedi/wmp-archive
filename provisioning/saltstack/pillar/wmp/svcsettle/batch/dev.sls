{% set project = slspath.split('/') | join('-') %}
ldap:
  wmp:
    - live-improve

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    source_dir: /opt/{{ project }}
    document_root: /opt/{{ project }}
    deploy_dir: /opt/deploy/
    deploy_tar: {{ project }}.tar
    user: daemon
    group: daemon
