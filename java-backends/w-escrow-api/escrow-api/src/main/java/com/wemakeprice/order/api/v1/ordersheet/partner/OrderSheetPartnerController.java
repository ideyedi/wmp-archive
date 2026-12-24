package com.wemakeprice.order.api.v1.ordersheet.partner;

import com.wemakeprice.escrow.api.service.partner.PartnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/ordersheet/partner")
public class OrderSheetPartnerController {

    private final PartnerService partnerService;

    @GetMapping("/seller/giftOrderYn")
    public String findSellerGiftOrderYn(@RequestParam(name = "partnerId") String partnerId) {
        return partnerService.getSellerGiftOrderYn(partnerId);
    }
}
