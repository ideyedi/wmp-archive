#!/bin/bash -e
## global variables
web_root=/opt/build-static/$profile/$project
target=indexer-search/indexer_manager
jar=$(find $target/target -name "*.jar" ! -name "original*" | awk -F/ '{print $NF}')
yml=indexermanager-$profile.yml

## init
[ -d "$web_root/jar" ] || mkdir -p $web_root/jar
[ -d "$web_root/conf" ] || mkdir -p $web_root/conf

## copy & symlink to jar
cp -f $target/target/$jar $web_root/jar/$output.jar
echo "cp -f $target/target/$jar $web_root/jar/$output.jar"
cp -f $target/conf/$yml $web_root/conf
echo "cp -f $target/conf/$yml $web_root/conf"


## delete
find $web_root -type f -mtime +3 -delete
