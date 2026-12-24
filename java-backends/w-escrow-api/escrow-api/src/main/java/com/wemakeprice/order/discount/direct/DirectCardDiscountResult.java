package com.wemakeprice.order.discount.direct;

import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.ProductDiscountRates;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class DirectCardDiscountResult {
    private List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList;

    private List<DiscountOrderGetDto> discounts;

    private List<DiscountOrderCardGetDto> cardDiscounts;

    public static DirectCardDiscountResult empty() {
        return new DirectCardDiscountResult();
    }

    public static DirectCardDiscountResult create(List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList,
                                                  List<DiscountOrderGetDto> discounts,
                                                  List<DiscountOrderCardGetDto> cardDiscounts) {
        DirectCardDiscountResult result = new DirectCardDiscountResult();
        result.benefitForOrderByProdSetDtoList = benefitForOrderByProdSetDtoList;
        result.discounts = discounts;
        result.cardDiscounts = cardDiscounts;
        return result;
    }

    public List<DiscountOrderCardGetDto> get() {
        if (CollectionUtils.isEmpty(cardDiscounts)) {
            return Collections.emptyList();
        }
        for (DiscountOrderCardGetDto discountOrderCardGetDto : cardDiscounts) {
            //DisocuntOrderCardGetDto DiscountOrderGetDto 동일 테이블 동일 정책이지만 일부 컬럼이 다르다 ㅡ,ㅡ 상품별 할인률 정보를 주입
            Optional<DiscountOrderGetDto> optionalDiscount = getDiscountByDiscountNo(discountOrderCardGetDto.getDiscountNo(), discounts);
            if (optionalDiscount.isPresent()) {
                ProductDiscountRates productDiscountRates = ProductDiscountRates.create(optionalDiscount.get(), benefitForOrderByProdSetDtoList);
                //상품리스트를 중복제거하여 입력 -> 중복 제거 안됨
                discountOrderCardGetDto.setProductDiscountRates(productDiscountRates);
            }
        }
        return cardDiscounts;
    }

    private Optional<DiscountOrderGetDto> getDiscountByDiscountNo(int discountNo, List<DiscountOrderGetDto> discounts) {
        return discounts.stream().filter(c -> c.getDiscountNo() == discountNo).findFirst();
    }
}