import java.text.SimpleDateFormat
import groovy.json.*

def greendeploy_hook(String git_url){
  def req_url = "http://internal.example.com/deploy/AutoModifyDeployStatus"
  def dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
  def date = new Date()
  def deployEndDate = dateFormat.format(date)

  def repository_url= git_url.tokenize('/')
  String deployEmpName = ''
  String deployRepositoryName = repository_url[-1].reverse().drop(4).reverse()

  try{
	deployEmpName = wrap([$class: 'BuildUser']){"${BUILD_USER}"}
  } catch(err) {
	deployEmpName = '배포팀'
  }

  if(deployEmpName == 'SCMTrigger'){
    deployEmpName='배포팀'
  }

  def req_body = "{\"deployEmpName\": \"${deployEmpName}\", \"deployEndDate\": \"${deployEndDate}\", \"deployTagVer\": \"${newVer}\", \"deployRepositoryName\": \"${deployRepositoryName}\"}"
  message.infoMessage("Green-Deploy Request Start!!")
  println req_body

  try{
      def response = httpRequest acceptType: 'APPLICATION_JSON', contentType: 'APPLICATION_JSON_UTF8',
      httpMode: 'POST', timeout: 10, requestBody: req_body, url: req_url,
      validResponseCodes: '200', consoleLogResponseBody: false
      message.successMessage("Green-Deploy Done")
  }catch (IllegalStateException e){
      message.warningMessage("Green-Deploy Request Fail!!")
  }catch (Exception e){
      message.warningMessage("Green-Deploy Request Fail!!")
  }
}

def greendeploy_check(String git_url){
	def req_url = "http://internal.example.com/deploy/GetDeploySchedule"
	def repository_url= git_url.tokenize('/')
	String deployRepositoryName = repository_url[-1].reverse().drop(4).reverse()

	def req_body = "{\"deployRepositoryName\": \"${deployRepositoryName}\"}"
	message.infoMessage("Green-Deploy Schedule Check")
	println req_body

	try{
		def response = httpRequest acceptType: 'APPLICATION_JSON', contentType: 'APPLICATION_JSON_UTF8',
			httpMode: 'POST', timeout: 10, requestBody: req_body, url: req_url,
			validResponseCodes: '200', validResponseContent : '"deployList":true', consoleLogResponseBody: true

		message.successMessage("Green-Deploy Schedule exist")
		def return_result = new JsonSlurper().parseText(response.content)
		deployVersion = return_result.'data'.'deployVersion'
	}catch (Exception e){
		message.warningMessage("Green-Deploy Schedule does not exist")
		currentBuild.description = "GetDeploySchedule Fail"
	}
}
return this;
