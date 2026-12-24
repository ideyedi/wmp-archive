{% set project = slspath.split('/') | join('-') %}

projects:
  {{ project }}:
    user: daemon
    group: daemon
    source_dir: /home/gagamel/
    deploy_dir: /home/deploy/
    deploy_tar: partner-api.tar
    document_root: /home/gagamel
    robots: on
    ssl: on
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
      - memcached 
    extension_list:
      - apcu
      - memcache
      - opcache 
    mon: off
    domain: 
      - api-lotte
    ns: internal.example.com
    php_ver: php54
    make_dir:
