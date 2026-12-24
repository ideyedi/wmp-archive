#!/bin/bash -e
web_root=/opt/build-static/$profile/$project
PATH=/usr/local/node8/bin:$PATH

[ -d "$web_root" ] || mkdir -p $web_root
npm install
echo "npm install"

if [ "$profile" == "dev" ]; then
  npm run build:dev 2>&1 | tee -i log
  echo "npm run build:dev 2>&1 | tee -i log"
elif [ "$profile" == "qa" ]; then
  npm run build:qa 2>&1 | tee -i log
  echo "npm run build:qa 2>&1 | tee -i log"
else
  npm run build 2>&1 | tee -i log
  echo "npm run build 2>&1 | tee -i log"
fi



if grep "Error" log; then
exit 1
fi
if grep "npm ERR" log; then
exit 1
fi

## copy file
rm -rf $web_root/dist
cp -rf dist $web_root/
echo "cp -rf dist $web_root/"
