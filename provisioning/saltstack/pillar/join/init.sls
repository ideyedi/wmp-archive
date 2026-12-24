projects:
  join:
    user: daemon
    group: daemon
    source_dir: /home/gagamel/www/
    document_root: /home/gagamel/www/
    deploy_dir: /home/deploy/
    deploy_tar: join.tar
    ssl: off
    nginx_type: simple
    app_list:
      - nginx
      - php-fpm
      - scribed
    domain: 
      - join
    ns: internal.example.com
    php_ver: php54
