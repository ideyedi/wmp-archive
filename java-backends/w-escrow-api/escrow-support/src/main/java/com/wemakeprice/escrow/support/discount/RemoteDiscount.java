package com.wemakeprice.escrow.support.discount;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RemoteDiscount {
    private int discountNo;
    private String discountNm;
    private String discountKind;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private String issueStartDt;
    private String issueEndDt;
    private String applyScope;
    private String applyCd;
    private String paymentMethod;
    private String parentMethodCd;
    private String paymentMethodNm;
    private int shareWmp;
    private int shareSeller;
    private int shareCard;
    private Long channelId;
    private String provider;
    private String chgDt;
    private int discount;
    private String isSupportWmp;
    private String isSupportWmpExcept;
    private long salePriceDiscount;
    private long prodNo;

    private int wmpChargeRate;
    private int sellerChargeRate;
    private int cardChargeRate;
}
