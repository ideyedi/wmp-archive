projects:
  gagamel-order-web:
    user: daemon
    group: daemon
    source_dir: /home/gagamel/
    deploy_dir: /home/deploy/
    deploy_tar: front-web.tar
    document_root: /home/gagamel/www
    robots: on
    ssl: on
    nginx_type: front
    app_list:
      - nginx
      - php-fpm
      - memcached 
      - scribed
{% if 'dev' not in grains['nodename'] %}
      - rsync
{% endif %}
    extension_list:
      - key_mng
      - apcu
      - memcache
      - opcache 
      - scisecux
      - cert
    mon: on
    domain: 
      - admin
      - www
    ns: internal.example.com
    php_ver: php54
    php_pool: slow
