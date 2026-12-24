package com.wemakeprice.order.create.validator.cashReceipt;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;


/**
 * 현금영수증 유형
 */
@Slf4j
@Getter
@RequiredArgsConstructor
public enum CashReceiptType {

    M(CashReceiptUsageType.RP, "휴대폰번호"),
    C(CashReceiptUsageType.RP, "현금영수증카드번호"),
    V(CashReceiptUsageType.RS, "사업자번호");

    private final CashReceiptUsageType usageType;
    private final String description;

    public static CashReceiptType find(String name) {
        try {
            return CashReceiptType.valueOf(name);
        } catch (Exception e) {
            log.error("CashReceiptType ValueOf Error. request value : {}", name);
            throw new IllegalArgumentException("현금영수증 유형이 올바르지 않습니다.");
        }
    }


    /**
     * 현금영수증 용도
     */
    @Slf4j
    @RequiredArgsConstructor
    public enum CashReceiptUsageType {

        RP("개인소득공제용"),
        RS("사업자증빙용"),
        RN("신청안함") {
            @Override
            public void validate(CashReceiptType cashReceiptType, String cashReceiptNo) {
                // there is nothing to do
            }
        };

        private final String description;

        public void validate(CashReceiptType cashReceiptType, String cashReceiptNo) {
            if (cashReceiptType == null || cashReceiptType.getUsageType() != this) {
                log.error("UsageType of CashReceiptType Error. CashReceiptUsageType : {}, CashReceiptType : {}", this, cashReceiptType);
                throw new IllegalArgumentException("현금영수증 유형의 용도가 올바르지 않습니다.");
            }

            if (StringUtils.isBlank(cashReceiptNo)) {
                throw new IllegalArgumentException("현금영수증 요청번호를 입력해주세요.");
            }
        }

        public static CashReceiptUsageType find(String name) {
            try {
                return CashReceiptUsageType.valueOf(name);
            } catch (Exception e) {
                log.error("CashReceiptUsageType ValueOf Error. request value : {}", name);
                throw new IllegalArgumentException("현금영수증 용도가 올바르지 않습니다.");
            }
        }
    }
}
