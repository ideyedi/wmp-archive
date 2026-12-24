package com.wemakeprice.escrow.common.dto.chatBot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wemakeprice.escrow.common.dto.BaseModel;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "챗봇-장바구니배송비정책번호")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatBotCartShipPolicyNo extends BaseModel {

    @ApiModelProperty(notes = "배송비정책번호", required = true, position = 1)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "묶음배송,상품배송에 대한 상품금액", required = true, position = 2)
    private long shipSalePrice;
    @ApiModelProperty(value = "무료조건비", required = true, position = 3)
    private long freeCondition;
    @ApiModelProperty(notes="챗봇-장바구니", required = true, position = 4)
    private List<ChatBotCart> chatBotCartList;
    @ApiModelProperty(value = "배송비대상 상품정보(일반상품:상품번호,묶음상품:상품번호_상품번호 방식)", required = true, position = 5)
    private String shipProdNo;
    @ApiModelProperty(notes="상품금액(묶음배송)별 조건부배송금액 만족여부", position = 6)
    public boolean prodFreeCondition = false;
    @ApiModelProperty(value = "선결제여부 (Y/N)", required = true, position = 7)
    private String prepaymentYn;

}
