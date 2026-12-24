package com.wemakeprice.escrow.common.dto.notification;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("문자메일 결과정보")
public class ResponseMessageMail{

    @ApiModelProperty(value = "정상 응답결과")
    private String data;

    @ApiModelProperty(value = "Http status 상태코드")
    private String status;

    @ApiModelProperty(value = "각 서비스별로 정의한 오류코드 (별도존재하지않으면 W3C 정의된 Http Status 코드 사용")
    private String code;

    @ApiModelProperty(value = "오류 제목")
    private String title;

    @ApiModelProperty(value = "상세 오류 내용")
    private String detail;

    @ApiModelProperty(value = "발송 Restful API Path Parametas")
    private String source;

    @ApiModelProperty(value = "서비스 메타 정보")
    private String meta;

    @ApiModelProperty(value = "API 요청시 유일한식별자로 생성되는 UUID 형태이며 결과조회시 필수값 해당 내용을 저장해야 결과 추적이 가능함.")
    private String responseId;

    @ApiModelProperty(value = "발송 Restful API Path Parameter")
    private String pointer;
}
