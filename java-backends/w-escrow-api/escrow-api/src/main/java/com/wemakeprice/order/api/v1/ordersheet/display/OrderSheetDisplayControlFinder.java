package com.wemakeprice.order.api.v1.ordersheet.display;

import com.wemakeprice.escrow.api.display.BannerService;
import com.wemakeprice.escrow.api.service.common.CommonShipAddressService;
import com.wemakeprice.escrow.api.service.order.OrderBannerManageService;
import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import com.wemakeprice.escrow.common.model.DisplayAreaType;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.MobileBannerResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderBannerResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderSheetDisplayControlRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderSheetDisplayControlResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OrderSheetDisplayControlFinder {

    private final CommonShipAddressService commonShipAddressService;
    private final OrderBannerManageService orderBannerManageService;
    private final BannerService bannerService;

    public OrderSheetDisplayControlResponse find(OrderSheetDisplayControlRequest request) {

        String shipAreaType = this.decideShipAreaType(request.getMid(), request.getBaseShipZipcode(), request.getPurchaseType().notTicketLocal());

        List<OrderBannerManage> banners = orderBannerManageService.getOrderSheetBannerInfo(request.getUserAgentType().name());
        Map<String, OrderBannerResponse> orderBannerManageMap = new HashMap<>();
        banners.stream()
            .collect(Collectors.groupingBy(OrderBannerManage::getDisplayArea))
            .forEach((area, bannerList) -> orderBannerManageMap.put(area, OrderBannerConverter.convert(bannerList.get(0))));

        OrderBannerResponse orderBannerForWeb = null;
        for (OrderBannerManage banner : banners) {
            if (DisplayAreaType.ORDER_SHEET.name().equals(banner.getDisplayArea())) {
                orderBannerForWeb = OrderBannerConverter.convert(banner);
            }
        }

        // 제휴 전용 주문서인 경우에만 배너 조회
        List<MobileBannerResponse> mobileBannerList = null;
        if (request.isAllianceOrder()) {
            mobileBannerList = bannerService.getAffiliateMobileBanners(request.getChannelId(), request.getUserAgentType());
        }

        OrderSheetDisplayControlResponse response = new OrderSheetDisplayControlResponse();
        response.setShipAreaType(shipAreaType);
        response.setOrderBannerMap(orderBannerManageMap);
        response.setOrderBannerForWeb(orderBannerForWeb);
        response.setCertificationMethod(RequiredCertificationMethodDecider.requiredCertificationMethod(request));
        response.setMobileBannerList(CollectionUtils.isEmpty(mobileBannerList) ? null : mobileBannerList);

        return response;
    }

    private String decideShipAreaType(long mid, String baseShipZipcode, boolean notTicketLocal) {
        if (notTicketLocal && StringUtils.hasText(baseShipZipcode)) {
            // 기본배송지 우편번호로 배송지역유형 조회
            return commonShipAddressService.getShipAreaType(mid, baseShipZipcode);
        }
        return null;
    }
}
