base:
  '.+\.categorysearch\.nd\.wemakeprice\.org':
    - match: pcre
    - etc.security.access-conf.elks-for-listing-team

  'web01c.prod.wcloud.internal.example.org':
    - match: pcre
    - etc.security.access-conf.elks-for-listing-team

  'web\d\d\.ids\.wmp\.wemakeprice\.org':
    - match: pcre
    - access.wmporg_salesepdev-pt

  'db-bk01.sys.internal.example.org':
    - etc.security.access-conf.hr-db

  '.+\.apm\.internal.example.org':
    - match: pcre
    - etc.security.access-conf.hadoop
