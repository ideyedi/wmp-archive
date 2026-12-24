package com.wemakeprice.escrow.common.dto.prod;

import com.wemakeprice.escrow.common.util.DateTimeUtils;
import io.swagger.annotations.ApiModelProperty;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@Getter
@Setter
public class Gift {

    @ApiModelProperty(value = "선물하기 번호", required = true, position = 1)
    private long giftNo;

    @ApiModelProperty(value = "구매번호", required = true, position = 2)
    private long purchaseNo;

    @ApiModelProperty(value = "선물하기 공유 Key", required = true, position = 3)
    private String shareKey;

    @ApiModelProperty(value = "선물하기 상태(G1 : 선물 받기 대기, G2 : 선물 받기 완료, G3 : 선물 받기 실패, G8 : 선물 거절, G9 : 선물 받기 유효 기간 만료)", required = true, position = 4)
    private String giftStatus;

    @ApiModelProperty(value = "선물 전송 채널 (SMS/SNS)", required = true, position = 5)
    private String giftChannelType;

    @ApiModelProperty(value = "카드 메시지", position = 6)
    private String cardMessage;

    @ApiModelProperty(value = "카드 템플릿", required = true, position = 7)
    private String cardTemplate;

    @ApiModelProperty(value = "받는 사람", required = true, position = 8)
    private String receiverNm;

    @ApiModelProperty(value = "선물 받기 기한", required = true, position = 9)
    private String receiveLimitDt;

    public LocalDate getReceiveLimitDtAsLocalDate() {
        return DateTimeUtils.parseToLocalDate(this.receiveLimitDt, DateTimeUtils.SHORT_DATE);
    }

    public String getGiftReceivePagePath() {
        return "/share/gift/receiving/" + this.giftNo + "/" + this.shareKey;
    }
}
