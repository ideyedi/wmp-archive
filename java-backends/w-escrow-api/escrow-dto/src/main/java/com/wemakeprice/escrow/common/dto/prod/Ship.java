package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wemakeprice.escrow.common.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Alias("Order.Ship")
@ApiModel("Order > 배송정보")
public class Ship {
    @ApiModelProperty(value = "배송비 정책 번호 (배송비즉시할인 적용시 : 배송정책번호_할인번호(132_58)  - ex) 배송비즉시할인 테스트 상품번호 : 10000224 ", required = true, position = 1)
    private String shipPolicyNo;
    @ApiModelProperty(value = "배송유형 (상품별 : PRD, 묶음배송 : BND)", required = true, position = 2)
    private String bundleKind;
    @ApiModelProperty(value = "배송종류 (COND:조건부, FIXED:유료, FREE:무료)", required = true, position = 3)
    private String shipType;
    @ApiModelProperty(value = "무료조건비 - 할인적용", required = true, position = 4)
    private long freeCondition;
    @ApiModelProperty(value = "배송비 - 할인적용", required = true, position = 5)
    private long shipFee;
    @ApiModelProperty(value = "배송종류 - 할인미적용 (COND:조건부, FIXED:유료, FREE:무료)")
    private String originShipType;
    @ApiModelProperty(value = "무료조건비 - 할인미적용", required = true, position = 7)
    private int originFreeCondition;
    @ApiModelProperty(value = "배송비 - 할인미적용", required = true, position = 8)
    private long originShipFee;
    @ApiModelProperty(value = "반품/교환 배송비", required = true, position = 6)
    private long claimShipFee;
    @ApiModelProperty(value = "배송방법 (...)", required = true, position = 7)
    private String shipMethod;
    @ApiModelProperty(value = "출고 기한", required = false, position = 8)
    private int releaseDay;
    @ApiModelProperty(value = "출고기한 1일 인 경우 출고시간(1~24)", required = false, position = 9)
    private Integer releaseTime;
    @ApiModelProperty(value = "휴일제외여부", required = false, position = 10)
    private String holidayExceptYn;
    @ApiModelProperty(value = "차등설정 (Y/N)", required = true, position = 11)
    private String diffYn;
    @ApiModelProperty(value = "차등개수", required = true, position = 12)
    private int diffCount;
    @ApiModelProperty(value = "선결제여부 (Y/N)", required = true, position = 13)
    private String prepaymentYn;
    @ApiModelProperty(value = "배송주체", required = true, position = 14)
    private String shipMng;
    @ApiModelProperty(value = "물류 센터P", required = true, position = 18)
    private String warehouseInside;
    @ApiModelProperty(value = "사외 창고", required = true, position = 19)
    private String warehouseOutside;
    @ApiModelProperty(value = "안심번호 서비스 사용 노출 여부", position = 20)
    private String safetyNoDispYn;
    @ApiModelProperty(value = "배송가능지역(전국 : WHOLE, 전국(제주, 도서산간 제외) : NO_MOUNTAIN_ISLAND)", required = true, position = 21)
    private String shipArea;
    @ApiModelProperty(value = "제주배송비", position = 22)
    private long jejuShipFee;
    @ApiModelProperty(value = "도서산간배송비", position = 23)
    private long islandMountainShipFee;
    @ApiModelProperty(value = "택배사 코드", required = true, position = 24)
    private String parcelCompanyCd;
    @ApiModelProperty(value = "희망배송일 지정 ( N : 사용안함 / LG : 엘지물류 / SAMSUNG : 삼성물류 )", required = true, position = 25)
    private String desiredDelivery;

    /**
     * Front-End에서 사용하는 정보 시작
     **/
    @ApiModelProperty(value = "차등부과 배송비")
    private long diffShipFee;

    /**
     * Front-End에서 사용하는 정보 종료
     **/

    @JsonIgnore
    public boolean hasExtraFee() {
        return jejuShipFee > 0 || islandMountainShipFee > 0;
    }

    @JsonIgnore
    public long calculateJejuShipFee(long salePriceQty) {
        return diffShipFee(salePriceQty, jejuShipFee);
    }

    @JsonIgnore
    public long calculateIslandMountainShipFee(long salePriceQty) {
        return diffShipFee(salePriceQty, islandMountainShipFee);
    }

    /**
     * 차등수량배송비 계산
     *
     * @param originQty long
     * @param shipFee   long
     * @return long
     */
    private long diffShipFee(long originQty, long shipFee) {
        if (Constants.isTrue(diffYn) && shipFee > 0) {
            long diffQuota = originQty / diffCount;
            long diffRemain = originQty % diffCount;

            if (diffRemain == 0) {
                return (shipFee * diffQuota);
            } else {
                return shipFee + (shipFee * diffQuota);
            }
        }
        return shipFee;
    }

    public ShipMethod getShipMethodType() {
        return ShipMethod.from(shipMethod);
    }

    public String getWarehouse() {
        if ("W".equals(getShipMng())) {
            return warehouseInside;
        }
        if ("O".equals(getShipMng())) {
            return warehouseOutside;
        }
        return null;
    }
}
