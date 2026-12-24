package com.wemakeprice.order.api.v1.ordersheet.payment.method.card;

import com.wemakeprice.order.adaptor.v1.ordersheet.payment.method.card.CardFreeInterest;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CardFreeInterestConverter {

    private final CardFreeInterestCreator cardFreeInterestCreator;

    public List<CardFreeInterest> toCardFreeInterests(String wmpInterest) {
        if (StringUtils.isBlank(wmpInterest)) {
            return Collections.emptyList();
        }

        String[] wmpFreeInterests = wmpInterest.split("\\^");

        return Arrays.stream(wmpFreeInterests)
            .map(interest -> interest.split("-"))
            .map(cardFreeInterestCreator::fromCardFreeInterest)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }
}