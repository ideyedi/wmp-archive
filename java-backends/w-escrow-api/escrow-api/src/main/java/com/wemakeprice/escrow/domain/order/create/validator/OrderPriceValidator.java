package com.wemakeprice.escrow.domain.order.create.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderPriceValidator {
    public void validate(OrderRequest request) {
        TotalOrderPrice totOrdPrc = request.getTotalOrderPrice();
        Purchase purchase = request.getPurchase();

        // PG결제금액 검증
        long orderPgPrice = purchase.getTotProdPrice() + purchase.getTotShipPrice() -
                purchase.getTotProdDiscount() - purchase.getTotShipDiscount() - purchase.getCartDiscountPrice() - purchase.getPointPaymentPrice();
        long createPgPrice = totOrdPrc.getTotProdPrice() + totOrdPrc.getTotShipPrice() - totOrdPrc.getTotProdCouponPrice() - totOrdPrc.getTotShipCouponPrice() -
                totOrdPrc.getTotCartDiscountPrice() - purchase.getPointPaymentPrice();

        /**1.총상품전체주문금액 **/
        if (purchase.getTotProdPrice() != totOrdPrc.getTotProdPrice()) {
            log.info("Invalid total product price .... request={}, calculate={}", purchase.getTotProdPrice(), totOrdPrc.getTotProdPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5061, EscrowApiResult.ORDER_CREATE_ERROR_5061.getMessage());
        }

        /** 2.총상품쿠폰할인금액(즉시할인,상품쿠폰 포함) **/
        if (purchase.getTotProdDiscount() != totOrdPrc.getTotProdCouponPrice()) {
            log.info("Invalid total product discount price .... request={}, calculate={}", purchase.getTotProdDiscount(), totOrdPrc.getTotProdCouponPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5062, EscrowApiResult.ORDER_CREATE_ERROR_5062.getMessage());
        }

        /** 3.총배송비금액 **/
        if (purchase.getTotShipPrice() != totOrdPrc.getTotShipPrice()) {
            log.info("Invalid total ship price .... request={}, calculate={}", purchase.getTotShipPrice(), totOrdPrc.getTotShipPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.NOT_SHIP_PRICE, EscrowApiResult.NOT_SHIP_PRICE.getMessage());
        }

        /** 4.총배송비쿠폰할인금액 **/
        if (purchase.getTotShipDiscount() != totOrdPrc.getTotShipCouponPrice()) {
            log.info("Invalid total ship discount price .... request={}, calculate={}", purchase.getTotShipDiscount(), totOrdPrc.getTotShipCouponPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5063, EscrowApiResult.ORDER_CREATE_ERROR_5063.getMessage());
        }

        /** 5.총장바구니할인금액 **/
        if (purchase.getCartDiscountPrice() != totOrdPrc.getTotCartDiscountPrice()) {
            log.info("Invalid total cart discount price .... request={}, calculate={}", purchase.getCartDiscountPrice(), totOrdPrc.getTotCartDiscountPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5064, EscrowApiResult.ORDER_CREATE_ERROR_5064.getMessage());

        }
        /** 6.총 PG결제금액 **/
        if (orderPgPrice != createPgPrice) {
            log.info("Invalid point payment price .... request={}, calculate={}", createPgPrice, orderPgPrice);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5065, EscrowApiResult.ORDER_CREATE_ERROR_5065.getMessage());
        }

        /** 7.총 PG결제금액(Purchase **/
        if (purchase.getPgPaymentPrice() != createPgPrice) {
            log.info("Invalid pg payment price .... request={}, calculate={}", purchase.getPgPaymentPrice(), totOrdPrc.calculatePgPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5103, EscrowApiResult.ORDER_CREATE_ERROR_5103.getMessage());
        }
    }
}
