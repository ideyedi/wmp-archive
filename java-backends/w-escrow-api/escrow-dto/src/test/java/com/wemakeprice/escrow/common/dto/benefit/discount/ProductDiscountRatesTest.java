package com.wemakeprice.escrow.common.dto.benefit.discount;

import com.wemakeprice.escrow.common.dto.benefit.ApplyScopePolicy;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductDiscountRatesTest {
    @Test
    public void testCreate_product() {
        long productNo = 100;
        int discountRate = 10;
        List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList = Lists.newArrayList(request(productNo));
        DiscountOrderGetDto discount = productDiscount(productNo, discountRate);

        ProductDiscountRates result = ProductDiscountRates.create(discount, benefitForOrderByProdSetDtoList);

        assertThat(result.size()).isEqualTo(1);
        assertThat(result.getByProductNo(productNo).getDiscountRate()).isEqualTo(discountRate);
    }

    @Test
    public void testCreate_category() {
        int categoryId = 100;
        int discountRate = 10;
        List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList = Lists.newArrayList(
                request(100, categoryId),
                request(200, categoryId)
        );

        DiscountOrderGetDto discount = categoryDiscount(categoryId, discountRate);

        ProductDiscountRates result = ProductDiscountRates.create(discount, benefitForOrderByProdSetDtoList);
        assertThat(result.getByProductNo(100)).isNotNull();
        assertThat(result.getByProductNo(200)).isNotNull();
    }

    private DiscountOrderGetDto productDiscount(long productNo, int discountRate) {
        DiscountOrderGetDto discount = new DiscountOrderGetDto();
        discount.setApplyScope(ApplyScopePolicy.PROD.getCode());
        discount.setApplyCd(String.valueOf(productNo));
        discount.setDiscountRate(discountRate);
        return discount;
    }

    private DiscountOrderGetDto categoryDiscount(int categoryId, int discountRate) {
        DiscountOrderGetDto discount = new DiscountOrderGetDto();
        discount.setApplyScope(ApplyScopePolicy.CATE.getCode());
        discount.setApplyCd(String.valueOf(categoryId));
        discount.setDiscountRate(discountRate);
        return discount;
    }

    private BenefitForOrderByProdSetDto request(long productNo, int... categoryId) {
        BenefitForOrderByProdSetDto dto = new BenefitForOrderByProdSetDto();
        dto.setProdNo(productNo);
        if (categoryId == null) {
            return dto;
        }

        if (categoryId.length > 0) {
            dto.setLcate(categoryId[0]);
        }
        if (categoryId.length > 1) {
            dto.setMcate(categoryId[1]);
        }
        if (categoryId.length > 2) {
            dto.setScate(categoryId[2]);
        }
        if (categoryId.length > 3) {
            dto.setDcate(categoryId[3]);
        }
        return dto;
    }
}