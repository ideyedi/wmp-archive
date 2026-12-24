package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.LOCAL_PROD_QTY;
import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_LT;
import static org.apache.commons.collections4.ListUtils.emptyIfNull;

/**
 * Created by escrow on 2019- 11- 27.
 */
@Slf4j
@Service
public class LocalProdOrderLogic {

    /**
     * 지역상품 주문시 데이터 분할처리(수량=1)하여 설정
     * Bundle > OrderProd > OrderOpt
     * OrderDiscount : 상품수량별 나누어 금액 재계산 설정
     *
     * @param paymentOrder
     */
    public void setLocalProdBundleList(PaymentOrder paymentOrder, PurchaseProdType purchaseProdType) {

        // 지역상품이 포함되지 않은경우
        if (!purchaseProdType.isContainLocalProd()) {
            return;
        }

        // 지역상품 상품수량단위 묶음(Bundle) List
        List<Bundle> localProdBundleList = new ArrayList<>();

        try {
            List<Bundle> bundleList = paymentOrder.getBundleList();
            // 묶음정보 List
            for (Bundle bundle : bundleList) {
                List<OrderProd> orderProdList = bundle.getOrderProdList();
                // 상품정보 List
                for (OrderProd orderProd : orderProdList) {
                    List<OrderOpt> orderOptList = orderProd.getOrderOpt();
                    // 옵션정보 List
                    for (OrderOpt orderOpt : orderOptList) {
                        // 옵션수량
                        for (int i = 0; i < orderOpt.getOptQty(); i++) {

                            /* OrderOpt */
                            // 옵션갯수당 하나의 옵션DTO 생성
                            OrderOpt localOpt = orderOpt.clone();
                            localOpt.setOptQty(LOCAL_PROD_QTY);

                            /* Order Prod */
                            OrderProd localOrderProd = orderProd.clone();
                            localOrderProd.setProdQty(LOCAL_PROD_QTY);
                            localOrderProd.setOrderOpt(Arrays.asList(localOpt));

                            /* Bundle */
                            // 지역상품 Bundle 생성
                            Bundle localBundle = bundle.clone();
                            localBundle.setShipMethod(PROD_SHIP_METHOD_LT); // 지역상품 배송방법 설정
                            localBundle.setOrderProdList(Arrays.asList(localOrderProd));

                            // 지역상품 묶음(Bundle)단위 추가
                            localProdBundleList.add(localBundle);
                        }
                    }

                    /* OrderDiscount */
                    // 할인금액을 상품수량 기준으로 설정
                    for (OrderDiscount orderDiscount : emptyIfNull(paymentOrder.getOrderDiscount())) {
                        if (orderDiscount.getProdNo() == orderProd.getProdNo()) {
                            /* 할인금액이 있고 수량이 2개이상인경우, 할인금액을 수량으로 나누어 설정 */
                            if (orderProd.getProdQty() > LOCAL_PROD_QTY) {
                                // 할인 금액
                                if (orderDiscount.getDiscountPrice() != null && orderDiscount.getDiscountPrice() > 0) {
                                    orderDiscount.setDiscountPrice(orderDiscount.getDiscountPrice() / orderProd.getProdQty());
                                }

                                // 위메프부담가격
                                if (orderDiscount.getWmpChargePrice() > 0) {
                                    orderDiscount.setWmpChargePrice(orderDiscount.getWmpChargePrice() / orderProd.getProdQty());
                                }

                                // 판매자부담가격
                                if (orderDiscount.getSellerChargePrice() > 0) {
                                    orderDiscount.setSellerChargePrice(orderDiscount.getSellerChargePrice() / orderProd.getProdQty());
                                }

                                // 카드사 부담가격
                                if (orderDiscount.getCardChargePrice() > 0) {
                                    orderDiscount.setCardChargePrice(orderDiscount.getCardChargePrice() / orderProd.getProdQty());
                                }

                                // 기타 부담 가격(현재 미사용 2019.12.12)
                                if (orderDiscount.getEtcChargePrice() > 0) {
                                    orderDiscount.setEtcChargePrice(orderDiscount.getEtcChargePrice() / orderProd.getProdQty());
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 지역상품 분할처리 오류로 주문실패..
            log.error("지역상품 분할처리 오류로 주문실패..", e);
            throw new RuntimeException(e);
        }

        /* 지역상품 수량단위 신규생성된 DTO 정보 설정 */
        if (EscrowStringUtils.isNotEmpty(localProdBundleList)) {
            paymentOrder.setBundleList(localProdBundleList);
        }
    }
}
