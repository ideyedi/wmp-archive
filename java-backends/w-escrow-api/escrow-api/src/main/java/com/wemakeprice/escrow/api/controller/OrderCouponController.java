package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.order.OrderCouponService;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountFinder;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequest;
import com.wemakeprice.escrow.api.service.order.discount.OrderSheetDiscountRequestFactory;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponBundle;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponDiscountCheckParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponParam;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCouponResponse;
import com.wemakeprice.escrow.common.util.EscrowStringUtils;
import com.wemakeprice.escrow.common.util.OrderUtils;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.AffiliateHeader;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import javax.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by we on 2017- 2- 14.
 */
@Slf4j
@RestController
@Api(description = "주문 쿠폰")
@RequestMapping("/order")
public class OrderCouponController {

    @Autowired
    private OrderCouponService orderCouponService;

    @Autowired
    private OrderSheetDiscountFinder orderSheetDiscountFinder;

    @Autowired
    private OrderSheetDiscountRequestFactory orderSheetDiscountRequestFactory;

    /**
     * 쿠폰팝업 API
     *
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = OrderCoupon.class)
    })
    @ApiOperation(value = "주문서-사용가능쿠폰정보조회")
    @GetMapping(value = "/selectCouponPopUp")
    public ResponseObject selectCouponPopUp(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") @ApiParam(value = "장바구니 정보 헤더", defaultValue = "") String cartHeaderStr,
            @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더", defaultValue = "") String affiliateHeaderStr,
            @RequestParam(name = "platForm", required = false, defaultValue = "") String platForm,
            @RequestParam(name = "cartPathNo", defaultValue = "0") long cartPathNo) throws Exception {

        OrderCouponParam orderCouponParam = new OrderCouponParam();
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = null;
        if (affiliateHeader != null) {
            affiliateCd = affiliateHeader.getChannelId();
        }
        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);

        // App이 넘어온경우 설정
        if (StringUtils.isNotEmpty(platForm) && UserAgentType.APP.name().equals(platForm)) {
            orderCouponParam.setUserAgentType(UserAgentType.APP);
        } else {
            UserAgentType userAgentType = WmpHeaders.getUserAgentType();
            orderCouponParam.setUserAgentType(userAgentType);
        }

        orderCouponParam.setAffiliateCd(affiliateCd);
        orderCouponParam.setCartPathNo(cartPathNo);
        orderCouponParam.setSessionId(cartHeader.getSessionId());
        orderCouponParam.setMid(mid);

        String wmpAppName = "";
        if (UserAgentType.APP.equals(orderCouponParam.getUserAgentType())) {
            wmpAppName = OrderUtils.getWmpAppName(); // TODO Header 데이터로 설정이 안될경우 주문서에 있는 앱이름을 가져온다.
        }
        // 위메프 앱 이름설정
        orderCouponParam.setWmpAppName(wmpAppName);

        return ResourceConverter.toResponseObject(getProductDiscountCoupons(orderCouponParam));
    }

    private OrderCouponResponse getProductDiscountCoupons(OrderCouponParam orderCouponParam) throws Exception {
        OrderSheetDiscountRequest request = orderSheetDiscountRequestFactory.create(orderCouponParam);
        OrderCouponBundle findResult = orderSheetDiscountFinder.get(request);

        OrderCouponResponse orderCouponResponse = OrderCouponResponse.create(findResult);
        //배송기준별로 쿠폰적용 상품을 정렬한다
        orderCouponResponse.setOrderCouponParam(orderCouponParam);
        orderCouponResponse.setOrderCouponPaymentPolicy(request.getOrderCouponPaymentPolicy());
        return orderCouponResponse;
    }

    /**
     * 쿠폰팝업 유효성 검사
     *
     * @param mid
     * @param affiliateHeaderStr
     * @param orderCouponDiscountCheckParam
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @ApiOperation(value = "주문서-쿠폰팝업유효성검사")
    @PostMapping(value = "/orderCouponPopupCheck")
    public ResponseObject orderCouponPopupCheck(
            @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더", defaultValue = "") String affiliateHeaderStr,
            @RequestBody OrderCouponDiscountCheckParam orderCouponDiscountCheckParam,
            HttpServletRequest request) throws Exception {
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = null;
        if (affiliateHeader != null) {
            affiliateCd = affiliateHeader.getChannelId();
        }

        if (EscrowStringUtils.isNotEmpty(orderCouponDiscountCheckParam) && UserAgentType.APP.name().equals(orderCouponDiscountCheckParam.getPlatform())) {
            orderCouponDiscountCheckParam.setUserAgentType(UserAgentType.APP);
        } else {
            UserAgentType userAgentType = WmpHeaders.getUserAgentType(request);
            orderCouponDiscountCheckParam.setUserAgentType(userAgentType);
        }

        orderCouponDiscountCheckParam.setMid(mid);
        orderCouponDiscountCheckParam.setAffiliateCd(affiliateCd);

        return ResourceConverter.toResponseObject(orderCouponService.orderCouponPopupCheck(orderCouponDiscountCheckParam));
    }

    /**
     * 장바구니쿠폰 유효성 검사
     *
     * @param mid
     * @param affiliateHeaderStr
     * @param orderCouponDiscountCheckParam
     * @return
     * @throws Exception
     */
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Success", response = String.class)
    })
    @ApiOperation(value = "주문서-장바구니쿠폰유효성검사")
    @PostMapping(value = "/orderCouponCartCheck")
    public ResponseObject orderCouponCartCheck(
            @RequestHeader(value = WmpHeaderKey.MID, required = false, defaultValue = "0") @ApiParam(value = "로그인 유저의 mid", defaultValue = "0") Long mid,
            @RequestHeader(value = WmpHeaderKey.AFFILIATE_INFO, required = false) @ApiParam(value = "제휴 정보 헤더", defaultValue = "") String affiliateHeaderStr,
            @RequestBody OrderCouponDiscountCheckParam orderCouponDiscountCheckParam,
            HttpServletRequest request) throws Exception {
        AffiliateHeader affiliateHeader = WmpHeaders.getAffiliate(affiliateHeaderStr);
        Long affiliateCd = null;
        if (affiliateHeader != null) {
            affiliateCd = affiliateHeader.getChannelId();
        }
        UserAgentType userAgentType = WmpHeaders.getUserAgentType(request);

        orderCouponDiscountCheckParam.setMid(mid);
        orderCouponDiscountCheckParam.setAffiliateCd(affiliateCd);
        orderCouponDiscountCheckParam.setUserAgentType(userAgentType);

        return ResourceConverter.toResponseObject(orderCouponService.orderCouponCartCheck(orderCouponDiscountCheckParam));
    }

}
