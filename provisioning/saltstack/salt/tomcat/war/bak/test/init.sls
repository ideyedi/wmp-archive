user_set:
  file.managed:
    - name: /root/jmx.user
    - source: salt://{{ slspath }}/conf/jmx.user.tmpl
    - template: jinja
