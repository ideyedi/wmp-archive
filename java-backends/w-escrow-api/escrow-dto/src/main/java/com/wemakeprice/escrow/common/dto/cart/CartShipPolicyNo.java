package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.mart.adaptor.RemoteBranchType;
import com.wemakeprice.order.product.DesiredDelivery;
import com.wemakeprice.order.product.ShipType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by we on 2017- 2- 24.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "장바구니배송비정책번호")
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartShipPolicyNo extends BaseModel {

    @ApiModelProperty(notes = "배송비정책번호", required = true)
    private String shipPolicyNo;
    @ApiModelProperty(notes = "묶음배송,상품배송에 대한 상품금액(옵션가 포함)", required = true)
    private long shipSalePrice;
    @ApiModelProperty(value = "무료조건비", required = true, position = 4)
    private long freeCondition;
    @ApiModelProperty(notes = "장바구니", required = true)
    private List<Cart> cartList = new ArrayList<>();
    @ApiModelProperty(value = "배송비대상 상품정보(일반상품:상품번호,묶음상품:상품번호_상품번호 방식)", required = true, position = 3)
    private String shipProdNo;
    private ShipType shipType;        //배송종류 (COND:조건부, FIXED:유료, FREE:무료)
    private String shipMethod;        // 배송방법 ( KP : 택배배송 / KD : 직접배송 / OP : 해외구매대행(택배) / OD : 해외구매대행(직접) )
    private boolean diffShipping;       // 차등적용여부
    private int diffCount;              // 차등수량

    @ApiModelProperty(notes = "장바구니 갯수")
    public int getRowSpan() {
        return this.cartList.size();
    }

    @ApiModelProperty(value = "선결제여부 (Y/N)", required = true)
    private String prepaymentYn;
    @ApiModelProperty(value = "추가배송비 포함여부")
    private String addShipPriceYn;
    @ApiModelProperty(value = "제주배송비(차등수량계산 포함)")
    private long jejuShipPrice;
    @ApiModelProperty(value = "도서산간배송비(차등수량계산 포함)")
    private long islandMountainShipPrice;
    @ApiModelProperty(value = "당일, 새벽배송 구분 영역 타이틀")
    private String branchGroupName;
    @ApiModelProperty(value = "GS마트 지점 타입")
    private RemoteBranchType branchType;

    @ApiModelProperty(value = "희망배송일 지정 사용여부 값")
    private DesiredDelivery desiredDelivery;

    @JsonIgnore
    public long calculateShipFee() {
        if (isProdFreeCondition() || CollectionUtils.isEmpty(cartList)) {
            return 0;
        }
        Ship ship = cartList.get(0).getShip();
        if (!"Y".equals(ship.getPrepaymentYn())) {
            return 0;
        }
        if (ShipType.FIXED.getCode().equals(ship.getShipType()) && "Y".equals(ship.getDiffYn())) {
            return ship.getDiffShipFee();
        }
        return ship.getShipFee();
    }

    public long shipFee() {
        return cartList.get(0).getShip().getShipFee();
    }

    public boolean isProdFreeCondition() {
        return ShipType.COND == this.shipType
                && getShipSalePrice() >= this.freeCondition;
    }

}
