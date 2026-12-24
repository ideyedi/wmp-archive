{% set project      = slspath.split('/') | join('-') %}
{% set env          = salt.pillar.get('env') %}
{% set profile      = salt.pillar.get('profile') %}


projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    java:
      opts:
        - "-Dspring.profiles.active={{ env }}"
