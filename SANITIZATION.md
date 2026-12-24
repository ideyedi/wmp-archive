# Sanitization & Redaction Guide

`wmp-archive`는 **공개 아카이브** 목적으로 기존 10개 저장소의 `.git` 히스토리와 대용량 바이너리를 배제하고 새로 구성되었습니다.

## 1. 플레이스홀더 규칙

| 플레이스홀더 | 원래 값의 유형 | 권장 운영 주입 방식 |
| :--- | :--- | :--- |
| `<REDACTED>` | DB/MQ/ArgoCD/BigIP/Harbor/Bitbucket 비밀번호, API 토큰, Webhook 등 | 환경변수 / Secret Manager / Vault |
| `<REDACTED_AWS_ACCESS_KEY>` | AWS IAM Access Key ID (`AKIA...`) | IAM Role / AWS Secrets Manager |
| `<REDACTED_JWT_TOKEN>` | ArgoCD / 서비스 인증용 JWT 토큰 | 런타임 발급 / K8s Secret |
| `<REDACTED_TOKEN>` | AWX OAuth2 / Bearer 토큰 | 환경변수 / Vault |
| `<REDACTED_USER>` / `<REDACTED_PASSWORD>` | Maven Nexus 저장소 자격증명 | `~/.gradle/gradle.properties` / CI Secret |
| `https://hooks.slack.com/services/<REDACTED>` | Slack Incoming Webhook URL | Jenkins Credentials / Secret |
| `internal.example.com` / `*.example.internal` | 사내 호스트명 및 도메인 | 환경별 설정 변수 |
| `203.0.113.x` / `10.0.0.x` / `172.16.0.x` / `192.168.0.x` | 공인·사설 IPv4 주소 | 인벤토리/네트워크 변수 |

## 2. 아카이브에서 제외된 파일 범주

- **바이너리·아카이브 (1,816개)**: `*.jar`, `*.war`, `*.ear`, `*.tar.gz`, `*.zip`, `*.rpm`, `*.mp4` 등 *(원본 약 470MB → 아카이브 약 48MB)*
- **개인키·인증서·라이선스 (34개)**:
  - `python-backend/tower-control-api/app/keys/ci_infracm` (SSH 개인키)
  - `provisioning/ansible/roles/cert/templates/ssl/*.pem` (SSL 개인키·인증서 5개)
  - `provisioning/saltstack/` 내 SSL/SCP 키·인증서·라이선스 (`*.pem`, `*.key`, `*.cer`, 27개 등)
- **캐시 / 에디터 파일 (53개+)**: `__pycache__/`, `*.pyc`, `.init.sls.swp`

## 3. 보안 검증 내역

- 원본 `.git` 히스토리 미포함 (신규 단일 커밋 루트)
- 금지 확장자·키 파일 0건
- 정규식 시크릿 스캔 0건
- GitHub Secret Scanning / **Push Protection 통과**
