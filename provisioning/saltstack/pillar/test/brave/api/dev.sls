{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'domain_tempinternal.example.com domain_tempinternal.example.com domain_tempinternal.example.com domain_temp.internal.example.com' %}
{% set maxPostSize = 3072000 %}
{% set conn_timeout = 300 %}
{% set read_timeout = 300 %}
{% set send_timeout = 300 %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    domain: localhost
    pinpoint:
      status: disable
      appname: www
      agentid: api01a.dev.testapi
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 10.0.0.87
        port: 1111
    ssl: off
    nginx_ssl_DN: internal.example.com
    module:
      crypto:
    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-DserverType=APP"
        - "-server"
        - "-Xms1024m"
        - "-Xmx1024m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"
    java:
      home: /usr/lib/jvm/java-8-oracle
    jmx:
      user-file: jmx.user
      pass-file: jmx.pass
      users:
        - wmp_jmx:
            pass: "<REDACTED>"
            perm: readonly
        - wmp_jmx_rw:
            pass: "<REDACTED>"
            perm: readwrite
      port: {{ base_port + 30000 }} ## = instance_port + 30000
    manager:
      users:
        manager:
          pass: "<REDACTED>"
          role: manager-gui
        system:
          pass: "<REDACTED>"
          role: manager-gui,admin-gui
        status:
          pass: "<REDACTED>"
          role: manager-status
        perf:
          pass: "<REDACTED>"
          role: manager-jmx
      allow: 127\.\d+\.\d+\.\d+|10\.102\.\d+\.\d+
    web.xml:
      addition: |
            <error-page>
                <exception-type>java.lang.Throwable</exception-type>
                <location>/errors/common</location>
            </error-page>

    conf:
      Server:
        shutdown_port: -1
      Service:
        Executor:
          name: tomcatThreadPool
          namePrefix: http-nio-exec-
          maxThreads: 50
          minSpareThreads: 25
          maxIdleTime: 60000
          maxQueueSize : 100
        Connector:
          executor: tomcatThreadPool
          port: {{ base_port }}
          connectionTimeout: 20000
          acceptCount: 50
          maxConnections: 10000
          maxPostSize: {{ maxPostSize }}
          compression: "on"
          compressionMinSize : 512
          compressableMimeType: text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json
          Host:
            name: localhost
            unpackWARs: "true"
            autoDeploy: "false"
            undeployOldVersions: "false"
            deployOnStartup: "true"
            Valves:
              - className: ch.qos.logback.access.tomcat.LogbackValve

    nginx:
      http:
        server:
          {{ project }}.conf:
            basic:
              listen:      '*:80'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}/access.log main
              error_log:   /var/log/nginx/{{ project }}/error.log  notice
              root:        /var/www/html
              client_max_body_size: {{ maxPostSize }}
              send_timeout: {{ send_timeout }}
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) { return 405; }
            include:
              conf/gzip.conf:    yes
              conf/status.conf:  yes

            location:
              /:
                try_files: $uri @proxy

              '@proxy':
                proxy_pass:         'http://localhost:{{ base_port }}'
                proxy_connect_timeout: {{ conn_timeout }}
                proxy_read_timeout: {{ read_timeout }}
                proxy_send_timeout: {{ send_timeout }}
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme

          {{ project }}-ssl.conf:
            basic:
              listen:      '*:443'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}-ssl/access.log main
              error_log:   /var/log/nginx/{{ project }}-ssl/error.log  notice
              root:        /var/www/html
              client_max_body_size: {{ maxPostSize }}
              send_timeout: {{ send_timeout }}
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) {
                    return 405;
                }
            include:
              'conf/gzip.conf':    yes
              'conf/status.conf':  yes
              'conf/ssl.conf':     yes
            location:
              /:
                try_files: $uri @proxy
              '@proxy':
                proxy_pass:         'http://localhost:{{ base_port }}'
                proxy_connect_timeout: {{ conn_timeout }}
                proxy_read_timeout: {{ read_timeout }}
                proxy_send_timeout: {{ send_timeout }}
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme
