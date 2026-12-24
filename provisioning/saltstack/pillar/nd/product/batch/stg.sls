{% set project = slspath.split('/') | join('-') %}
{% set hostname = salt.grains.get('nodename').replace('.internal.example.org','') %}
projects:
  ## This is the KEY to get this pillar data from state argument
  {{ project }}:
    deploy_dir: /opt/deploy
    excute_dir: /opt/{{ project }}
    excute_jar: {{ project }}.jar
    user: daemon
    group: daemon
    pinpoint:
      entrypoint: org.springframework.batch.core.launch.support.SimpleJobLauncher.run
    java:
      home: /usr/lib/jvm/java-8-oracle
      opts:
        - "-Xmx8192m"
        - "-Xms8192m"
        - "-XX:+UseG1GC"
        - "-Dfile.path.lbstatus=/opt/{{ project }}/run/lbStatusCheck.txt"
        - "-Dlogging.path=/opt/{{ project }}/logs"
        - "-XX:+HeapDumpOnOutOfMemoryError"
        - "-XX:-UseAdaptiveSizePolicy"
        - "-XX:HeapDumpPath=/opt/{{ project }}/logs"
        - "-XX:ErrorFile=/opt/{{ project }}/logs/hs_err_pid%p.log" 
        - "-Dnd.hostname={{ hostname }}"
        - "-Dmessage.job.name=stickerLinkProductJob,stickerDisplayStartJob,stickerDisplayEndJob"
        - "-Dstream.job.name=adminInsertSubscribeJob,prodStatusModSubscribeJob,prodInfoModSubscribeJob,partnerProdExcelSubscribeJob,naverProdExcelSubscribeJob,coupangProdExcelSubscribeJob,stickerExcelJob"
