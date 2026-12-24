package com.wemakeprice.escrow.common.util;


import com.wemakeprice.escrow.common.dto.prod.Prod;
import org.springframework.util.ObjectUtils;

import java.util.List;

/**
 * 상품 추가정보 관련 Util
 */
public class ProdAdditionUtils {

    private ProdAdditionUtils() {
        throw new IllegalStateException("Utility class");
    }

    public static boolean hasCultureWithNormalProducts(List<Prod> prodList) {
        if (ObjectUtils.isEmpty(prodList)) {
            return false;
        }
        long cultureProdCount = prodList.stream().filter(p -> p.getAddition().isIsbnAndValidCode()).count();
        if (cultureProdCount > 0 && cultureProdCount != prodList.size()) {
            return true;
        } else {
            return false;
        }
    }

    public static boolean isAllCultureProduct(List<Prod> prodList) {
        if (ObjectUtils.isEmpty(prodList)) {
            return false;
        }
        long cultureProdCount = prodList.stream().filter(p -> p.getAddition().isIsbnAndValidCode()).count();
        if (cultureProdCount > 0 && cultureProdCount == prodList.size()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 상품리스트에서 첫번째 문화비소득공제 대상상품 정보를 가져온다
     *
     * @param prodList List<Prod>
     * @return Prod
     */
    public static Prod getCultureProd(List<Prod> prodList) {
        if (EscrowStringUtils.isNotEmpty(prodList)) {
            /* 구매하기 일경우에만 상품별 문화비 공제대상 상품여부 체크한다. */
            return prodList.stream()
                    .filter(p -> p.getAddition().isIsbnAndValidCode())
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
}
