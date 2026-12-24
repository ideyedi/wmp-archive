app:
  name: datagathering
  user: namu
  env:
    LANG: 'en_US.UTF-8'
    LC_CTYPE: 'en_US.UTF-8'

java:
  xms: 10240m
  xmx: 10240m
  bin:
    - /usr/local/jdk1.8.0_77/jre/bin/java
    - -Xms$xms
    - -Xmx$xmx
    - -cp
    - :$w_dir/lib/*:$w_dir/config
    - com.wemakeprice.search.datagathering.App
