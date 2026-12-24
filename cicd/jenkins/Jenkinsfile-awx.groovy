import groovy.json.*
import org.jenkinsci.plugins.pipeline.modeldefinition.Utils
import org.jenkinsci.plugins.builduser.BuildUser
import java.text.SimpleDateFormat


node_name = ""
lock_name = ""

test_skip_str = ""

rollback = false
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
			buildDiscarder(logRotator(numToKeepStr: '15')), compressBuildLog(), disableConcurrentBuilds()])
		message.infoMessage("Webhook Deploy Setting : $webhook_filter")
	}
	else {
		properties([office365ConnectorWebhooks([[name: msteams_name, notifyAborted: true, notifyBackToNormal: true, notifyFailure: true, notifySuccess: true, notifyUnstable: true, startNotification: true, url: msteams_url ]]),
			buildDiscarder(logRotator(numToKeepStr: '15')), compressBuildLog(), disableConcurrentBuilds()])
		message.infoMessage("Manual Deploy Setting")
	}

	if(projectConfig.lockname != null){
		lock_name = projectConfig.lockname.replaceAll("PROFILE","$profile")
	}

	if(env.test_task) {
		if(params.test_task == false)
			test_skip_str = "-x test"
	}

	if(env.integrationTest_task) {
		if(params.integrationTest_task == false) {
			test_skip_str = "-x integrationTest"
		}
	}
}

def pipeLine()
{
	if(params.profile == 'dev') node_name = "DEV-JENKINS"
	else if(params.profile == 'qa') node_name = "QA-JENKINS"
	else if(params.profile == 'stg') node_name = "STG-JENKINS"
	else if(params.profile == 'prod') node_name = "PROD-JENKINS"

    // towerProfile 값이 정의되지 않은 경우 Active를 따라가게 처리
    // 먼저 towerProfile 값에 대한 선 처리 진행
    try {
        println "Check tower profile ${towerProfile}"
    } catch (MissingPropertyException e) {
        towerProfile = "Active"
    }

    /*
    Preprocessing for awx-info
    Standby 설정이 된 경우 해당 설정을 수행
    이외 Active prior가 높음
    */
    if("${towerProfile}" == "Standby") {
        message.infoMessage("Standby AWX tower profile")
        towerServer = commonConfig."${profile}".awx_standby.name
        plb_getHostIndex = commonConfig."${profile}".awx_standby.application
        plb_deliveryIndex = commonConfig."${profile}".awx_standby.application 
    } else {
        message.infoMessage("Active AWX tower profile")
        towerServer = commonConfig."${profile}".awx_active.name
        plb_getHostIndex = commonConfig."${profile}".awx_active.application
        plb_deliveryIndex = commonConfig."${profile}".awx_active.application
    }
	
    node(node_name) {
		stage("Get Target List") {
            getTargetList.getInventoryGroup("${towerServer}")
		}
		
        stage ('code Update') {
			if (params.build_skip) {
				message.infoMessage("BUILD SKIP")
				Utils.markStageSkippedForConditional(STAGE_NAME)
			} else {
				checkout.git(projectConfig.git_url, commonConfig."${profile}".git_credentialsId)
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
			//build 시 jdk11로 JAVA_HOME 변경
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

        stage("deploy"){
            saltdeploy.ansibleDeploy("${towerServer}")
		}

		stage("Deploy Result") {
			deployResult.deployResult()
			if (projectConfig.hookUrl != null) {
				for ( int i = 0; i< projectConfig.hookUrl.size(); i++ ) {
					slackNoti.slackNoti(projectConfig.hookUrl[i])
				}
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
