package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderMapper;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.Payment;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentStatus;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.ActiveProfile;
import java.util.EnumSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class OrderCreateInputValidator {

    private static final Set<ParentMethodCd> NO_PAYMENT_METHODS = EnumSet.of(ParentMethodCd.VBANK, ParentMethodCd.FREE);

    private final ActiveProfile activeProfile; // PG정보 변조 구별하기 위해 필요
    private final OrderMapper orderMapper;

    /**
     * paymentOrder 검증 및 셋팅
     */
    public void validationPaymentOrder(PaymentOrder paymentOrder) {
        // MOBILE 일 경우에만 검증 (pgMobileSetAuth 관련)
        if (paymentOrder.getUserAgentType() != UserAgentType.APP && paymentOrder.getUserAgentType() != UserAgentType.MWEB) {
            return;
        }
        checkPayment(paymentOrder);

        // pgMobileSetAuth 객체 빈 값 체크
        checkPgMobileSetAuth(paymentOrder);

    }

    private void checkPayment(PaymentOrder paymentOrder) {
        // 1. payment 빈 값 체크
        if (paymentOrder.getPayment() != null) {
            return;
        }

        // pgMobileSetAuth 빈 값 체크
        if (paymentOrder.getPgMobileSetAuth() == null) {
            log.info("validation fail ... pgMobileSetAuth is null");
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5108);
        }
        // pgOid 빈 값 체크
        String pgOid = paymentOrder.getPgMobileSetAuth().getPgOid();
        if (StringUtils.isBlank(pgOid)) {
            log.info("validation fail ... pgMobileSetAuth.pgOid is null = {}", paymentOrder.getPgMobileSetAuth());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5108);
        }
        // 주문생성 중복 체크
        Payment payment = orderMapper.selectPaymentByOid(pgOid);
        if (payment != null && PaymentStatus.F3 == payment.getPaymentStatus()) {
            log.info("validation fail ... 완료된 주문 존재 - pgOid={}", pgOid);
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5109);
        }
        // 진행불가 Exception
        log.info("validation fail ... 진행불가 Exception");
        throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5108);
    }

    private void checkPgMobileSetAuth(PaymentOrder paymentOrder) {
        // 2. pgMobileSetAuth 가 없는 무통장과 0원결제는 제외
        if (NO_PAYMENT_METHODS.contains(paymentOrder.getPayment().getParentMethodCd())) {
            return;
        }
        if (paymentOrder.getPgMobileSetAuth() == null) {
            log.info("validation fail ... pgMobileSetAuth is null");
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5114);
        }

        // pgMobileSetAuth 필드(pgKind, pgMid) 빈 값 체크
        if (paymentOrder.getPgMobileSetAuth().getPgKind() == null || paymentOrder.getPgMobileSetAuth().getPgMid() == null) {
            log.info("validation fail ... pgMobileSetAuth 이상 pgKind={}, pgMid={}", paymentOrder.getPgMobileSetAuth().getPgKind(), paymentOrder.getPgMobileSetAuth().getPgMid());
            throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5114);
        }
        // 운영일 때만 pgMobileSetAuth 필드(pgKind, pgMid) 변조 체크
        if (activeProfile.isProduction()) {
            if (paymentOrder.getPayment().getPgKind() != paymentOrder.getPgMobileSetAuth().getPgKind()) {
                log.info("validation fail ... pgMobileSetAuth 이상 [요청 pgKind={}, 승인 pgKind={}]", paymentOrder.getPayment().getPgKind(), paymentOrder.getPgMobileSetAuth().getPgKind());
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5114);
            }

            if (!paymentOrder.getPgMobileSetAuth().getPgMid().equals(paymentOrder.getPayment().getPgMid())) {
                log.info("validation fail ... pgMobileSetAuth 이상 [요청 pgMid={}, 승인 pgMid={}]", paymentOrder.getPayment().getPgMid(), paymentOrder.getPgMobileSetAuth().getPgMid());
                throw InvalidRequestParameterException.create(EscrowApiResult.ORDER_CREATE_ERROR_5114);
            }
        }
    }
}
