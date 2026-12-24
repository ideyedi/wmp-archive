{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set project      = slspath.split('/') | join('-') %}
{% set base_port    = 8080 %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com' %}
{% set maxPostSize  = 3072000 %}
{% set conn_timeout = 300 %}
{% set read_timeout = 300 %}
{% set send_timeout = 300 %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    lbstatus_file: {{ lbstatus_file }}
    deploy_dir: /opt/deploy
    excute_dir: /opt/{{ project }}
    excute_jar: {{ project }}.jar
    user: daemon
    group: daemon
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Xmx1024m"
        - "-Xms1024m"
        - "-XX:+UseG1GC"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dcom.sun.management.jmxremote"
        - "-Dcom.sun.management.jmxremote.port=38080"
        - "-Dcom.sun.management.jmxremote.rmi.port=38080"
        - "-Dcom.sun.management.jmxremote.ssl=false"
        - "-Dcom.sun.management.jmxremote.authenticate=false"
        - "-XX:+HeapDumpOnOutOfMemoryError"
        - "-XX:HeapDumpPath=/opt/{{ project }}/logs"
        - "-XX:ErrorFile=/opt/{{ project }}/logs/hs_err_pid%p.log"
        - "-Dnd.hostname={{ hostname }}"

    conf:
      port: {{ base_port }}
    jmx:
      port: {{ base_port + 30000 }} ## = instance_port + 30000

    nginx_ssl_DN: internal.example.com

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

