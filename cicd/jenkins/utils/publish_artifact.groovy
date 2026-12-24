
def maven_artfacts(){
  sh """
      #!/bin/bash -e
      ## global variables
      web_root=/opt/build-java/$profile/$project
      jar=\$(cd target && if [ -f *.war ]; then ls *.war | head -n 1; else ls *.jar | head -n 1; fi; )

      ## init
      [ -d "\$web_root" ] || mkdir -p \$web_root

      ## copy & symlik to jar
      mv -f target/\$jar \$web_root
      if [ \$? -eq 0 ]
      then
        cd \$web_root
        ln -sf \$jar latest-build
        echo \$(md5sum latest-build) > latest-build.md5
      fi

      ##delete
      #find \$web_root -type f -mtime +3 -delete
    """
}

def gradle_artifacts() {
  sh """
      #!/bin/bash -e
      ## global variables
      web_root=/opt/build-java/$profile/$project
      target=build/libs
      jar=\$(cd \$target && if [ -f *.war ]; then ls *.war | head -n 1; else ls *.jar | head -n 1; fi; )

      ## init
      [ -d "\$web_root" ] || mkdir -p \$web_root

      ## copy & symlik to jar
      mv -f \$target/\$jar \$web_root
      if [ \$? -eq 0 ]
      then
        cd \$web_root
        ln -sf \$jar latest-build
        echo \$(md5sum latest-build) > latest-build.md5
      fi

      ##delete
      #find \$web_root -type f -mtime +3 -delete
    """
}

def gradle_multi_artifacts() {
  def output = projectConfig.output
  sh """
      #!/bin/bash -e
      ## global variables
      web_root=/opt/build-java/$profile/$project
      target=$output/build/libs
      jar=\$(cd \$target && if [ -f *.war ]; then ls *.war | head -n 1; else ls *.jar | head -n 1; fi; )

      ## init
      [ -d "\$web_root" ] || mkdir -p \$web_root

      ## copy & symlik to jar
      mv -f \$target/\$jar \$web_root
      if [ \$? -eq 0 ]
      then
        cd \$web_root
        ln -sf \$jar latest-build
        echo \$(md5sum latest-build) > latest-build.md5
      fi

      ##delete
      #find \$web_root -type f -mtime +3 -delete
    """
}

def npm_artifacts() {
  sh """
            #!/bin/bash -e
            ## global variables
            build_hist_dir=/opt/build-static/${profile}/${project}

            ## init
            [ -d "\$build_hist_dir" ] || mkdir -p \$build_hist_dir

            ## copy to build hist dir
            rsync -a --delete --exclude=.git* . \$build_hist_dir

            mkdir -p \$build_hist_dir/run
            echo "disable" | tee \$build_hist_dir/run/lbStatusCheck.txt
            """
}

return this;
