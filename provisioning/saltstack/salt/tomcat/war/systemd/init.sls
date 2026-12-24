## state pillar arguments
{% set project = salt.pillar.get('project') %}

/lib/systemd/system/{{ project }}.service:
  file.managed:
    - source: salt://{{ slspath }}/tmpl/systemd.tmpl
    - template: jinja

reload_systemd_{{ project }}:
  cmd.run:
    - name: systemctl daemon-reload
    - onchanges:
      - /lib/systemd/system/{{ project }}.service

enable_systemd_{{ project }}:
  cmd.run:
    - name: systemctl enable {{ project }}
    - unless:
      - systemctl is-enabled {{ project }}
