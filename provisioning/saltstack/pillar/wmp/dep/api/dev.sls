{% set project = slspath.split('/') | join('-') %}

projects:
  {{ project }}:
    user: daemon
    group: daemon
    source_dir: /home/exapi/
    deploy_dir: /home/deploy/
    deploy_tar: exapi.tar
    document_root: /home/exapi/www
    robots: on
    ssl: on
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
      - memcached 
    extension_list:
      - key_mng
      - apcu
      - memcache
      - opcache 
      - scisecux
      - cert
    mon: off
    domain: 
      - exapi
    ns: internal.example.com
    php_ver: php54
