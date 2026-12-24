#!/bin/bash

SCP_DIR=/opt/wmp-tcryptokey-api/scp
export LD_LIBRARY_PATH=$LD_LIBRARY_PATH:${SCP_DIR}
java -Djava.libarary.path=${SCP_DIR} -classpath .:scpdb.jar ScpDbSampleCode_TotalExport


