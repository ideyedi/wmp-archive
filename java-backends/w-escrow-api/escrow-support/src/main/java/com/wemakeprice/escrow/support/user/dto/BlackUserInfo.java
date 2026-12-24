package com.wemakeprice.escrow.support.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BlackUserInfo {
    @ApiModelProperty(value = "권한정지범위 1:댓글, 2:구매 3:포인트 4:블랙컨슈머")
    private Integer blackUserType;
    @ApiModelProperty(value = "권한정지시작일자")
    private String startDate;
    @ApiModelProperty(value = "권한정지종료일자")
    private String endDate;
}
