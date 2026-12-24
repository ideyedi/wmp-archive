#!/bin/bash -e
## global variables
web_root=/opt/build-java/$profile/$project
target=payment-batch/build/libs
jar=$output.jar

## init
[ -d "$web_root" ] || mkdir -p $web_root

## copy & symlink to jar
cp -f $target/$jar $web_root
echo "cp -f $target/$jar $web_root"
tar -C $output/src/main/resources -cf $web_root/$project.tar pgconfig
echo "tar -C $output/src/main/resources -cf $web_root/$project.tar pgconfig"

if [ $? -eq 0 ]
then
  cd $web_root
  tar -rf $project.tar $output.jar --remove-files
  ln -sf $project.tar latest-build
  echo $(md5sum latest-build) > latest-build.md5
fi

## delete
find $web_root -type f -mtime +3 -delete
