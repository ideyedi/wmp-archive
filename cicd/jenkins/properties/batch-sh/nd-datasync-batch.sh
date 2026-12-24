#!/bin/bash
## global variables
web_root=/opt/build-java/$profile/$project
target=build/libs
jar=$output.jar

## init
[ -d "$web_root" ] || mkdir -p $web_root

## copy & symlink to jar
cp -f $target/$jar $web_root
echo "cp -f $target/$jar $web_root"

if [ $? -eq 0 ]
then
  cd $web_root
  ln -sf $jar latest-build
  echo $(md5sum latest-build) > latest-build.md5
fi

## delete
find $web_root -type f -mtime +30 -delete
