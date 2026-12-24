package com.wemakeprice.escrow.common.dto.order.production;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.stock.StockBuy;
import com.wemakeprice.escrow.common.dto.stock.StockSell;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.util.List;

/**
 * Created by escrow on 2017. 4. 21..
 */
@Data
public class OrderOpt implements Cloneable {

    @ApiModelProperty(notes = "주문 옵션번호", required = true)
    private long orderOptNo;
    @ApiModelProperty(notes = "주문 번호", required = true)
    private long orderNo;
    @ApiModelProperty(notes = "옵션번호", required = true)
    private long optNo;
    @ApiModelProperty(notes = "선택옵션1 타이틀", required = true)
    private String sopt1Title;
    @ApiModelProperty(notes = "선택옵션1 값", required = true)
    private String sopt1Val;
    @ApiModelProperty(notes = "선택옵션2 타이틀", required = true)
    private String sopt2Title;
    @ApiModelProperty(notes = "선택옵션2 값", required = true)
    private String sopt2Val;

    public String getSopt1Title() {
        return EscrowStringUtils.NVL(sopt1Title);
    }

    public String getSopt1Val() {
        return EscrowStringUtils.NVL(ObjectUtils.isEmpty(sopt1Title) ? "" : sopt1Val);
    }

    public String getSopt2Title() {
        return EscrowStringUtils.NVL(sopt2Title);
    }

    public String getSopt2Val() {
        return EscrowStringUtils.NVL(ObjectUtils.isEmpty(sopt2Title) ? "" : sopt2Val);
    }

    public void setSopt2TitleForDb(OptionSel optionSel) {
        if (optionSel.getOptTitles().size() < 2) {
            sopt2Title = "";
        } else {
            sopt2Title = String.join(" | ", optionSel.getOptTitles().subList(1, optionSel.getOptTitles().size()));
        }
    }

    public void setSopt2ValForDb(OptionSel optionSel) {
        List<String> optVales = optionSel.getSelectedOption(optNo).getValues();
        if (optVales.size() < 2) {
            sopt2Val = "";
        } else {
            sopt2Val = String.join(" | ", optVales.subList(1, optVales.size()));
        }
    }

    public void setSelectedOption(OptionSel optionSel) {
        if (optionSel.isOptUse()) {
            List<String> optionValues = optionSel.getSelectedOption(optNo).getValues();
            sopt1Title = optionSel.getOptTitle1();
            sopt1Val = optionValues.get(0);
            setSopt2TitleForDb(optionSel);
            setSopt2ValForDb(optionSel);
            optPrice = optionSel.getSelectedOption(optNo).get().getOptPrice();
        }
    }

    @ApiModelProperty(notes = "텍스트옵션단계정보 (1:1단계,2:2단계)")
    private int depth;
    @ApiModelProperty(notes = "텍스트 옵션1 타이틀", required = true)
    private String topt1Title;
    @ApiModelProperty(notes = "텍스트 옵션1 값", required = true)
    private String topt1Val;
    @ApiModelProperty(notes = "텍스트 옵션2 타이틀", required = true)
    private String topt2Title;
    @ApiModelProperty(notes = "텍스트 옵션2 값", required = true)
    private String topt2Val;
    @ApiModelProperty(notes = "옵션 수량", required = true)
    private int optQty;
    @ApiModelProperty(notes = "판매자옵션코드", required = true)
    private String sellerOptCd;
    @ApiModelProperty(notes = "사자주문번호")
    private long stockBuyNo;
    @ApiModelProperty(notes = "등록일자")
    private String regDt;
    @ApiModelProperty(notes = "재고구입 객체")
    private StockBuy stockBuy;
    @ApiModelProperty(notes = "주문수량SUM")
    private int sumBuyQty;
    @ApiModelProperty(notes = "재고판매객체")
    private StockSell stockSell;
    @ApiModelProperty(notes = "장바구니Seq")
    private long cartSeq;
    @ApiModelProperty(notes = "장바구니번호")
    private long cartNo;
    @ApiModelProperty(notes = "옵션가")
    private long optPrice;

    // 링크프라이스 옵션가격
    @JsonIgnore
    private long linkPriceOptPrice;

    /* OrderOpt Clone */
    public OrderOpt clone() throws CloneNotSupportedException {
        return (OrderOpt) super.clone();
    }
}
