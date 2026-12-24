### Process
```
1. Version별 Jennifer Agent 배포
2. HostName 기반의 설정 파일 생성
3. pillar에 정의된 항목에 대해 설정 파일 적용
4. grains 내 jennifer:agent:id 값을 확인 후 존재 시 Jennifer Agent Instance ID로 사용
5. grains 가 없을 경우 update_grains.sls 를 수행하여 grains Update 진행
```

## Jennifer Agent Install
### Pillar (add in XXX.sls file)
```
third_party:
    jennifer:
        host:
        port:
     version:
```
### Example
```
[in prod.sls] file

third_party:
    jennifer:
        host: 1.1.1.1
        port: 1234
     version: 5.4.0 (option, default: 5.4.0)
```
```
salt -E 'api\d{3}b.fdeal.nd' state.apply tomcat.war.jennifer pillar='{ project: nd-test-api }'
```

## Grains Update
### Grains
```
jennifer:
  agent:
    id: xxxxx ( Tomcat 기동시 Jennifer Server 에서 순차로 부여된 ID를 이용하여 갱신함
```
### Example
```
+ Execute
salt -E 'api\d{3}b.fdeal.nd' state.apply tomcat.war.jennifer.update_grains
```
```
+ check
salt -C 'E@api\d{3}b.fdeal.nd and G@jennifer:agent' grains.item jennifer:agent:id
```
