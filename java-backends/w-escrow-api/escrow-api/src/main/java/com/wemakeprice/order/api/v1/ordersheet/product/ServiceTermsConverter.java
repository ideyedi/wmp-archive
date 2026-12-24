package com.wemakeprice.order.api.v1.ordersheet.product;

import com.wemakeprice.escrow.common.dto.order.Conditions;
import com.wemakeprice.order.adaptor.v1.ordersheet.product.ServiceTermsResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ServiceTermsConverter {
    public List<ServiceTermsResponse> convert(List<Conditions> conditions) {
        if (CollectionUtils.isEmpty(conditions)) {
            return Collections.emptyList();
        }
        return conditions.stream()
                .map(condition -> {
                    ServiceTermsResponse serviceTerms = new ServiceTermsResponse();
                    serviceTerms.setPartnerId(condition.getPartnerId());
                    serviceTerms.setPartnerNm(condition.getPartnerNm());
                    serviceTerms.setShipMethod(condition.getShipMethod());
                    serviceTerms.setShowType(condition.getShowType());
                    serviceTerms.setTransType(condition.getTransType());
                    return serviceTerms;
                })
                .collect(Collectors.toList());
    }
}
