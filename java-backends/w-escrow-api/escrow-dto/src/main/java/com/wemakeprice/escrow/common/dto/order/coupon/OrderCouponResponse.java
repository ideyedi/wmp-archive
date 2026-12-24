package com.wemakeprice.escrow.common.dto.order.coupon;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.util.WmpUserDeviceParserUtils;
import com.wemakeprice.green.web.client.header.UserDeviceInfo;
import com.wemakeprice.green.web.client.header.UserDeviceOsType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;

/**
 * Created by we on 2017- 2- 14.
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문서쿠폰정보배송정책")
public class OrderCouponResponse extends BaseModel {

    @ApiModelProperty(notes = "결제정책정보", required = true)
    private OrderCouponPaymentPolicy orderCouponPaymentPolicy;
    @ApiModelProperty(notes = "OS 유형")
    private String osType;
    @ApiModelProperty(notes = "위메프 앱이름")
    private String wmpAppName;

    /**
     * FRONT 사용하는 정보 시작
     **/
    private String platform;

    /**
     * FRONT 사용하는 정보 종료
     **/

    @JsonIgnore
    private OrderCouponBundle orderCouponBundle;

    public static OrderCouponResponse create(OrderCouponBundle orderCouponBundle) {
        OrderCouponResponse response = new OrderCouponResponse();
        response.setBundle(orderCouponBundle);
        response.sortBundle(); // PC에서만 사용. 모바일에서는 OrderAdaptor에서 정렬하고 있어서 맞춰줌
        return response;
    }

    public void sortBundle() {
        orderCouponBundle.getOrderCouponShipNoList().stream()
                .flatMap(c -> c.getOrderCouponList().stream())
                .forEach(o -> {
                    o.setCouponProdBasicList(sortCoupon(o.getCouponProdBasicList()));
                    o.setCouponProdAddList(sortCoupon(o.getCouponProdAddList()));
                    o.setCouponShipList(sortCoupon(o.getCouponShipList()));
                });
        orderCouponBundle.getOrderCouponShipNoList().forEach(o -> o.setCouponShipList(sortCoupon(o.getCouponShipList())));
    }

    private List<CouponOrderGetDto> sortCoupon(List<CouponOrderGetDto> orderGetDtoList) {
        return orderGetDtoList.stream().sorted(
                comparing(CouponOrderGetDto::getSalePriceDiscount)
                        .thenComparing(CouponOrderGetDto::getCouponNo)
                        .reversed())
                .collect(Collectors.toList());
    }

    public void setBundle(OrderCouponBundle orderCouponBundle) {
        this.orderCouponBundle = orderCouponBundle;
    }

    //TODO front에서 처리할 데이터
    @ApiModelProperty(notes = "쿠폰팝업(쿠폰적용 대상상품번호)", required = true)
    public List<String> getProdNo() {
        return orderCouponBundle.getProdNos();
    }

    @ApiModelProperty(notes = "쿠폰팝업(쿠폰적용 배송정책번호)", required = true)
    public List<OrderCouponShipNo> getOrderCouponShipNoList() {
        return orderCouponBundle.getOrderCouponShipNoList();
    }

    @ApiModelProperty(notes = "쿠폰팝업(쿠폰적용 배송정책번호)", required = true)
    public List<String> getShipNo() {
        return orderCouponBundle.getShipNoList();
    }

    @ApiModelProperty(notes = "총배송비금액", required = true)
    public long getTotDlvAmt() {
        return orderCouponBundle.getTotDlvAmt();
    }

    @ApiModelProperty(notes = "총상품금액", required = true)
    private long getTotProdAmt() {
        return orderCouponBundle.getTotalSalePrice();
    }

    @ApiModelProperty(notes = "중복제거된 쿠폰정보(상품쿠폰,배송비쿠폰)", required = true)
    public List<CouponOrderGetDto> getOrderCouponOriginList() {
        return orderCouponBundle.getFilteredProductCoupons();
    }

    @ApiModelProperty(notes = "중복제거된 할인정보(상품할인,제휴할인)", required = true)
    public List<DiscountOrderGetDto> getDiscountOrderOriginList() {
        return orderCouponBundle.getFilteredDirectDiscountCoupons();
    }

    @ApiModelProperty(notes = "쿠폰갯수(상품,배송비,즉시할인)", required = true)
    public long getCouponCount() {
        return (getOrderCouponOriginList().size() + getDiscountOrderOriginList().size());
    }

    @ApiModelProperty(notes = "총상품금액 + 총배송비 금액", required = true)
    public long getTotDiscountAmt() {
        return getTotProdAmt() + getTotDlvAmt();
    }

    //TODO Front-end에서 처리
    public void setOrderCouponParam(OrderCouponParam orderCouponParam) {
        setPlatform(orderCouponParam.getUserAgentType().name());
        setWmpAppName(orderCouponParam.getWmpAppName());

        //아이폰에서 특정결제 수단이 먹지 않아야 됨으로 osType를 가져온다.
        String osType = "";
        UserDeviceInfo userDeviceInfo = WmpUserDeviceParserUtils.parse(WmpHeaders.getUserAgent());
        if (userDeviceInfo.getUserDeviceOsType() == UserDeviceOsType.IOS) {
            osType = UserDeviceOsType.IOS.toString();
        }
        setOsType(osType);
    }
}
