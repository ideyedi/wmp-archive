package com.wemakeprice.order.discount.coupon;


import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderCartGetDto;
import com.wemakeprice.escrow.common.dto.benefit.coupon.CouponOrderGetDto;
import com.wemakeprice.escrow.support.coupon.RemoteCoupon;

public class CouponDtoConverter {

    public static CouponOrderGetDto toCouponOrderGetDto(RemoteCoupon c) {
        CouponOrderGetDto dto = new CouponOrderGetDto();

        dto.setIssueNo(c.getIssueNo());
        dto.setIssueDt(c.getIssueDt());
        dto.setCouponNo(c.getCouponNo());
        dto.setCouponNoEnc(c.getCouponNoEnc());
        dto.setCouponNm(c.getCouponNm());
        dto.setCouponPurpose(c.getCouponPurpose());
        dto.setCouponType(c.getCouponType().getCode());
        dto.setApplyType(c.getApplyType().getCode());
        dto.setDiscountType(c.getDiscountType().getCode());

        dto.setDiscountPrice(c.getDiscountPrice());
        dto.setDiscountRate(c.getDiscountRate());
        dto.setDiscountMax(c.getDiscountMax());
        dto.setPurchaseMin(c.getPurchaseMin());

        dto.setValidType(c.getValidType());
        dto.setValidStartDt(c.getValidStartDt());
        dto.setValidEndDt(c.getValidEndDt());
        dto.setValidDay(c.getValidDay());
        dto.setValidDiffDay(c.getValidDiffDay());

        dto.setCouponEndDt(c.getCouponEndDt());
        dto.setApplyScope(c.getApplyScope());
        dto.setApplyCd(c.getApplyCd());
        dto.setParentMethodCd(c.getParentMethodCd());
        dto.setPaymentMethod(c.getPaymentMethod());
        dto.setPaymentMethodNm(c.getPaymentMethodNm());

        dto.setIsApplyPc(c.getIsApplyPc());
        dto.setIsApplyApp(c.getIsApplyApp());
        dto.setIsApplyMw(c.getIsApplyMw());
        dto.setShareWmp(c.getShareWmp());
        dto.setShareSeller(c.getShareSeller());
        dto.setShareCard(c.getShareCard());
        dto.setShareOther(c.getShareOther());
        dto.setWpayYn(c.getWpayYn().getCode());
        dto.setChgDt(c.getChgDt());
        dto.setSalePriceDiscount(c.getSalePriceDiscount());

        return dto;
    }

    public static CouponOrderCartGetDto toCouponOrderCartGetDto(RemoteCoupon c) {
        CouponOrderCartGetDto dto = new CouponOrderCartGetDto();

        dto.setIssueNo(c.getIssueNo());
        dto.setIssueDt(c.getIssueDt());
        dto.setCouponNo(c.getCouponNo());
        dto.setCouponNm(c.getCouponNm());
        dto.setCouponPurpose(c.getCouponPurpose());
        dto.setCouponType(c.getCouponType().getCode());
        dto.setApplyType(c.getApplyType().getCode());
        dto.setDiscountType(c.getDiscountType().getCode());

        dto.setDiscountPrice(c.getDiscountPrice());
        dto.setDiscountRate(c.getDiscountRate());
        dto.setDiscountMax(c.getDiscountMax());
        dto.setPurchaseMin(c.getPurchaseMin());

        dto.setValidType(c.getValidType());
        dto.setValidStartDt(c.getValidStartDt());
        dto.setValidEndDt(c.getValidEndDt());
        dto.setValidDay(c.getValidDay());
        dto.setValidDiffDay(c.getValidDiffDay());

        dto.setCouponEndDt(c.getCouponEndDt());
        dto.setApplyScope(c.getApplyScope());
        dto.setApplyCd(c.getApplyCd());
        dto.setParentMethodCd(c.getParentMethodCd());
        dto.setPaymentMethod(c.getPaymentMethod());
        dto.setPaymentMethodNm(c.getPaymentMethodNm());

        dto.setIsApplyPc(c.getIsApplyPc());
        dto.setIsApplyApp(c.getIsApplyApp());
        dto.setIsApplyMw(c.getIsApplyMw());
        dto.setShareWmp(c.getShareWmp());
        dto.setShareSeller(c.getShareSeller());
        dto.setShareCard(c.getShareCard());
        dto.setShareOther(c.getShareOther());
        dto.setWpayYn(c.getWpayYn().getCode());
        dto.setChgDt(c.getChgDt());

        dto.setProdNoList(c.getProdNoList());

        return dto;
    }


    public static CouponInfoCheckForOrderGetDto toCouponInfoCheckForOrderGetDto(RemoteCoupon c) {
        CouponInfoCheckForOrderGetDto dto = new CouponInfoCheckForOrderGetDto();

        dto.setCouponNo(c.getCouponNo());
        dto.setIssueNo(c.getIssueNo());
        dto.setApplyType(c.getApplyType().getCode());
        dto.setDiscountType(c.getDiscountType().getCode());
        dto.setDiscountPrice(c.getDiscountPrice());
        dto.setDiscountRate(c.getDiscountRate());
        dto.setDiscountMax(c.getDiscountMax());
        dto.setPurchaseMin(c.getPurchaseMin());
        dto.setWmpChargeRate(c.getWmpChargeRate());
        dto.setSellerChargeRate(c.getSellerChargeRate());
        dto.setCardChargeRate(c.getCardChargeRate());
        dto.setEtcChargeRate(c.getEtcChargeRate());
        dto.setPaymentMethod(c.getPaymentMethod());
        dto.setIsSupportWmp(c.getIsSupportWmp().getCode());
        dto.setIsSupportWmpExcept(c.getIsSupportWmpExcept().getCode());
        dto.setWpayYn(c.getWpayYn().getCode());
        dto.setFirstBuyLimit(c.getFirstBuyLimit().getCode());

        return dto;
    }
}
