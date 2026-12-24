package com.wemakeprice.escrow.common.dto.chatBot;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ChatBotShip {

    @ApiModelProperty(value = "배송비 정책 번호 (배송비즉시할인 적용시 : 배송정책번호_할인번호(132_58) ", required = true, position = 1)
    private String shipPolicyNo;
    @ApiModelProperty(value = "배송유형 (상품별 : PRD, 묶음배송 : BND)", required = true, position = 2)
    private String bundleKind;
    @ApiModelProperty(value = "배송종류 (COND:조건부, FIXED:유료, FREE:무료)", required = true, position = 3)
    private String shipType;
    @ApiModelProperty(value = "무료조건비 - 할인적용", required = true, position = 4)
    private long freeCondition;
    @ApiModelProperty(value = "배송비 - 할인적용", required = true, position = 5)
    private long shipFee;
    @ApiModelProperty(value = "배송종류 - 할인미적용 (COND:조건부, FIXED:유료, FREE:무료)", position = 6)
    private String originShipType;
    @ApiModelProperty(value = "무료조건비 - 할인미적용", required = true, position = 7)
    private int originFreeCondition;
    @ApiModelProperty(value = "배송비 - 할인미적용", required = true, position = 8)
    private long originShipFee;
    @ApiModelProperty(value = "차등설정 (Y/N)", required = true, position = 9)
    private String diffYn;
    @ApiModelProperty(value = "차등개수", required = true, position = 10)
    private int diffCount;
    @ApiModelProperty(value = "선결제여부 (Y/N)", required = true, position = 11)
    private String prepaymentYn;
    @ApiModelProperty(value = "차등부과 배송비", required = true, position = 12)
    private long diffShipFee;

}
