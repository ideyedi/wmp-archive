package com.wemakeprice.escrow.api.service.analytics;

import com.wemakeprice.escrow.api.mapper.order.OrderCompleteMapper;
import com.wemakeprice.escrow.common.dto.analytics.AffiliateChannelType;
import com.wemakeprice.escrow.common.dto.analytics.CookieOvenRequest;
import com.wemakeprice.escrow.common.dto.analytics.CookieOvenRequest.CookieOvenOrder;
import com.wemakeprice.escrow.common.dto.analytics.CookieOvenResponse;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.model.ResultMessageType;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.ResourceClientException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@RequiredArgsConstructor
@Service
public class AnalyticsMktService {

    private final OrderCompleteMapper orderCompleteMapper;
    private final ResourceClient resourceClient;

    @Value("${channel-id.adison}")
    private Long adisonChannelId;

    public void cookieOven(PaymentOrder paymentOrder) {

        try {
            // 결제완료가 아닌 경우
            if (!PaymentStatus.F3.equals(paymentOrder.getPaymentStatus())) {
                return;
            }

            // ChannelID로 제휴업체 코드 조회
            AffiliateChannelType affiliateChannel = getAffiliateChannel(paymentOrder.getAffiliateCd());
            if (affiliateChannel == null || StringUtils.isEmpty(paymentOrder.getAffiliateExtraInfo())) {
                return;
            }

            // 쿠키오븐 적립 연동
            requestCookieOven(affiliateChannel, paymentOrder);

        } catch (ResourceClientException e) {
            log.error("[AnalyticsMkt] ResourceClientException...PurchaseNo[{}] : {}", paymentOrder.getPurchase().getPurchaseNo(), e.getResponseBodyString(), e);
        } catch (Exception e) {
            log.error("CookieOven Error...PurchaseNo[{}] : {}", paymentOrder.getPurchase().getPurchaseNo(), e.getMessage(), e);
        }
    }

    private AffiliateChannelType getAffiliateChannel(Long affiliateCd) {

        if (adisonChannelId.equals(affiliateCd)) { // AdiSON 제휴채널 ID
            return AffiliateChannelType.ADISON;
        }
        return null;
    }

    private void requestCookieOven(AffiliateChannelType channelType, PaymentOrder paymentOrder) {
        // 실 결제금액이 30,000원 이상인 경우에만 로직 수행
        if (paymentOrder.getPurchase().getPgPaymentPrice() < 30000) {
            return;
        }

        List<OrderProd> orderProdList = new ArrayList<>();
        for (Bundle bundle : paymentOrder.getBundleList()) {
            orderProdList.addAll(bundle.getOrderProdList());
        }
        // 장바구니 구매 제외
        if (orderProdList.size() > 1) {
            return;
        }

        CookieOvenRequest requestBody = createCookieOvenRequest(paymentOrder, orderProdList);
        log.info("Request CookieOven[{}] - {}", channelType, requestBody);

        String apiPath = MessageFormat.format(ApiName.COOKIE_OVEN.getPath(), channelType.getCode());

        @SuppressWarnings("unchecked")
        ResponseEntity<CookieOvenResponse> response = resourceClient.postForResponseEntity(ApiType.ANALYTICS_MKT.getId(), requestBody
            , apiPath, new ParameterizedTypeReference<CookieOvenResponse>() {});

        long purchaseNo = paymentOrder.getPurchase().getPurchaseNo();
        handleResponse(purchaseNo, channelType, orderProdList, response.getBody());
    }

    private CookieOvenRequest createCookieOvenRequest(PaymentOrder paymentOrder, List<OrderProd> orderProdList) {
        Purchase purchase = paymentOrder.getPurchase();
        long purchaseNo = purchase.getPurchaseNo();

        // 단건이기에 pg승인금액 전송, 다건으로 개발 시 재개발 필요
        List<CookieOvenOrder> cookieOvenOrders = orderProdList.stream()
            .map(orderProd -> CookieOvenOrder.create(orderProd, (int) purchase.getPgPaymentPrice()))
            .collect(Collectors.toList());

        return CookieOvenRequest.builder()
            .clickKey(paymentOrder.getAffiliateExtraInfo())
            .orderNumber(String.valueOf(purchaseNo))
//            .point((int) purchase.getPointPaymentPrice())
//            .discount((int) (purchase.getTotShipDiscount() + purchase.getCartDiscountPrice()))
            .orders(cookieOvenOrders)
            .build();
    }

    /*
     * 상품별 장바구니 할인 금액 분배
     */
//    private CookieOvenRequest createCookieOvenRequestCart(PaymentOrder paymentOrder, List<OrderProd> orderProdList) {
//        Purchase purchase = paymentOrder.getPurchase();
//        long purchaseNo = purchase.getPurchaseNo();
//
//        Map<Long, Long> prodCartDiscountMap = getProdCartDiscountMap(orderProdList, paymentOrder.getOrderDiscountCart());
//
//        List<CookieOvenOrder> cookieOvenOrders = orderProdList.stream()
//            .map(orderProd -> CookieOvenOrder.create(orderProd, prodCartDiscountMap))
//            .collect(Collectors.toList());
//
//        return CookieOvenRequest.builder()
//            .clickKey(paymentOrder.getAffiliateExtraInfo())
//            .orderNumber(String.valueOf(purchaseNo))
//            .point((int) purchase.getPointPaymentPrice())
//            .discount((int) purchase.getTotShipDiscount())
//            .orders(cookieOvenOrders)
//            .build();
//    }
//
//    private Map<Long, Long> getProdCartDiscountMap(List<OrderProd> orderProdList, OrderDiscountCart orderDiscountCart) {
//        if (orderDiscountCart == null) {
//            return Collections.emptyMap();
//        }
//
//        // 장바구니 적용 대상 상품, 대상 상품 총 갯수 구하기
//        long totalPrice = 0L;
//        Map<Long, OrderProd> applyOrderProds = new HashMap<>();
//        for (Long prodNo : orderDiscountCart.getApplyProdNos()) {
//            for (OrderProd orderProd : orderProdList) {
//                if (prodNo.equals(orderProd.getProdNo())) {
//                    if (orderProd.getDiscountedOrderPrice() >= 500) { // 상품할인 적용 금액이 500원 미만인 경우 장바구니 할인 적용 제외
//                        applyOrderProds.put(prodNo, orderProd);
//                        totalPrice += orderProd.getDiscountedOrderPrice();
//                    }
//                    break;
//                }
//            }
//        }
//        // 장바구니 적용 대상 상품 가격 총 합이 500원 미만인 경우 할인 적용 제외
//        if (totalPrice < 500) {
//            return Collections.emptyMap();
//        }
//
//        Map<Long, Long> prodCartDiscountMap = new HashMap<>();
//        Long cartDiscountPrice = orderDiscountCart.getDiscountPrice();
//
//        // 금액 비율(상품 판매가 : 총 판매가)로 장바구니 대상 상품 별 할인 가 계산
//        for (Long prodNo : orderDiscountCart.getApplyProdNos()) {
//            OrderProd orderProd = applyOrderProds.get(prodNo);
//            long prodCartDiscountPrice = (cartDiscountPrice * orderProd.getDiscountedOrderPrice() / (totalPrice * 10L)) * 10L; // 10원 미만 절삭
//            prodCartDiscountMap.put(prodNo, prodCartDiscountPrice);
//        }
//
//        return prodCartDiscountMap;
//    }

    private void handleResponse(long purchaseNo, AffiliateChannelType channelType, List<OrderProd> orderProdList, CookieOvenResponse response) {
        StringBuilder responseLog = new StringBuilder()
            .append("Response CookieOven[").append(channelType).append("] : \n")
            .append("PurchaseNo : ").append(purchaseNo).append("\n");

        if (!ResultMessageType.SUCCESS.name().equals(response.getCode())) {
            responseLog.append("Fail : [").append(response.getCode()).append("] ")
                    .append(response.getMessage());
            log.info(responseLog.toString());
            return;
        }

        List<Integer> validProdNos = response.getValidProdNumbers();
        responseLog.append("validProdNos : ").append(validProdNos);
        log.info(responseLog.toString());

        List<Long> validOrderNos = orderProdList.stream()
            .filter(orderProd -> validProdNos.contains((int) orderProd.getProdNo()))
            .map(OrderProd::getOrderNo)
            .collect(Collectors.toList());

        orderCompleteMapper.updateOrderProdExtLink(validOrderNos);
    }
}
