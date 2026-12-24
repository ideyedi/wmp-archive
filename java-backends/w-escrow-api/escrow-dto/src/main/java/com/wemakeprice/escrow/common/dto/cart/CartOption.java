package com.wemakeprice.escrow.common.dto.cart;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.order.product.SelectedOption;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Setter;

import java.util.List;

/**
 * Created by we on 2017- 2- 20.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "장바구니추가정보")
public class CartOption extends BaseModel {

    @ApiModelProperty(notes = "장바구니순번", required = true)
    private long cartSeq;
    @ApiModelProperty(notes = "옵션번호", required = true)
    private long optNo;
    @ApiModelProperty(notes = "상품텍스트옵션1타이틀", required = true)
    private String prodTopt1Title;
    @ApiModelProperty(notes = "상품텍스트옵션2타이틀", required = true)
    private String prodTopt2Title;
    @ApiModelProperty(notes = "상품텍스트옵션 depth")
    private int prodDepth;
    @ApiModelProperty(notes = "텍스트옵션1타이틀", required = true)
    private String topt1Title;
    @ApiModelProperty(notes = "텍스트옵션2타이틀", required = true)
    private String topt2Title;
    @ApiModelProperty(notes = "텍스트옵션1값", required = true)
    private String topt1Val;
    @ApiModelProperty(notes = "텍스트옵션2값", required = true)
    private String topt2Val;
    @ApiModelProperty(notes = "선택옵션목록")
    private List<OptionSelValue> selectedOptions;
    @Setter(AccessLevel.PRIVATE)
    private List<String> selectedOptionValues;  // 선택형 옵션 단계별 옵션값
    @ApiModelProperty(notes = "옵션 depth")
    private int depth;
    @ApiModelProperty(notes = "수량", required = true)
    private int qty;
    @ApiModelProperty(notes = "옵션우선순위", required = true)
    private Integer priority;
    @ApiModelProperty(notes = "옵션판매상태(A:판매중)???", required = true)
    private String saleStatus;
    @ApiModelProperty(value = "재고수량 (Order API에만 드립니다.)", required = true, position = 5)
    private Integer stockCount;
    @ApiModelProperty(value = "노출여부 (Y:노출, N:비노출)", required = true, position = 7)
    private String dispYn;
    @ApiModelProperty(value = "옵션별 판매가격")
    private long optSalePrice;
    @ApiModelProperty(value = "옵션추가가격")
    private long optPrice;
    @ApiModelProperty(value = "업체옵션코드")
    private String sellerOptCd;

    @ApiModelProperty(value = "텍스트옵션 타이틀 변경유무(true:변경,false:미변경)", required = true, position = 7)
    public boolean isTxtOptionChangeFlag() {
        return (!EscrowStringUtils.NVL(prodTopt1Title).equals(topt1Title)
                || !EscrowStringUtils.NVL(prodTopt2Title).equals(topt2Title));
    }

    public void setSelectedOption(SelectedOption selectedOption) {
        if (!selectedOption.isEmpty()) {
            selectedOptions = selectedOption.getSelected();
            saleStatus = selectedOption.get().getSaleStatus();
            priority = selectedOption.get().getPriority();
            stockCount = selectedOption.get().getStockCount();
            dispYn = selectedOption.get().getDispYn();
            selectedOptionValues = selectedOption.getValues();
            optPrice = selectedOption.get().getOptPrice();
            optSalePrice = selectedOption.get().getOptSalePrice();
            sellerOptCd = selectedOption.get().getSellerOptCd();
        }
    }

    public void setTextOption(Option option) {
        if ("Y".equals(option.getTxt().getOptUseYn())) {
            //옵션별 텍스트옵션 타이틀 저장
            prodTopt1Title = option.getTxt().getOptTitle1();
            prodTopt2Title = option.getTxt().getOptTitle2();
            //옵션별 텍스트옵션 단계 저장
            prodDepth = option.getTxt().getOptDepth();
        }
    }

    public static CartOption create(long cartSeq, long optNo, int depth, String topt1Title, String topt1Val, String topt2Title, String topt2Val, int qty) {
        CartOption cartOption = new CartOption();
        cartOption.setCartSeq(cartSeq);
        cartOption.setOptNo(optNo);
        cartOption.setDepth(depth);
        cartOption.setTopt1Title(topt1Title);
        cartOption.setTopt1Val(topt1Val);
        cartOption.setTopt2Title(topt2Title);
        cartOption.setTopt2Val(topt2Val);
        cartOption.setQty(qty);
        return cartOption;
    }

    public static CartOption create(long optNo, int qty, long optPrice, long optSalePrice) {
        CartOption cartOption = new CartOption();
        cartOption.setOptNo(optNo);
        cartOption.setQty(qty);
        cartOption.setOptPrice(optPrice);
        cartOption.setOptSalePrice(optSalePrice);
        return cartOption;
    }

    public boolean isNotSale() {
        return ("S".equals(saleStatus) || isEndOfSale() || isTxtOptionChangeFlag());
    }

    public boolean isSoldOut() {
        return "S".equals(saleStatus);
    }

    /**
     * 판매종료 여부
     *
     * @return
     */
    private boolean isEndOfSale() {
        return ("F".equals(saleStatus) || "N".equals(dispYn));
    }

}
