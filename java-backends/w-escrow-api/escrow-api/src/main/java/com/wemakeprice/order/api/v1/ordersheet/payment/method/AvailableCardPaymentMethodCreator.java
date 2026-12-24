package com.wemakeprice.order.api.v1.ordersheet.payment.method;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.WPayAffiliateCard;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.AvailableCardPaymentMethod;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card.CardFreeInterest;
import com.wemakeprice.order.api.v1.ordersheet.payment.method.card.CardFreeInterestConverter;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AvailableCardPaymentMethodCreator {

    private final CardFreeInterestConverter cardFreeInterestConverter;

    private static final List<String> OVERSEA_CARD_METHOD_CDS = ImmutableList.of("W910", "W920", "W930", "W940"); // 해외카드

    public AvailableCardPaymentMethod fromAvailableCardPaymentMethod(PaymentMethod paymentMethod) {
        List<CardFreeInterest> cardFreeInterests = cardFreeInterestConverter.toCardFreeInterests(paymentMethod.getWmpCardFree());
        int minCardFreeInterestPrice = cardFreeInterests
            .stream()
            .min(Comparator.comparing(CardFreeInterest::getBasePrice))
            .map(CardFreeInterest::getBasePrice)
            .orElse(0);
        boolean overseaCard = OVERSEA_CARD_METHOD_CDS.contains(paymentMethod.getMethodCd());
        boolean wpayAffiliateCard = WPayAffiliateCard.isWPayAffiliateCard(paymentMethod.getMethodCd());

        return AvailableCardPaymentMethod.builder()
            .parentMethodCd(paymentMethod.getParentMethodCd())
            .methodCd(paymentMethod.getMethodCd())
            .methodNm(paymentMethod.getMethodNm())
            .imgUrlMobile(paymentMethod.getImgUrlMobile())
            .eventMessage(paymentMethod.getEventMessage())
            .cardImgUrlMobile(paymentMethod.getCardImgUrlMobile())
            .cardFreeInterests(cardFreeInterests)
            .minCardFreeInterestPrice(minCardFreeInterestPrice)
            .overseaCard(overseaCard)
            .wpayAffiliateCard(wpayAffiliateCard)
            .build();
    }
}
