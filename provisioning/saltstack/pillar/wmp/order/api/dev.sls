{% set project = slspath.split('/') | join('-') %}

projects:
  {{ project }}:
    user: daemon
    group: daemon
    source_dir: /home/gagamel_order_rpc/
    deploy_dir: /home/deploy/
    deploy_tar: order-rpc-api.tar
    document_root: /home/gagamel_order_rpc
    robots: on
    ssl: off
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
      - memcached 
    extension_list:
      - apcu
      - key_mng
      - memcache
      - opcache 
      - scisecux
      - cert
      - oci8
    mon: off
    domain: 
      - order-rpc 
    ns: internal.example.com
    php_ver: php54
    make_dir:
      - /home/gagamel_rpc_logs
