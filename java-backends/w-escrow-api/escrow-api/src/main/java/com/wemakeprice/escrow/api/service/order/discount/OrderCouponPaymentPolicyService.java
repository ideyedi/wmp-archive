package com.wemakeprice.escrow.api.service.order.discount;

import com.wemakeprice.escrow.api.service.order.OrderPolicyService;
import com.wemakeprice.escrow.api.service.user.UserInfoService;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyApplyMethod;
import com.wemakeprice.escrow.common.dto.admin.PaymentPolicyMethodResponse;
import com.wemakeprice.escrow.common.dto.cart.CartCouponPath;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponPaymentPolicy;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.user.UserClassifyType;
import java.util.ArrayList;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
public class OrderCouponPaymentPolicyService {

    private OrderPolicyService orderPolicyService;
    private UserInfoService userInfoService;

    public OrderCouponPaymentPolicy get(OrderCouponParam orderCouponParam, List<CartCouponPath> orderCoupons) {

        //우선순위 가장 높은 결제정책 조회
        PaymentPolicyMethodResponse paymentPolicyMethodResponse = paymentPolicyParamSetting(orderCoupons, orderCouponParam);
        PaymentPolicyApplyMethod paymentPolicyApplyMethod = orderPolicyService.selectPaymentPolicyApplyMethodList(paymentPolicyMethodResponse);

        //우선순위 결제수단 조회
        return new OrderCouponPaymentPolicy(paymentPolicyApplyMethod.getCardPaymentMethodList(), getUserClassifyType(orderCouponParam));
    }

    /**
     * 우선순위 결제수단 조회용 Param Setting
     *
     * @return
     */
    private PaymentPolicyMethodResponse paymentPolicyParamSetting(List<CartCouponPath> cartCouponPathList, OrderCouponParam orderCouponParam) {

        List<Long> prodNoList = new ArrayList<>();
        List<Integer> lCateList = new ArrayList<>();
        List<Integer> mCateList = new ArrayList<>();
        List<Integer> sCateList = new ArrayList<>();
        List<Integer> dCateList = new ArrayList<>();

        for (CartCouponPath cartCouponPath : cartCouponPathList) {
            prodNoList.add(cartCouponPath.getProdNo());
            lCateList.add(cartCouponPath.getLcateCd());
            mCateList.add(cartCouponPath.getMcateCd());
            sCateList.add(cartCouponPath.getScateCd());
            dCateList.add(cartCouponPath.getDcateCd());
        }

        PaymentPolicyMethodResponse paymentPolicyMethodResponse = new PaymentPolicyMethodResponse();
        //우선순위 결제수단 조회용 Parameter Setting
        paymentPolicyMethodResponse.setProdNoList(prodNoList);
        paymentPolicyMethodResponse.setLcateList(lCateList);
        paymentPolicyMethodResponse.setMcateList(mCateList);
        paymentPolicyMethodResponse.setScateList(sCateList);
        paymentPolicyMethodResponse.setDcateList(dCateList);
        //우선순위 가장 높은 결제정책 조회를 위한 Parameter 세팅.

        paymentPolicyMethodResponse.setChannelId(orderCouponParam.getAffiliateCd());
        paymentPolicyMethodResponse.setUserAgentType(orderCouponParam.getUserAgentType());

        return paymentPolicyMethodResponse;
    }

    private UserClassifyType getUserClassifyType(OrderCouponParam orderCouponParam) {
        try {
            if (orderCouponParam.getMid() > 0) {
                User user = userInfoService.userInfo(orderCouponParam.getMid());
                return UserClassifyType.get(user.getUserClassify());
            }
        } catch (Exception e) {
            log.warn("OrderSheetDiscountRequestFactory userInfoService.userInfo error > mid[{}]", orderCouponParam.getMid());
        }
        return null;
    }
}
