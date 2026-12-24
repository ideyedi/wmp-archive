def deploy_batch(salt_credentialsId, salt_master) {

  def deploy_opt = ""

  /*
  if(env.rolling_deploy){
	  if(params.rolling_deploy == true)
		deploy_opt = ", deploy_method: rolling"
  }
  */

  if (projectConfig.max_deploy == true) {
	  MAX_DEPLOY = target_list.size()
	  message.infoMessage("Deploy Server Count change : $MAX_DEPLOY")
  }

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

				for (int j=0;j<projectConfig.salt_func.size(); j++) {
					def salt_func = projectConfig.salt_func[j]
					def salt_args = projectConfig.salt_args[j]
					salt_args = salt_args.replaceAll("BATCH_PROJECT","$project")
					salt_args = salt_args.replaceAll("BATCH_PROFILE","$profile")
					if ( params.rolling_deploy ) {
						salt_args = salt_args.replaceAll("}'",", deploy_method: rolling}'")
					}
					//salt_args = salt_args.replaceAll("DEPLOY_OPT","$deploy_opt")

					message.infoMessage("$salt_func $salt_args")

					saltresult = common.saltRequest ({
						salt authtype: 'pam',
						clientInterface:
							local(
								arguments: "${salt_args}",
								blockbuild: true,
								function: "${salt_func}",
								jobPollTime: 5,
								target: "${deploy_target}",
								targettype: 'pcre'
							),
						credentialsId: "${salt_credentialsId}",
						saveEnvVar: false,
						servername: "${salt_master}"
					},deploy_target)

					if (saltresult != 'Success') {
						break
					}
				}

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
