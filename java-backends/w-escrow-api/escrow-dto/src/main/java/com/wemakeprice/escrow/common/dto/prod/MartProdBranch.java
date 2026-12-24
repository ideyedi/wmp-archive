package com.wemakeprice.escrow.common.dto.prod;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@Setter
public class MartProdBranch {
    private String sellerMartType;                          // 마트 구분
    private String branchId;                                // 지점 번호
    private String branchUseYn;                             // 지점 사용여부
    private long branchSalePrice;                           // 지점 판매가격
    private Map<String, List<MartPromotion>> promotions;    // 프로모션 정보 Map(k:프로모션타입, v:프로모션 ID)

    public List<MartPromotionKind> getActivePromotionKinds() {
        if (!ObjectUtils.isEmpty(promotions)) {
            return promotions.keySet().stream().map(MartPromotionKind::findByName).collect(Collectors.toList());
        } else {
            return Lists.newArrayList();
        }
    }
}