projects:
  gagamel-admin-web:
    user: daemon
    group: daemon
    source_dir: /home/gagamel/
    deploy_dir: /home/deploy/
    deploy_tar: gagamel-admin-web.tar
    document_root: /home/gagamel/www
    robots: on
    ssl: off
    nginx_type: batch
    app_list:
      - nginx
      - php-fpm
{% if 'dev' not in grains['nodename'] %}
      - scribed
      - memcached
      - rsync
      - fail2ban
{% endif %}
    extension_list:
      - key_mng
      - apcu
      - memcache
      - opcache
    mon: on
    domain:
      - admin
      - www
    ns: internal.example.com
    php_ver: php54
