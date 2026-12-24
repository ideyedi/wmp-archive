# provisioning

서버 프로비저닝·형상관리·이미지 빌드 템플릿 모음입니다.

| 디렉토리 | 도구 | 구성 | 정제 / 제외 항목 |
| :--- | :--- | :--- | :--- |
| [`ansible/`](ansible/) | Ansible | `inventories/`, `roles/`, `playbook_*.yml` (158개 파일) | SSL 개인키/인증서 5개 제거, Tomcat/Pinpoint 바이너리·아카이브 139개 제외, 내부 호스트명/IP/이메일 치환 |
| [`packer/`](packer/) | Packer | `tomcat*.json`, `artifacts/` (22개 파일) | Tomcat/Pinpoint 바이너리·아카이브 128개 제외 *(JSON은 주석 미지원 → 본 문서 참고)* |
| [`saltstack/`](saltstack/) | SaltStack | `salt/`, `pillar/`, `reactor/`, `bootstrap_*.sh` (3,001개 파일) | SSL/SCP 키·라이선스 27개 제거, AWS Access/Secret Key·Pillar 비밀번호 마스킹, 바이너리·아카이브 1,546개 제외 |
