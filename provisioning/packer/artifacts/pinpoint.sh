CATALINA_OPTS="$CATALINA_OPTS -javaagent:/usr/local/tomcat/lib/pinpoint-agent-2.0.4/pinpoint-bootstrap-2.0.4.jar"
CATALINA_OPTS="$CATALINA_OPTS -Dpinpoint.applicationName=nd-sample-api"
CATALINA_OPTS="$CATALINA_OPTS -Dpinpoint.agentId=api01a.dev.board.nd"
CATALINA_OPTS="$CATALINA_OPTS -Dpinpoint.profiler.profiles.active=stg"
