#!/bin/sh -e

export JAVA_HOME=/usr/lib/jvm/java-8-oracle
export CATALINA_HOME=/usr/local/tomcat
export PATH=$PATH:$JAVA_HOME/bin:$CATALINA_HOME/bin

if [ ! -d $JAVA_HOME ]; then
	    mkdir -p $JAVA_HOME
    fi
    tar xfz /deployTemp/installations/jdk-8u201-linux-x64.tar.gz -C $JAVA_HOME --strip-components=1 1>/dev/null

    ln -s $JAVA_HOME/bin/java /usr/bin/java
    rm /deployTemp/installations/jdk-8u201-linux-x64.tar.gz


