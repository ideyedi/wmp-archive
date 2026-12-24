package com.wemakeprice.escrow.common.dto.cart;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ChargeDiscount {

    private String discountType;    // 할인방법:정액/정률
    private long discount;        // 할인율/할인금액
    private String cardCode;        // 카드코드
    private String cardName;        // 카드명
    private String pgKind;          // PG종류
    private String pgMid;           // PG상점ID
    private int purchaseMin;           // 최소구매금액
    private int discountMax;           // 최대할인금액(정률인경우 해당)

    public static ChargeDiscount create(String discountType, long discount, String cardCode, String cardName,
                                        String pgKind, String pgMid, int purchaseMin, int discountMax) {
        ChargeDiscount chargeDiscount = new ChargeDiscount();
        chargeDiscount.setDiscountType(discountType);
        chargeDiscount.setDiscount(discount);
        chargeDiscount.setCardCode(cardCode);
        chargeDiscount.setCardName(cardName);
        chargeDiscount.setPgKind(pgKind);
        chargeDiscount.setPgMid(pgMid);
        chargeDiscount.setPurchaseMin(purchaseMin);
        chargeDiscount.setDiscountMax(discountMax);

        return chargeDiscount;
    }
}
