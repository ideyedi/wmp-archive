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
@ApiModel("메일 정보")
public class MailInfo{

    @ApiModelProperty(value = "템플릿 이름", required = true, position = 1)
    private String templateCode;

    @ApiModelProperty(value = "보낼 메일 주소", required = true, position = 2)
    private String email;

    @ApiModelProperty(value = "메일 받는 사람 이름", position = 3)
    private String name;

    @ApiModelProperty(value = "메일 받는 사람 회원 id(mid)", position = 4)
    private String mid;

    @ApiModelProperty(value = "문자발송후 정산시 어느 서비스에서 전달되었는지 파악을 위한 내용 ex) escrow-api", required = true, position = 5)
    private String service;

    @ApiModelProperty(value = "각 템플릿 별로 HTML영역에 $_TAG1_$ ~ $_TAG30_$ 까지 지정되어 이를 대체 할 값을 배열에 등록 ex)\"tags\":[\"신청일자\", \"회원정보수정\", \"[A]위메프 쇼핑하러 가기 버튼\"]", position = 6)
    private List<String> tags;
}
