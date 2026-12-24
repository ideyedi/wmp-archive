package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import lombok.Getter;

import java.util.Comparator;
import java.util.List;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Getter
public class AvailableCardPaymentMethod extends AvailablePaymentMethod {
    private List<CardFreeInterest> cardFreeInterests;
    private int minCardFreeInterestPrice;
    /**
     * 해외 카드 여부
     */
    private boolean overseaCard;

    public AvailableCardPaymentMethod(String methodNm, String methodCd, List<CardFreeInterest> cardFreeInterests, boolean overseaCard) {
        super(methodNm, methodCd);
        this.cardFreeInterests = cardFreeInterests;
        this.overseaCard = overseaCard;

        this.minCardFreeInterestPrice = cardFreeInterests
                .stream()
                .min(Comparator.comparing(CardFreeInterest::getBasePrice))
                .map(CardFreeInterest::getBasePrice)
                .orElse(0);
    }
}
