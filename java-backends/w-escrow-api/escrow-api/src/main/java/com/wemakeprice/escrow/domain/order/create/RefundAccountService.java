package com.wemakeprice.escrow.domain.order.create;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.OrderPaymentService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.order.OrderPaymentResponse;
import com.wemakeprice.escrow.common.dto.payment.AccountDto;
import com.wemakeprice.escrow.common.dto.payment.BankAccountVerifyParam;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.Refund;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.wemakeprice.escrow.common.Constants.REFUND_TYPE_ACCOUNT;
import static com.wemakeprice.escrow.common.Constants.USER_TYPE_3;

@Slf4j
@Component
public class RefundAccountService {
    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private OrderPaymentService orderPaymentService;

    /**
     * 환불계좌 정보 검증 및 환불 수단 등록
     *
     * @param paymentOrder
     */
    public void validateAndSave(PaymentOrder paymentOrder) throws Exception {

        Refund refund = paymentOrder.getRefund();
        User user = paymentOrder.getUser();

        if (EscrowStringUtils.isEmpty(refund) || EscrowStringUtils.isEmpty(refund.getRefundType())) {
            // 환불 수단에 대한 정보가 없을 경우 리턴
            return;
        }

        AccountDto accountDto = refund.getAccountDto();
        // 환불 계좌 등록일 경우에만 유효 체크.
        if (refund.getRefundType().equals(REFUND_TYPE_ACCOUNT)) {
            if (EscrowStringUtils.isEmpty(accountDto.getAccountNumber()) || EscrowStringUtils.isEmpty(accountDto.getBankCode()) || EscrowStringUtils.isEmpty(accountDto.getUserName())) {
                log.info(" - 환불계좌 정보에 빈값");
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5091, EscrowApiResult.ORDER_CREATE_ERROR_5091.getMessage());
            }

            String userName = user.getUserName();
            boolean isCompanyName = false;
            //사업자 회원과 비회원의 이름 비교는 달리 한다
            if (user.getUserType() == USER_TYPE_3) {   // 사업자
                userName = EscrowStringUtils.isEmpty(user.getCompanyName()) ? user.getUserName() : user.getCompanyName();
                isCompanyName = true;
            }

            if (!EscrowStringUtils.NVL(userName).equals(accountDto.getUserName())) {
                if (isCompanyName) {
                    log.info(" - 환불계좌명과 사업자명이 일치하지 않음 userName={}, requestUserName={}", userName, accountDto.getUserName());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5092, EscrowApiResult.ORDER_CREATE_ERROR_5092.getMessage());
                } else {
                    log.info(" - 환불계좌명과 주문자명이 일치하지 않음");
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5093, EscrowApiResult.ORDER_CREATE_ERROR_5093.getMessage());
                }
            }

            if (accountDto.getAccountNumber().equals(user.getBankAccountNo()) && accountDto.getBankCode().equals(user.getBankCode())) {
                if (!refund.getRefundType().equals(user.getRefundType())) {
                    userInfoService.addOrModifyAccountAndRefundType(user, refund);
                }
                // 기등록 된 정보와 같으면 리턴
                return;
            }

            try {
                // 계좌 인증
                BankAccountVerifyParam verifyParam = new BankAccountVerifyParam();
                verifyParam.setBankAccount(accountDto.getAccountNumber());
                verifyParam.setDepositor(accountDto.getUserName());
                verifyParam.setBankCd(accountDto.getBankCode());

                OrderPaymentResponse orderPaymentResponse = orderPaymentService.checkValidBankAccount(verifyParam);
                if (EscrowStringUtils.isEmpty(orderPaymentResponse) || !"SUCCESS".equals(orderPaymentResponse.getReceiveMessage())) {
                    log.warn("[{}]환불계좌 일치 하지 않음. {}, {}, {}", user.getMid(), accountDto.getAccountNumber(), accountDto.getUserName(), accountDto.getBankCode());
                    throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5094, EscrowApiResult.ORDER_CREATE_ERROR_5094.getMessage());
                }
            } catch (Exception e) {
                log.warn("[{}]환불계좌 일치 하지 않음. {}, {}, {}", user.getMid(), accountDto.getAccountNumber(), accountDto.getUserName(), accountDto.getBankCode());
                throw new InvalidRequestParameterException(EscrowApiResult.ORDER_CREATE_ERROR_5094, EscrowApiResult.ORDER_CREATE_ERROR_5094.getMessage());
            }
        }
        userInfoService.addOrModifyAccountAndRefundType(user, refund);
    }
}
