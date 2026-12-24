projects:
  wlogis-web:
    user: daemon
    group: daemon
    source_dir: /home/wlogis/
    deploy_dir: /home/deploy/
    deploy_tar: wlogis-web.tar
    document_root: /home/wlogis
    robots: on
    ssl: on
    nginx_type: wlogis
    app_list:
      - nginx
      - php-fpm
{% if 'dev' not in grains['nodename'] %}
      - logstash
      - scribed
      - memcached 
      - rsync
{% endif %}
    extension_list:
      - key_mng
      - memcache
      - opcache 
      - phalcon
      - cert
    mon: on
    domain: 
      - wlogis
    ns: internal.example.com
    php_ver: php7
    php_pool: slow
