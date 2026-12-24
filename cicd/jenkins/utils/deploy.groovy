def ansibleDeploy(awxTower) {
    def deploy_opt = "manual"
    def jvm_options = []
    def awxdeploys = [:]
    
    if ( params.rolling_deploy == true ) {
		deploy_opt = "rolling"
	}
    
    if(projectConfig.java_opt != null) {
        for(int i=0; i < projectConfig.java_opt.size(); i++) {
            def tmp_index = projectConfig.java_opt[i]
            def tmp_str = "-D" + tmp_index + "=" + params."${tmp_index}"
            jvm_options.add(tmp_str)
        }
    }
	message.infoMessage("Ansible API [ project: ${project}, profile: ${profile} ]")

	latch = new java.util.concurrent.LinkedBlockingDeque(MAX_DEPLOY)
	for (int i=0;i<MAX_DEPLOY;i++) {
		latch.offer("$i")
	}

	for (int i = 0; i < target_list.size(); i++) {
		def target = target_list.get(i).trim()
		def deploy_target = "${target}"

		awxdeploys[deploy_target] = {
			def thing = null

			waitUntil(quiet: true) {
				thing = latch.pollFirst()
				return thing != null
			}
			timestamps {
				try {
					if (deploy_stop == true){
						println "Deploy Stoped : $deploy_target"
						target_stoped.add(deploy_target)
						return null
					}
					
                    def waiting_count = target_count - deploied_count
					println "Deploy Start : $deploy_target (Waiting : $waiting_count)"
					ansibleResult = common.ansibleRequest({
                        ansibleTower(
							towerServer: "${awxTower}",
							//templateType: '',
							jobTemplate: "${plb_deliveryIndex}",
							importTowerLogs: false,
							//inventory: '',
							//jobTags: '',
							//limit: '',
							removeColor: false,
							verbose: true,
							//credential: '',
							extraVars: """
                                project: "${project}"
                                profile: "${profile}"
                                host_name: "${target}"
                                java_opts: ${jvm_options}
                                deploy_method: "${deploy_opt}"
                            """,
							async: false
                        )},
                        deploy_target
                    )

					deploied_count++
					waiting_count = target_count - deploied_count
                    
                    switch(ansibleResult) {

                        case "Success":
							target_deploied.add(deploy_target)
							message.successMessage("Deploy Done : $deploy_target (Waiting : $waiting_count)")
							break

                        case "Stop":
                            target_failed.add(deploy_target)
                            message.infoMessage("Deploy Failed : $deploy_target")

                            def max_err_count = target_count/4 as int;

                            if (target_failed.size() > max_err_count) {
                                message.errorMessage("Force Deploy Stop : " + target_failed.size() +" > $max_err_count")
                                // Deploy stop flag
                                deploy_stop = true
                            }                           
                            break

                        case 'Timeout':
							target_timeout.add(deploy_target)
							message.errorMessage("Deploy Fail (TimeOut) : $deploy_target")
							if ( target_count <= 4 ) {
								println "Force Deploy Stop : Services 4 under"
								deploy_stop = true
							}
							break
                        
                        default:
                            message.infoMessage("Target Check: $deploy_target, [$ansibleResult]")
                            break
					}
                } finally { // put something back into the queue to allow others to proceed
                    latch.offer(thing)
				}
			}
		}
	}
    // .. 
	parallel awxdeploys
}

def deploy(salt_credentialsId, salt_master) {
	def deploy_opt = ""
	if ( params.profile == 'prod' && params.rolling_deploy == true ) {
		deploy_opt = ", deploy_method: rolling"
	}

	if(projectConfig.deploy_opt != null)
	{
		for (int i=0;i<projectConfig.deploy_opt.size(); i++) {
			if ( projectConfig.deploy_opt[i].contains("params.") ) {
				def tmp_str = projectConfig.deploy_opt[i].replaceAll("params.","")
				deploy_opt = deploy_opt + params."${tmp_str}"
			} else {
				deploy_opt = deploy_opt + projectConfig.deploy_opt[i]
			}
		}
	}

	message.infoMessage("${projectConfig.args} \'pillar={project: ${project}, profile: ${profile}${deploy_opt}}\'")
	def deploys = [:]
	latch = new java.util.concurrent.LinkedBlockingDeque(MAX_DEPLOY)
	for (int i=0;i<MAX_DEPLOY;i++) {
		latch.offer("$i")
	}

	for (int i = 0; i < target_list.size(); i++) {
		def target = target_list.get(i)
		def deploy_target = "${target}"
		deploys[deploy_target] = {
			def thing = null
			waitUntil(quiet: true) {
				thing = latch.pollFirst()
				return thing != null
			}
			timestamps {
				try {
					if (deploy_stop == true){
						println "Deploy Stoped : $deploy_target"
						target_stoped.add(deploy_target)
						return null
					}
					def waiting_count = target_count - deploied_count
					println "Deploy Start : $deploy_target (Waiting : $waiting_count)"
					saltresult = common.saltRequest ({
						salt authtype: 'pam', clientInterface: local(
							arguments: "${projectConfig.args} \'pillar={project: ${project}, profile: ${profile}${deploy_opt}}\'",
                            //arguments: projectConfig.args."${profile}",
                            blockbuild: true,
                            function: 'state.apply',
                            jobPollTime: 5,
                            target: "${deploy_target}",
                            targettype: 'pcre'
                        ),
                        credentialsId: "${salt_credentialsId}",
                        saveEnvVar: false,
                        servername: "${salt_master}"
					},deploy_target)

					deploied_count++
					waiting_count = target_count - deploied_count

					switch(saltresult) {
						case 'Success':
							target_deploied.add(deploy_target)
							message.successMessage("Deploy Done : $deploy_target (Waiting : $waiting_count)")
							break
						case 'Already':
							target_already.add(deploy_target)
							message.infoMessage("Deploy Already : $deploy_target (Waiting : $waiting_count)")
							break
						case 'Stop':
							target_failed.add(deploy_target)
							message.warningMessage("Deploy Fail (Stoped) : $deploy_target")

							def max_err_count = target_count/4 as int;
							if (target_failed.size() > max_err_count) {
								message.errorMessage("Force Deploy Stop : " + target_failed.size() +" > $max_err_count")
								deploy_stop = true
							}
							break
						case 'Check':
							target_check.add(deploy_target)
							message.warningMessage("Deploy Check (Non-stop): $deploy_target")
							break
						case 'Timeout':
							target_timeout.add(deploy_target)
							message.errorMessage("Deploy Fail (TimeOut) : $deploy_target")
							if ( target_count <= 4 ) {
								println "Force Deploy Stop : Services 4 under"
								deploy_stop = true
							}
							break
					}
				}
				finally { // put something back into the queue to allow others to proceed
					latch.offer(thing)
				}
			}
		}
	}
	parallel deploys
}

return this;
