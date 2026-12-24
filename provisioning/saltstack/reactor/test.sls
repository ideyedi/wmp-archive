log_new_minion:
  local.cmd.run:
    - tgt: 'salt-master.sys.internal.example.org'
    - arg:
      - 'echo "[{{ data['id'] }}][minion started] A new Minion has (re)born on $(date). Say hello to him ({{ tag }})" >> /tmp/salt.reactor.log'

