app:
  name: discovery-server
  user: namu
  env:
    LANG: 'en_US.UTF-8'

java:
  xms: 1024m
  xmx: 1024m 
  jar:
    name: discovery-server.jar
    relpath: bin
  bin:
    - java
    - -Xms$xms
    - -Xmx$xmx
