TOMCAT_USER=tomcat
SERVICE_START_WAIT_TIME=180
CATALINA_OPTS="$CATALINA_OPTS -Djava.net.preferIPv4Stack=true"
CATALINA_OPTS="$CATALINA_OPTS -Duser.timezone=Asia/Seoul"
CATALINA_OPTS="$CATALINA_OPTS -Djava.security.egd=file:/dev/./urandom"
CATALINA_OPTS="$CATALINA_OPTS -Dfile.encoding=UTF8"
CATALINA_OPTS="$CATALINA_OPTS -server"
CATALINA_OPTS="$CATALINA_OPTS -Xms1024m"
CATALINA_OPTS="$CATALINA_OPTS -Xmx1024m"
CATALINA_OPTS="$CATALINA_OPTS -XX:+UseG1GC"
CATALINA_OPTS="$CATALINA_OPTS -XX:-UseAdaptiveSizePolicy"
CATALINA_OPTS="$CATALINA_OPTS -Dlogging.path=/usr/local/tomcat/logs"
CATALINA_OPTS="$CATALINA_OPTS -XX:+HeapDumpOnOutOfMemoryError"
CATALINA_OPTS="$CATALINA_OPTS -XX:HeapDumpPath=/usr/local/tomcat/logs"
CATALINA_OPTS="$CATALINA_OPTS -XX:ErrorFile=/usr/local/tomcat/logs/hs_err_pid%p.log"
CATALINA_PID=/usr/local/tomcat/run/sample-api.pid
JAVA_OPTS="$JAVA_OPTS -Dspring.profiles.active=stg"

ADD_OPTS="/usr/local/tomcat/bin/setenv.d/pinpoint.sh"
test -r $ADD_OPTS && . $ADD_OPTS

if [ ! -f /usr/local/tomcat/bin/setenv.d/*.sh  ]; then
    for add_env in $(ls /usr/local/tomcat/bin/setenv.d/*.sh)
    do
      	test -r $add_env && . $add_env
    done
fi


