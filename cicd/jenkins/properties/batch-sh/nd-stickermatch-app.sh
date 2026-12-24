#!/bin/bash -e
## global variables
web_root=/opt/build-java/$profile/$project
target=build/libs
jar=$(cd $target && if [ -f *.war ]; then ls *.war | head -n 1; else ls *.jar | head -n 1; fi;)

## init
[ -d "$web_root" ] || mkdir -p $web_root

## copy & symlink to jar
cp -f $target/$jar $web_root/$project.jar
echo "cp -f $target/$jar $web_root/$project.jar"

if [ $? -eq 0 ]
then
  cd $web_root
  ln -sf $project.jar latest-build
  echo $(md5sum latest-build) > latest-build.md5
fi

## delete
find $web_root -type f -mtime +30 -delete
