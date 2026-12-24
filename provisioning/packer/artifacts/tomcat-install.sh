#!/bin/bash -e

export JAVA_HOME=/usr/lib/jvm/java-8-oracle
export CATALINA_HOME=/usr/local/tomcat
TOMCAT_FILE=apache-tomcat-8.5.55.tar.gz
TOMCAT_HOME=/usr/local/tomcat
COMMONS_DAEMON=$TOMCAT_HOME/bin/commons-daemon
TOMCAT_NATIVE=$TOMCAT_HOME/bin/tomcat-native

if [ ! -d $TOMCAT_HOME ]; then
    mkdir -p $TOMCAT_HOME/bin/setenv.d
    mkdir -p $TOMCAT_HOME/run
fi
echo "tomcat installation start" 

#commons-daemon insatll
echo "COMMONS DAEMON INSTALL.."
tar xzf /deployTemp/installations/$TOMCAT_FILE -C $TOMCAT_HOME --strip-components=1 1> /dev/null
mkdir -p $COMMONS_DAEMON
tar xfz $TOMCAT_HOME/bin/commons-daemon-native.tar.gz -C $COMMONS_DAEMON --strip-components=1 1> /dev/null
cd $COMMONS_DAEMON/unix
support/buildconf.sh 1> /dev/null
./configure --with-java=$JAVA_HOME 1> /dev/null
make 1> /dev/null
cp $COMMONS_DAEMON/unix/jsvc $TOMCAT_HOME/bin/

#tomcat-native install
echo "TOMCAT NATIVE INSTALL.."
mkdir -p $TOMCAT_NATIVE

tar xfz $TOMCAT_HOME/bin/tomcat-native.tar.gz -C $TOMCAT_NATIVE --strip-components=1 1> /dev/null
  
cd $TOMCAT_NATIVE/native

./configure --with-java-home=$JAVA_HOME 1> /dev/null

make 1> /dev/null
make install 1> /dev/null

rm -rf $CATALINA_HOME/webapps/*
mv /deployTemp/installations/pinpoint.sh $CATALINA_HOME/bin/setenv.d/
mv /deployTemp/installations/setenv.sh $CATALINA_HOME/bin/
mv /deployTemp/installations/server.xml $CATALINA_HOME/conf/
mv /deployTemp/installations/pinpoint-agent-2.0.4 $CATALINA_HOME/lib/
chown -Rf tomcat:tomcat $CATALINA_HOME
  
mv /deployTemp/installations/sample-api.service /etc/systemd/system/sample-api.service
systemctl enable sample-api.service

rm -rf /deployTemp
