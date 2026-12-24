package com.wemakeprice.escrow.common.dto.prod;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Alias("Order.Ticket")
@ApiModel("Order > 티켓정보")
public class Ticket {
    @ApiModelProperty(value = "연동 유형 (INTERNAL:내부티켓, PARTNER:외부티켓, EXTERNAL:외부연동티켓, DIRECT:직접연동)", required = true, position = 1)
    private String linkType;
    @ApiModelProperty(value = "유효기간 (기간: PERIOD, 구매일로부터: DATE)", required = true, position = 2)
    private String validPeriod;
    @ApiModelProperty(value = "티켓 구매일로부터 기간 설정", required = true, position = 3)
    private Integer validDay;
    @ApiModelProperty(value = "유효기간 시작일", required = true, position = 4)
    private String validStartDt;
    @ApiModelProperty(value = "유효기간 종료일", required = true, position = 5)
    private String validEndDt;
}
