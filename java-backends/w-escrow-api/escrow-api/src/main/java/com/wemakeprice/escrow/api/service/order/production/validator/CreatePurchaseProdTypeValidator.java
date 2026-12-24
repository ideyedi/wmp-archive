package com.wemakeprice.escrow.api.service.order.production.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.OrderLogicUtil;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.order.product.Products;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.AFFI_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.PROD_DISCOUNT;
import static com.wemakeprice.escrow.common.Constants.USER_STATUS_Y;
import static com.wemakeprice.escrow.common.Constants.Y;
import static com.wemakeprice.escrow.common.ProdConstants.E_TICKET_PROD_PURCHASE_LIMIT_COUNT;

/**
 * 구매상품타입 기준 상품검증 (주문단위 검증)
 */
@Slf4j
@Component
public class CreatePurchaseProdTypeValidator {
    public void validate(OrderRequest orderRequest) {
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();
        Products products = orderRequest.getProducts();
        PurchaseProdType purchaseProdType = orderRequest.getPurchaseProdType();

        List<OrderDiscount> orderDiscountList = paymentOrder.getOrderDiscount();
        String userStatus = paymentOrder.getJoinNonuserParam().getUserStatus();
        ShippingAddress shippingAddress = paymentOrder.getShippingAddress();

        /* E티켓 주문 validation */
        if (purchaseProdType.isContainTicket()) {
            // 1. 비회원 구매제한
            if (userStatus.equals(USER_STATUS_Y)) {
                log.info("E티켓 비회원 구매제한 .... [userStatus=Y]");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5227, EscrowApiResult.ORDER_CREATE_ERROR_5227.getMessage());
            }
            // 2. 안심번호 사용제한
            if (Y.equals(shippingAddress.getSafetyNoUseYn())) {
                log.error("E티켓 안심번호 사용제한 - { safetyNoUseYn:Y }");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5230, EscrowApiResult.ORDER_CREATE_ERROR_5230.getMessage());
            }
            // 3. E티켓 단독주문이 아니면 구매제한
            if (!products.isOnlyETicketOrder()) {
                log.error("E티켓 배송상품 멀티구매 제한 - [products={}]", products);
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5233, EscrowApiResult.ORDER_CREATE_ERROR_5233.getMessage());
            }
            // 4. 최대구매수량(30개) 제한
            int totProdQtyEticket = paymentOrder.getBundleList().stream().mapToInt(OrderLogicUtil::selectOrderProdQty).sum();
            if (totProdQtyEticket > E_TICKET_PROD_PURCHASE_LIMIT_COUNT) {
                log.error("E티켓 최대구매수량(30개) 제한 ... [totProdQtyEticket={}, bundle={}]");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5229, EscrowApiResult.ORDER_CREATE_ERROR_5229.getMessage());
            }
        }
        /* 지역상품 주문 validation */
        if (purchaseProdType.isContainLocalProd()) {
            // 1. 비회원 구매제한
            if (userStatus.equals(USER_STATUS_Y)) {
                log.info("지역상품 비회원 구매제한 - { userStatus:Y }");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5227, EscrowApiResult.ORDER_CREATE_ERROR_5227.getMessage());
            }
            // 2. 안심번호 사용제한
            if (Y.equals(shippingAddress.getSafetyNoUseYn())) {
                log.error("지역상품 안심번호 사용제한 - { safetyNoUseYn:Y }");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5230, EscrowApiResult.ORDER_CREATE_ERROR_5230.getMessage());
            }
            // 3. 지역상품 단독주문이 아니면 구매제한
            boolean onlyLocalProdOrder = products.isOnlyLocalOrder();
            if (!onlyLocalProdOrder) {
                log.error("지역상품 배송상품 멀티구매 제한 ... [products={}]", products);
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5233, EscrowApiResult.ORDER_CREATE_ERROR_5233.getMessage());
            }
            // 4. 최대구매수량(30개) 제한
            int totProdQtyLocalProd = paymentOrder.getBundleList().stream().mapToInt(OrderLogicUtil::selectOrderProdQty).sum();
            if (totProdQtyLocalProd > E_TICKET_PROD_PURCHASE_LIMIT_COUNT) {
                log.error("지역상품 최대구매수량(30개) 제한 ... [totProdQtyLocalProd={}, bundle={}]", totProdQtyLocalProd, paymentOrder.getBundleList());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5229, EscrowApiResult.ORDER_CREATE_ERROR_5229.getMessage());
            }

            // 5. 장바구니쿠폰 사용 제한
            if (paymentOrder.getOrderDiscountCart().getDiscountPrice() > 0) {
                log.error("지역상품 장바구니 쿠폰 사용제한 ... [discount={}, prod={}", paymentOrder.getOrderDiscountCart(), products);
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5245, EscrowApiResult.ORDER_CREATE_ERROR_5245.getMessage());
            }
            // 6. 상품쿠폰, 제휴쿠폰 사용 제한
            if (EscrowStringUtils.isNotEmpty(orderDiscountList)) {
                boolean isApplyDiscount = orderDiscountList.stream().allMatch(p -> p.getDiscountKind().equals(PROD_DISCOUNT) || p.getDiscountKind().equals(AFFI_DISCOUNT));
                if (!isApplyDiscount) {
                    log.error("지역상품 상품쿠폰,제휴쿠폰 사용제한 ... [prod={}, discounts={}]", products, orderDiscountList);
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5245, EscrowApiResult.ORDER_CREATE_ERROR_5245.getMessage());
                }
            }
        }
    }
}
