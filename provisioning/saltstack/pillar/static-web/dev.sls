projects:
  static-web:
    user: daemon
    group: daemon
    source_dir: /home/static-web/
    deploy_dir: /home/deploy/
    deploy_tar: static-web.tar
    document_root: /home/static-web/
    robots: on
    ssl: on
    nginx_type: none
    app_list:
      - nginx
    domain: 
      - static
    ns: internal.example.com
