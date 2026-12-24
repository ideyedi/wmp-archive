/root/setenv.sh
  file.managed:
    - source: salt://{{ slspath }}/conf/setenv.sh.tmpl_new
    - template: jinja
