projects:
  ## This is the KEY to get this pillar data from state argument
  crm_web:
    systemd: 
      bin: crm_web
      user: daemon
      group: daemon
      opts:
        - "GOPATH=/opt/crm_web/src"
        - "LOG_PATH=/opt/crm_web/logs/"
        - "UPLOAD_PATH=/opt/crm_upload/"
        - "LBSTATUS_FILE_PATH=/opt/crm_web/run/deploy.state"
    go:
      root: /usr/local/go
      project: psc_crm_service
