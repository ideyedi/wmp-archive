projects:
  domain_fe_package:
    user: daemon
    group: daemon
    source_dir: /home/domain_fe_package/
    deploy_dir: /home/deploy/
    deploy_tar: domain_fe_package.tar
    document_root: /home/domain_fe_package/
{% if 'stg' in grains['nodename'] %}
    l4: localhost
{% else %}
    l4: 192.168.0.213
{% endif %}

