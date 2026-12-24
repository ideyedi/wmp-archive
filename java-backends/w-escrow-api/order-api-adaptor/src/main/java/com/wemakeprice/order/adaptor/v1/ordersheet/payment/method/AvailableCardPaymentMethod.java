package com.wemakeprice.order.adaptor.v1.ordersheet.payment.method;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card.CardFreeInterest;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
public class AvailableCardPaymentMethod extends AvailablePaymentMethod {

    private final String imgUrlMobile; // 노출 이미지
    private final String eventMessage; // 이벤트 메세지
    private final String cardImgUrlMobile; // 카드 이미지 경로
    private final List<CardFreeInterest> cardFreeInterests;
    private final int minCardFreeInterestPrice;
    private final boolean overseaCard; // 해외 카드 여부
    private final boolean wpayAffiliateCard; // 위메프페이 제휴카드 여부

    @Builder
    public AvailableCardPaymentMethod(String parentMethodCd, String methodCd, String methodNm, String imgUrlMobile,
        String eventMessage, String cardImgUrlMobile,
        List<CardFreeInterest> cardFreeInterests, int minCardFreeInterestPrice, boolean overseaCard,
        boolean wpayAffiliateCard) {
        super(parentMethodCd, methodCd, methodNm);
        this.imgUrlMobile = imgUrlMobile;
        this.eventMessage = eventMessage;
        this.cardImgUrlMobile = cardImgUrlMobile;
        this.cardFreeInterests = cardFreeInterests;
        this.minCardFreeInterestPrice = minCardFreeInterestPrice;
        this.overseaCard = overseaCard;
        this.wpayAffiliateCard = wpayAffiliateCard;
    }
}
