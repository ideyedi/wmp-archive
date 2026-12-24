import groovy.json.*
import java.util.concurrent.*

def semVer() {
  def oldVer = "0.0.0"
  def tagVer = ""
  def tagRev = ""
  def newRev = ""

  try {
	  tagVer = sh(returnStdout: true, script: "git tag -l --sort=-v:refname 'v[0-9]*.[0-9]*.[0-9]*' | head -n 1").trim()
	  if ( tagVer ==~ /v\d+.\d+.\d+/ ) {
		  message.infoMessage("latest tag : $tagVer")
		  tagRev = sh(returnStdout: true, script: "git show $tagVer | grep commit | head -n 1 | awk '{print \$2}'").trim()
		  oldVer = tagVer.drop(1)
	  }
	  else {
		  message.infoMessage("no tags")
	  }
  }
  catch(err){
	  message.infoMessage("no tags")
  }

  def versionParts = oldVer.tokenize('.')
  def vMajor = versionParts[0].toInteger()
  def vMinor = versionParts[1].toInteger()
  def vPatch = versionParts[2].toInteger()

  newRev = sh(returnStdout: true, script: "git log -n 1 --pretty=format:'%H'").trim()

  if (newRev != tagRev) {
	  if (deployVersion == "") {
		  deployVersion = params.version_selector
	  }

	  switch(deployVersion) {
		  case "PATCH":
		  	vPatch++
			break;
		  case "MINOR":
		  	vPatch=0
			vMinor++
			break;
		  case "MAJOR":
		    vPatch=0
			vMinor=0
			vMajor++
			break;
		}

		newVer = "v$vMajor.$vMinor.$vPatch"

		message.infoMessage("Tagging Version : $newVer")

		sh """
			git tag -af $newVer -m "$newVer"
			git push origin $newVer -f
		"""
	}
	else {
		message.infoMessage("Already tagged : $tagVer")
		newVer = tagVer
    hotfix = false
	}
}

return this;
