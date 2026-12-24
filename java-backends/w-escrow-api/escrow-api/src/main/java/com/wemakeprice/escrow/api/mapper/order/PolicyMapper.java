package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.api.config.db.annotation.EscrowMasterConnection;
import com.wemakeprice.escrow.common.dto.admin.MngPgDivision;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.order.api.v1.ordersheet.payment.wpay.WonderMidCondition;
import java.util.List;

/**
 * Created by dhyoo on 2017. 5. 15..
 */
@EscrowMasterConnection
public interface PolicyMapper {
    //결제 정책 별 결제수단
    PaymentPolicyApplyMethod selectPaymentPolicyApply(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    List<PaymentPolicyApplyMethod> selectPaymentPolicyApplyList(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    List<PaymentMethod> selectPaymentPolicyApplyMethodList(PaymentPolicyApplyMethod paymentPolicyApplyMethod);
    List<PaymentMethod> selectPaymentMethod(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    MngPgDivision selectPaymentPgDivisionPolicy(PaymentPolicyMethodResponse paymentPolicyMethodResponse);
    String selectWonderMid(WonderMidCondition wonderMidCondition);
    int selectExistsIosVer(String appOsVersion);
}
