package com.wemakeprice.order.api.v1.ordersheet.payment.method.card;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card.CardFreeInterest;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CardFreeInterestCreator {

    public CardFreeInterest fromCardFreeInterest(String[] wmpFreeInterest) {
        if (ArrayUtils.isEmpty(wmpFreeInterest)) {
            return null;
        }

        try {
            int basePrice = Integer.parseInt(wmpFreeInterest[0]) * 10000;
            int[] freeInterestMonth = Arrays.stream(wmpFreeInterest[1].split(":"))
                .mapToInt(Integer::parseInt)
                .toArray();
            return CardFreeInterest.of(basePrice, freeInterestMonth);
        } catch (Exception e) {
            log.error("CardFreeInterest Parse Error! {}", wmpFreeInterest, e);
            return null;
        }
    }
}