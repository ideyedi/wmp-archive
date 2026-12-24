package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.product.DataProcessService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.order.production.*;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static com.wemakeprice.escrow.common.Constants.AFFI_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.N;
import static com.wemakeprice.escrow.common.Constants.PROD_COMMISSION_TYPE_FR;
import static com.wemakeprice.escrow.common.Constants.PROD_COUPON;
import static com.wemakeprice.escrow.common.Constants.PROD_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_C;

/**
 * Created by we on 2017- 11- 29.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProdLogic {

    private final OrderCreateParamSet orderCreateParamSet;
    private final DataProcessService dataProcessService;

    /**
     * 주문관련 테이블 저장
     * 상품 정보를 저장
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createOrderProd(OrderRequest orderRequest) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        List<Bundle> bundleList = paymentOrder.getBundleList();
        for (Bundle bundle : bundleList) {
            this.createProd(orderRequest, bundle);
        }
    }


    /**
     * 주문대상 상품 정보를 저장한다.
     * 1. 상품정보 저장
     * 2. 옵션정보 저장
     * 3. 재고 S0 -> S3 변경, remainQty Update, 상품API전송
     * 4. 직매입 상품은 자재정보 Insert
     */
    private void createProd(OrderRequest orderRequest, Bundle bundle) {

        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        Map<Long, Prod> prodMapApi = orderRequest.getProdMapApi();

        List<OrderDiscount> orderDiscountList = paymentOrder.getOrderDiscount();
        Purchase purchase = paymentOrder.getPurchase();
        UserAgentType userAgentType = paymentOrder.getUserAgentType();
        UserDeviceOsType userDeviceOsType = paymentOrder.getUserDeviceOsType();
        Long affiliateCd = paymentOrder.getAffiliateCd();
        String affiliateExtraNo = paymentOrder.getAffiliateExtraNo();
        String cultureCostYn = paymentOrder.getPayment().getCultureCostYn();
        String pcstamp = orderRequest.getPaymentOrder().getPcstamp();

        long bundleNo = bundle.getBundleNo();
        List<OrderProd> orderProdList = bundle.getOrderProdList();
        if (EscrowStringUtils.isEmpty(orderProdList)) {
            throw InvalidRequestParameterException.create(EscrowApiResult.INVALID_REQUEST_PARAMETER);
        }

        for (OrderProd orderProd : orderProdList) {
            Prod resultProd = prodMapApi.get(orderProd.getProdNo());
            Basic basic = resultProd.getBasic();
            orderCreateParamSet.setOrderProd(orderProd, resultProd, basic, bundleNo, purchase.getPurchaseNo(), userAgentType, userDeviceOsType, affiliateCd, affiliateExtraNo, cultureCostYn);

            /**
             * 위탁상품 수수료 계산
             * 상품수수료 소수점 첫째짜리 반올림
             **/
            if (resultProd.getBasic().getTransType().equals(ORDER_PROD_TRANS_TYPE_C)) {
                orderProd.setCommissionType(EscrowStringUtils.NVL(resultProd.getSale().getCommissionType()));
                if (resultProd.getSale().getCommissionType().equals(PROD_COMMISSION_TYPE_FR)) {
                    orderProd.setCommissionRate(resultProd.getSale().getCommissionRate());
                    BigDecimal percent = resultProd.getSale().getCommissionRate().divide(new BigDecimal(100), 4, BigDecimal.ROUND_DOWN);
                    BigDecimal commissionPrice = new BigDecimal(orderProd.getProdPrice()).multiply(percent).setScale(0, BigDecimal.ROUND_HALF_UP);
                    orderProd.setCommissionPrice(commissionPrice.intValue());
                    orderProd.setCostPrice(orderProd.getProdPrice() - orderProd.getCommissionPrice());
                } else {
                    orderProd.setCommissionPrice(resultProd.getSale().getCommissionPrice());
                    orderProd.setCostPrice(orderProd.getProdPrice() - orderProd.getCommissionPrice());
                }
            }

            //상품할인 가격을 상품별로 SUM한다
            if (EscrowStringUtils.isNotEmpty(orderDiscountList)) {
                long prodDiscountPrice = orderDiscountList.stream()
                        .filter(p -> (p.getDiscountKind().equals(PROD_COUPON) || p.getDiscountKind().equals(PROD_DISCOUNT) || p.getDiscountKind().equals(AFFI_DISCOUNT))
                                && p.getProdNo() == orderProd.getProdNo()).mapToLong(x -> x.getDiscountPrice()).sum();
                orderProd.setDiscountPrice(prodDiscountPrice);
            }

            orderProd.setPcstamp(pcstamp);
            orderProd.setEpCommissionYn(isEpCommissionYn(orderRequest, orderProd) ? Y : N);

            /** 주문대상 상품정보를 저장합니다. **/
            dataProcessService.createOrderProd(orderProd);

            dataProcessService.createOrderProdExt(OrderProdExt
                    .builder()
                    .orderNo(orderProd.getOrderNo())
                    .pcstamp(pcstamp)
                    .build());
        }
    }

    boolean isEpCommissionYn(OrderRequest orderRequest, OrderProd orderProd) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        if (paymentOrder.getAffiliateChannelInfo() == null || Constants.isFalse(paymentOrder.getAffiliateChannelInfo().getEpCommissionYn())) {
            return false;
        }

        if (Constants.isFalse(paymentOrder.getAffiliateChannelInfo().getDirectVisitCouponYn())) { //파트너수수료 대상 제휴이면서 직방쿠폰사용 가능한 채널일 경우
            return true;

        }
        return !orderRequest.isDirectVisitCouponUsed(orderProd);  // 주문상품에 직방쿠폰 사용시 파트너수수료를 부과하지 않음 (이중수수료로 인해 제외)
    }
}
