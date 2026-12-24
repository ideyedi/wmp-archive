{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %} 
{% set project   = 'wpay-api' %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com' %}

ldap:
  wmp:
    - new-business-dev

projects:
  ## This is the KEY to get this pillar data from state argument
  wpay-api:
    profile: stg
    lbstatus_file: {{ lbstatus_file }}
    domain: wpay-api.internal.example.com
    pinpoint:
      tomcat-exclude-url: /**/*.png, /**/*.jpg, /**/*.css, /**/*.css.map, /**/*.js, /**/*.woff2, /**/health, /**/*.ico, /robots.txt
      kafka:
        producer: "true"
      springkafka:
        consumer: "true"

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=euc-kr"
        - "-server"
        - "-Xms2048m"
        - "-Xmx2048m"
        - "-XX:+UseParallelGC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/wpay-api/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/wpay-api"

    nginx:
      http:
        server:
          {{ project }}.conf:
            basic:
              listen:      '*:80'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}/access.log main
              error_log:   /var/log/nginx/{{ project }}/error.log  notice
              root:        /var/html/www
              return: 307 https://$host$request_uri
            hard_conf: >
                if ( $request_method !~ ^(GET|HEAD|POST|PUT|DELETE)$ ) { return 405; }
            include:
              conf/gzip.conf:    yes
              conf/status.conf:  yes

          {{ project }}-ssl.conf:
            basic:
              listen:      '*:443'
              server_name: 127.0.0.1 localhost {{ domain }}
              access_log:  /var/log/nginx/{{ project }}-ssl/access.log main
              error_log:   /var/log/nginx/{{ project }}-ssl/error.log  notice
              root:        /var/html/www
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
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme

