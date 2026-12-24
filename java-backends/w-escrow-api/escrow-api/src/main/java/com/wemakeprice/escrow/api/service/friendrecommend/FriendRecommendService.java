package com.wemakeprice.escrow.api.service.friendrecommend;

import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.model.ResponseObject;
import com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend.ReceivePolicyRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend.ReceivePolicyResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class FriendRecommendService {

    private final ResourceClient resourceClient;

    public void saveFriendRecommendOrder(PaymentOrder paymentOrder) {
        // 결제완료가 아니거나 PG결제금액이 0원인 경우
        if (paymentOrder.getPayment().getPaymentStatus() != PaymentStatus.F3 || paymentOrder.getPaymentSeed().getPgAmount() <= 0) {
            return;
        }

        Purchase purchase = paymentOrder.getPurchase();
        long mid = purchase.getMid();

        try {
            // 장바구니 주문 제외
            if (this.isCartPurchase(paymentOrder.getBundleList())) {
                log.debug("[친구추천] 장바구니 주문 제외. 주문번호:: {}", purchase.getPurchaseNo());
                return;
            }

            FriendRecommendOrderRequest requestBody = FriendRecommendOrderRequest.builder()
                .mid(mid)
                .purchaseNo(purchase.getPurchaseNo())
                .build();

            resourceClient.postForResponseEntity(ApiType.ESCROW_EXT.getId(), requestBody, ApiName.FRIEND_RECOMMEND_ORDER.getPath(), Void.class);

        } catch (Exception e) {
            log.error("[친구추천] 주문 정보 전송 실패[{}]", purchase.getPurchaseNo(), e);
        }
    }

    public ReceivePolicyResponse findReceivePolicy(ReceivePolicyRequest request) {
        try {
            String uri = ApiName.FRIEND_RECOMMEND_RECEIVE_POLICY.getPath() + request.createQueryString();
            HttpHeaders headers = request.createHeaders();

            @SuppressWarnings("unchecked")
            ResponseEntity<ResponseObject<ReceivePolicyResponse>> responseEntity = resourceClient.getForResponseEntity(
                ApiType.ESCROW_EXT.getId(),
                uri,
                headers,
                new ParameterizedTypeReference<ResponseObject<ReceivePolicyResponse>>() {});

            if (responseEntity == null
                    || responseEntity.getBody() == null
                    || responseEntity.getBody().getData() == null) {
                return ReceivePolicyResponse.fail();
            }

            return responseEntity.getBody().getData();
        } catch (Exception e) {
            log.error("[친구추천] 친구 추천 참여 정책 조회 실패[{}]", request, e);
            return ReceivePolicyResponse.fail();
        }
    }

    /*
     * 장바구니 구매 여부
     */
    private boolean isCartPurchase(List<Bundle> bundleList) {

        List<OrderProd> orderProdList = new ArrayList<>();
        Set<Long> dealNos = new HashSet<>();

        for (Bundle bundle : bundleList) {
            orderProdList.addAll(bundle.getOrderProdList());

            for (OrderProd orderProd : bundle.getOrderProdList()) {
                dealNos.add(orderProd.getDealNo());
            }
        }

        // 단일 상품 구매
        if (orderProdList.size() == 1) {
            return false;
        }

        // 단일 상품이 아닐 경우 단일 딜 구매
        if (dealNos.size() == 1 && !dealNos.contains(0L)) {
            return false;
        }

        return true;
    }
}
