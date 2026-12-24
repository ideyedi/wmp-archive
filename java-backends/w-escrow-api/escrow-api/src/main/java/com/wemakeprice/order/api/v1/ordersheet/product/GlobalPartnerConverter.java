package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.common.dto.order.production.GlobalPartner;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.GlobalPartnerResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class GlobalPartnerConverter {
    public List<GlobalPartnerResponse> convert(List<GlobalPartner> globalPartnerList) {
        if (CollectionUtils.isEmpty(globalPartnerList)) {
            return Collections.emptyList();
        }

        return globalPartnerList.stream()
                .map(p -> {
                    GlobalPartnerResponse globalPartner = new GlobalPartnerResponse();
                    globalPartner.setBusinessNm(p.getBusinessNm());
                    globalPartner.setCountryNm(p.getCountryNm());
                    globalPartner.setInfoCenter(p.getInfoCenter());
                    return globalPartner;
                })
                .collect(Collectors.toList());
    }
}
