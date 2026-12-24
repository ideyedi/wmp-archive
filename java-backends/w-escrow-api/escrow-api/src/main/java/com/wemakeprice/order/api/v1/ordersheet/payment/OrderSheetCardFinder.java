package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.admin.CardFreeInterestService;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.CardFreeInterestResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderSheetCardFinder {
    private final CardFreeInterestService cardFreeInterestService;
    private final CardFreeInterestConverter cardFreeInterestConverter;

    public List<CardFreeInterestResponse> findCardFreeInterest(String regDate, UserAgentType userAgentType) throws Exception {
        List<CardFreeInterest> cardFreeInterests = cardFreeInterestService.selectCardFreeInterest(regDate, userAgentType);

        if (CollectionUtils.isEmpty(cardFreeInterests)) {
            return Collections.emptyList();
        }

        return cardFreeInterests.stream()
                .map(c -> {
                    CardFreeInterestResponse response = new CardFreeInterestResponse();
                    response.setMethodNm(c.getMethodNm());
                    response.setImgUrl(c.getImgUrl());
                    response.setFreeInterests(cardFreeInterestConverter.convert(c.getWmpInterset()));
                    return response;
                })
                .collect(Collectors.toList());
    }
}
