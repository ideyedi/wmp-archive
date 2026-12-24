def jira_comment() {
  script {
    jiraIssueSelector(issueSelector: [$class: 'DefaultIssueSelector'])
    .each {
      id -> jiraComment(issueKey: id,
        body: "This issue was [Production : ${project}] deployed in #[${env.BUILD_NUMBER}|${currentBuild.absoluteUrl}] \n - ${currentBuild.absoluteUrl}"
        )
      }
    }
}

return this;
