import java.util.concurrent.*

def deployResult() {
  message.successMessage( "Deploy Done : " + target_deploied.size() + ", Deploy List: " +  target_deploied)
  if ( target_already.size() > 0 ) {
    message.errorMessage( "Deploy Already : " + target_already.size() + ", Deploy List: " + target_already)
  }
  if ( target_timeout.size() > 0 ) {
    message.warningMessage( "Deploy Timeout : " + target_timeout.size() + ", Deploy List: " + target_timeout)
  }


  def fail_list = ""
  for (int i=0; i < target_failed.size(); i++) {
    fail_list = fail_list + "\n" + target_failed[i]
  }

  if (target_failed.size() > 0) {
    message.errorMessage( "Deploy Fail : " + target_failed.size() + ", Deploy List: " + fail_list)
  }

  def check_list = ""
  for (int i=0; i < target_check.size(); i++) {
    check_list = check_list + "\n" + target_check[i]
  }
  if(target_check.size() > 0) {
    message.errorMessage( "Deploy Check : " + target_check.size() + ", Deploy List: " + check_list)
  }


  def stop_list = ""
  for (int i=0; i < target_stoped.size(); i++) {
    stop_list = stop_list + "\n" + target_stoped[i]
  }
  if (target_stoped.size() > 0) {
    message.errorMessage( "Deploy Stop : " + target_stoped.size() + ", Deploy List: " + stop_list)
  }

  if (params.profile == 'prod') {
    manager.addShortText("$newVer [" + target_deploied.size() + "]")
  }


  if( target_check.size() > 0 || target_already.size() > 0 || target_deploied.size() == 0 )
    currentBuild.result='UNSTABLE'
  if( target_failed.size() > 0 ) {
    message.errorMessage('Deploy Fail : ' + target_failed)
    currentBuild.result='FAILURE'
  }
    //error()
  }

return this;
