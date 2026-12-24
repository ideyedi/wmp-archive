package com.wemakeprice.escrow.common.dto.benefit.coupon;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.DiscountRule;
import com.wemakeprice.order.user.UserClassifyType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.wemakeprice.escrow.common.Constants.isTrue;
import static com.wemakeprice.escrow.common.dto.payment.EasyPaymentMethodCd.WDPY;

@Slf4j
@Data
public class CouponOrderCartGetDto implements DiscountRule {

    private long issueNo;
    private String issueDt;
    private int couponNo;
    private String couponNm;
    private String couponPurpose;
    private String couponType;
    private String applyType;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private String validType;
    private String validStartDt;
    private String validEndDt;
    private String validDay;
    private String validDiffDay;
    private String couponEndDt;
    private String applyScope;
    private String applyCd;
    public String parentMethodCd;
    private String paymentMethod;
    public String paymentMethodNm;
    private String isApplyPc;
    private String isApplyApp;
    private String isApplyMw;
    private int shareWmp;
    private int shareSeller;
    private int shareCard;
    private int shareOther;
    private String chgDt;
    private String wpayYn;
    private String firstBuyLimit;

    private List<Long> prodNoList;

    public boolean isApplyPc() {
        return "Y".equals(isApplyPc);
    }

    public boolean isApplyApp() {
        return "Y".equals(isApplyApp);
    }

    public boolean isApplyMw() {
        return "Y".equals(isApplyMw);
    }

    public boolean isApply(UserAgentType userAgentType) {
        if (userAgentType == UserAgentType.APP) {
            return isApplyApp();
        } else if (userAgentType == UserAgentType.MWEB) {
            return isApplyMw();
        } else if (userAgentType == UserAgentType.PC) {
            return isApplyPc();
        } else {
            return false;
        }
    }

    public boolean isApplicable(OrderCouponPaymentPolicy orderCouponPaymentPolicy) {
        if (isTrue(getWpayYn())) {
            return orderCouponPaymentPolicy.getMethodCd().contains(WDPY.getCode());
        }

        // 위메프페이 결제수단 쿠폰인경우,
        if (WDPY.getCode().equals(getPaymentMethod())) { // 위메프페이 결제이면서
            // 위메프페이 결제수단이 존재하는경우
            return UserClassifyType.NORMAL.equals(orderCouponPaymentPolicy.getUserClassifyType()) && // 일반회원이면서
                    orderCouponPaymentPolicy.getMethodCd().contains(getPaymentMethod());
        }

        return orderCouponPaymentPolicy.getMethodCd().contains(getPaymentMethod()) || StringUtils.isEmpty(getPaymentMethod());
    }

    public String getValidDiffDay() {
        return DiffDay.INSTANCE.get(validType, validDiffDay);

    }

    public String getMobCouponEndDt() {
        if (getCouponEndDt() == null) {
            return null;
        }
        /** 모바일 쿠폰종료일시 노출용 couponEndDt를 이용하여 mm/dd HH:mm 형식으로 변환한다.**/
        return DateTimeUtils.parseDate(DateTimeUtils.parseDate(getCouponEndDt(), DateTimeUtils.LONG_DATE_TIME), DateTimeUtils.SHOT_DATE_TIME3);
    }

    @JsonIgnore
    @Override
    public DiscountCalculateType getDiscountCalculateType() {
        return DiscountCalculateType.fromCode(discountType);
    }
}
