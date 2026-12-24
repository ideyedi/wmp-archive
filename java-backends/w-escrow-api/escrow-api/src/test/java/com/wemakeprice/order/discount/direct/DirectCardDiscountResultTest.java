package com.wemakeprice.order.discount.direct;

import com.wemakeprice.escrow.common.dto.benefit.ApplyScopePolicy;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DirectCardDiscountResultTest {

    @Test
    public void testGet() {
        BenefitForOrderByProdSetDto benefitForOrderByProdSetDto = new BenefitForOrderByProdSetDto();
        benefitForOrderByProdSetDto.setProdNo(1);

        DiscountOrderGetDto discountOrderGetDto = new DiscountOrderGetDto();
        discountOrderGetDto.setDiscountRate(10);
        discountOrderGetDto.setApplyScope(ApplyScopePolicy.PROD.getCode());
        discountOrderGetDto.setApplyCd("1");

        DiscountOrderCardGetDto directDiscount = new DiscountOrderCardGetDto();
        DirectCardDiscountResult target = DirectCardDiscountResult.create(
                Lists.newArrayList(benefitForOrderByProdSetDto),
                Lists.newArrayList(discountOrderGetDto),
                Lists.newArrayList(directDiscount));

        List<DiscountOrderCardGetDto> result = target.get();
        assertThat(result).containsExactly(directDiscount);
        assertThat(directDiscount.getProductDiscountRates().getByProductNo(1).getDiscountRate()).isEqualTo(10);
    }

    @Test
    public void testGet_empty() {
        DirectCardDiscountResult result = DirectCardDiscountResult.empty();
        assertThat(result.get()).isEmpty();
    }
}