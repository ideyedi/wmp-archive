package com.wemakeprice.order.discount.coupon;


import com.wemakeprice.escrow.common.dto.benefit.BenefitForOrderByProdSetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountInfoCheckForOrderGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderCardGetDto;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.support.coupon.RemoteBenefitProd;
import com.wemakeprice.escrow.support.discount.RemoteDiscount;
import com.wemakeprice.escrow.support.discount.RemoteCardDiscount;
import com.wemakeprice.order.discount.direct.DirectCardDiscountResult;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DiscountDtoConverter {

    public static DiscountOrderGetDto toDiscountOrderGetDto(RemoteDiscount d) {
        if (d == null) {
            return null;
        }

        DiscountOrderGetDto dto = new DiscountOrderGetDto();
        dto.setDiscountNo(d.getDiscountNo());
        dto.setDiscountNm(d.getDiscountNm());
        dto.setDiscountKind(d.getDiscountKind());
        dto.setDiscountType(d.getDiscountType());
        dto.setDiscountPrice(d.getDiscountPrice());
        dto.setDiscountRate(d.getDiscountRate());
        dto.setDiscountMax(d.getDiscountMax());
        dto.setPurchaseMin(d.getPurchaseMin());
        dto.setIssueStartDt(d.getIssueStartDt());
        dto.setIssueEndDt(d.getIssueEndDt());
        dto.setApplyScope(d.getApplyScope());
        dto.setApplyCd(d.getApplyCd());
        dto.setPaymentMethod(d.getPaymentMethod());
        dto.setPaymentMethodNm(d.getPaymentMethodNm());
        dto.setShareWmp(d.getShareWmp());
        dto.setShareSeller(d.getShareSeller());
        dto.setShareCard(d.getShareCard());
        dto.setChannelId(d.getChannelId());
        dto.setProvider(d.getProvider());
        dto.setChgDt(d.getChgDt());
        dto.setDiscount(d.getDiscount());
        dto.setIsSupportWmp(d.getIsSupportWmp());
        dto.setIsSupportWmpExcept(d.getIsSupportWmpExcept());
        dto.setSalePriceDiscount(d.getSalePriceDiscount());
        dto.setProdNo(d.getProdNo());
        return dto;
    }

    public static DiscountOrderCardGetDto toDiscountOrderCardGetDto(RemoteDiscount d) {
        if (d == null) {
            return null;
        }

        DiscountOrderCardGetDto dto = new DiscountOrderCardGetDto();
        dto.setDiscountNo(d.getDiscountNo());
        dto.setDiscountNm(d.getDiscountNm());
        dto.setDiscountKind(d.getDiscountKind());
        dto.setDiscountType(d.getDiscountType());
        dto.setDiscountPrice(d.getDiscountPrice());
        dto.setDiscountRate(d.getDiscountRate());
        dto.setDiscountMax(d.getDiscountMax());
        dto.setPurchaseMin(d.getPurchaseMin());
        dto.setIssueStartDt(d.getIssueStartDt());
        dto.setIssueEndDt(d.getIssueEndDt());
        dto.setApplyScope(d.getApplyScope());
        dto.setPaymentMethod(d.getPaymentMethod());
        dto.setParentMethodCd(d.getParentMethodCd());
        dto.setPaymentMethodNm(d.getPaymentMethodNm());
        dto.setShareWmp(d.getShareWmp());
        dto.setShareSeller(d.getShareSeller());
        dto.setShareCard(d.getShareCard());
        dto.setChgDt(d.getChgDt());
        return dto;
    }

    public static DiscountInfoCheckForOrderGetDto toDiscountInfoCheckForOrderGetDto(RemoteDiscount d) {
        if (d == null) {
            return null;
        }

        DiscountInfoCheckForOrderGetDto dto = new DiscountInfoCheckForOrderGetDto();
        dto.setDiscountNo(d.getDiscountNo());
        dto.setDiscountKind(d.getDiscountKind());
        dto.setDiscountType(d.getDiscountType());
        dto.setDiscountPrice(d.getDiscountPrice());
        dto.setDiscountRate(d.getDiscountRate());
        dto.setDiscountMax(d.getDiscountMax());
        dto.setPurchaseMin(d.getPurchaseMin());
        dto.setWmpChargeRate(d.getWmpChargeRate());
        dto.setSellerChargeRate(d.getSellerChargeRate());
        dto.setCardChargeRate(d.getCardChargeRate());
        dto.setProvider(d.getProvider());
        dto.setPaymentMethod(d.getPaymentMethod());
        dto.setChannelId(d.getChannelId());
        dto.setIsSupportWmp(d.getIsSupportWmp());
        dto.setIsSupportWmpExcept(d.getIsSupportWmpExcept());

        return dto;
    }

    private static BenefitForOrderByProdSetDto toBenefitForOrderByProdSetDto(RemoteBenefitProd p) {
        BenefitForOrderByProdSetDto dto = new BenefitForOrderByProdSetDto();
        dto.setProdNo(p.getProdNo());
        dto.setLcate(p.getLcate());
        dto.setMcate(p.getMcate());
        dto.setScate(p.getScate());
        dto.setDcate(p.getDcate());
        dto.setPartnerId(p.getPartnerId());
        dto.setWmpSupportDiscountYn(p.getWmpSupportDiscountYn());
        dto.setBrandNo(p.getBrandNo());
        dto.setDealNoList(p.getDealNoList());
        dto.setPromoNoList(p.getPromoNoList());
        dto.setIsNotExcept(p.getIsNotExcept());
        return dto;
    }

    public static DirectCardDiscountResult toDirectCardDiscountResult(RemoteCardDiscount d) {
        if (d == null) {
            return new DirectCardDiscountResult();
        }

        List<BenefitForOrderByProdSetDto> benefitForOrderByProdSetDtoList = get(d.getBenefitForOrderByProdSetDtoList()).stream().map(DiscountDtoConverter::toBenefitForOrderByProdSetDto).collect(Collectors.toList());
        List<DiscountOrderGetDto> discounts = get(d.getDiscounts()).stream().map(DiscountDtoConverter::toDiscountOrderGetDto).collect(Collectors.toList());
        List<DiscountOrderCardGetDto> cardDiscounts = get(d.getCardDiscounts()).stream().map(DiscountDtoConverter::toDiscountOrderCardGetDto).collect(Collectors.toList());

        return DirectCardDiscountResult.create(benefitForOrderByProdSetDtoList, discounts, cardDiscounts);
    }

    private static <T> List<T> get(List<T> list) {
        return Optional.ofNullable(list).orElse(Collections.emptyList());
    }
}
