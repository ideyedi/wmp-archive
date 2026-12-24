{% if 'jenkins' in data['user'] %}

log_minion_new_job:
  local.cmd.run:
    - name: log minion job
    - tgt: 'salt-master.sys.internal.example.org'
    - arg:
      - 'echo "id: {{ data['seccess'] }} " >> /tmp/salt.reactor.log'


{% endif %}
