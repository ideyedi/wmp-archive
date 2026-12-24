package com.wemakeprice.order.stock.crawling;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StockFakeDecider {

    /**
     * 상품재고를 속일지 말지 결정한다
     * @param isMember
     * @param requestedTotalQty
     * @param remainQty
     * @return true면 넘어가고 false면 재고를 속여야함.
     */
    public  boolean passOnProductDetail(boolean isMember, long requestedTotalQty, long remainQty){
        if(isMember){
            return true;
        }

        if(requestedTotalQty <= remainQty){
            return true;
        }

        if(requestedTotalQty >= 100){
            log.warn("requestedTotalQty : {}, remainQty : {}", requestedTotalQty, remainQty);
            return false;
        }
        return true;
    }

    /**
     * 상품재고를 속일지 말지 결정한다
     * @param isMember
     * @param remainQty
     * @return true면 넘어가고 false면 재고를 속여야함.
     */
    public boolean passOnCart(boolean isMember, long remainQty){
        if(this.passOnCart(isMember)){
            return true;
        }

        return remainQty < 200;
    }

    /**
     * 상품재고를 속일지 말지 결정한다
     * @param isMember
     * @return true면 넘어가고 false면 재고를 속여야함.
     */
    public boolean passOnCart(boolean isMember){
        return isMember;
    }
}
