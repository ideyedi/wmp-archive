# [ARCHIVE] 공개 아카이브용으로 정제된 설정 파일입니다.
# - <REDACTED_*> 값은 운영 시 환경변수/Secret Manager로 주입하세요.
# - 도메인/IP/UUID는 예시 값(example.com, 203.0.113.x, 00000000-...)으로 치환됨

aws:
  nd_project:
    iam:
      nd-view-fuse:
        aws_access_key_id: <REDACTED_AWS_ACCESS_KEY>
        aws_secret_access_key: "<REDACTED>"
