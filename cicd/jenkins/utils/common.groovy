import groovy.json.*
import java.io.IOException

/*
@action        : Jenkins ansibleTower API function 
@deploy_target : Deploy hostName
@count         : retries counts
*/
public <R> R ansibleRequest(final Closure<R> action, final String deploy_target = '', final int count = 0) {
    try {
        timeout(time: 720, unit: 'SECONDS') {
            result = action.call()
            
            if (result.JOB_RESULT == "SUCCESS")
                return "Success"
            else
                message.infoMessage(result)
        }
    } catch (hudson.AbortException e) {
        // Jenkin ansibleTower plugin 내부에서 Failed일 경우 AbortException: Ansible Tower build step failed로 처리.
        // 이 때문에 Failed state 처리를 Error handling 내부에서 처리하도록 구현
        message.infoMessage(e.getMessage())
        println "#" * 100

        try {
            if (count < 2) {
                return ansibleRequest(action, deploy_target, count + 1)
            } else {
                return "Stop";
            }
        }
        catch(err) { 
            // input false
            println(err.getMessage())
            return "Stop";
        }

    } catch (Exception err) { // timeout reached or input false
        println("Error msg: " + err.getMessage())
        return "Timeout";

    }
}

public <R> R saltRequest(final Closure<R> action, final String deploy_target = '', final int count = 0) {
    try {
        timeout(time: 720, unit: 'SECONDS') {
            saltresult = action.call()
            if ( saltresult.contains('"return":["The function \\"state.apply\\" is running') ) {
                def prettyJson = JsonOutput.prettyPrint(saltresult)
                println(prettyJson)
            }

            if ( saltresult.contains('"return":["The function \\"state.apply\\" is running') ) {
                return "Already";
            }
            else {
                return "Success";
            }
        }
    } catch (com.waytta.SaltException e) {
        def salt_output = JsonOutput.prettyPrint(e.getMessage())
        println(salt_output)
        println "#" * 100
        println "#" * 100
        println "#" * 100

        try {
            if (count < 2) {
                return saltRequest(action, deploy_target, count + 1)
            } else {
                return "Stop";
            }
        }
        catch(err) { // input false
            println(err.getMessage())
            return "Stop";
        }

    } catch (java.io.IOException e ) {
        println(e.getMessage())
        println "#" * 100
        println "#" * 100
        println "#" * 100

        try {
            if (count < 2) {
                return saltRequest(action, deploy_target, count + 1)
            } else {
                return "Stop";
            }
        }
        catch(err) { // input false
            println(err.getMessage())
            return "Stop";
        }

    } catch (err) { // timeout reached or input false
        println("Error msg: " + err.toString())
        return "Timeout";

    }
};

return this;
