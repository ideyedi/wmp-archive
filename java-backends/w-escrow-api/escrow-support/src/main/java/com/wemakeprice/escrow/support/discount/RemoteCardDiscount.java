package com.wemakeprice.escrow.support.discount;

import com.wemakeprice.escrow.support.coupon.RemoteBenefitProd;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RemoteCardDiscount {
    private List<RemoteBenefitProd> benefitForOrderByProdSetDtoList;
    private List<RemoteDiscount> discounts;
    private List<RemoteDiscount> cardDiscounts;
}
