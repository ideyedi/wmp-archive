package com.wemakeprice.escrow.api.service.order.realtime;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RealTimePartner {

    GS_SHOP_PROD(Collections.singletonList("gsshopapi")),
    GS_SHOP_STG(Collections.singletonList("gsshop01")),
    GS_RETAIL(Collections.singletonList("gsshopemd")),
    CJO_SHOP(Arrays.asList("cjmall0", "cjoshopping", "cjmallw", "cjosplus")),
    HNS_MALL(Arrays.asList("hnsmall", "hnsmalltv"))
    ;

    private final List<String> partnerIds;

    private static final List<String> REAl_TIME_PARTNER_ID_LIST = Arrays.stream(RealTimePartner.values())
        .flatMap(value -> value.partnerIds.stream())
        .collect(Collectors.toList());

    public static boolean isRealTimePartner(String partnerId) {
        return REAl_TIME_PARTNER_ID_LIST.contains(partnerId);
    }

    public static RealTimePartner fromPartnerId(String partnerId) {
        return Arrays.stream(RealTimePartner.values())
            .filter(value -> value.getPartnerIds().contains(partnerId))
            .findFirst()
            .orElse(null);
    }
}
