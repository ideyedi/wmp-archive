jacocoReportPath = ""
unitTestReportPath = ""
source = ""
binaries = ""

def sonarscanner(build_tool, project_name, profile_name) {
  if (build_tool == "GradleSingle") {
    binaries = "build"
    libraries = ".gradle/**/*.jar"
    jacocoReportPath = "build/reports/jacoco/test/jacocoTestReport.xml"
    unitTestReportPath = "build/test-results/test"
  } else if (build_tool == "GradleMulti") {
    source = "**/"
    binaries = "**/build"
    libraries = ".gradle/**/*.jar"
    output = projectConfig.output
    jacocoReportPath = output + "/build/reports/jacoco/test/jacocoTestReport.xml"
    unitTestReportPath = output + "/build/test-results/test"
  } else if (build_tool == "Maven") {
    if (project_name == 'nd-totalsearch-batch' || project_name == 'nd-category-search-batch')
     {
      binaries = "indexer-search/indexer_manager/target"
      } else {
      binaries = "target"
    }
    libraries = ".m2/repository/**/*.jar"
    jacocoTestReport = "$binaries/site/jacoco/jacoco.xml"
    unitTestReportPath = "$binaries/surefire-reports/test"
  }

  if (project_name == 'nd-escrow-api'){
    jacocoReportPath = jacocoReportPath + ",escrow-support/build/reports/jacoco/test/jacocoTestReport.xml"
    unitTestReportPath = unitTestReportPath + ",escrow-support/build/test-results/test"
  }

  def scannerHome = tool 'sonarscaner4_0_0';
  def user_home = System.getProperty("user.home");
  withSonarQubeEnv('sonar') {
      def sonar_cli = """
      ${scannerHome}/bin/sonar-scanner
      -Dsonar.projectKey=${project_name}-${profile_name}
      -Dsonar.projectName=${project_name}-${profile_name}
      -Dsonar.source=${source}src/main/java
      -Dsonar.java.binaries=${binaries}/classes
      -Dsonar.java.libraries=${user_home}/${libraries}
      -Dsonar.coverage.exclusions=**/*.html,**/*.css,**/*.png,**/*.jpg,**/*.JPG,**/*.js,**/*-dto/**
      -Dsonar.coverage.jacoco.xmlReportPaths="$jacocoReportPath"
      -Dsonar.junit.reportPaths="$unitTestReportPath"
      """
      sh sonar_cli.replaceAll('\n', ' ')
  }
}

return this;
