package com.wemakeprice.escrow.common.dto.order.production;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Created by escrow on 2017. 4. 21..
 */

@Data
public class Bundle implements Cloneable {
    @ApiModelProperty(notes = "묶음 번호", required = true)
    private long bundleNo;
    @ApiModelProperty(notes = "구매 번호", required = true)
    private long purchaseNo;
    @JsonProperty(required = false)
    @ApiModelProperty(notes = "묶음배송금액(주문생성시 묶음배송금액 계산용으로 사용함)", required = true)
    private long bundlePrice;
    @ApiModelProperty(value = "배송비(할인미적용) 차등수량 배송비는 수량기준으로 계산된 금액", required = true)
    private long originalShipPrice;
    @ApiModelProperty(notes = "배송비 할인금액", required = true)
    private long discountPrice;
    @ApiModelProperty(notes = "배송가격(배송비에서 할인금액을 제외한 금액)", required = true)
    private long shipPrice;
    @ApiModelProperty(notes = "추가 배송비(상품 배송정보 및 배송지역에 따른 도서산간/제주 추가 배송가격)", required = true)
    private long addShipPrice;
    @ApiModelProperty(notes = "배송가능지역(WHOLE:전국,NO_MOUNTAIN_ISLAND:도서산간제외)", required = true)
    private String shipArea;
    @ApiModelProperty(notes = "배송지 지역유형(NORMAL:일반배송지,REMOTE:도서산간,JEJU:제주지역)", required = true)
    private String shipAreaType;
    @ApiModelProperty(notes = "배송정책번호", required = true)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "묶음 종류", required = true)
    private String bundleKind;
    @ApiModelProperty(notes = "배송방법 ( KP : 택배배송 / KD : 직접배송 / OP : 해외구매대행(택배) / OD : 해외구매대행(직접) )", required = true)
    private String shipMethod;
    @ApiModelProperty(notes = "배송비 선결제여부(Y:선불, N:착불)", required = true)
    private String prepaymentYn;
    @ApiModelProperty(notes = "배송유형(FREE:무료,FIXED:유료,COND:조건부)", required = true)
    private String shipType;
    @ApiModelProperty(notes = "배송정책비", required = true)
    private long shipFee;
    @ApiModelProperty(notes = "추가 배송정책비", required = true)
    private long addShipFee;
    @ApiModelProperty(notes = "무료조건비", required = true)
    private long freeCondition;
    @ApiModelProperty(notes = "출고기한 (상품API에서 제공하는 출고날짜)", required = true)
    private int releaseDay;
    @ApiModelProperty(notes = "출고기한 1일 인 경우 출고시간(1~24)", required = true)
    private Integer releaseTime;
    @ApiModelProperty(notes = "휴일제외여부(Y:주말,공휴일 제외, N:주말,공휴일 포함, A:주말,공휴일 및 전일 제외)", required = true)
    private String holidayExceptionYn;      //FIXME enum
    @ApiModelProperty(notes = "차등여부", required = true)
    private String diffYn;
    @ApiModelProperty(notes = "차등수량", required = true)
    private int diffCount;
    @ApiModelProperty(notes = "클레임배송비", required = true)
    private long claimShipFee;
    @ApiModelProperty(notes = "등록일시")
    private String regDt;
    @ApiModelProperty(notes = "수정일시")
    private String chgDt;
    @ApiModelProperty(notes = "주문대상 상품리스트")
    private List<OrderProd> orderProdList;
    @ApiModelProperty(notes = "배송정보")
    private Shipping shipping;
    @ApiModelProperty(notes = "배송주소록")
    private ShippingAddress shippingAddress;

    /* Bundle Clone */
    public Bundle clone() throws CloneNotSupportedException {
        return (Bundle) super.clone();
    }

    @JsonIgnore
    public long getBundlePrice() {
        if (CollectionUtils.isEmpty(orderProdList)) {
            return 0;
        }

        return orderProdList.stream().mapToLong(OrderProd::getOrderPrice).reduce(0L, Long::sum);
    }
}
