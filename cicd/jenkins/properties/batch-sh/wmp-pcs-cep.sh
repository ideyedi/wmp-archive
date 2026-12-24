#!/bin/bash -e
web_root=/opt/build-static/$profile/$project
target=build/libs

[ -d "$web_root" ] || mkdir -p $web_root
rm -rf $web_root/*
cp -f -r $target/* $web_root
