tomcat:
  home:  /usr/local/tomcat
  user:  tomcat
  id: 200
  group: tomcat
  shell: /bin/false
  ver:   apache-tomcat-8.5.55
  env:
    SERVICE_START_WAIT_TIME: 180
  logrotate:
    access.log:
      size: 100M
      rotate: 1000
      maxage: 7
    catalina-daemon.out:
      size: 100M
      rotate: 1000
      maxage: 7

jmx:
  user: wmp_jmx readonly
  pass: "<REDACTED>"
  port: 59010

java:
  home: /usr/lib/jvm/java-8-oracle
