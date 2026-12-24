{% set project        = salt.pillar.get('project') %}
{% set profile        = salt.pillar.get('profile') %}
{% set excute_dir     = salt.pillar.get('projects:' ~ project ~ ':excute_dir') %}
{% set user           = salt.pillar.get('projects:' ~ project ~ ':user') %}
{% set group          = salt.pillar.get('projects:' ~ project ~ ':group') %}

make_excute_dir:
  file.directory:
    - name: {{ excute_dir }}
    - user: {{ user }}
    - group: {{ group }}
    - makedir: True

make_excute_run_dir:
  file.directory:
    - name: {{ excute_dir }}/run
    - user: {{ user }}
    - group: {{ group }}
    - makedir: True

make_logs_dir:
  file.directory:
    - name: {{ excute_dir }}/logs
    - user: {{ user }}
    - group: {{ group }}
    - makedir: True
