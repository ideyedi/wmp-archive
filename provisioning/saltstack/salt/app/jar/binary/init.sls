{% set project        = salt.pillar.get('project') %}
{% set profile        = salt.pillar.get('profile') %}
{% set deploy_dir     = salt.pillar.get('projects:' ~ project ~ ':deploy_dir') %}
{% set excute_dir     = salt.pillar.get('projects:' ~ project ~ ':excute_dir') %}
{% set excute_jar     = salt.pillar.get('projects:' ~ project ~ ':excute_jar') %}
{% set jenkins_build  = salt.pillar.get('jenkins:build-web') %}

download_source:
  file.managed:
    - name: {{ deploy_dir }}/{{ excute_jar }}
    - source: {{ jenkins_build }}/{{ profile }}/{{ project }}/latest-build
    - source_hash: {{ jenkins_build }}/{{ profile }}/{{ project }}/latest-build.md5
    - makedirs: True
