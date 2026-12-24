package com.wemakeprice.escrow.api.service.slave.order;

import com.wemakeprice.escrow.api.mapper.order.PolicyMapper;
import com.wemakeprice.escrow.api.mapper.order.PolicySlaveMapper;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@RequiredArgsConstructor
@Service
public class OrderPolicySlaveService {

    private final PolicyMapper policyMapper;
    private final PolicySlaveMapper policySlaveMapper;

    /**
     * 상품,카테고리에 해당되는 모든 결제정책을 가져온다
     */
    public List<PaymentPolicyApplyMethod> selectPaymentPolicyApplyList(PaymentPolicyMethodResponse paymentPolicyMethodResponse) {

        List<PaymentPolicyApplyMethod> paymentPolicyApplyMethod;
        try {
            paymentPolicyApplyMethod = policySlaveMapper.selectSlavePaymentPolicyApplyList(paymentPolicyMethodResponse);
        } catch (Exception e) {
            log.error("[ORDER_POLICY_SLAVE_SERVICE] selectPaymentPolicyApplyList slave error {}", paymentPolicyMethodResponse, e);
            paymentPolicyApplyMethod = policyMapper.selectPaymentPolicyApplyList(paymentPolicyMethodResponse);
        }

        return paymentPolicyApplyMethod;
    }

    /**
     * 결제정책 따른 PG 배분율 조회
     */
    public MngPgDivision selectPaymentPgDivisionPolicy(PaymentPolicyMethodResponse paymentPolicyMethodResponse) {

        MngPgDivision mngPgDivision;
        try {
            mngPgDivision = policySlaveMapper.selectSlavePaymentPgDivisionPolicy(paymentPolicyMethodResponse);
        } catch (Exception e) {
            log.error("[ORDER_POLICY_SLAVE_SERVICE] selectPaymentPgDivsionPolicy slave error {}", paymentPolicyMethodResponse, e);
            mngPgDivision = policyMapper.selectPaymentPgDivisionPolicy(paymentPolicyMethodResponse);
        }

        return mngPgDivision;
    }

    /**
     * selectPaymentPolicyApplyMethodList
     * 결제정책 우선순위의 결제수단을 가져온다
     * slaveMaseterService for policyMapper.selectPaymentPolicyApply
     */
    public PaymentPolicyApplyMethod selectPaymentPolicyApply(PaymentPolicyMethodResponse paymentPolicyMethodResponse) {

        PaymentPolicyApplyMethod paymentPolicyApplyMethod;
        try {
            paymentPolicyApplyMethod = policySlaveMapper.selectSlavePaymentPolicyApply(paymentPolicyMethodResponse);
        } catch (Exception e) {
            log.error("[ORDER_POLICY_SLAVE_SERVICE] selectSlavePaymentPolicyApply slave error {}", paymentPolicyMethodResponse, e);
            paymentPolicyApplyMethod = policyMapper.selectPaymentPolicyApply(paymentPolicyMethodResponse);
        }

        return paymentPolicyApplyMethod;
    }

    /**
     * selectPaymentPolicyApplyMethodList
     * 결제정책 우선순위의 결제수단을 가져온다
     * slaveMaseterService for policyMapper.selectSlavePaymentPolicyApplyMethodList
     */
    public List<PaymentMethod> selectPaymentPolicyApplyMethodList(PaymentPolicyApplyMethod paymentPolicyApplyMethod) {

        List<PaymentMethod> paymentMethodList;
        try {
            paymentMethodList = policySlaveMapper.selectSlavePaymentPolicyApplyMethodList(paymentPolicyApplyMethod);
        } catch (Exception e) {
            log.error("[ORDER_POLICY_SLAVE_SERVICE] selectSlavePaymentPolicyApplyMethodList slave error {}", paymentPolicyApplyMethod, e);
            paymentMethodList = policyMapper.selectPaymentPolicyApplyMethodList(paymentPolicyApplyMethod);
        }

        return paymentMethodList;
    }

    /**
     * selectPaymentPolicyApplyMethodList
     * 결제정책 우선순위의 결제수단을 가져온다
     * slaveMaseterService for policyMapper.selectPaymentMethod
     */
    public List<PaymentMethod> selectPaymentMethod(PaymentPolicyMethodResponse paymentPolicyMethodResponse) {

        List<PaymentMethod> paymentMethodList;
        try {
            paymentMethodList = policySlaveMapper.selectSlavePaymentMethod(paymentPolicyMethodResponse);
        } catch (Exception e) {
            log.error("[ORDER_POLICY_SLAVE_SERVICE] selectPaymentMethod slave error {}", paymentPolicyMethodResponse, e);
            paymentMethodList = policyMapper.selectPaymentMethod(paymentPolicyMethodResponse);
        }

        return paymentMethodList;
    }
}
