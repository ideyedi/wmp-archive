import groovy.json.*

def checkServicemanager() {
	def healthCheck = [:]
	def healthCheck_fail = [:]
	def getService = [:]

	message.infoMessage("checkServicemanager")

	latch = new java.util.concurrent.LinkedBlockingDeque(MAX_DEPLOY)
	for (int i=0;i<MAX_DEPLOY;i++) {
		latch.offer("$i")
	}

	for (int i = 0; i < target_list.size(); i++) {
		def list = target_list.get(i)
		getService[list] = {
			def thing = null

			waitUntil(quiet: true) {
				thing = latch.pollFirst()
				return thing != null
			}

			def req_url = "http://${list}.internal.example.org:8080/servicemanager/health"
			try {
				def response = httpRequest httpMode: 'GET', timeout: 30, consoleLogResponseBody: false, url: req_url,
					validResponseCodes: '200,404'
				if (response.getStatus() == 200) {
					if( response.content.substring(0,14) == "{\"status\":\"UP\"" ) {
						healthCheck[list] = "UP"
					} else {
						healthCheck_fail[list] = response.content
					}
				} else {
					healthCheck[list] = 'Not Found'
				}
			}
			catch (IllegalStateException e){ // error
				def splitMessage = e.getMessage().split(": ",2)
				healthCheck_fail[list] = splitMessage[1]
			}
			catch (Exception e) {
				def splitMessage = e.getMessage().split(": ",2)
				healthCheck_fail[list] = splitMessage[1]
			}
			finally {
				latch.offer(thing)
			}
		}
	}
	parallel getService

	if(healthCheck_fail.size() > 0) {
        currentBuild.result='UNSTABLE'
        message.infoMessage("healthCheck fail list")
        for ( String key : healthCheck_fail.keySet() ) {
            message.warningMessage("[healthCheck Fail] " + key + " : " + healthCheck_fail[key])
        }
    }
    else {
        message.successMessage("healthCheck all servers Successed")
    }
}

def validationMD5(salt_credentialsId, salt_master) {
	def md5sumCheck = [:]
	def md5sumCheck_fail = [:]
	def deploys = [:]
	def salt_arg = ""

	message.infoMessage("validationMD5")

	if (projectConfig.args == "app.jar")
		salt_arg = "\"md5sum /opt/${project}/${project}.jar\""
	else if (params.project != "nd-prerender-api")
		salt_arg = "\"md5sum /opt/${project}/webapps/ROOT.war\""
	else salt_arg = "\"cat /lib/systemd/system/nd-prerender-api.service | grep FRONT_VER\""

	latch = new java.util.concurrent.LinkedBlockingDeque(MAX_DEPLOY)
	for (int i=0;i<MAX_DEPLOY;i++) {
		latch.offer("$i")
	}

	for (int i = 0; i < target_list.size(); i++) {
		def deploy_target = target_list.get(i)
		deploys[deploy_target] = {
			def thing = null
			waitUntil(quiet: true) {
				thing = latch.pollFirst()
				return thing != null
			}

			try {
				timeout(time: 60, unit: 'SECONDS') {
					saltresult = salt authtype: 'pam',
						clientInterface:
						local(
							arguments: "${salt_arg}",
							blockbuild: true,
							function: 'cmd.run',
							jobPollTime: 5,
							target: "${deploy_target}",
							targettype: 'pcre'
						),
						credentialsId: "${salt_credentialsId}",
						saveEnvVar: false,
						servername: "${salt_master}"

					def slurper = new JsonSlurper()
					def slurper_output = slurper.parseText(saltresult)
					def return_result = slurper_output."${deploy_target}.internal.example.org".'return'
					def splitMessage = return_result[0].split(" ")
					md5sumCheck[deploy_target] = splitMessage[0]
				}
			}
			catch (com.waytta.SaltException e) {
				def salt_output = JsonOutput.prettyPrint(e.getMessage())
				md5sumCheck_fail[deploy_target] = "Can't GET MD5 value"
			}
			catch (err) { // timeout reached or input false
				md5sumCheck_fail[deploy_target] = "Can't GET MD5 value"
				//currentBuild.result='UNSTABLE'
			}
			finally { // put something back into the queue to allow others to proceed
				latch.offer(thing)
			}
		}
	}
	parallel deploys

	def baseMD5 = ""
	def md5Result = true
    for ( String key : md5sumCheck.keySet() ) {
        if (baseMD5 == "")
            baseMD5 = md5sumCheck[key]
        if (baseMD5 != md5sumCheck[key] ) {
            currentBuild.result='UNSTABLE'
            message.warningMessage("[md5sum values : check this server] " + key + " : " + md5sumCheck[key])
			md5Result = false
        }
        else println ("[md5sum values] " + key + " : " + md5sumCheck[key])
    }
    for ( String key1 : md5sumCheck_fail.keySet() ) {

        println ("[md5sum values : check this server] " + key1 + " : " + md5sumCheck_fail[key1])
        currentBuild.result='UNSTABLE'
		md5Result = false
    }

	if(md5Result) {
		message.successMessage("validationMD5 all servers Successed")
	}
}

def checkLbstatus() {
	def lbStatusCheck = [:]
	def lbStatusCheck_fail = [:]
	def getlbStatus = [:]

	message.infoMessage("checkLbstatus")

	latch = new java.util.concurrent.LinkedBlockingDeque(MAX_DEPLOY)
	for (int i=0;i<MAX_DEPLOY;i++) {
		latch.offer("$i")
	}
	for (int i = 0; i < target_list.size(); i++) {
		def list = target_list.get(i)
		getlbStatus[list] = {
			def thing = null
			waitUntil(quiet: true) {
				thing = latch.pollFirst()
				return thing != null
			}
			def req_url = "http://${list}.internal.example.org:8080/lbStatusCheck"
			try {
				def response = httpRequest httpMode: 'GET', timeout: 30, consoleLogResponseBody: false, url: req_url,
					validResponseCodes: '200', validResponseContent: 'enable'
				def result = response.content
				lbStatusCheck[list] = result
			}
			catch (IllegalStateException e){ //404 etc, error
				def splitMessage = e.getMessage().split(": ",2)
				lbStatusCheck_fail[list] = splitMessage[1]
			}
			catch (Exception e) {
				def splitMessage = e.getMessage().split(": ",2)
				lbStatusCheck_fail[list] = splitMessage[1]
			}
			finally {
				latch.offer(thing)
			}
		}
	}
	parallel getlbStatus

	if(lbStatusCheck_fail.size() > 0) {
        currentBuild.result='UNSTABLE'
        message.warningMessage("lbStatusCheck fail list")
        for ( String key : lbStatusCheck_fail.keySet() ) {
            println ("[lbStatusCheck Fail] " + key + " : " + lbStatusCheck_fail[key])
        }
    }
    else {
        message.successMessage("lbStatusCheck all servers Successed")
    }
}

return this;
