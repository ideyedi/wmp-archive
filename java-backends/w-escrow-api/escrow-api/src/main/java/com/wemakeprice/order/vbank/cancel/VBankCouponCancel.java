package com.wemakeprice.order.vbank.cancel;

import com.wemakeprice.escrow.api.mapper.order.ExternalOrderMapper;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.support.coupon.CouponAdaptor;
import com.wemakeprice.escrow.support.coupon.RemoteCouponUse;
import com.wemakeprice.escrow.support.vertical.benefit.VBenefitAdaptor;
import com.wemakeprice.green.web.client.header.WmpAppName;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
@Component
public class VBankCouponCancel {

    private final ExternalOrderMapper externalOrderMapper;
    private final CouponAdaptor couponAdaptor;
    private final VBenefitAdaptor vBenefitAdaptor;

    public void cancel(long mid, long purchaseNo) {
        List<OrderDiscount> orderDiscountList = externalOrderMapper.selectOrderDiscount(purchaseNo);
        // 사용된 쿠폰이 존재할경우
        List<RemoteCouponUse> remoteCouponUseList = Optional.ofNullable(orderDiscountList)
                .orElse(Collections.emptyList()).stream()
                .map(discountCoupon ->
                        new RemoteCouponUse(discountCoupon.getCouponNo(),
                                discountCoupon.getDiscountPrice(), discountCoupon.getIssueNo())
                )
                .filter(d -> d.getIssueNo() > 0L && d.getCouponNo() > 0L)
        .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(remoteCouponUseList)) {
            return;
        }

        // 쿠폰사용여부 미사용으로 변경
        try {
            Purchase purchase = externalOrderMapper.selectPurchase(purchaseNo);
            if (WmpAppName.W_Style.equals(purchase.getAppNm())) {
                vBenefitAdaptor.cancel(mid, remoteCouponUseList);
            } else {
                couponAdaptor.cancel(mid, remoteCouponUseList);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }
}
