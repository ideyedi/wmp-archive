package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.payment.PaymentSeed;
import com.wemakeprice.escrow.support.shipping.ShippingAdaptor;
import com.wemakeprice.escrow.support.shipping.dto.MonthAchievement;
import com.wemakeprice.escrow.support.wmember.MemberAdaptor;
import com.wemakeprice.escrow.support.wmember.dto.Grade;
import com.wemakeprice.escrow.support.wmember.dto.InnerGrade;
import com.wemakeprice.escrow.support.wmember.dto.Membership;
import com.wemakeprice.escrow.support.wmember.dto.MembershipPeriodRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Created by jcwon on 2021- 4- 22.
 */

@RequiredArgsConstructor
@Slf4j
@Service
public class OrderMembershipLogic {

    private static final long VIP_MIN_PURCHASE_AMOUNT = 200_000L;
    private static final int VIP_MIN_PURCHASE_COUNT = 3;
    private static final String NEXT_MONTH_ONE_DAY_TIME_WHEN_VIP_PERIOD_EXPIRE = "07:59:59";

    private final MemberAdaptor memberAdaptor;
    private final ShippingAdaptor shippingAdaptor;

    public Membership findMembershipForOrder(long mid) {
        Membership membership;
        try {
            Optional<Membership> opMemberShip = memberAdaptor.getMemberShip(mid);
            membership = opMemberShip.orElse(createDefaultMembership(mid));
        } catch (IOException | NullPointerException e) {
            log.error("Finding membership is failed", e);
            membership = createDefaultMembership(mid);
        }
        log.debug("{}", membership);
        return membership;
    }

    public Membership createDefaultMembership(long mid) {
        Membership membership = new Membership();
        membership.setMemberId(mid);
        membership.setGrade(Grade.FAMILY);
        membership.setInnerGrade(InnerGrade.STD);
        return membership;
    }

    /* VIP 실시간 승급 */
    public void promoteToVipIfAchievement(PaymentOrder paymentOrder, String currentInnerGrade, long mid) {
        try {

            // 계좌 이체의 경우 대상 제외
            if (ParentMethodCd.VBANK == paymentOrder.getPayment().getParentMethodCd()) {
                return;
            }

            InnerGrade innerGrade = InnerGrade.valueOf(currentInnerGrade);
            if (innerGrade == InnerGrade.VIP) {
                log.debug("Skip Realtime Vip Advancement. {}'s VIP", mid);
                return;
            }

            Optional<MonthAchievement> monthlyAchievement = shippingAdaptor.getMonthlyAchievement(mid, (int) paymentOrder.getPurchase().getPurchaseNo());
            MonthAchievement monthAchievement = monthlyAchievement.orElse(new MonthAchievement());
            PaymentSeed paymentSeed = paymentOrder.getPaymentSeed();
            long pgAmount = paymentSeed.getPgAmount();
            long pgAmountSum = pgAmount + monthAchievement.getMonthlyPurchaseAmount();

            if (pgAmountSum >= VIP_MIN_PURCHASE_AMOUNT) {
                promoteToVip(mid);
                log.info("{} is Advanced VIP. New PG Amount : [{}] & Accumulate Amount : [{}] = {}", mid, pgAmount,
                        monthAchievement.getMonthlyPurchaseAmount(), pgAmountSum);
                return;
            }

            int purchaseCount = monthAchievement.getMonthlyPurchaseCount() + 1;
            if (purchaseCount >= VIP_MIN_PURCHASE_COUNT) {
                promoteToVip(mid);
                log.info("{} is Advanced VIP. Purchase Count : {}", mid, purchaseCount);
                return;
            }

            log.debug("{} has not yet met the condition VIP. PG Amount : {}, Purchase Count : {}", mid, pgAmountSum, purchaseCount);
        } catch (Exception e) {
            log.info(e.getMessage(), e);
        }
    }


    private void promoteToVip(long mid) throws IOException {
        LocalDate nextMonthLocalDate = LocalDate.now().plusMonths(1);
        LocalDate reviseFirstDayOfMonth = nextMonthLocalDate.withDayOfMonth(1);

        String endDate =
                reviseFirstDayOfMonth.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "T" + NEXT_MONTH_ONE_DAY_TIME_WHEN_VIP_PERIOD_EXPIRE;
        String startDate = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        MembershipPeriodRequest request = new MembershipPeriodRequest();
        request.setInnerGrade(InnerGrade.VIP);
        request.setStartDate(startDate.substring(0, 19));
        request.setEndDate(endDate);

        memberAdaptor.updateMemberShipInnerGrade(mid, request);
    }
}
