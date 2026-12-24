package com.wemakeprice.escrow.common.dto.user;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.wemakeprice.escrow.common.dto.common.ShipAddressDto;
import com.wemakeprice.order.user.UserClassifyType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Front 사용자 정보 Dto
 */
@Data
@JsonPropertyOrder({
        "mid", "userClassify", "userType", "userStatus", "userId", "userName", "userNick", "birthDay", "sex",
        "isRealName", "realNameCertificateType", "isAdult", "adultCertificateExpireDate","certCoInfo","certDupInfo",
        "mobile", "isSms", "smsYnUpdateDate", "email", "isMailing", "mailingYnUpdateDate",
        "zipcode", "addr1", "addr2", "streetAddr1", "streetAddr2",
        "regDate", "updateDate",
        "interestLocation1", "interestLocation2", "interestLocation3",
        "companyNo", "companyName"
})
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
    @JsonIgnore
    @ApiModelProperty(value = "비밀번호", hidden = true)
    private String userPassword;
    @ApiModelProperty(value = "이름")
    private String userName;
    @ApiModelProperty(value = "닉네임")
    private String userNick;
    @ApiModelProperty(value = "생일")
    private String birthDay;
    @ApiModelProperty(value = "성별")
    private Integer sex;

    @ApiModelProperty(value = "실명인증 여부")
    private Boolean isRealName; // 실명인증 여부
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

    @ApiModelProperty(value = "관심지역1")
    private Integer interestLocation1;
    @ApiModelProperty(value = "관심지역2")
    private Integer interestLocation2;
    @ApiModelProperty(value = "관심지역3")
    private Integer interestLocation3;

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

    @ApiModelProperty(notes = "기본배송지정보", required = true)
    private ShipAddressDto shipAddressDefaultDto;

    @ApiModelProperty(value = "19금 제한여부 (Y:제한사용, N:제한미사용)", required = true)
    private String adultLimitYn;

    @ApiModelProperty(value = "인증여부", required = true, position = 1)
    @Deprecated
    private boolean certicated; // 사용하지 않음 -> isCertificate

    @ApiModelProperty(value = "기본 배송지 수취인")
    private String receiverName;
    @ApiModelProperty(value = "기본 배송지 전화번호")
    private String shipMobileNo;
    @ApiModelProperty(value = "기본 배송지 Seq")
    private Integer mshipAddrSeq;
    @ApiModelProperty(value = "기본 배송지 우편번호")
    private String baseShipZipcode;
    @ApiModelProperty(value = "기본 배송지 지번주소")
    private String baseShipAddr1;
    @ApiModelProperty(value = "기본 배송지 지번주소 상세")
    private String baseShipAddr2;
    @ApiModelProperty(value = "기본 배송지 도로명주소")
    private String baseShipRoadNmAddr1;
    @ApiModelProperty(value = "기본 배송지 도로명주소 상세")
    private String baseShipRoadNmAddr2;

    /************** 주문에서 사용 시작 **************/
    @ApiModelProperty(value = "사업자회원여부 (Y or N)", required = true)
    private String businessMember;
    @ApiModelProperty(value = "인증여부", required = true)
    private boolean userCertificateFlag;
    @ApiModelProperty(value = "비회원여부", required = true)
    private boolean memberOrderTrue;

    @ApiModelProperty(value = "환불수단 계좌입금만", required = true)
    private boolean refundAccountBankOnly;
    @ApiModelProperty(value = "환불수단(계좌:ACCOUNT,포인트:POINT)")
    private String refundType;
    @ApiModelProperty(value = "블랙컨슈머 정보", required = true)
    private List<BlackUserInfo> blackUserInfo;
    @ApiModelProperty(value = "개인통관고유부호", required = true)
    private String personalOverseaNo;

    /************** 점유인증 추가 ******************/
    @ApiModelProperty(value = "첫구매 SMS인증여부")
    private Boolean isSmsCert;

    public static User create(long mid, String mobile, String userName){
        User user = new User();
        user.setMid(mid);
        user.setMobile(mobile);
        user.setUserName(userName);
        return user;
    }
    /************** 주문에서 사용 종료 **************/

    public UserClassifyType getUserClassifyType() {
        return UserClassifyType.get(userClassify);
    }

    public boolean isMemberOrderTrue() {
        return mid > 0;
    }

    public boolean isMember() {
        return isMemberOrderTrue();
    }

    public boolean isBusinessMember() {
        return "Y".equals(businessMember);
    }
}


