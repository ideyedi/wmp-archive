package com.wemakeprice.escrow.common.dto.order.manage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 주문배치관리
 */

@Data
public class OrderBatchManage {

    @ApiModelProperty(notes = "배치번호 seq", position = 1)
    long batchNo;

    @ApiModelProperty(notes = "배치타입", position = 2)
    String batchType;

    @ApiModelProperty(notes = "배치명", position = 3)
    String batchNm;

    @ApiModelProperty(notes = "배치주기(스케줄러에 등록된 주기설정 정보)", position = 4)
    String batchTerm;

    @ApiModelProperty(notes = "설명", position = 5)
    String description;

    @ApiModelProperty(notes = "사용여부", position = 6)
    String useYn;

    @ApiModelProperty(notes = "메타필드1", position = 7)
    String metaField1;

    @ApiModelProperty(notes = "메타필드2", position = 8)
    String metaField2;

    @ApiModelProperty(notes = "메타필드3", position = 9)
    String metaField3;

    @ApiModelProperty(notes = "메타필드4", position = 10)
    String metaField4;

    @ApiModelProperty(notes = "메타필드5", position = 11)
    String metaField5;

    @ApiModelProperty(notes = "등록자아이디", position = 12)
    String regId;

    @ApiModelProperty(notes = "등록자명", position = 13)
    String regNm;

    @ApiModelProperty(notes = "등록일시", position = 14)
    String regDt;

    @ApiModelProperty(notes = "수정자아이디", position = 15)
    String chgId;

    @ApiModelProperty(notes = "수정자명", position = 16)
    String chgNm;

    @ApiModelProperty(notes = "수정일시", position = 17)
    String chgDt;
}
