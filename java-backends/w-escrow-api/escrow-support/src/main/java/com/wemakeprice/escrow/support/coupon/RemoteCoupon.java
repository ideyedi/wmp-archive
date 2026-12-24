package com.wemakeprice.escrow.support.coupon;

import com.google.common.base.Optional;
import com.wemakeprice.escrow.support.dto.BooleanType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import lombok.ToString;

/**
 * issueNo (integer): 쿠폰발급번호 ,
 * couponNo (integer): 쿠폰번호 ,
 * applyType (string): 적용방식 (기본: basic, 추가: add) = ['BASIC', 'ADD']stringEnum:"BASIC", "ADD",
 * discountType (string): 할인방법 (정액: price, 정률: rate) = ['PRICE', 'RATE']stringEnum:"PRICE", "RATE",
 * discountPrice (integer, optional): 할인금액(정액) ,
 * discountRate (integer, optional): 할인금액(정률) integerMax. Value:100,
 * discountMax (integer, optional): 최대할인금액 ,
 * purchaseMin (integer): 최소구매금액 ,
 * wmpChargeRate (integer, optional): 분담설정 (위메프) integerMax. Value:100,
 * sellerChargeRate (integer, optional): 분담설정 (판매자) integerMax. Value:100,
 * cardChargeRate (integer, optional): 분담설정 (카드사) integerMax. Value:100,
 * etcChargeRate (integer, optional): 분담설정 (기타) integerMax. Value:100,
 * paymentMethod (string, optional): 결제수단 (코드사용) ,
 * isSupportWmp (string): 위메프 할인 지원 프로그램 여부(사용안함: N, 사용: Y) = ['Y', 'N']stringEnum:"Y", "N",
 * isSupportWmpExcept (string): 지원할인 적용 제외 (Y:제외, N:적용) = ['Y', 'N']stringEnum:"Y", "N",
 * wpayYn (string): 위메프페이 전용 쿠폰 여부 = ['Y', 'N']stringEnum:"Y", "N",
 * firstBuyLimit (string): 발급대상 (제한없음: NL, 첫구매: NB, 기간 내 비구매: RB, 직접방문: DV, EP쿠폰: EP) = ['NL', 'NB', 'RB', 'DV', 'SC', 'EP']stringEnum:"NL", "NB", "RB", "DV", "SC", "EP"
 */
@ToString
@Getter
@Setter
public class RemoteCoupon {
    private int couponNo;
    private long issueNo;
    private RemoteApplyType applyType;
    private RemoteDiscountCalculateType discountType;
    private RemoteCouponType couponType;
    private int discountPrice;
    private int discountRate;
    private int discountMax;
    private int purchaseMin;
    private int wmpChargeRate;
    private int sellerChargeRate;
    private int cardChargeRate;
    private int etcChargeRate;
    private String paymentMethod;
    private BooleanType isSupportWmp;
    private BooleanType isSupportWmpExcept;
    private BooleanType wpayYn;
    private RemoteUseRestrictionType firstBuyLimit;
    private BooleanType isCouponUse;

    public BooleanType getIsSupportWmp() {
        return Optional.fromNullable(isSupportWmp).or(BooleanType.N);
    }

    public BooleanType getIsSupportWmpExcept() {
        return Optional.fromNullable(isSupportWmpExcept).or(BooleanType.N);
    }

    public BooleanType getWpayYn() {
        return Optional.fromNullable(wpayYn).or(BooleanType.N);
    }

    private String issueDt;
    private String couponNoEnc;
    private String couponNm;
    private String couponPurpose;
    private String validType;
    private String validStartDt;
    private String validEndDt;
    private String validDay;
    private String validDiffDay;
    private String couponEndDt;
    private String applyScope;
    private String applyCd;
    private String parentMethodCd;
    private String paymentMethodNm;
    private String isApplyPc;
    private String isApplyApp;
    private String isApplyMw;
    private int shareWmp;
    private int shareSeller;
    private int shareCard;
    private int shareOther;
    private String chgDt;
    private String directVisitCouponYn;
    private char isSuperCoupon;
    private long salePriceDiscount;

    // 장바구니 쿠폰인경우,
    private List<Long> prodNoList;

    private String returnCode = "0";
    private String returnMsg;
    private String returnKey;
    private int returnCnt;
}
