package com.wemakeprice.escrow.common.dto.order.manage;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 주문배치이력
 */

@Data
public class OrderBatchHistory {

    @ApiModelProperty(notes = "이력번호 seq", position = 1)
    long historyNo;

    @ApiModelProperty(notes = "배치번호 seq", position = 2)
    long batchNo;

    @ApiModelProperty(notes = "배치시작일시", position = 3)
    String batchStartDt;

    @ApiModelProperty(notes = "배치종료일시", position = 4)
    String batchEndDt;

    @ApiModelProperty(notes = "배치진행시간", position = 5)
    String batchTime;

    @ApiModelProperty(notes = "실패건수", position = 6)
    long failCount;

    @ApiModelProperty(notes = "성공건수", position = 7)
    long successCount;

    @ApiModelProperty(notes = "전체건수", position = 8)
    long totalCount;

    @ApiModelProperty(notes = "오류메시지", position = 9)
    String errorMessage;

    @ApiModelProperty(notes = "메타필드1", position = 10)
    String metaField1;

    @ApiModelProperty(notes = "메타필드2", position = 11)
    String metaField2;

    @ApiModelProperty(notes = "메타필드3", position = 12)
    String metaField3;

    @ApiModelProperty(notes = "메타필드4", position = 13)
    String metaField4;

    @ApiModelProperty(notes = "메타필드5", position = 14)
    String metaField5;


    /**
     * admin-web 조회시 사용
     */
    @ApiModelProperty(notes = "조회 From Date", position = 15)
    String searchFromDate;

    @ApiModelProperty(notes = "조회 From Date", position = 16)
    String searchToDate;
}
