base:
  '*.system.*':
    - tomcat.dev
    - tomcat.system
    - jenkins.stg
    - env.qa
    - memcache.stg
    - elasticsearch
    - ldap.nd.stg
    - filebeat.dev
    - filebeat.stg

  'test\d+\w\.system.sysadmin':
    - match: pcre
    - test.brave.api.dev
    - nd.front.api.dev

  'test01c.inhong.internal.example.org':
    - match: pcre
    - nd.front.api.dev
