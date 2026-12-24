package com.wemakeprice.escrow.common.dto.order.complete;

import io.swagger.annotations.ApiModelProperty;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderCompleteGiftInfo {

    @ApiModelProperty(value = "선물하기 No", required = true,  position = 1)
    private String giftNo;

    @ApiModelProperty(value = "선물하기 공유용 key", required = true,  position = 2)
    private String shareKey;

    @ApiModelProperty(value = "선물하기 채널 타입(SMS/SNS)", required = true,  position = 3)
    private String giftChannelType;

    @ApiModelProperty(value = "받는 사람 이름", required = true,  position = 4)
    private String receiverNm;

    @ApiModelProperty(value = "선물하기 유효기간", required = true,  position = 5)
    private LocalDate giftExpireDate;
}
