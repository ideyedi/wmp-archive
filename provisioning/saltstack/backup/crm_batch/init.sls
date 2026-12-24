projects:
  ## This is the KEY to get this pillar data from state argument
  crm_batch:
    systemd:
      bin: crm_batch
      user: daemon
      group: daemon
      opts:
        - "GOPATH=/opt/crm_batch/src"
        - "LOG_PATH=/opt/crm_batch/logs/"
        - "UPLOAD_PATH=/opt/crm_upload/"
    go:
      root: /usr/local/go
      project: psc_crm_batch
