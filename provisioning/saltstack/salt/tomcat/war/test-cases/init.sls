{% set project = salt.pillar.get('project') %}
{% set test_cases = salt.pillar.get('projects:' ~ project ~ ':test_cases') %}

{% for case_dic in test_cases %}
http-test-case-{{ case_dic.uri }}:
  http.query:
    - name: {{ case_dic.uri }}
    - status: {{ case_dic.code }}
{% if case_dic.expect is defined %}
    - match: "{{ case_dic.expect }}"
    - match_type: pcre
{% endif %}
{% endfor %}
