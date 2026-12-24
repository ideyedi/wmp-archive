package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowSlaveConnection;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;

import java.util.List;

@EscrowSlaveConnection
public interface PolicySlaveMapper {
    List<PaymentPolicyApplyMethod> selectSlavePaymentPolicyApplyList(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    MngPgDivision selectSlavePaymentPgDivisionPolicy(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    PaymentPolicyApplyMethod selectSlavePaymentPolicyApply(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    List<PaymentMethod> selectSlavePaymentPolicyApplyMethodList(PaymentPolicyApplyMethod paymentPolicyApplyMethod);
    List<PaymentMethod> selectSlavePaymentMethod(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
}
