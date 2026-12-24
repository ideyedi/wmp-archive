package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PgKind;
import com.wemakeprice.escrow.common.dto.order.RtnPg;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

import static com.wemakeprice.escrow.common.dto.admin.PgKind.INICIS;
import static com.wemakeprice.order.LogMarker.ORDER_SHEET_INFO;

@Slf4j
@Component
@RequiredArgsConstructor
public class VBankDivisionPolicyService {
    private final OrderPolicyService orderPolicyService;

    /**
     * 무통장 PG 배분로직
     */
    public void setVBankPgDivisionPolicy(OrderRequest orderRequest) {
        // 외환,수협,SC제일,씨티,광주은행 일 경우 이니시스로 고정
        final String[] VBANK_ONLY_INICIS = {"W005", "W007", "W023", "W027", "W034"};
        PaymentOrder paymentOrder = orderRequest.getPaymentOrder();

        if (paymentOrder.getPayment().getParentMethodCd().equals(ParentMethodCd.VBANK) && Stream.of(VBANK_ONLY_INICIS).anyMatch(x -> x.equals(paymentOrder.getPayment().getMethodCd()))) {
            paymentOrder.getPayment().setPgKind(INICIS);
            paymentOrder.getPayment().setPgMid(INICIS.getPgName());
        }


        // PG결제금액이 0보다 큰경우,
        if (orderRequest.getPurchase().getPgPaymentPrice() > 0) {

            log.info(ORDER_SHEET_INFO, "[getVBankPgDivisionPolicy]ParentMethodCd :{}", orderRequest.getPayment().getParentMethodCd());
            // 무통장 결제수단 일경우, PG배분로직 수행
            if (orderRequest.getPayment().getParentMethodCd().equals(ParentMethodCd.VBANK)) {

                if (EscrowStringUtils.isEmpty(orderRequest.getPayment().getPgKind())) {
                    RtnPg rtnPg = orderPolicyService.getPgDivisionPolicy(orderRequest.getPaymentOrder(), orderRequest.getMid());

                    if (EscrowStringUtils.isNotEmpty(rtnPg)) {
                        log.info(ORDER_SHEET_INFO, "[getVBankPgDivisionPolicy]rtnPg :{}", rtnPg);
                        orderRequest.getPayment().setPgKind(PgKind.getPgKindName(rtnPg.getPgKind()));
                        orderRequest.getPayment().setPgMid(rtnPg.getMid());
                    } else {
                        log.error(ORDER_SHEET_INFO, "[getVBankPgDivisionPolicy]rtnPg is Null!! paymentOrder : {}", orderRequest.getPaymentOrder());
                    }
                } else {
                    // 외환,수협,SC제일,씨티,광주은행 일 경우 이니시스로 고정, VBANK_ONLY_INICIS = {"W005", "W007", "W023", "W027", "W034"}
                    log.info(ORDER_SHEET_INFO, "[getVBankPgDivisionPolicy]pgKind :{}, methodCd:{}", orderRequest.getPayment().getPgKind(), orderRequest.getPayment().getMethodCd());
                }
            }
        }
    }
}
