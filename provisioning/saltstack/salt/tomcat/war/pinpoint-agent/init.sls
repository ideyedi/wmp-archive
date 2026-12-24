copy-pinpoint-agent:
  file.recurse:
    - name: /opt/pinpoint-agent
    - source: salt://{{ slspath }}/src
    - makedirs: True

print-usage:
  cmd.run:
    - name: |
        CATALINA_OPTS="$CATALINA_OPTS -javaagent:/opt/pinpoint-agent/pinpoint-bootstrap-1.5.2.jar"
        CATALINA_OPTS="$CATALINA_OPTS -Dpinpoint.agentId=agentId-01"
        CATALINA_OPTS="$CATALINA_OPTS -Dpinpoint.applicationName=agentId-01-Name"
