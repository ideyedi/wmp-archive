package com.wemakeprice.order.api.v1.ordersheet.display;

import com.wemakeprice.escrow.common.dto.order.OrderBannerManage;
import com.wemakeprice.order.adaptor.v1.ordersheet.display.OrderBannerResponse;

public class OrderBannerConverter  {
    private OrderBannerConverter(){}

    public static OrderBannerResponse convert(OrderBannerManage orderBannerManage){
        if(orderBannerManage == null){
            return null;
        }

        OrderBannerResponse response = new OrderBannerResponse();
        response.setImgMobileUrl(orderBannerManage.getImgMobileUrl());
        response.setImgPcUrl(orderBannerManage.getImgPcUrl());
        response.setLinkPcUrl(orderBannerManage.getLinkPcUrl());
        response.setLinkMobileUrl(orderBannerManage.getLinkMobileUrl());
        response.setMobileHeaderNm(orderBannerManage.getMobileHeaderNm());
        return response;
    }
}
