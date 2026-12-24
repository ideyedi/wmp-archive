package com.wemakeprice.escrow.common.dto.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 7. 27..
 */
@Data
public class UserPoint {
    @ApiModelProperty(value = "회원일련번호")
    private String mid;

    @ApiModelProperty(value = "보유 포인트")
    private String totalPoint;

    @ApiModelProperty(value = "유료 포인트")
    private String paidPoint;

    @ApiModelProperty(value = "무료 포인트")
    private String freePoint;


    public static UserPoint create(String mid, String totalPoint, String paidPoint, String freePoint){
        UserPoint userPoint = new UserPoint();
        userPoint.setMid(mid);
        userPoint.setTotalPoint(totalPoint);
        userPoint.setPaidPoint(paidPoint);
        userPoint.setFreePoint(freePoint);
        return userPoint;
    }

    public static UserPoint empty(long mid) {
        return UserPoint.create(String.valueOf(mid), "0", "0", "0");
    }
}
