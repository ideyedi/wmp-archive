package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.api.service.order.discount.paymentmethod.PaymentMethodDiscountCalculator;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.ChargeDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.CouponDiscount;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountBundle;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class OrderSheetDiscountV1Finder {

    private final OrderSheetChargeDiscountFinder orderSheetChargeDiscountFinder;
    private final OrderSheetDiscountBundlesFinder orderSheetDiscountBundlesFinder;
    private final OrderSheetCartDiscountFinder orderSheetCartDiscountFinder;
    private final OrderSheetDiscountCalculator orderSheetDiscountCalculator;
    private final PaymentMethodDiscountCalculator paymentMethodDiscountCalculator;

    public DiscountResponse find(DiscountRequest request) throws Exception {

        Predicate<CouponDiscount> filter = OrderSheetCouponFilterCondition.OR(request.getCouponFilterList());

        List<DiscountBundle> discountBundles = orderSheetDiscountBundlesFinder.find(request, filter);
        List<CouponDiscount> cartDiscounts = orderSheetCartDiscountFinder.find(request, filter);
        List<ChargeDiscountResponse> chargeDiscount = orderSheetChargeDiscountFinder.find(request);

        DiscountResponse response = new DiscountResponse();
        response.setDiscountBundles(discountBundles);
        response.setCartDiscounts(cartDiscounts);
        response.setChargeDiscountList(chargeDiscount);
        response.setCouponCount(orderSheetDiscountCalculator.calculateCouponCount(discountBundles));
        response.setPaymentMethodDiscountList(paymentMethodDiscountCalculator.calculate(discountBundles, cartDiscounts));

        return response;
    }
}
