#!/bin/bash -e
## global variables
timestamp=$(date +%Y%m%d%H%M)
web_root=/opt/build-static/$profile/$project
target=indexer-search/indexer_manager
version=$(cat indexer-search/indexer_manager/target/maven-archiver/pom.properties\
         | grep 'version' | awk -F\= '{print $2}')
jar=$output-$version
yml=indexermanager-$profile.yml
run=run-$profile.sh
count=$(ls $web_root/jar -1 | wc -l)
BASE_JAR="$jar-"

## init
[ -d "$web_root/jar" ] || mkdir -p $web_root/jar
[ -d "$web_root/conf" ] || mkdir -p $web_root/conf
[ -d "$web_root/script" ] || mkdir -p $web_root/script

##delete
#rm -rf $web_root/conf/* $web_root/jar/* $web_root/script/*
while [ $count -gt 3 ]
do
#   echo "file counts .."
   old_file=""
   le_num=""
   files=$(ls $web_root/jar -1)
   for file in ${files[@]}; do
       part_name=${file#"$BASE_JAR"}
       number=${part_name%".jar"}
       if [[ -z "$le_num" ]] || [[ "$number" -le "$le_num" ]]; then
          le_num=$number
          old_file=$web_root/jar/$file
       fi
   done
      echo "rm $old_file"
      rm $old_file
      count=$(ls $web_root/jar -1 | wc -l)
done

## copy & symlink to jar
cp -f $target/target/$jar.jar $web_root/jar
echo "cp -f $target/target/$jar.jar $web_root/jar"
cp -f $target/conf/$yml $web_root/conf
echo "cp -f $target/conf/$yml $web_root/conf"
cp -f $target/script/$run $web_root/script
echo "cp -f $target/script/$run $web_root/script"

##chomod +x
chmod +x $web_root/script/$run

##rename to jar
mv $web_root/jar/$jar.jar $web_root/jar/$jar-$timestamp.jar
echo "mv $web_root/jar/$jar.jar $web_root/jar/$jar-$timestamp.jar"
