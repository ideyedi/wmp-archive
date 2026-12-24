{% set jennifer_dir  = '/opt/jennifer' %}
{% set hostname      = salt.grains.get('nodename') %}
{% set instance_name = hostname.split('.') | join('_')|replace("_wemakeprice_org","") %}
{% set instance_str  = salt.cmd.run('grep ^inst_id ' ~ jennifer_dir ~ '/agent.java/conf/' ~ instance_name ~ '.conf')|default('result : false', true) %}
{% set instance_id   = instance_str.split(' ') %}

jennifer_agent_grains:
  grains.present:
    - name: jennifer:agent:id
    - value: {{ instance_id[2] }}
