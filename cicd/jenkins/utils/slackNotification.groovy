def slackNoti(hookUrl) {

  String build_user = ''
  try{
	build_user = wrap([$class: 'BuildUser']){"${BUILD_USER}"}
  } catch(err) {
	build_user = '배포팀'
  }
  println "BUILD_USER : " + "$build_user"

  build(
    job: 'MAINTENANCE/slack-notification',
    //includeMyParameters: true,
    wait: false,
    parameters: [
      string(name: 'hookUrl', value: "${hookUrl}"),
      string(name: 'JOB_NAME', value: "${env.JOB_NAME}"),
      string(name: 'BUILD_DISPLAY_NAME', value: "${env.BUILD_DISPLAY_NAME}"),
      string(name: 'BUILD_NUMBER', value: "${env.BUILD_NUMBER}"),
      string(name: 'BUILD_TIMESTAMP', value: "${env.BUILD_TIMESTAMP}"),
      string(name: 'BUILD_URL', value: "${env.BUILD_URL}"),
      string(name: 'BUILD_USER', value: "${build_user}"),
      string(name: 'GIT_BRANCH', value: "${params.branch}"),
      string(name: 'JOB_BASE_NAME', value: "${env.JOB_BASE_NAME}"),
      string(name: 'JOB_NAME', value: "${env.JOB_NAME}"),
      string(name: 'FRONT_VER', value: "${params.FRONT_VER}"),
      string(name: 'CSS_VER', value: "${params.CSS_VER}"),
      string(name: 'profile', value: "${params.profile}")
    ]
  )
}

return this;
