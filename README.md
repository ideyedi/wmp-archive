# wmp-archive

WeMakePrice 관련 **10개 저장소**(`tmpl-*` 7개 + API 백엔드 3개)를 역할·기술 스택 기준으로 통합·정제한 **공개 아카이브(Public Archive)** 입니다.

> [!NOTE]
> 대용량 바이너리·아카이브(1,816개), 개인키·인증서(34개), 시크릿, 내부 도메인/IP는 공개 안전 수준으로 제거 또는 치환되었습니다. 자세한 내역은 [SANITIZATION.md](SANITIZATION.md)를 참고하세요. (구조 참고용이며 그대로 실행/배포할 수 없습니다.)

## 파이프라인 / 아키텍처 개요

```mermaid
flowchart LR
    subgraph Backends["Backend Services"]
        REV["java-backends/w-review-api\n(Spring / Gradle)"]
        ESC["java-backends/w-escrow-api\n(Spring / Gradle)"]
        TOWER["python-backend/tower-control-api\n(FastAPI / Celery)"]
    end

    subgraph CICD["cicd/"]
        JNK["jenkins\n(Jenkinsfile / Groovy)"]
        CP["codepipeline\n(AWS CodePipeline)"]
        ARGO["ArgoRollout\n(Helm / Rollout)"]
    end

    subgraph Prov["provisioning/"]
        PKR["packer\n(Tomcat AMI/Image)"]
        ANS["ansible\n(Playbooks / Roles)"]
        SALT["saltstack\n(States / Pillars)"]
    end

    subgraph Data["data-pipeline/"]
        AF["airflow\n(DAGs / Executors)"]
    end

    TOWER --> JNK
    TOWER --> ARGO
    JNK --> PKR
    JNK --> ANS
    JNK --> ARGO
    CP --> ANS
    PKR --> SALT
    REV -.-> JNK
    ESC -.-> JNK
    ARGO --> Backends
    AF -.-> Backends
```

## 카테고리 구성

| 카테고리 | 포함 프로젝트 | 역할 / 기술 스택 | 문서 |
| :--- | :--- | :--- | :---: |
| [`java-backends/`](java-backends/) | `w-review-api`, `w-escrow-api` | Spring · Gradle 멀티모듈 백엔드 API | [README](java-backends/README.md) |
| [`python-backend/`](python-backend/) | `tower-control-api` | FastAPI · Celery · 배포/인프라 제어 API | [README](python-backend/README.md) |
| [`cicd/`](cicd/) | `ArgoRollout`, `codepipeline`, `jenkins` | CI/CD 파이프라인 및 Kubernetes Rollout | [README](cicd/README.md) |
| [`provisioning/`](provisioning/) | `ansible`, `packer`, `saltstack` | 서버 프로비저닝 및 이미지 빌드 IaC | [README](provisioning/README.md) |
| [`data-pipeline/`](data-pipeline/) | `airflow` | Airflow DAG 및 Executor 예시 | [README](data-pipeline/README.md) |

## 치환 규칙 요약

- 자격증명·토큰·키 → `<REDACTED>`, `<REDACTED_AWS_ACCESS_KEY>`, `<REDACTED_JWT_TOKEN>`, `<REDACTED_TOKEN>`, `<REDACTED_USER>`, `<REDACTED_PASSWORD>` 등
- 내부 호스트명·도메인(`*.wemakeprice.*`, `*.wemep.co.kr`, `*.wmp.dev`, `*.wonders.internal`) → `internal.example.com` / `example.internal` *(Java `package`/`import com.wemakeprice.*`는 가독성을 위해 유지)*
- 사내 이메일 → `user@example.com`
- 사설/공인 IP → RFC 1918 / RFC 5737(`203.0.113.x`) 대역

> 과거 커밋 이력에 노출되었던 실제 키와 비밀번호는 반드시 각 시스템에서 **폐기/재발급(Rotation)** 해야 합니다.
