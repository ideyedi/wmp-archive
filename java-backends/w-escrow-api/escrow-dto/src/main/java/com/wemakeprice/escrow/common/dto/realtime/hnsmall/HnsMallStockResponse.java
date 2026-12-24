package com.wemakeprice.escrow.common.dto.realtime.hnsmall;

import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Setter
@Getter
public class HnsMallStockResponse {

    @ApiModelProperty(name = "정상 응답")
    private HnsMallStockData data;
    @ApiModelProperty(name = "에러 응답")
    private List<HnsMallStockError> errors;


    @ToString
    @Setter
    @Getter
    public static class HnsMallStockData {

        @ApiModelProperty(name = "업체 ID", required = true)
        private String partnerId;
        @ApiModelProperty(name = "전체상품 주문가능여부", required = true)
        private String orderYn;
    }

    @ToString
    @Setter
    @Getter
    public static class HnsMallStockError {

        @ApiModelProperty(name = "HTTP Status Code", required = true)
        private String status;
        @ApiModelProperty(name = "오류 Title", required = true)
        private String title;
        @ApiModelProperty(name = "오류 내용", required = true)
        private String detail;
    }
}
