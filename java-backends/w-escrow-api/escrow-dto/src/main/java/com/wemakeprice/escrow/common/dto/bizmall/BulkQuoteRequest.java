package com.wemakeprice.escrow.common.dto.bizmall;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BulkQuoteRequest {
    @ApiModelProperty(hidden = true)
    private long mid;
    private List<Long> cartSeq; // 장바구니순번목록
}
