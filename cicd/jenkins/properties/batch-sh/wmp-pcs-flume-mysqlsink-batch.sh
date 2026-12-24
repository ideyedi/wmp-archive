#!/bin/bash -e
web_root=/opt/build-static/$profile/$project
target=build/libs
output=$(find $target/ -name "*.jar" | awk -F/ '{print $NF}')

[ -d "$web_root" ] || mkdir -p $web_root
rm -rf $web_root/*
cp -f $target/$output $web_root
