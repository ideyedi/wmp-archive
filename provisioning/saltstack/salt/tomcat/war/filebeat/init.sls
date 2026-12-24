{% set project = salt.pillar.get('project') %}
{% set filebeat_dic = salt.pillar.get('projects:' ~ project ~ ':third_party:filebeat') %}

include:
  - filebeat

{% for type, val_dic in filebeat_dic.items() %}
  {% if type %}
    {% if type == 'tomcat' %}
config-tomcat-access-{{ project }}:
  file.managed:
    - name: /etc/filebeat/conf.d/tomcat-access-{{ project }}.yml
    - source: salt://{{ slspath }}/tmpl/filebeat.tomcat.yml.tmpl
    - template: jinja
    - require:
      - sls: filebeat
    - watch_in:
      - service: restart-filebeat-for-{{ type }}-{{ project }}
    {% endif %}

    {% if type == 'tomcat_nd' %}
config-tomcat-access-{{ project }}-nd:
  file.managed:
    - name: /etc/filebeat/conf.d/tomcat-access-{{ project }}.yml
    - source: salt://{{ slspath }}/tmpl/filebeat.tomcat.nd.yml.tmpl
    - template: jinja
    - require:
      - sls: filebeat
    - watch_in:
      - service: restart-filebeat-for-{{ type }}-{{ project }}

config-access-recovery-{{ project }}-nd:
  file.managed:
    - name: /etc/filebeat/conf.d/tomcat-access-recovery.yml
    - source: salt://{{ slspath }}/tmpl/tomcat-access-recovery.tmpl
    - template: jinja
    - require:
      - sls: filebeat
    - watch_in:
      - service: restart-filebeat-for-{{ type }}-{{ project }}
    {% endif %}

    {% if type == 'app' %}
      {% for log, bool in val_dic.items() %}
        {% if bool %}
config-applog-{{ project }}-{{ log }}:
  file.managed:
    - name: /etc/filebeat/conf.d/{{ log }}.yml
    - contents: |
        filebeat.prospectors:
          - input_type: log
            tail_files: true
            paths:
              - /opt/{{ project }}/logs/{{ log }}
            document_type:     tomcat_app
            multiline.pattern: '^[0-9]{4}-[0-9]{2}-[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}'
            multiline.negate:  true
            multiline.match:   after
    - require:
      - sls: filebeat
    - watch_in:
      - service: restart-filebeat-for-{{ type }}-{{ project }}
        {% endif %}
      {% endfor %}
    {% endif %}

restart-filebeat-for-{{ type }}-{{ project }}:
  service.running:
    - name: filebeat

  {% endif %}
{% endfor %}
