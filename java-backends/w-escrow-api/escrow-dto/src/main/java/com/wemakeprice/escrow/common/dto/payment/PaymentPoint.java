package com.wemakeprice.escrow.common.dto.payment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 4. 21..
 */
@Data
public class PaymentPoint {
    @ApiModelProperty(notes = "결제번호", required = true)
    long paymentNo;

    @ApiModelProperty(notes = "결제 포인트 번호", required = true)
    long paymentPointNo;

    @ApiModelProperty(notes = "포인트 이력", required = true)
    long pointHistoryNo;


}
