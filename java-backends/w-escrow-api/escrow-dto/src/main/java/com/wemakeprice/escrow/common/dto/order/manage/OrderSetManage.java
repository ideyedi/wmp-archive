package com.wemakeprice.escrow.common.dto.order.manage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * 주문설정 관리정보
 */

@Data
public class OrderSetManage {

    @ApiModelProperty(notes = "관리번호 Seq", position = 1)
    long mngNo;

    @ApiModelProperty(notes = "설정코드", position = 2)
    String setCd;

    @ApiModelProperty(notes = "설정명", position = 3)
    String setNm;

    @ApiModelProperty(notes = "설정값", position = 4)
    String setVal;

    @ApiModelProperty(notes = "설명", position = 5)
    String description;

    @ApiModelProperty(notes = "사용여부", position = 6)
    String useYn;

    @ApiModelProperty(notes = "등록자아이디", position = 7)
    String regId;

    @ApiModelProperty(notes = "등록자명", position = 8)
    String regNm;

    @ApiModelProperty(notes = "등록일시", position = 9)
    String regDt;

    @ApiModelProperty(notes = "수정자아이디", position = 10)
    String chgId;

    @ApiModelProperty(notes = "수정자명", position = 11)
    String chgNm;

    @ApiModelProperty(notes = "수정일시", position = 12)
    String chgDt;
}
