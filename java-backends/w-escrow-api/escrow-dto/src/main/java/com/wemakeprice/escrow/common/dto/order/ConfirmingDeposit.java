package com.wemakeprice.escrow.common.dto.order;


import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

@Getter
@Setter
public class ConfirmingDeposit {

    @ApiModelProperty(notes = "주문번호", required = true)
    private long orderNo;

    @ApiModelProperty(notes = "주문일시", required = true)
    private String orderDt;

    @ApiModelProperty(notes = "구매자아이디", required = true)
    private String mId;

    @ApiModelProperty(notes = "구매자명", required = true)
    private String buyerNm;

    @ApiModelProperty(notes = "무통장 입금기한", required = true)
    private String vbankExpireDt;

    @ApiModelProperty(notes = "상품 번호", required = true)
    private long prodNo;

    @ApiModelProperty(notes = "상품명", required = true)
    private String prodNm;

    @ApiModelProperty(notes = "옵션명")
    private String optNm;

    public String getOptNm() {
        StringBuilder optNmBuilder = new StringBuilder();
        if (StringUtils.isNotBlank(sopt1Val)) {
            optNmBuilder.append(sopt1Val);
        }
        if (StringUtils.isNotEmpty(sopt2Val)) {
            optNmBuilder.append(" | ").append(sopt2Val);
        }
        if (StringUtils.isNotEmpty(topt1Title)) {
            if (StringUtils.isNotEmpty(optNmBuilder.toString())) {
                optNmBuilder.append(", ");
            }
            optNmBuilder.append(topt1Title).append(":").append(topt1Val);
        }
        if (StringUtils.isNotEmpty(topt2Title)) {
            optNmBuilder.append(" | ").append(topt2Title).append(":").append(topt2Val);
        }
        return optNmBuilder.toString();
    }

    @ApiModelProperty(notes = "선택 옵션값1")
    private String sopt1Val;

    @ApiModelProperty(notes = "선택 옵션값2")
    private String sopt2Val;

    @ApiModelProperty(notes = "텍스트 옵션 타이틀1")
    private String topt1Title;

    @ApiModelProperty(notes = "텍스트 옵션 타이틀2")
    private String topt2Title;

    @ApiModelProperty(notes = "텍스트 옵션값1")
    private String topt1Val;

    @ApiModelProperty(notes = "텍스트 옵션값2")
    private String topt2Val;

    @ApiModelProperty(notes = "옵션번호")
    private long optNo;

    @ApiModelProperty(notes = "옵션 수량", required = true)
    private int optQty;

    @ApiModelProperty(notes = "옵션 금액", required = true)
    private long optPrice;
}
