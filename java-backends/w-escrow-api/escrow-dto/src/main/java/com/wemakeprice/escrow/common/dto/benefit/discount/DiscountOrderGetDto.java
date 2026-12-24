package com.wemakeprice.escrow.common.dto.benefit.discount;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.benefit.ApplyScopePolicy;
import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.order.discount.DiscountCalculateType;
import com.wemakeprice.order.discount.DiscountRule;
import lombok.Data;

@Data
public class DiscountOrderGetDto implements Cloneable, DiscountRule {
    private int discountNo;
    private String discountNm;
    private String discountKind;
    private String discountType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private String issueStartDt;
    private String issueEndDt;
    private String applyScope;
    private String applyCd;
    private String paymentMethod;
    public String paymentMethodNm;
    private int shareWmp;
    private int shareSeller;
    private int shareCard;
    private Long channelId;
    private String provider;
    private String chgDt;
    private int discount;
    private String isSupportWmp;
    private String isSupportWmpExcept;

    /**
     * 주문FRONT에서 사용 시작
     **/
    //할인금액
    private long salePriceDiscount;
    private long prodNo;

    //주문에서 사용하는 즉시할인 종류 코드
    public String getOrderDiscountKind() {
        return this.discountKind.equals("PROD") ? "prod_discount" : "affi_discount";
    }

    /**
     * 주문FRONT에서 사용 종료
     **/
    //상품별 쿠폰정보를 독립적으로 가지기 위해 clone
    public Object clone() {
        try {
            DiscountOrderGetDto cloneObj = (DiscountOrderGetDto) super.clone();
            return cloneObj;
        } catch (CloneNotSupportedException e) {

        }
        return null;
    }

    public boolean isApplicable(BenefitForOrderByProdSetDto request) {
        ApplyScopePolicy applyScopePolicy = ApplyScopePolicy.of(applyScope);
        if (applyScopePolicy == ApplyScopePolicy.PROD) {
            return getApplyCd().equals(String.valueOf(request.getProdNo()));
        }
        if (applyScopePolicy == ApplyScopePolicy.CATE) {
            try {
                int intApplyCd = Integer.parseInt(getApplyCd());
                return request.getAllCategoryIds().contains(intApplyCd);
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    @JsonIgnore
    @Override
    public DiscountCalculateType getDiscountCalculateType() {
        return DiscountCalculateType.fromCode(discountType);
    }
}
