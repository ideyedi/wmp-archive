{% set project = slspath.split('/') | join('-') %}

projects:
  {{ project }}:
    user: daemon
    group: daemon
    source_dir: /home/gagamel_rpc/
    deploy_dir: /home/deploy/
    deploy_tar: internal-api.tar
    document_root: /home/gagamel_rpc
    robots: on
    ssl: off
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
      - memcached 
    extension_list:
      - apcu
      - memcache
      - opcache 
      - scisecux
      - cert
    mon: off
    domain: 
      - rpc 
    ns: internal.example.com
    php_ver: php54
    make_dir:
      - /home/gagamel_rpc_logs
