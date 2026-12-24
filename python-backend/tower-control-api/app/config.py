# [ARCHIVE] 공개 아카이브용으로 정제된 설정 파일입니다.
# - <REDACTED_*> 값은 운영 시 환경변수/Secret Manager로 주입하세요.
# - 도메인/IP/UUID는 예시 값(example.com, 203.0.113.x, 00000000-...)으로 치환됨

from pydantic import BaseSettings
from typing_extensions import Literal

REGIONS = Literal["dev", "qa", "stg", "prod"]

AWX_URLS = {
    "dev": "http://internal.example.com",
    "qa": "http://internal.example.com",
    "stg": "http://internal.example.com",
    "prod": "http://internal.example.com",
}

# AWX 'jenkins' Token expires time '3/31/3022'..
OAUTH2_TOKENS = {
    "dev": "<REDACTED_TOKEN>",
    "qa": "<REDACTED_TOKEN>",
    "stg": "<REDACTED_TOKEN>",
    "prod": "<REDACTED_TOKEN>",
}

AWX_PROJECT_IDX = {
    "dev": 8,
    "qa": 6,
    "stg": 8,
    "prod": 6,
}

AWX_INVENTORY_IDX = {
    "dev": 2,
    "qa": 1,
    "stg": 2,
    "prod": 1,
}

AWX_HOST_FILTER = {
    "dev": "[A-Za-z]+\d+\w+.dev.",
    "qa": "[A-Za-z]+\d+\w+.qa.",
    "stg": "[A-Za-z]+\d+\w+.stg.",
    "prod": "[A-Za-z]+\d+\w+.(?!dev|qa|stg)[a-z].",
}

"""
'--no-sandbox'
- Linux system에서 사용하기 위함

'--window-size'
- input tag에 키워드 전달 시 창 크기 정의가 없는 경우 상호 작용이 안될수 있음
"""
CHROME_OPTION = [
    "--incognito",
    "--headless",
    "--no-sandbox",
    "--window-size=1920,1080"
]

tags_metadata = [
    {
        "name": "awx",
        "description": "AWX 관련 업무 크롤링을 통한 자동화"
    }
]


class Settings(BaseSettings):
    """
    project 'SRE Crawler API'
    infra-DevOps 메일링 주소..
    OpenAPI tags는 타입 명시를 뭐로 해야하지..
    """
    app_name: str = "sre-api"
    admin_email: str = "user@example.com"
    app_description: str = "WeMakePrice SRE Automation restful API"
    app_version: str
    docs_url: str
    openapi_tags = tags_metadata
