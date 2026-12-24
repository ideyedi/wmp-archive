package com.wemakeprice.escrow.common.dto.order.coupon;

import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.green.web.client.header.UserAgentType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "주문서쿠폰조회")
public class OrderCouponParam extends BaseModel {
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 1)
    private long mid;
    @ApiModelProperty(notes = "세션아이디", required = true, position = 2)
    private String sessionId;
    @ApiModelProperty(notes = "제휴코드(가격비교,제휴업체를 통해 인입시 생성되는 코드값)", required = true, position = 4)
    private Long affiliateCd;
    @ApiModelProperty(value = "장바구니통로번호(암호화해서 전송)", required = true, position = 5)
    private long cartPathNo;
    @ApiModelProperty(notes = "(PC, MWEB, APP, UNKNOWN 반환)", required = true, position = 6)
    private UserAgentType userAgentType;
    @ApiModelProperty(notes = "위메프 앱이름")
    private String wmpAppName;

    public static OrderCouponParam create(long mid, long cartPathNo, Long affiliateCd, UserAgentType userAgentType) {
        OrderCouponParam orderCouponParam = new OrderCouponParam();
        orderCouponParam.setMid(mid);
        orderCouponParam.setCartPathNo(cartPathNo);
        orderCouponParam.setAffiliateCd(affiliateCd);
        orderCouponParam.setUserAgentType(userAgentType);
        return orderCouponParam;
    }
}
