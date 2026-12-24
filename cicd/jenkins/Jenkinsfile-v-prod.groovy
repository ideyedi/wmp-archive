import groovy.json.*
import org.jenkinsci.plugins.pipeline.modeldefinition.Utils
import org.jenkinsci.plugins.builduser.BuildUser
import java.text.SimpleDateFormat


node_name = ""
lock_name = ""

test_skip_str = "-x test"

rollback = false
hotfix = false
newVer = ""
deployVersion = ""

MAX_DEPLOY = 2
target_list = [:]
target_deploied = []
target_already = []
target_failed = []
target_timeout = []
target_stoped = []
target_check = []
target_count = 0
deploied_count = 0
deploy_stop = false

node{
	def rootDir = pwd()
	def scriptDIR = rootDir.split("@")

	projectConfig = readYaml file: "${scriptDIR[0]}@script/properties/project/${project}.yml"
	commonConfig = readYaml file: "${scriptDIR[0]}@script/properties/common.yml"

	message = load "${scriptDIR[0]}@script/utils/message.groovy"
	greendeploy = load "${scriptDIR[0]}@script/utils/greenDeploy.groovy"
	getTargetList = load "${scriptDIR[0]}@script/utils/getTargetList.groovy"
	checkout = load "${scriptDIR[0]}@script/utils/git.groovy"
	chkquery = load "${scriptDIR[0]}@script/utils/chkquery.groovy"
	//sonar = load "${scriptDIR[0]}@script/utils/sonarQube.groovy"
	build = load "${scriptDIR[0]}@script/utils/build.groovy"
	publish_artifact = load "${scriptDIR[0]}@script/utils/publish_artifact.groovy"
	tagVersion = load "${scriptDIR[0]}@script/utils/TagVersion.groovy"
	common = load "${scriptDIR[0]}@script/utils/common.groovy"
	saltdeploy = load "${scriptDIR[0]}@script/utils/deploy.groovy"
	jira = load "${scriptDIR[0]}@script/utils/jira.groovy"
	deployCheck = load "${scriptDIR[0]}@script/utils/postDeployCheck.groovy"
	slackNoti = load "${scriptDIR[0]}@script/utils/slackNotification.groovy"
	deployResult = load "${scriptDIR[0]}@script/utils/result.groovy"
	emailNoti = load "${scriptDIR[0]}@script/utils/emailNotification.groovy"

	def msteams_name = ""
	def msteams_url = ""

	if(rootDir.contains("WONDER/")){
		msteams_name = "jenkins_${profile}"
		msteams_url = commonConfig."${profile}".wonder_MSteams
	}
	else if(rootDir.contains("CULTURE/")){
		msteams_name = "jenkins_culture_${profile}"
		msteams_url = commonConfig."${profile}".culture_MSteams
	}
	else if(rootDir.contains("TOUR/")){
		msteams_name = "jenkins_tour_${profile}"
		msteams_url = commonConfig."${profile}".tour_MSteams
	}
	else {
		msteams_name = "jenkins_${profile}"
		msteams_url = commonConfig."${profile}".wonder_MSteams
	}

	if( projectConfig.webhook == true && params.profile != 'dev') {
		def webhook_filter = ''
		if(params.profile == 'qa') webhook_filter = '^release/qa$'
		else if(params.profile == 'stg') webhook_filter = '^release/stg$'
		else if(params.profile == 'prod') webhook_filter = '^master$'

		properties([pipelineTriggers([ [$class: 'GenericTrigger', genericVariables: [
			[key: 'HOOK_BRANCH', value: '$.pullRequest.toRef.displayId', expressionType: 'JSONPath'] ],
			causeString: 'Triggered on $HOOK_BRANCH',
			token: "${project}",
			//printContributedVariables: true,
			//printPostContent: true,
			//silentResponse: false,
			regexpFilterText: '$HOOK_BRANCH',
			regexpFilterExpression: webhook_filter ]]),
			office365ConnectorWebhooks([[name: msteams_name, notifyAborted: true, notifyBackToNormal: true, notifyFailure: true, notifySuccess: true, notifyUnstable: true, startNotification: true, url: msteams_url ]]),
			buildDiscarder(logRotator(daysToKeepStr: '370')), compressBuildLog(), disableConcurrentBuilds()])
		message.infoMessage("Webhook Deploy Setting : $webhook_filter")
	}
	else {
		properties([office365ConnectorWebhooks([[name: msteams_name, notifyAborted: true, notifyBackToNormal: true, notifyFailure: true, notifySuccess: true, notifyUnstable: true, startNotification: true, url: msteams_url ]]),
			buildDiscarder(logRotator(daysToKeepStr: '370')), compressBuildLog(), disableConcurrentBuilds()])
		message.infoMessage("Manual Deploy Setting")
	}

	if(projectConfig.lockname != null){
		lock_name = projectConfig.lockname.replaceAll("PROFILE","$profile")
	}

	if(params.test_task) {
		test_skip_str = ""
	} else {
		test_skip_str = "-x test"
	}

	if(env.integrationTest_task) {
		if(params.integrationTest_task == false) {
			test_skip_str = "-x integrationTest"
		}
	}

	if(params.greenDeploy_skip == true && params.build_skip == false) {
		hotfix = true
	}
}

def pipeLine()
{
	if(params.profile == 'dev') node_name = "DEV-JENKINS"
	else if(params.profile == 'qa') node_name = "QA-JENKINS"
	else if(params.profile == 'stg') node_name = "STG-JENKINS"
	else if(params.profile == 'prod') node_name = "PROD-JENKINS"

	node(node_name) {
		stage('Green Deploy Schedule Check') {
			if(params.build_skip == false && params.branch == 'master' && hotfix == false) {
				greendeploy.greendeploy_check(projectConfig.git_url)
				if (deployVersion == "") {
					error("Green-Deploy Schedule does not exist")
				}
			} else {
				message.infoMessage("Green Deploy Schedule Check SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			}
		}

		stage("Get Target List") {
			if (params.saltTest) {
				message.infoMessage("TEST SALTMASTER :: $commonConfig.test.salt_master")
				getTargetList.getTargetList(commonConfig."${profile}".salt_credentialsId, commonConfig.test.salt_master)
			} else {
				getTargetList.getTargetList(commonConfig."${profile}".salt_credentialsId, commonConfig."${profile}".salt_master)
			}
		}

		stage ('code Update') {
			if (params.build_skip) {
				hotfix = false
				rollback = false
				message.infoMessage("BUILD SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			} else {
				checkout.git(projectConfig.git_url, commonConfig."${profile}".git_credentialsId)
				if (params.branch != "master") {
					rollback = (params.branch ==~ /v\d+.\d+.\d+/)
					if(rollback) {
						hotfix = false
					} else {
						hotfix = true
					}
				}
			}
		}

		stage ('Query Check') {
			if (params.build_skip) {
				message.infoMessage("BUILD SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			} else {
				chkquery.checkQuery()
			}
		}

		stage ('build') {
			if (projectConfig.jdk11 == true) {
				env.JAVA_HOME = "/usr/lib/jvm/java-11-openjdk"
				env.PATH="${env.JAVA_HOME}/bin:${env.PATH}"
				sh "java -version"
			}
			if (params.build_skip || projectConfig.build == null) {
				message.infoMessage("BUILD SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			} else {
				def buildProject = projectConfig.build
				println "${buildProject}"
				build."${buildProject}"(projectConfig.build_tool_Version)
			}
		}

		stage ('publish artifacts') {
			if (params.build_skip) {
				message.infoMessage("BUILD SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			} else {
				def buildProject = projectConfig.publish_artifact
				publish_artifact."${buildProject}"()
			}
		}


		if(projectConfig.tagging!="none") {
			stage("Tagging"){
				if (params.build_skip) {
					message.infoMessage("TAG SKIP")
					Utils.markStageSkippedForConditional(STAGE_NAME)
					newVer = "noBuild"
				} else if (rollback == false){
					if(projectConfig.tagging == null) {
						tagVersion.semVer()
					} else {
						newVer = params."${projectConfig.tagging}"
					}
				} else {
					newVer = "$branch"
					message.infoMessage("No tagging due to Rollback $newVer")
					Utils.markStageSkippedForConditional(STAGE_NAME)
				}
			}
		}

		if(env.schedule_disable) {
			stage("Disable Job"){
				println "[Disable Job] : $params.schedule_disable"
				sh """
					#!/bin/bash -e
					~/batch-cli/batch01-changeStatus.sh "$params.schedule_disable" disable
				"""
			}
		}

		stage("Deploy"){
			if (params.saltTest) {
				saltdeploy.deploy(commonConfig."${profile}".salt_credentialsId, commonConfig.test.salt_master)
			} else {
				saltdeploy.deploy(commonConfig."${profile}".salt_credentialsId, commonConfig."${profile}".salt_master)
			}
		}

		if(env.schedule_disable) {
			stage("Disable Job"){
				println "[Disable Job] : $params.schedule_disable"
				sh """
					#!/bin/bash -e
					~/batch-cli/batch01-changeStatus.sh "$params.schedule_disable" enable
				"""
			}
		}

		stage("Jira Comment") {
			if(params.build_skip == false) {
				jira.jira_comment()
			} else {
				message.infoMessage("Jira Comment SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			}
		}

		stage("Post Deploy Check") {
			if(projectConfig.deploycheck) {
				if(projectConfig.deploycheck.contains("checkServicemanager")) {
				 	deployCheck.checkServicemanager()
				}
				if(projectConfig.deploycheck.contains("validationMD5")) {
				 	deployCheck.validationMD5(commonConfig."${profile}".salt_credentialsId, commonConfig."${profile}".salt_master)
				}
				if(projectConfig.deploycheck.contains("checkLbstatus")) {
				 	deployCheck.checkLbstatus()
				}
			} else {
				message.infoMessage("${project} projcet do not run Post-Deploy-Check.")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			}
		}

		stage("Deploy Result") {
			deployResult.deployResult()
			if (projectConfig.hookUrl != null) {
				for ( int i = 0; i< projectConfig.hookUrl.size(); i++ ) {
					slackNoti.slackNoti(projectConfig.hookUrl[i])
				}
			}
			if(params.build_skip == false && rollback == false ) {
				greendeploy.greendeploy_hook(projectConfig.git_url)
			}

			if (rollback == true) {
				currentBuild.description = "Rollback deploy"
			}
			else if (hotfix == true) {
				emailNoti.hotfix_email_noti()
				currentBuild.description = "Hotfix deploy"
			}
		}
	}
}


if(lock_name.contains('label')){
	lock(label: lock_name, quantity: 1){
		pipeLine()
	}
}
else if(lock_name != ""){
	lock(lock_name){
		pipeLine()
	}
}
else {
	pipeLine()
}
