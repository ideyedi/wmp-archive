//package git;

def git(git_url, credentialsId) {
  def req_branch = "${branch}"
  req_branch = req_branch.trim()

  checkout poll: false,
  changelog: true,
  scm: [$class: 'GitSCM',
  branches: [[name: req_branch]],
  doGenerateSubmoduleConfigurations: false,
  extensions: [[$class: 'PruneStaleBranch'],[$class: 'WipeWorkspace']],
  submoduleCfg: [],
  userRemoteConfigs: [[credentialsId: "${credentialsId}",
  url: "${git_url}"]]]
}

return this;
