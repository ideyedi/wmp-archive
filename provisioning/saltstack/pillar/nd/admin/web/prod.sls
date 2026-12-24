{% set lbstatus_file = 'lbStatusCheck.txt' %}
{% set base_port = 8080 %}
{% set project = slspath.split('/') | join('-') %}
{% set domain = 'internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com internal.example.com' %}
{% set maxPostSize = 51200000 %}

projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    network: private
    lb:
      host: lb11.internal.example.org
    third_party:
      jennifer:
        version: 5.4.0.5
        host: 172.16.0.212
        port: 1110

    catalina:
      opts:
        - "-Djava.net.preferIPv4Stack=true"
        - "-Duser.timezone=Asia/Seoul"
        - "-Djava.security.egd=file:/dev/./urandom"
        - "-Dfile.encoding=UTF8"
        - "-server"
        - "-Xms6144m"
        - "-Xmx6144m"
        - "-XX:+UseG1GC"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/{{ lbstatus_file }}"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-Dnd.hostname={{ salt.grains.get('nodename') }}"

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
              return: ""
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
                proxy_redirect:     'off'
                proxy_http_version: '1.1'
                proxy_set_header:
                  Host:              $host
                  X-Forwarded-For:   $remote_addr
                  X-Forwarded-Proto: $scheme
