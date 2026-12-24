second:
  cmd.run:
    - name: echo "done"

first:
  cmd.run:
    - name: sleep 5
    - require_in:
      - second
