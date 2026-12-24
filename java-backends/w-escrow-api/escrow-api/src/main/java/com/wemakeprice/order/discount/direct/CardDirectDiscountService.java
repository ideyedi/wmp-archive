package com.wemakeprice.order.discount.direct;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.ProductDiscountRate;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;
import com.wemakeprice.order.discount.DiscountCalculateRule;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.coupon.temp.CouponRequestContext;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.COUPON_DISCOUNT_TYPE_RATE;

@Slf4j
@Component
@AllArgsConstructor
public class CardDirectDiscountService {
    private DirectDiscountAdaptor directDiscountAdaptor;

    /**
     * 카드사즉시할인
     *
     * @throws Exception
     * @returnf
     */
    public List<DiscountOrderCardGetDto> getDiscounts(CouponRequestContext couponRequestContext) throws Exception {
        BenefitForOrderSetDto benefitForOrderSetDto = couponRequestContext.getBenefitForOrderSetDto();

        List<DiscountOrderCardGetDto> cardDiscounts = directDiscountAdaptor.getAvailableCardDiscount(DirectDiscountRequestForAvailable.create(benefitForOrderSetDto, couponRequestContext.getOrderCouponPaymentPolicy()));

        return cardDiscounts.stream()
                .filter(d -> applicable(couponRequestContext.getDiscountParams(), d))
                .collect(Collectors.toList());
    }

    /**
     * 카드사즉시할인 조회
     * 카드사즉시할인 할인금액 계산
     * (카드사즉시할인은 정률만 가지고 있음)
     * 상품가 * (카드사즉시할인율) = 상품별카드사즉시할인금액
     * 상품별카드사즉시할인금액 * 주문수량 = 카드사즉시할인금액
     * Front에서 사용가능한 형태로 변경
     *
     * @return
     */
    boolean applicable(List<DiscountParam> discountParams, DiscountOrderCardGetDto directCard) {
        DiscountPrice discountPrice = calculate(discountParams, directCard);
        if(discountPrice.discountPrice <= 0) {
            return false;
        }

        /**
         * 카드사즉시할인 제외기준
         * 1.결제수단정책 적용된 쿠폰은 결제수단 신용카드가 있는 쿠폰만
         * 2.카드사즉시할인 대상 상품 합계금액이 0원이상인 쿠폰만
         */
        return directCard.getPurchaseMin() <= discountPrice.targetOriginPrice || directCard.getPurchaseMin() == 0;
    }

    private DiscountPrice calculate(List<DiscountParam> discountParams, DiscountOrderCardGetDto directCard) {
        long totalOriginSalePrice = 0;
        long prodSalePriceRateAmt = 0;
        //카드사즉시할인 1개에 대한 할인금액을 계산한다.
        for (DiscountParam cardDiscountParam : discountParams) {
            ProductDiscountRate productDiscountRate = directCard.getProductDiscountRateByProductNo(cardDiscountParam.getProdNo());

            if (productDiscountRate != null && cardDiscountParam.getProdNo() == productDiscountRate.getProdNo()) {
                totalOriginSalePrice += cardDiscountParam.getTotalOriginPrice();
                //해당상품 즉시할인 금액 적용
                prodSalePriceRateAmt += discountPrice(cardDiscountParam.getTotalOriginPrice(), COUPON_DISCOUNT_TYPE_RATE, 0, productDiscountRate.getDiscountRate(), 0);
            }
        }

        return DiscountPrice.of(totalOriginSalePrice, prodSalePriceRateAmt);
    }

    /**
     * 쿠폰별 할인금액 계산
     * 최대할인금액(discountMax)가 0일경우는 할인된 금액을 사용한다.
     *
     * @param salePriceSum
     * @param discountType
     * @param discountPrice
     * @param discountRate
     * @param discountMax
     * @return
     */
    private long discountPrice(long salePriceSum, String discountType, int discountPrice, int discountRate, int discountMax) {
        return DiscountCalculateRule.create(DiscountCalculateType.fromCode(discountType), discountPrice, discountRate, discountMax).calculate(salePriceSum);
    }

    @AllArgsConstructor
    private static class DiscountPrice {
        private long targetOriginPrice;
        private long discountPrice;

        public static DiscountPrice of(long originPrice, long discountPrice) {
            return new DiscountPrice(originPrice, discountPrice);
        }
    }
}
