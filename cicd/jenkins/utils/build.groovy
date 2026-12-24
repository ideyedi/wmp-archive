output_tmp = ""

if(projectConfig.testresultDependency == true) {
	if(projectConfig.sonar == 'GradleMulti'){
		output_tmp = " commonTest :$projectConfig.output:build :$projectConfig.output:jacocoTestReport "
		test_skip_str = ""
	} else if (projectConfig.sonar == 'GradleSingle') {
		output_tmp = " commonTest build jacocoTestReport "
		test_skip_str = ""
	}
}
else {
	if(projectConfig.output != null && projectConfig.sonar == 'GradleMulti'){
		output_tmp = " initJacocoReport :$projectConfig.output:build :$projectConfig.output:jacocoTestReport "
	} else {
		output_tmp = " initJacocoReport build jacocoTestReport "
	}
}

if ( "$project" == 'nd-escrow-api' ) {
    output_tmp = output_tmp + " :escrow-support:test :escrow-support:jacocoTestReport "
}

// multi folder 구조를 위한 처리
// ex) projectConfig.sonar = mart-box/mart-api
output = output_tmp.replaceAll("/",":")

def gradle(build_tool_Version) {
  def gradle_home = commonConfig."${profile}".gradle_home
  message.infoMessage("SPRING_PROFILES_ACTIVE=${profile} ${gradle_home}/gradle -Pprofile=${profile} clean" + output + test_skip_str + " --refresh-dependencies")
  sh "#!/bin/sh -e\n " + "SPRING_PROFILES_ACTIVE=${profile} ${gradle_home}/gradle -Pprofile=${profile} clean" + output + test_skip_str + " --refresh-dependencies"
}

//culture projects
def gradle5(build_tool_Version) {
  def gradle_home = commonConfig."${profile}".gradle_5_home
  def target = projectConfig.output
  message.infoMessage("${gradle_home}/gradle -Pprofile=${profile} clean :${target}:build " + test_skip_str + " --refresh-dependencies")
  sh "#!/bin/sh -e\n " + "${gradle_home}/gradle -Pprofile=${profile} clean :${target}:build " + test_skip_str + " --refresh-dependencies"
}

def gradlePoint(build_tool_Version) {
  def gradle_home = commonConfig."${profile}".gradle_home
  def buildHome = projectConfig.build_home
  message.infoMessage("${gradle_home}/gradle -Pprofile=${profile} clean point-web:${buildHome}:install " + test_skip_str)
  sh "#!/bin/sh -e\n " + "${gradle_home}/gradle -Pprofile=${profile} clean point-web:${buildHome}:install " + test_skip_str
}

def gradleWrapper(build_tool_Version) {
	sh "chmod +x gradlew"
	message.infoMessage("SPRING_PROFILES_ACTIVE=${profile} ./gradlew -Pprofile=${profile} clean " + output + test_skip_str + " --refresh-dependencies")
    sh "#!/bin/sh -e\n " + "SPRING_PROFILES_ACTIVE=${profile} ./gradlew -Pprofile=${profile} clean " + output + test_skip_str + " --refresh-dependencies"
}

def gradleWrapper_noTest(build_tool_Version) {
	sh "chmod +x gradlew"
	message.infoMessage("SPRING_PROFILES_ACTIVE=${profile} ./gradlew -Pprofile=${profile} clean build -x test --refresh-dependencies")
    sh "#!/bin/sh -e\n " + "SPRING_PROFILES_ACTIVE=${profile} ./gradlew -Pprofile=${profile} clean build -x test --refresh-dependencies"
}

def maven(build_tool_Version) {
	def skipTest = "-DskipTests=true"
	if(test_skip_str == "")
		skipTest = ""
  println "START BUILD - MAVEN"
  withMaven(
    maven: "${build_tool_Version}",
    publisherStrategy: 'EXPLICIT',
    ){
       sh "#!/bin/sh -e\n " + "mvn -P ${profile} clean org.jacoco:jacoco-maven-plugin:0.7.9:prepare-agent install org.jacoco:jacoco-maven-plugin:0.7.9:report -Dmaven.test.failure.ignore=true " + skipTest + " -U"
    }
}

def npm(build_tool_Version) {
  sh '''
    #!/bin/bash -e
    #PATH=/usr/local/node8/bin:$PATH
    npm run setup 2>&1 | tee log
    if grep "ERR!" log; then
       exit 1
    fi
    '''
}

return this;
