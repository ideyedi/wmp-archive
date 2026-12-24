{% set project = slspath.split('/') | join('-') %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    java:
      home: /usr/lib/jvm/java-8-oracle
    source_dir: /opt/{{ project }}
    document_root: /opt/{{ project }}
    deploy_dir: /opt/deploy/
    deploy_tar: {{ project }}.tar
    user: daemon
    group: daemon
