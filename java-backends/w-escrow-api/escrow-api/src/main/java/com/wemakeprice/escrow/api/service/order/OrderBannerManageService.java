package com.wemakeprice.escrow.api.service.order;

import static com.wemakeprice.escrow.common.Constants.DEVICE_TYPE_MOBILE;
import static com.wemakeprice.escrow.common.Constants.DEVICE_TYPE_PC;

import com.wemakeprice.escrow.api.mapper.order.OrderBannerManageMapper;
import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.model.DisplayAreaType;
import com.wemakeprice.escrow.common.model.DisplayTargetType;
import com.wemakeprice.escrow.common.model.UserAgentType;
import com.wemakeprice.order.product.MallType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@RequiredArgsConstructor
@Service
public class OrderBannerManageService {

    private final OrderBannerManageMapper orderBannerManageMapper;

    /**
     * 주문완료 배너 조회
     */
    public OrderBannerManage getOrderBannerInfo(String userAgentTypeStr, List<OrderProd> orderProdList) {

        /* userAgentTypeStr,wmpAppName을 기준으로 배너 리스트 선택 */
        List<OrderBannerManage> orderBannerList = this.getOrderBannerList(userAgentTypeStr, Collections.singletonList(DisplayAreaType.ORDER_COMPLETE.name()));
        if (CollectionUtils.isEmpty(orderBannerList)) {
            return new OrderBannerManage();
        }

        /* display_target,npu 상품 유무를 기준으로 배너리스트에서 배너1개 선택 */
        // NPU 상품 유무와 NPU 배너 유무 체크
        boolean isNpu = orderProdList.stream()
            .anyMatch(prod -> MallType.NPU.isType(prod.getMallType()));

        Optional<OrderBannerManage> orderBanner = orderBannerList.stream()
            .filter(banner -> DisplayTargetType.NPU.name().equals(banner.getDisplayTarget()))
            .findFirst();

        // NPU 상품과 NPU 배너가 둘 다 있는 경우
        if (isNpu && orderBanner.isPresent()) {
            return orderBanner.get();
        }

        // 그외의 나머지 경우
        return orderBannerList.stream()
            .filter(banner -> DisplayTargetType.COMMON.name().equals(banner.getDisplayTarget()))
            .findFirst()
            .orElseGet(OrderBannerManage::new);
    }

    /**
     * 주문서 배너 조회
     */
    public List<OrderBannerManage> getOrderSheetBannerInfo(String userAgentTypeStr) {
        return this.getOrderBannerList(userAgentTypeStr, Arrays.asList(DisplayAreaType.ORDER_SHEET.name(), DisplayAreaType.ORDER_SHEET_TOP.name()));
    }

    /**
     * 배너리스트 조회
     */
    private List<OrderBannerManage> getOrderBannerList(String userAgentTypeStr, List<String> displayAreas) {

        UserAgentType userAgent = UserAgentType.ofName(userAgentTypeStr);

        /* userAgentTypeStr,wmpAppName을 기준으로 배너 리스트 선택 */
        List<OrderBannerManage> orderBannerList;
        switch (userAgent) {
            case PC:
                orderBannerList = orderBannerManageMapper.selectOrderBannerList(DEVICE_TYPE_PC, displayAreas);
                break;

            case APP:
            case MWEB:
                orderBannerList = orderBannerManageMapper.selectOrderBannerList(DEVICE_TYPE_MOBILE, displayAreas);
                break;

            default:
                orderBannerList = Collections.emptyList();
                break;
        }

        return orderBannerList;
    }
}
