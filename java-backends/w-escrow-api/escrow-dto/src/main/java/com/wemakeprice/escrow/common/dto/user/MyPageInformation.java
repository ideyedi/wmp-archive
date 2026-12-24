package com.wemakeprice.escrow.common.dto.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 8. 2..
 */
@Data
public class MyPageInformation {

    @ApiModelProperty(value = "배송 중 count")
    private int shippingCount;

    @ApiModelProperty(value = "할인 쿠폰 count")
    private int myCouponCount;

    @ApiModelProperty(value = "포인트 count")
    private int myPoint;

    @ApiModelProperty(value = "포인트 count")
    private int ticketCount;


    public static MyPageInformation create(int shippingCount, int myCouponCount, int myPoint){
        MyPageInformation myPageInformation = new MyPageInformation();
        myPageInformation.setShippingCount(shippingCount);
        myPageInformation.setMyCouponCount(myCouponCount);
        myPageInformation.setMyPoint(myPoint);
        return myPageInformation;
    }

}
