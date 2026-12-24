package com.wemakeprice.escrow.common.dto.order.complete;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.prod.BrandNameType;
import com.wemakeprice.escrow.common.dto.common.AdditionalOrderCompleteInfo;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Delegate;

import java.util.Optional;

/**
 * @Delegate
 * OrderProd 변경이 있으면 OrderCompleteProd 도 일부 수정 필요
 * OrderCompleteProd 를 수정하지 않으면 빌드시 반영이 되지 않음
 */
public class OrderCompleteProd {

    @Getter
    @JsonIgnore
    @Delegate
    private final OrderProd orderProd;

    @Getter
    @JsonIgnore
    private final AdditionalOrderCompleteInfo additionalOrderCompleteInfo;

    @Builder
    public OrderCompleteProd(OrderProd orderProd, AdditionalOrderCompleteInfo additionalOrderCompleteInfo) {
        this.orderProd = orderProd;
        this.additionalOrderCompleteInfo = additionalOrderCompleteInfo;
    }

    public String getLcateNm() {
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getLcateNm)
                .orElse(null);
    }

    public String getMcateNm() {
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getMcateNm)
                .orElse(null);
    }

    public String getScateNm() {
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getScateNm)
                .orElse(null);
    }

    public String getDcateNm() {
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getDcateNm)
                .orElse(null);
    }

    public Long getBrandNo(){
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getBrandNo)
                .orElse(null);
    }

    public String getCategoryName(){
        return String.format("%s>%s>%s>%s",
                this.getLcateNm(),
                this.getMcateNm(),
                this.getScateNm(),
                this.getDcateNm());
    }

    public String getPartnerNm(){
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getPartnerNm)
                .orElse(null);
    }

    public String getBusinessNm(){
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(AdditionalOrderCompleteInfo::getBusinessNm)
                .orElse(null);
    }

    public String getDisplayBrandName(){
        return Optional.ofNullable(additionalOrderCompleteInfo)
                .map(v -> BrandNameType.getDisplayBrandName(v.getBrandDispNm(),v.getBrandNm(),v.getBrandNmEng()))
                .orElse(null);
    }
}
