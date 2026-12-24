pinpoint:
    ver:  pinpoint-agent-2.2.2
    bootstrap: pinpoint-bootstrap-2.2.2
    collector:
        ip: pinpoint-collector.wemake-dev.com
    profiler:
        sampling:
            rate: 1
    log4j:
        logger:
            level: INFO
    transactioninfo:
        logging: "true"
