package com.wemakeprice.order.api.v1.ordersheet.payment.policy;

import com.wemakeprice.order.adaptor.v1.ordersheet.user.ParentMethodCd;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;

/**
 * 일반 결제 탭
 * 비노출 처리된 결제수단으로 인해, 저장/디폴트 결제수단을 노출할 수 없을 경우, 우선순위에 따라 디폴트 노출함
 * (신용카드>무통장입금>실시간>휴대폰결제>간편결제)
 */
@Deprecated // TODO 결제수단 노출방식 개선 이후 삭제
public enum PriorityParentMethodDisplayPolicy {

    CARD(ParentMethodCd.CARD),
    VBANK(ParentMethodCd.VBANK),
    RBANK(ParentMethodCd.RBANK),
    PHONE(ParentMethodCd.PHONE),
    EASY(ParentMethodCd.EASY);

    @Getter
    private final ParentMethodCd parentMethodCd;

    PriorityParentMethodDisplayPolicy(ParentMethodCd parentMethodCd) {
        this.parentMethodCd = parentMethodCd;
    }

    private static final List<ParentMethodCd> POLICY_LIST = Arrays.stream(values())
        .map(PriorityParentMethodDisplayPolicy::getParentMethodCd)
        .collect(Collectors.toList());

    public static List<ParentMethodCd> getPolicyList() {
        return POLICY_LIST;
    }
}