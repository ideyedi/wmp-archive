package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.verification.TotalOrderPrice;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TotalPriceChecker {
    /**
     * 포인트 인증 완료 후 주문서요청 금액과 주문생성 게산 금액이 동일한지 비교
     *
     * @param paymentOrder
     * @param totOrdPrc
     */
    public void check(PaymentOrder paymentOrder, TotalOrderPrice totOrdPrc) {
        Purchase purchase = paymentOrder.getPurchase();
        // PG결제금액 검증
        long orderPgPrice = purchase.getTotProdPrice() + purchase.getTotShipPrice() -
                purchase.getTotProdDiscount() - purchase.getTotShipDiscount() - purchase.getCartDiscountPrice() - purchase.getPointPaymentPrice();

        long createPgPrice = totOrdPrc.getTotProdPrice() + totOrdPrc.getTotShipPrice() -
                totOrdPrc.getTotProdCouponPrice() - totOrdPrc.getTotShipCouponPrice() - totOrdPrc.getTotCartDiscountPrice() - totOrdPrc.getTotPointPrice();

        /** 1.생성 PG결제금액, 주문서 PG결제금액 비교 **/
        if (orderPgPrice != createPgPrice) {
            log.info(" - 최종결제금액 생성:{}, 주문서:{}", createPgPrice, orderPgPrice);
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5104, EscrowApiResult.ORDER_CREATE_ERROR_5104.getMessage());
        }

        /** 2. 생성 Point사용금액, 주문서 Point사용금액 비교 **/
        if (purchase.getPointPaymentPrice() != totOrdPrc.getTotPointPrice()) {
            log.info(" - 최종포인트금액 생성:{}, 주문서:{}", totOrdPrc.getTotPointPrice(), purchase.getPointPaymentPrice());
            throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5073, EscrowApiResult.ORDER_CREATE_ERROR_5073.getMessage());
        }

        /** 3. 0원결제(FREE)인경우 최종결제금액 체크 */
        if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.FREE)) {
            if (createPgPrice > 0) {
                log.info(" - 결제수단:{}, 주문서 결제금액:{}", paymentOrder.getPayment().getParentMethodCd().getViewName(), paymentOrder.getPayment().getAmount());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5200, EscrowApiResult.ORDER_CREATE_ERROR_5200.getMessage());
            }
        } else {
            /** 3. 0원결제외 최종결제금액 체크 */
            if (createPgPrice <= 0) {
                log.info(" - 결제수단:{}, 주문서 결제금액:{}", paymentOrder.getPayment().getParentMethodCd().getViewName(), paymentOrder.getPayment().getAmount());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5201, EscrowApiResult.ORDER_CREATE_ERROR_5201.getMessage());
            }
        }

        /** PG승인 요청 금액과 생성계산 완료값 비교 */
        if (paymentOrder.getUserAgentType() == UserAgentType.MWEB || paymentOrder.getUserAgentType() == UserAgentType.APP) {
            if (EscrowStringUtils.isNotEmpty(paymentOrder.getPgMobileSetAuth()) && EscrowStringUtils.isNotEmpty(paymentOrder.getPgMobileSetAuth().getPgAmount())
                    && createPgPrice != Long.parseLong(paymentOrder.getPgMobileSetAuth().getPgAmount())) {
                log.info(" - 모바일 PG승인요청금액 생성:{}, 주문서:{}", createPgPrice, paymentOrder.getPgMobileSetAuth().getPgAmount());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5105, EscrowApiResult.ORDER_CREATE_ERROR_5105.getMessage());
            }
        } else {
            if (EscrowStringUtils.isNotEmpty(paymentOrder.getPgSetAuth()) && EscrowStringUtils.isNotEmpty(paymentOrder.getPgSetAuth().getPgAmount())
                    && createPgPrice != Long.parseLong(paymentOrder.getPgSetAuth().getPgAmount())) {
                log.info(" - PC PG승인요청금액 생성:{}, 주문서:{}", createPgPrice, paymentOrder.getPgSetAuth().getPgAmount());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5106, EscrowApiResult.ORDER_CREATE_ERROR_5106.getMessage());
            }
        }

        /** PG승인시 검증가격 저장 **/
        totOrdPrc.setCreatePgPrice(createPgPrice);
    }
}
