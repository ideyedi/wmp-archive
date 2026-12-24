package com.wemakeprice.escrow.common.dto.order;

import com.wemakeprice.escrow.common.util.DateTimeUtils;
import lombok.Data;

/**
 * Created by hoons on 2017. 8. 22..
 */
@Data
public class OrderItem {
    private long orderNo;
    private long orderOptNo;
    private String itemNo;
    private long optNo;
    private long prodNo;
    private int itemCount;
    private long salePrice;
    private String regDt;

//    public static OrderItem create(long orderNo, long orderOptNo, String itemNo, long optNo, long prodNo, int itemCount, long salePrice){
//        OrderItem orderItem = new OrderItem();
//        orderItem.setOrderNo(orderNo);
//        orderItem.setOrderOptNo(orderOptNo);
//        orderItem.setItemNo(itemNo);
//        orderItem.setOptNo(optNo);
//        orderItem.setProdNo(prodNo);
//        orderItem.setItemCount(itemCount);
//        orderItem.setSalePrice(salePrice);
//        orderItem.setRegDt(DateTimeUtils.getToday());
//        return orderItem;
//    }
}
