def checkQuery() {
  try {
    sh "#!/bin/bash \n " + """
          LIST=\$(grep -rl "<insert")
          if [ "\$LIST" ]
          then
              for FILE_LIST in \$LIST
              do
                  COUNT=\$(grep -c "<insert" \$FILE_LIST)
                  x=0
                  while [ \$x -lt \$COUNT ]
                  do
                      x=\$(( \$x + 1 ))
                          if [ "\$(xmllint --xpath "/mapper/insert[\$x]" \$FILE_LIST \
                              | grep -vE "<insert|insert>" \
                              | grep -ic "INSERT")" -ge 1 ]
                          then
                              if [ "\$(xmllint --xpath "/mapper/insert[\$x]" \$FILE_LIST \
                                  | sed 's/\\(_value\\|\\.value\\|value,\\)//g' \
                                  | grep -i "VALUE")" ]
                              then
                                  if [ "\$(xmllint --xpath "/mapper/insert[\$x]" \$FILE_LIST \
                                      | grep -vE "<insert|insert>" \
                                      | sed 's/\\s//g'  \
                                      | tr '[a-z]' '[A-Z]' \
                                      | awk '/^INSERT/,/^VALUE|\\)VALUES/' \
                                      | sed 's/\\(^VALUE\\|)VALUES\\)\\(.*\\)//g' \
                                      | sed 's/\\/\\*\\*\\(.*\\)\\*\\///g' | grep "(")" ]
                                  then
                                      #xmllint --xpath "/mapper/insert[\$x]" \$FILE_LIST > /dev/null
                                      echo "" > /dev/null
                                  else
                                      echo "### ERROR FILE : \$FILE_LIST  "
                                      echo "--------------------------------------------"
                                      xmllint --xpath "/mapper/insert[\$x]" \$FILE_LIST
                                      echo ""
                                      echo "--------------------------------------------"
                                      exit 1
                                  fi
                              fi
                          fi
                      done
                  done
              fi
          """
  } catch(err) {
    def mailRecipients = "user@example.com"
    def jobName = currentBuild.fullDisplayName

    emailext body: '$DEFAULT_CONTENT',
        mimeType: 'text/html',
        subject: "[Jenkins] ${jobName} - INSERT 쿼리 형식 체크 실패",
        replyTo: "${mailRecipients}",
        to: "${mailRecipients}",
        recipientProviders: [[$class: 'RequesterRecipientProvider'],
            [$class: 'DevelopersRecipientProvider'],
            [$class: 'CulpritsRecipientProvider']]

    if ( "$profile" == "prod" ) {
		currentBuild.result='UNSTABLE'
		message.errorMessage("CHECK YOUR INSERT QUERY!!!")
	}
  }
}

return this;
