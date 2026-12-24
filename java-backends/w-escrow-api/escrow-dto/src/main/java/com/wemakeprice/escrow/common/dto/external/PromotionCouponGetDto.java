package com.wemakeprice.escrow.common.dto.external;

import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("라이브 기획전 쿠폰 조회 Data")
@Data
@JsonNaming(PropertyNamingStrategy.SnakeCaseStrategy.class)
public class PromotionCouponGetDto {
    @ApiModelProperty(value = "쿠폰번호")
    private int no;

    @ApiModelProperty(value = "쿠폰번호(암호화)")
    private String encodingCouponNo;

    @ApiModelProperty(value = "'쿠폰이흠")
    private String couponName;

    @ApiModelProperty(value = "관리쿠폰명")
    private String couponNameMng;

    @ApiModelProperty(value = "쿠폰상태\\n0 : 등록/수정 , 11 : 승인대기 , 12 : 승인완료, 21 : 발급대기, 22 : 발급중, 31 : 반려, 32 : 취소'")
    private int couponInfoStatus;

    @ApiModelProperty(value = "쿠폰 사용 가능시간")
    private String usableTime;

    @ApiModelProperty(value = "쿠폰사용만료일")
    private String expireTime;

    @ApiModelProperty(value = "사용타입(1:상품할인, 2:배송비할인, 3:장바구니)")
    private int saleType;

    @ApiModelProperty(value = "할인타입 (1:정액할인, 2:정율할인)")
    private int couponType;

    @ApiModelProperty(value = "할인금액 또는 할인률")
    private int couponValue;

    @ApiModelProperty(value = "최대 할인금액(0:제한없음)")
    private int maxDiscountPrice;

    @ApiModelProperty(value = "최소결제금액")
    private int minPaymentAmount;

    @ApiModelProperty(value = "1인당 사용가능횟수 (0:무제한)")
    private String usableCount;

    @ApiModelProperty(value = "쿠폰 적용 디바이스 (2진수,1:웹,2:모바일웹,4:앱)")
    private int applyScope;

    @ApiModelProperty(value = "'작성자seq' = mid")
    private String partnerMemberSeq;

    @ApiModelProperty(value = "발급대상 회원수 - 사용안함")
    private String targetMemberCount;

    @ApiModelProperty(value = "'실제 발급 회원수(계획)' - 사용안함")
    private String distributeMemberCount;

    @ApiModelProperty(value = "'타겟지정방식 (1:DB조회,2:파일업로드) ' - 사용안함")
    private String targetSearchType;

    @ApiModelProperty(value = "'타겟검색값' - 사용안함")
    private String targetSearchValue;

    @ApiModelProperty(value = "'발송대상 조건:회원 활동기간 (구분자 -)' - 사용안함")
    private String targetActiveDate;

    @ApiModelProperty(value = "'발송대상 조건:접속횟수 (구분자 -)' - 사용안함")
    private String targetConnectCount;

    @ApiModelProperty(value = "'발송대상 조건:로그인횟수 (구분자 -)' - 사용안함")
    private String targetLoginCount;

    @ApiModelProperty(value = "'발송대상 조건:구매횟수 (구분자 -)' - 사용안함")
    private String targetBuyCount;

    @ApiModelProperty(value = "'발송대상 조건:구매 카테고리 (구분자 (comma))' - 사용안함")
    private String targetBuyCategory;

    @ApiModelProperty(value = "쿠폰발행일")
    private String distributedTime;

    @ApiModelProperty(value = "최근수정시간")
    private String lastModifiedTime;

    @ApiModelProperty(value = "생성시간")
    private String createdTime;

    @ApiModelProperty(value = "팝업 알림범위(2진수 : 1:웹, 2:모바일웹, 4:앱)")
    private String popupScope;

    @ApiModelProperty(value = "팝업 알림적용 여부(0:적용하지않음, 1:적용함)")
    private String popupUseYn;

    @ApiModelProperty(value = "발행방식구분 (1.결제시적용, 2.다운로드, 3.온라인인증, 4.회원쿠폰함)")
    private int publishType;

    @ApiModelProperty(value = "쿠폰발급가능 시작시간")
    private String publishStartTime;

    @ApiModelProperty(value = "쿠폰발급가능 종료시간")
    private String publishEndTime;

    @ApiModelProperty(value = "유효기간 지정방식 (1.날짜지정, 2.기간지정)")
    private String validDateType;

    @ApiModelProperty(value = "유효기간 일수 (발급일로부터 며칠)")
    private String validTerm;

    @ApiModelProperty(value = "총 발행매수 지정방식 (1.제한없음, 2.제한)")
    private String publishCountType;

    @ApiModelProperty(value = "최대 발급가능 매수 (0.무제한, 그 외 입력한 제한수)")
    private String publishMaxCount;

    @ApiModelProperty(value = "'실제 발급된 쿠폰수' - 사용안함")
    private String publishRealCount;

    @ApiModelProperty(value = "쿠폰사용 지정범위 ( 2진수합 : 1.메인노출GNB, 2.딜ID, 4.기획전, 8:카드, 16:간편결제, 32:EP쿠폰 )")
    private String usableScope;

    @ApiModelProperty(value = "딜 상세 리스트 노출 여부 - 사용안함")
    private String downloadDisplay;

    @ApiModelProperty(value = "혜택존 노출 여부")
    private String benefitzoneDisplay;

    @ApiModelProperty(value = "적용대상문구")
    private String applyComment;

    @ApiModelProperty(value = "'쿠폰 분담 설정 플래그 값 (W : 위메프, P : 파트너, B : 위메프+파트너)' - 사용안함")
    private String couponRateType;

    @ApiModelProperty(value = "'위메프 쿠폰 분담률 (0~100 까지 입력 가능)' - 0")
    private String wmpCouponRate;

    @ApiModelProperty(value = "'파트너 쿠폰 분담률 (0~100 까지 입력 가능)' - 0")
    private String partnerCouponRate;

    @ApiModelProperty(value = "'이름' - 등록자명")
    private String partnerMemberName;

    @ApiModelProperty(value = "생성시간")
    private String examineRequestedTime;
}
