package com.wemakeprice.order.adaptor.v1.ordersheet.product;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ProductOption {

    private long optNo;
    private boolean txtOptionChange;    // 텍스트옵션 타이틀 변경유무(true:변경,false:미변경)
    private boolean notSale;            // 옵션 판매 불가
    private boolean soldOut;            // 옵션 품절

    private List<String> selectedOptionValues;  // 선택형 옵션 단계별 옵션값

    private String topt1Title;  // 텍스트옵션1타이틀
    private String topt1Val;    // 텍스트옵션1값
    private String topt2Title;  // 텍스트옵션2타이틀
    private String topt2Val;    // 텍스트옵션2값

    private long cartSeq;
    private int qty;
    private int depth;

    // 옵션가
    private long optSalePrice;  // 상품가 + 옵션추가가격 포함
    private long optPrice;      // 옵션추가가격

    private String sellerOptCd; // 업체옵션코드

}
