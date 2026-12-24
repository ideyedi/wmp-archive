package com.wemakeprice.escrow.common.dto.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 주문 회원 확장 정보
 */
@Data
public class OrderMemberExtInfo {
    @ApiModelProperty(notes = "회원번호", required = true)
    private long mid;
    @ApiModelProperty(notes = "회원의 최근 배송 메세지 코드를 저장하는 필드입니다.")
    private String metaField1;
    @ApiModelProperty(notes = "회원의 최근 배송 메세지를 저장하는 필드입니다.")
    private String metaField2;
    @ApiModelProperty(notes = "회원의 최근 새벽배송 출입방법코드를 저장하는 필드입니다.")
    private String metaField3;
    @ApiModelProperty(notes = "메타필드4")
    private String metaField4;
    @ApiModelProperty(notes = "메타필드5")
    private String metaField5;
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDt;
    @ApiModelProperty(notes = "수정일시", required = true)
    private String chgDt;
}
