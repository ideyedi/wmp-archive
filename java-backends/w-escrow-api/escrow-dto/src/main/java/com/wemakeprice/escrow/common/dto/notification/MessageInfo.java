package com.wemakeprice.escrow.common.dto.notification;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
@ApiModel("메시지(SMS, LMS) 정보")
public class MessageInfo {

    @ApiModelProperty(value = "받는사람('-'하이픈 없이 숫자만 입력)", required = true, position = 1)
    private String callTo;

    @ApiModelProperty(value = "템플릿 Key 정보 : 기획과 개발쪽에서 정책적으로 정의된 템플릿 키정보 ex) APPDOWN_MESSAGE_SMS", required = true, position = 2)
    private String templateCode;

    @ApiModelProperty(value = "템플릿에 정의된 파라메타 정보이며 배열형태로 등록됨(등록한 배열에 순서대로 템플릿에 매핑됨)", required = true, position = 3)
    private List<String> templateArg;

    @ApiModelProperty(value = "문자발송후 정산시 어느 서비스에서 전달되었는지 파악을 위한 내용 ex) escrow-api", required = true, position = 4)
    private String service;

    @ApiModelProperty(value = "옵션 이며 미등록시 즉시발송으로 값 세팅 ex)즉시 :NOW, 예약 :RES", position = 5)
    private String sendFormat;

    @ApiModelProperty(value = "예약 발송시 입력하는 시간, 현재시간보다 이전시간을 입력 하시게되면 정상 동작하지않습니다. 날짜 포맷형식(yyyy-MM-dd HH:mm:ss) ex)2018-01-31 11:23:25", position = 6)
    private String reservationTime;

    @ApiModelProperty(value = "회원번호", position = 7)
    private Long mid;

    @ApiModelProperty(value = "채널구분(E :에스크로 기획팀) : 에스크로 푸시 E로 고정", position = 8)
    private String channel;

    @ApiModelProperty(value = "푸시구분값 (1: 정보성, 2: 광고성) : 에스크로 푸시 \"1\"로 고정\n", position = 9)
    private Integer pushMode;

    @ApiModelProperty(value = "키 속성 파라미터 (구매번호 등) 템플릿 별로 키 속성 인자가 필요할 경우 사용. ex)DELIVERY_MESSAGE_00015_ALT 템플릿의 경우 구매번호 필요.", position = 10)
    private String reference;

    @ApiModelProperty(value = "앱 이름 ex) WMP, WFresh", position = 11)
    private String appName;
}
