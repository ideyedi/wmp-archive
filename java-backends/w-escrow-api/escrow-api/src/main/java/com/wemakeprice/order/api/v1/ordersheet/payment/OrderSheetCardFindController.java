package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.adaptor.v1.ordersheet.payment.CardFreeInterestResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/ordersheet/card")
public class OrderSheetCardFindController {

    private final OrderSheetCardFinder orderSheetCardFinder;

    // TODO: 결제수단 노출방식 개선 후 리팩토링 필요
    @GetMapping(value = "/freeInterest")
    public List<CardFreeInterestResponse> findCardFreeInterest(
            @RequestParam(name = "regDate", required = false, defaultValue = "") String regDate) throws Exception {
        UserAgentType userAgentType = WmpHeaders.getUserAgentType();
        return orderSheetCardFinder.findCardFreeInterest(regDate, userAgentType);
    }
}
