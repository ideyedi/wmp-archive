package com.wemakeprice.escrow.support.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Front 사용자 정보 Dto
 */
@Data
public class User {

    @ApiModelProperty(value = "회원일련번호")
    private Long mid;
    @ApiModelProperty(value = "사용자 분류 - 10 : 개인회원, 15 : 사업자구매회원, 20 : md, 30 : 판매자, 40 : CS", example = "10 : 개인회원, 15 : 사업자구매회원, 20 : md, 30 : 판매자, 40 : CS")
    private Integer userClassify; // 사용자 분류
    @ApiModelProperty(value = "회원 타입")
    private Integer userType;
    @ApiModelProperty(value = "회원 상태")
    private Integer userStatus;
    @ApiModelProperty(value = "아이디")
    private String userId;

    @ApiModelProperty(value = "이름")
    private String userName;
    @ApiModelProperty(value = "닉네임")
    private String userNick;
    @ApiModelProperty(value = "생일")
    private String birthDay;
    @ApiModelProperty(value = "성별")
    private Integer sex;

    @ApiModelProperty(value = "본인인증 여부")
    private Boolean isCertificate; // 본인인증 여부
    @ApiModelProperty(value = "본인인증 수단 - 0:미인증, 1:주민번호인증, 2:아이핀인증, 3:핸드폰인증?")
    private Integer certificateType; // 본인인증 수단
    @ApiModelProperty(value = "성인인증 여부")
    private Boolean isAdult; // 성인인증 여부
    @ApiModelProperty(value = "성인인증 만료일")
    private String adultCertificateExpireDate; // 성인인증 인증일

    @ApiModelProperty(value = "i-pin C.I - 연계정보(Connecting Information)")
    private String certCoInfo;
    @ApiModelProperty(value = "i-pin D.I - 중복가입확인정보(Duplication Information)")
    private String certDupInfo;

    @ApiModelProperty(value = "핸드폰")
    private String mobile;
    @ApiModelProperty(value = "핸드폰 첫번째자리")
    private String mobile1;
    @ApiModelProperty(value = "핸드폰 두번째 자리")
    private String mobile2;
    @ApiModelProperty(value = "핸드폰 세번째 자")
    private String mobile3;
    @ApiModelProperty(value = "SMS수신여부")
    private Boolean isSms;
    @ApiModelProperty(value = "SMS수신여부 변경일")
    private String smsYnUpdateDate;
    @ApiModelProperty(value = "이메일")
    private String email;
    @ApiModelProperty(value = "메일링수신여부")
    private Boolean isMailing;
    @ApiModelProperty(value = "메일링수신여부 변경일")
    private String mailingYnUpdateDate;

    @ApiModelProperty(value = "우편번호")
    private String zipcode;
    @ApiModelProperty(value = "지번주소")
    private String addr1; // 지번주소 parcel address
    @ApiModelProperty(value = "지번주소 상세")
    private String addr2; // 지번주소 상세 parcel address

    @ApiModelProperty(value = "도로명주소")
    private String roadNmAddr1; // 도로명주소
    @ApiModelProperty(value = "도로명주소 상세")
    private String roadNmAddr2; // 도로명주소 상세

    @ApiModelProperty(value = "등록일자")
    private String regDate;
    @ApiModelProperty(value = "수정일자")
    private String updateDate;


    @ApiModelProperty(value = "사업자구매회원-사업자번호")
    private Long companyNo;
    @ApiModelProperty(value = "사업자구매회원-사업자명")
    private String companyName;

    @ApiModelProperty(value = "환불계좌 설정 동의 여부")
    private String bankAccountAgreementYn;
    @ApiModelProperty(value = "은행 코드")
    private String bankCode;
    @ApiModelProperty(value = "은행 명")
    private String bankName;
    @ApiModelProperty(value = "환불 계좌번호")
    private String bankAccountNo;
    @ApiModelProperty(value = "예금주")
    private String bankAccountHolder;
}


