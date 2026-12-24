#!/bin/bash -e
## global variables
web_root=/opt/build-static/$profile/$project/jar
target=build/libs
version=$(cat build.gradle | grep  "version " | awk -F\' '{print $2}')
jar=$output-$version.jar

## init
[ -d "$web_root" ] || mkdir -p $web_root

## copy & symlink to jar
cp -f $target/$jar $web_root
echo "cp -f $target/$jar $web_root"

if [ $? -eq 0 ]
then
  cd $web_root
  mv $jar $output.jar
#  tar -cf $project.tar $output.jar --remove-files
#  ln -sf $project.tar latest-build
#  echo $(md5sum latest-build) > latest-build.md5
fi

## delete
find $web_root -type f -mtime +3 -delete
