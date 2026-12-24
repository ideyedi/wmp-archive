import jenkins.model.*
import groovy.json.*
import java.util.concurrent.*

def getInventoryGroup(awxTower) {
    println "$input_target_list"
    def lists = params.input_target_list.readLines()
    def list = ''
    def hostname = ''
    def serviceGroupName = "${project}"
    def serviceList = []

    if (serviceGroupName.isEmpty()==false) {
        retry(3) {
            try{
                timeout(time: 60, unit: 'SECONDS') {
                    result = ansibleTower(
                            towerServer: "${awxTower}",
                            //templateType: '',
                            jobTemplate: "${plb_getHostIndex}",
                            importTowerLogs: true,
                            //inventory: '',
                            //jobTags: '',
                            //limit: '',
                            removeColor: false,
                            verbose: true,
                            //credential: '',
                            extraVars: """
                                project: ${project}
                            """,
                            async: false
                    )
                    message.infoMessage("Result: " + result)
                    serviceList = Eval.me(result.TargetList)
                }
            } catch (com.waytta.SaltException e) {
                message.errorMessage( e.getMessage() )
                sleep(5)
                error('Get Target list Fail : ' + list )
            } catch (AssertionError e) { // "result": false
                message.errorMessage("deploy_list: " + list + ", get_hostname : " + hostname )
                sleep(5)
                error("Parttern Match Fail")
            } catch (err) { // timeout reached or input false
                message.errorMessage("Error msg: $err")
                sleep(5)
                error('Get Target list Fail')
            }
        }
    }
    // target_list : inventory Group hosts
    // list : jenkins input_target_list value
    for (int i = 0; i < lists.size(); i++) {
        for (int index = 0; index < serviceList.size(); index++) {
            list = lists[i].trim()
            hostname = serviceList[index]

            def pattern_match = (hostname ==~ list)
            if (pattern_match) {
                if ( !target_list.containsValue(hostname) ) {
                    target_list[target_count] = hostname
                    target_count++
                }
            }
        }
    }
    println("target_list : " + target_list)

    if(target_count == 0){
        message.errorMessage("Get Target List Fail : target_count = 0")
        error()
    }

    if ( env.max_deploy ) {
        def get_deploy_count = "$params.max_deploy" as int

        if ( target_count/2  < get_deploy_count) {
            def deploy_count_check = false
            try {
                deploy_count_check = input(
                        id: 'deploy_count', message: "전체 서버 : ${target_count} / 최대 배포 댓수 : ${get_deploy_count}", parameters: [
                        [$class: 'BooleanParameterDefinition', defaultValue: true, description: '', name: 'Please confirm you agree with deployment']
                ])
            } catch (err) {
                deploy_count_check = false
            }
            if (deploy_count_check == true) {
                MAX_DEPLOY = get_deploy_count
            }
            else {
                currentBuild.result = 'ABORTED'
                error('Aborting the build')
            }

        } else {
            MAX_DEPLOY = get_deploy_count
        }
    }

    else {
        if ( target_count >= 20)        MAX_DEPLOY = target_count/4 as int;
        else if ( target_count >= 16)   MAX_DEPLOY = 4;
        else if ( target_count >= 8)    MAX_DEPLOY = 3;
        else if ( target_count >= 4)    MAX_DEPLOY = 2;
        else                            MAX_DEPLOY = 1;
    }

    message.infoMessage("Deploy Target List : $target_list / Deploy Server Count : $MAX_DEPLOY")
}

def getTargetList(salt_credentialsId, salt_master) {
  println "$input_target_list"
  def lists = params.input_target_list.readLines()
  def list = ''
  def hostname = ''

  for (int i=0; i < lists.size(); i++) {
      list = lists[i].trim()

      if (list.isEmpty()==false) {
		  retry(3) {
	          try{
	              timeout(time: 60, unit: 'SECONDS') {
	                  saltresult = salt authtype: 'pam',
	                      clientInterface:
	                          local(
	                              arguments: "hostname",
	                              blockbuild: true,
	                              function: 'cmd.run',
	                              jobPollTime: 5,
	                              target: "${list}",
	                              targettype: 'pcre'
	                          ),
	                          credentialsId: "${salt_credentialsId}",
	                          saveEnvVar: false,
	                          servername: "${salt_master}"
	                  def result = new JsonSlurper().setType(JsonParserType.LAX).parseText(saltresult)
	                  def result1 = result.collect{it.keySet()}

	                  result1[0].each{
	                      hostname = it - ".internal.example.org"
	                      def pattern_match = (hostname ==~ list)
	                      assert pattern_match
	                      if ( !target_list.containsValue(hostname) ) {
	                          target_list[target_count] = hostname
	                          target_count++
	                      }
	                  }
	              }
	          }
	          catch (com.waytta.SaltException e) {
	              message.errorMessage( e.getMessage() )
				  sleep(5)
	              error('Get Target list Fail (Salt Error) : ' + list )
	          }
	          catch (AssertionError e) { // "result": false
	              message.errorMessage("deploy_list: " + list + ", get_hostname : " + hostname )
				  sleep(5)
	              error("Parttern Match Fail")
	          }
	          catch (err) { // timeout reached or input false
	              message.errorMessage("Error msg: $err")
				  sleep(5)
	              error('Get Target list Fail')
	          }
		  }
      }
  }


  if(target_count == 0){
      message.errorMessage("Get Target List Fail : target_count = 0")
      error()
  }

  if ( env.max_deploy ) {
    def get_deploy_count = "$params.max_deploy" as int

    if ( target_count/2  < get_deploy_count) {
        def deploy_count_check = false
        try {
            deploy_count_check = input(
                id: 'deploy_count', message: "전체 서버 : ${target_count} / 최대 배포 댓수 : ${get_deploy_count}", parameters: [
                [$class: 'BooleanParameterDefinition', defaultValue: true, description: '', name: 'Please confirm you agree with deployment']
                ])
        } catch (err) {
          deploy_count_check = false
        }
        if (deploy_count_check == true) {
          MAX_DEPLOY = get_deploy_count
        }
        else {
          currentBuild.result = 'ABORTED'
          error('Aborting the build')
        }

    } else {
        MAX_DEPLOY = get_deploy_count
    }
  }

  else {
    if ( target_count >= 20)        MAX_DEPLOY = target_count/4 as int;
        else if ( target_count >= 16)   MAX_DEPLOY = 4;
        else if ( target_count >= 8)    MAX_DEPLOY = 3;
        else if ( target_count >= 4)    MAX_DEPLOY = 2;
        else                            MAX_DEPLOY = 1;
  }

  message.infoMessage("Deploy Target List : $target_list / Deploy Server Count : $MAX_DEPLOY")
}

return this;
