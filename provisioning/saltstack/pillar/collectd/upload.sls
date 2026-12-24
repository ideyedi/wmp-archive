collectd:
  typesdb: /usr/share/collectd/types.db
  network:
    - server: influx.internal.example.com
      port: 25826
    - server: data-store01.internal.example.org
      port: 25826
    - server: data-store02.internal.example.org
      port: 25826
  logfile: /var/log/collectd
  df:
    Device: '"/dev/vda1"'
    FSType: '"ext4"'
    ReportInodes: true
