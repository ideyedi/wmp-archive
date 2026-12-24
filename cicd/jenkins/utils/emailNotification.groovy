def hotfix_email_noti() {
  String build_user_email = ''
  try{
    build_user_email = wrap([$class: 'BuildUser']){"${env.BUILD_USER_EMAIL}"}
  } catch(err) {
    build_user_email = 'user@example.com'
  }

  emailext subject: "Hotfix 배포에 대한 GreenDeploy 작성 안내",
    body: """안녕하세요. 배포관리파트입니다.<br><br>Project: ${env.JOB_BASE_NAME}<br>Build Branch: ${params.branch}<br>Build URL: ${env.BUILD_URL}<br><br>HotFix 으로 배포가 완료되었습니다.<br><a href="http://http://internal.example.com/">GreenDeploy</a>에 배포 리스트 작성 내역 확인 부탁드리며, 미등록 상태인 경우엔 해당 빌드에 대한 추가 등록 부탁드립니다.<br><br><font color=\"red\"><b>긴급사항으로 배포를 먼저 진행하시고 이후에 반드시 GreenDeploy 스케줄 작성 및 배포 완료 처리 하셔야합니다.<br> GreenDeploy 스케줄 작성 없이 배포를 하시면 전산감사 지적사항은 전적인 책임은 배포한 팀에서 가지게 됩니다.</b></font><br><br>감사합니다.<br>""",
    from: "user@example.com",
    to: "${build_user_email}"
}

return this;
