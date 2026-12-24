package com.wemakeprice.escrow.common.dto.order;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class OrderBannerManage {
    @ApiModelProperty(notes = "배너 관리번호 seq", required = true)
    private long bannerSeq;
    @ApiModelProperty(notes = "배너명", required = true)
    private String bannerNm;
    @ApiModelProperty(notes = "전시영역", required = true)
    private String displayArea;
    @ApiModelProperty(notes = "전시 시작일", required = true)
    private String displayStartDt;
    @ApiModelProperty(notes = "전시 종료일", required = true)
    private String displayEndDt;
    @ApiModelProperty(notes = "전시대상", required = true)
    private String displayTarget;
    @ApiModelProperty(notes = "디바이스", required = true)
    private String deviceType;
    @ApiModelProperty(notes = "링크유형", required = true)
    private String linkType;
    @ApiModelProperty(notes = "프로모션 번호", required = true)
    private long promotionNo;
    @ApiModelProperty(notes = "프로모션 명", required = true)
    private String promotionNm;
    @ApiModelProperty(notes = "링크 PC URL", required = true)
    private String linkPcUrl;
    @ApiModelProperty(notes = "링크 모바일 URL", required = true)
    private String linkMobileUrl;
    @ApiModelProperty(notes = "이미지 PC URL", required = true)
    private String imgPcUrl;
    @ApiModelProperty(notes = "이미지 모바일 URL", required = true)
    private String imgMobileUrl;
    @ApiModelProperty(notes = "모바일 헤더 명", required = true)
    private String mobileHeaderNm;
    @ApiModelProperty(notes = "사용여부", required = true)
    private String useYn;
    @ApiModelProperty(notes = "등록자", required = true)
    private String regId;
    @ApiModelProperty(notes = "등록일자", required = true)
    private String regDt;
    @ApiModelProperty(notes = "수정자", required = true)
    private String chgId;
    @ApiModelProperty(notes = "수정일자", required = true)
    private String chgDt;
}