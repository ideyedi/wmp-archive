package com.wemakeprice.order.toss.comparator;

import com.wemakeprice.escrow.common.dto.toss.cart.TossCartProduct;
import java.util.Comparator;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TossCartProductComparator implements Comparator<TossCartProduct> {

    /**
     * 품절 상품 최하단 처리
     */
    @Override
    public int compare(TossCartProduct o1, TossCartProduct o2) {
        try {
            boolean isSoldout1 = o1.getOptions().get(0).isSoldout();
            boolean isSoldout2 = o2.getOptions().get(0).isSoldout();
            return Boolean.compare(isSoldout1, isSoldout2);
        } catch (Exception e) {
            log.info("[TOSS] " + e.getClass().getSimpleName(), e);
            return 0;
        }
    }
}
