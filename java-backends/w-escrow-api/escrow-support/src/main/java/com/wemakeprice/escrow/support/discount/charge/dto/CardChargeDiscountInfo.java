package com.wemakeprice.escrow.support.discount.charge.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardChargeDiscountInfo {

    private String discountType;    // 할인방법:정액/정률
    private long discount;        // 할인율/할인금액
    private String cardCode;        // 카드코드
    private String cardName;        // 카드명
    private String pgKind;          // PG종류
    private String pgMid;           // PG상점ID
    private int purchaseMin;           // 최소구매금액
    private int discountMax;           // 최대할인금액(정률인경우 해당)


    public static CardChargeDiscountInfo create(String discountType, long discount, String cardCode, String cardName,
                                                String pgKind, String pgMid, int purchaseMin, int discountMax) {
        CardChargeDiscountInfo cardChargeDiscountInfo = new CardChargeDiscountInfo();
        cardChargeDiscountInfo.setDiscountType(discountType);
        cardChargeDiscountInfo.setDiscount(discount);
        cardChargeDiscountInfo.setCardCode(cardCode);
        cardChargeDiscountInfo.setCardName(cardName);
        cardChargeDiscountInfo.setPgKind(pgKind);
        cardChargeDiscountInfo.setPgMid(pgMid);
        cardChargeDiscountInfo.setPurchaseMin(purchaseMin);
        cardChargeDiscountInfo.setDiscountMax(discountMax);

        return cardChargeDiscountInfo;
    }
}
