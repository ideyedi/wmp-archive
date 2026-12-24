projects:
  ## This is the KEY to get this pillar data from state argument
  airflow-ods-batch:
    user: daemon
    group: daemon
    source_dir: /opt/airflow/dags/
    document_root: /opt/airflow/dags/
    deploy_dir: /opt/air-flow-deploy/
    deploy_tar: airflow-ods-batch.tar
