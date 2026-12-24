package com.wemakeprice.escrow.common.dto.chatBot;

import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "챗봇-장바구니")
public class ChatBotCart extends BaseModel {

    @ApiModelProperty(notes = "상품번호", required = true)
    private long prodNo;
    @ApiModelProperty(notes = "옵션번호", required = true)
    private long optNo;
    @ApiModelProperty(notes = "상품텍스트옵션1타이틀", required = true)
    private String prodTopt1Title;
    @ApiModelProperty(notes = "상품텍스트옵션2타이틀", required = true)
    private String prodTopt2Title;
    @ApiModelProperty(notes = "옵션1타이틀", required = true)
    private String topt1Title;
    @ApiModelProperty(notes = "옵션2타이틀", required = true)
    private String topt2Title;
    @ApiModelProperty(notes = "옵션1텍스트", required = true)
    private String topt1Val;
    @ApiModelProperty(notes = "옵션2텍스트", required = true)
    private String topt2Val;
    @ApiModelProperty(notes = "수량", required = true)
    private int qty;
    @ApiModelProperty(notes = "배송정책번호", required = true)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "상품판매상태(A:판매중,S:품절/판매중지,F:판매종료)", required = true)
    private String saleStatus;
    @ApiModelProperty(notes = "옵션여부(Y/N)", required = true)
    private String optYn;
    @ApiModelProperty(notes = "텍스트형옵션여부(Y/N)", required = true)
    private String txtOptYn;
    @ApiModelProperty(notes = "전시상품명", required = true, position = 1)
    private String prodNm;
    @ApiModelProperty(notes = "파트너몰명")
    private String mallNm;
    @ApiModelProperty(notes = "판매업체명")
    private String businessNm;
    @ApiModelProperty(notes = "판매업체ID")
    private String partnerId;
    @ApiModelProperty(value = "상품유형 (N:새상품, U:중고, R:리퍼, B:반품(리세일), O:주문제작, E:E티켓, L:지역상품)", position = 54)
    private String prodType;
    @ApiModelProperty(value = "상품기준 상품판매가", required = true, position = 2)
    private long prodSalePrice;
    @ApiModelProperty(value = "상품판매수량 SUM(옵션별수량)", required = true, position = 2)
    private long salePriceQty;
    @ApiModelProperty(value = "썸네일이미지URL", required = true, position = 2)
    private String imgUrl;
    @ApiModelProperty(value = "19금 제한여부 (Y:제한사용, N:제한미사용)", required = true, position = 1)
    private String adultLimitYn;
    @ApiModelProperty(notes = "챗봇-장바구니추가정보", required = true)
    private List<ChatBotCartOption> chatBotCartOptionList = new ArrayList<>();
    @ApiModelProperty(notes = "챗봇-배송정책", required = true)
    private ChatBotShip ChatBotShip;
}
