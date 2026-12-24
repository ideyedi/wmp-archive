package com.wemakeprice.escrow.api.service.order.realtime;

import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.api.service.order.realtime.cjoshop.RealTimeCheckCjoShop;
import com.wemakeprice.escrow.api.service.order.realtime.gsshop.RealTimeCheckGsShop;
import com.wemakeprice.escrow.api.service.order.realtime.hnsmall.RealTimeCheckHnsMall;
import com.wemakeprice.escrow.api.service.slave.order.OrderPartnerRealTimeSlaveService;
import com.wemakeprice.escrow.common.dto.realtime.PartnerStockMapping;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class RealTimeCheckServicePartner implements RealTimeCheckService {

    private final OrderPartnerRealTimeSlaveService orderPartnerRealTimeSlaveService;
    private final RealTimeCheckGsShop realTimeStockCheckGsShop;
    private final RealTimeCheckCjoShop realTimeStockCheckCjoShop;
    private final RealTimeCheckHnsMall realTimeStockCheckHnsMall;

    /**
     * 업체기반 실시간 재고 체크
     */
    @Override
    public void check(OrderRequest request, List<String> partnerIds) throws Exception {
        // 파트너 아이디로 실시간 재고체크 여부와 URL을 가져온다
        List<PartnerStockMapping> partnerStockMappingList = orderPartnerRealTimeSlaveService.selectOrderRealTimeMappingUrl(partnerIds);
        if (CollectionUtils.isEmpty(partnerStockMappingList)) {
            return;
        }

        for (PartnerStockMapping partnerStockMapping : partnerStockMappingList) {
            // 실시간 재고 체크
            this.realTimeStockCheck(partnerStockMapping, request);
        }
    }

    /**
     * 실시간 재고체크 (실시간 재고 체크 사용여부 Y 인 경우)
     */
    private void realTimeStockCheck(PartnerStockMapping partnerStockMapping, OrderRequest request) {
        if (!partnerStockMapping.isRealTimeStockCheckAvailable()) {
            return;
        }

        String partnerId = partnerStockMapping.getPartnerId();
        RealTimePartner realTimePartner = RealTimePartner.fromPartnerId(partnerId);
        switch (realTimePartner) {
            case GS_SHOP_PROD:
            case GS_SHOP_STG:
            case GS_RETAIL:
                realTimeStockCheckGsShop.stockCheck(partnerStockMapping, request);
                break;

            case CJO_SHOP:
                realTimeStockCheckCjoShop.stockCheck(partnerStockMapping, request);
                break;

            case HNS_MALL:
                realTimeStockCheckHnsMall.stockCheck(partnerStockMapping, request);
                break;

            default: break;
        }
    }
}
