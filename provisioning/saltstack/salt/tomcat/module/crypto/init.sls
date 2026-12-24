{% set project      = salt.pillar.get('project') %}
{% set java_home    = salt.pillar.get('projects:' ~ project ~ ':java:home') %}

{{ java_home }}/jre/lib/security/local_policy.jar:
  file.managed:
    - source: salt://{{ slspath }}/src/local_policy.jar
    - makedirs: True

{{ java_home }}/jre/lib/security/US_export_policy.jar:
  file.managed:
    - source: salt://{{ slspath }}/src/US_export_policy.jar
    - makedirs: True
