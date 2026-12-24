#!/bin/bash -e
web_root=/opt/build-static/$profile/$project
PATH=/usr/local/node8/bin:$PATH

[ -d "$web_root" ] || mkdir -p $web_root
rm -rf $web_root/*

echo "CSS_VER=$CSS_VER"

npm install cross-env
echo "npm install cross-env"
CSS_VER=$CSS_VER npm run build:$profile
echo "CSS_VER=$CSS_VER npm run build:$profile"

## copy file
cp -rf dist/* $web_root
echo "cp -rf dist/* $web_root"

mkdir -p /$web_root/run
echo "enable" | tee /$web_root/run/lbStatusCheck.txt
