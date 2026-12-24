package com.wemakeprice.order.api.v1.ordersheet.payment;

import com.wemakeprice.escrow.api.service.order.SlaveMasterService;
import com.wemakeprice.escrow.common.dto.admin.CardFreeInterest;
import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.admin.PaymentMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.FREE_INTEREST_USE;
import static java.util.stream.Collectors.toList;

@Deprecated // TODO: 결제수단 노출방식 개선 후 삭제 예정
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderSheetCardFreeInterestDecider {
    private final SlaveMasterService slaveMasterService;

    public void setFreeInterest(PaymentPolicyApplyMethod paymentPolicyApplyMethod) throws Exception {
        // 무이자 지원하는 경우,
        if (FREE_INTEREST_USE.equals(paymentPolicyApplyMethod.getIsFreeInterest()) && EscrowStringUtils.isNotEmpty(paymentPolicyApplyMethod.getPaymentMethod())) {
            List<PaymentMethod> paymentMethodList = paymentPolicyApplyMethod.getPaymentMethod();
            boolean isCardMethod = paymentMethodList.stream().anyMatch(p -> p.getParentMethodCd().equals(ParentMethodCd.CARD.getName()));

            // 신용카드 결제수단이 존재하고
            if (isCardMethod) {
                List<CardFreeInterest> cardFreeInterestList = slaveMasterService.getAllCardFreeInterest(DateTimeUtils.getCurrentYyyymm() + "01");
                // 신용카드 무이자할부 정보가 존재하고
                if (EscrowStringUtils.isNotEmpty(cardFreeInterestList)) {
                    // 할부개월수 설정
                    StringBuilder logInfo = new StringBuilder();
                    paymentMethodList.stream().filter(p -> p.getParentMethodCd().equals(ParentMethodCd.CARD.getName()))
                            .map(paymentMethod -> {
                                for (CardFreeInterest cardFreeInterest : cardFreeInterestList) {
                                    // 무이자할부개월수가 존재하면 설정
                                    if (paymentMethod.getMethodCd().equals(cardFreeInterest.getMethodCd())) {
                                        paymentMethod.setWmpCardFree(cardFreeInterest.getWmpInterset());
                                        logInfo.append("{ ").append(paymentMethod.getMethodNm()).append("|").append(paymentMethod.getMethodCd()).append(" - ").append(paymentMethod.getWmpCardFree()).append(" }\n");
                                        break;
                                    }
                                }
                                return paymentMethod;
                            }).collect(toList());
                }
            }
        }
    }
}
