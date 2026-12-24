package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.CardFreeInterest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component(value = "CardFreeInterestConverterV1")
public class CardFreeInterestConverter {
    public List<CardFreeInterest> convert(String wmpInterest) {
        if (StringUtils.isBlank(wmpInterest)) {
            return Collections.emptyList();
        }

        String[] wmpFreeInterests = wmpInterest.split("\\^");
        List<CardFreeInterest> freeInterests = new ArrayList<>();

        if (wmpFreeInterests.length > 0) {

            for (int i = 0; i < wmpFreeInterests.length; i++) {
                String[] wmpFreeInterest = wmpFreeInterests[i].split("-");
                if (wmpFreeInterest.length > 0) {
                    CardFreeInterest freeInterest = createFreeInterest(wmpFreeInterest);
                    freeInterests.add(freeInterest);
                }
            }
        }
        return freeInterests;
    }

    public CardFreeInterest createFreeInterest(String[] wmpFreeInterest) {
        if (wmpFreeInterest.length <= 0) {
            return null;
        }

        try {
            CardFreeInterest freeInterest = new CardFreeInterest();
            freeInterest.setBasePrice(Integer.parseInt(wmpFreeInterest[0] ) * 10000);

            String[] wmpFreeInterestMonth = wmpFreeInterest[1].split(":");
            if (wmpFreeInterestMonth.length > 0) {
                int[] freeInterestMonth = new int[wmpFreeInterestMonth.length];

                for (int k = 0; k < wmpFreeInterestMonth.length; k++) {
                    freeInterestMonth[k] = Integer.parseInt(wmpFreeInterestMonth[k]);
                }

                freeInterest.setFreeInterestMonth(freeInterestMonth);
            }

            return freeInterest;
        } catch (Exception e) {
            log.error("CardFreeInterest Parse Error! {}", wmpFreeInterest, e);
            return null;
        }
    }
}
