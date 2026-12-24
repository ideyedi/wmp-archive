## state pillar arguments
{% set project = salt.pillar.get('project') %}

module_/lib/systemd/system/{{ project }}.service:
  file.managed:
    - name: /lib/systemd/system/{{ project }}.service
    - source: salt://{{ slspath }}/tmpl/systemd.tmpl
    - template: jinja

module_reload_systemd_{{ project }}:
  cmd.run:
    - name: systemctl daemon-reload
    - onchanges:
      - /lib/systemd/system/{{ project }}.service
