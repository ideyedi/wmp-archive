package com.wemakeprice.escrow.common.dto.order.coupon;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.order.product.ProductType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.PROD_DIFF_Y;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "주문서쿠폰정보")
public class OrderCoupon extends BaseModel {

    @ApiModelProperty(notes = "상품번호", required = true)
    private long prodNo;
    @ApiModelProperty(notes = "제휴코드(가격비교,제휴업체를 통해 인입시 생성되는 코드값)", required = true, position = 1)
    private Long affiliateCd;
    @ApiModelProperty(notes = "상품명", required = true)
    private String prodNm;
    @ApiModelProperty(value = "썸네일이미지(70x70)", position = 7)
    private String imgUrl;
    @ApiModelProperty(notes = "판매가", required = true)
    private long salePrice;
    @ApiModelProperty(notes = "SUM(주문수량)", required = true)
    private long salePriceQty;

    @ApiModelProperty(value = "대카테고리", required = true, position = 9)
    private int lcateCd;
    @ApiModelProperty(value = "중카테고리", required = true, position = 10)
    private int mcateCd;
    @ApiModelProperty(value = "소카테고리", required = true, position = 12)
    private int scateCd;
    @ApiModelProperty(value = "세카테고리", required = true, position = 14)
    private int dcateCd;

    @ApiModelProperty(notes = "배송비정책번호", required = true)
    private String shipPolicyNo;

    @ApiModelProperty(notes = "배송비", required = true)
    private long shipFee;
    @ApiModelProperty(value = "배송종류 (COND:조건부, FIXED:유료, FREE:무료)", required = true, position = 3)
    private String shipType;
    @ApiModelProperty(value = "무료배송비조건금액", required = true, position = 3)
    private long freeCondition;
    @ApiModelProperty(value = "배송유형(PRD:상품별, BND:묶음배송)", required = true, position = 3)
    private String bundleKind;
    @ApiModelProperty(value = "선결제여부(Y:선결제,N:착불)", required = true, position = 3)
    private String prepaymentYn;
    @ApiModelProperty(value = "파트너ID", required = true, position = 7)
    private String partnerId;
    @ApiModelProperty(value = "차등설정(Y/N)", required = true, position = 7)
    private String diffYn;
    @ApiModelProperty(value = "차등개수", required = true, position = 7)
    private int diffCount;
    @ApiModelProperty(value = "차등부과 배송비", required = true, position = 5)
    private long diffShipFee;
    @ApiModelProperty(value = "묶음상품금액", required = true, position = 7)
    private long shipSalePrice;
    @ApiModelProperty(value = "쿠폰팝업 구분자용 Seq번호", required = true, position = 7)
    private int prodSeq;

    @ApiModelProperty(value = "장바구니쿠폰적용시 즉시할인값 추출을 위한 용도", required = true, position = 7)
    private ArrayList<Cart> cartList;
    @ApiModelProperty(value = "상품기본쿠폰정보", required = true, position = 7)
    private List<CouponOrderGetDto> couponProdBasicList = new ArrayList<>();
    @ApiModelProperty(value = "상품추가쿠폰정보", required = true, position = 7)
    private List<CouponOrderGetDto> couponProdAddList = new ArrayList<>();
    @ApiModelProperty(value = "배송쿠폰정보", required = true, position = 7)
    private List<CouponOrderGetDto> couponShipList = new ArrayList<>();
    @ApiModelProperty(value = "즉시할인(상품,제휴)", required = true, position = 7)
    private List<DiscountOrderGetDto> directProdList = new ArrayList<>();

    @JsonIgnore
    private ProductType productType;

    public ProductType getProductType(){
        return this.productType == null ? ProductType.UNKNOWN : this.productType;
    }
    private Long totalAmount;

    @ApiModelProperty(notes = "장바구니추가정보")
    private List<CartOption> cartOption = new ArrayList<>();

    /**
     * FRONT 사용하는 정보 시작
     **/

    //상품쿠폰(기본,추가), 즉시할인 모두 존재 여부
    //미존재시 쿠폰팝업에 "적용 가능한 상품쿠폰이 없습니다." 문구 노출
    public boolean getIsCouponExist() {
        return (couponProdBasicList.size() <= 0 && couponProdAddList.size() <= 0 && directProdList.size() <= 0);
    }

    /**
     * FRONT 사용하는 정보 종료
     **/

    @ApiModelProperty(value = "판매가 * SUM(주문수량)", required = true, position = 7)
    public long getTotalSalePrice() {
        return totalAmount != null ? totalAmount : salePrice * salePriceQty;
    }

    /**
     * 기본배송비
     *
     * @return
     */
    @JsonIgnore
    public long getBasicShipFee() {
        if (PROD_DIFF_Y.equals(getDiffYn())) {
            return getDiffShipFee();
        }
        return getShipFee();
    }


    public void setDiscount(DiscountOrderGetDto discount) {
        if (discount == null) {
            return;
        }

        //FIXME 화면에서 prodNo 사용
        discount.setProdNo(getProdNo());
        this.directProdList = Lists.newArrayList(discount);
    }

    @ApiModelProperty(value = "제휴즉시할인 존재여부", required = true, position = 7)
    public boolean isAffiDiscountExist() {
        if (CollectionUtils.isEmpty(directProdList)) {
            return false;
        }
        return Constants.COUPON_TYPE_AFFI.equals(directProdList.get(0).getDiscountKind());
    }

}
