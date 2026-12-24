package com.wemakeprice.order.adaptor.v1.ordersheet.payment;

import com.wemakeprice.order.adaptor.v1.ordersheet.app.AppInfo;
import com.wemakeprice.order.adaptor.v1.ordersheet.user.UserClassifyType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Setter
@Getter
public class OrderSheetPaymentRequest {
    private long mid;
    private UserClassifyType userClassifyType;

    // policyMapper.selectPaymentPolicyApplyMethodList conditions
    private AppInfo appInfo;
    private boolean containNpuRpu; // exceptVBankYn

    // policyMapper.selectPaymentPolicyApply conditions
    private List<Long> prodNoList;
    private List<Integer> lcateList;
    private List<Integer> mcateList;
    private List<Integer> scateList;
    private List<Integer> dcateList;
    private Long channelId;

    private String platform;
    private String appVersion;
}