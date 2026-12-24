#!/bin/bash -e
## global variables
web_root=/opt/build-static/$profile/$project/jar
target=build/libs
jar=$(find $target -name "*.jar" | awk -F/ '{print $NF}')

## init
[ -d "$web_root" ] || mkdir -p $web_root

## copy & symlink to jar
rm -f $web_root/*
cp -f $target/$jar $web_root/$project.jar
echo "cp -f $target/$jar $web_root/$project.jar"

## delete
find $web_root -type f -mtime +3 -delete
