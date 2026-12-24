#!/bin/bash -e
web_root=/opt/build-static/$profile/$project

[ -d "$web_root" ] || mkdir -p $web_root
rm -rf $web_root/*
cp -f $output $web_root
