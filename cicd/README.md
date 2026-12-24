# cicd

CI/CD 파이프라인 및 Kubernetes 배포 템플릿 모음입니다.

| 디렉토리 | 도구 | 구성 | 정제 / 설정 포인트 |
| :--- | :--- | :--- | :--- |
| [`ArgoRollout/`](ArgoRollout/) | Argo Rollouts · Helm | `project/`, `wmp-spring-app/` (163개 파일) | `project/infracm/web-api/values-*.yaml` 내 `ARGOCD_TOKEN`, `BIGIP_PASSWORD`, `JENKINS_TOKEN`, `DB_PASSWORD`, `BITBUCKET_TOKEN`, `HARBOR_PASSWORD`, `PIPELINE_WEBHOOK` 마스킹 |
| [`codepipeline/`](codepipeline/) | AWS CodePipeline · CodeDeploy | `appspec.yml`, `buildspec.yml`, `scripts/`, `src/` (17개 파일) | 내부 도메인·공인 IP 치환 |
| [`jenkins/`](jenkins/) | Jenkins · Groovy · Ansible/AWX | `Jenkinsfile*.groovy`, `properties/`, `utils/` (351개 파일) | `properties/project/nd-*.yml` Slack Webhook 및 내부 호스트명/IP 치환 |
| [`auto-target-changer/`](auto-target-changer/) | Python · Selenium | `AutoTargetChanger.py` (4개 파일) | Jenkins URL/계정/비밀번호 환경변수화, `chromedriver`(16.5MB) 제외 |
