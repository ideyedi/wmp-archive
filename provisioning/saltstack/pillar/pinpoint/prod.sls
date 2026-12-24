pinpoint:
    ver:  pinpoint-agent-2.2.2
    bootstrap: pinpoint-bootstrap-2.2.2
    collector:
        ip: internal.example.com
    profiler:
        sampling:
            rate: 10
    log4j:
        logger:
            level: ERROR
    transactioninfo:
        logging: "true"
