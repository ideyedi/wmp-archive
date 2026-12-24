package com.wemakeprice.escrow.api.service.order.realtime;

import static com.wemakeprice.order.LogMarker.REAL_TIME_STOCK_PRICE;

import com.google.common.annotations.VisibleForTesting;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckManager {

    private final RealTimeCheckServiceWmp realTimeCheckServiceWmp;
    private final RealTimeCheckServicePartner realTimeCheckServicePartner;

    /**
     * 파트너사 실시간 재고/가격 체크
     */
    public void stockCheck(OrderRequest request) throws Exception {
        // 위메프기반 실시간 제고 체크
        List<String> stockCheckByWmp = this.getWmpBasedPartnerIds(request);
        realTimeCheckServiceWmp.check(request, stockCheckByWmp);

        // 업체기반 실시간 재고체크
        List<String> stockCheckByPartner = this.getPartnerBasedPartnerIds(request);
        realTimeCheckServicePartner.check(request, stockCheckByPartner);
    }

    @VisibleForTesting
    List<String> getWmpBasedPartnerIds(@NotNull OrderRequest request) {
        List<String> partnerIds = request.getProducts().getValues().stream()
            .map(prod -> prod.getBasic().getPartnerId()).distinct()
            .filter(partnerId -> !RealTimePartner.isRealTimePartner(partnerId))
            .collect(Collectors.toList());

        if (!partnerIds.isEmpty()) {
            log.info(REAL_TIME_STOCK_PRICE, "WMP Based Stock Check PartnerIds: [{}]", partnerIds);
        }
        return partnerIds;
    }

    @VisibleForTesting
    List<String> getPartnerBasedPartnerIds(@NotNull OrderRequest request) {
        List<String> partnerIds = request.getProducts().getValues().stream()
            .map(prod -> prod.getBasic().getPartnerId()).distinct()
            .filter(RealTimePartner::isRealTimePartner)
            .collect(Collectors.toList());

        if (!partnerIds.isEmpty()) {
            log.info(REAL_TIME_STOCK_PRICE, "Partner Based Stock Check PartnerIds: [{}]", partnerIds);
        }
        return partnerIds;
    }
}
