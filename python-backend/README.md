# python-backend

배포·인프라 자동화 제어용 Python API 서버입니다.

| 프로젝트 | 스택 | 핵심 설정 파일 | 정제 내역 |
| :--- | :--- | :--- | :--- |
| [`tower-control-api/`](tower-control-api/) | Python · FastAPI · Celery · Flower · Docker | `app/config.py`, `app/keys/jenkins_url.yaml` | SSH 개인키(`app/keys/ci_infracm`) 제거, `OAUTH2_TOKENS`(AWX)·Jenkins API 토큰 마스킹, 내부 도메인/IP/이메일 치환 |
