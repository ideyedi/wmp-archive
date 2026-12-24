package com.wemakeprice.review.api.user.v3.dto

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.annotations.ApiModelProperty


data class UserApi(
        @ApiModelProperty(value = "회원일련번호")
        var mid: Long? = null,

        @ApiModelProperty(value = "사용자 분류")
        val userClassify: Int? = null,

        @ApiModelProperty(value = "회원 타입")
        val userType: Int? = null,

        @ApiModelProperty(value = "회원 상태")
        val userStatus: Int? = null,

        @ApiModelProperty(value = "아이디")
        val userId: String? = null,

        @JsonIgnore
        @ApiModelProperty(value = "비밀번호", hidden = true)
        val userPassword: String? = null,

        @ApiModelProperty(value = "이름")
        val userName: String? = null,

        @ApiModelProperty(value = "닉네임")
        val userNick: String? = null,

        @ApiModelProperty(value = "생일")
        val birthDay: String? = null,

        @ApiModelProperty(value = "성별")
        val sex: Int? = null,

        @ApiModelProperty(value = "실명인증 여부")
        val isRealName // 실명인증 여부
        : Boolean? = null,

        @ApiModelProperty(value = "본인인증 여부")
        val isCertificate // 본인인증 여부
        : Boolean? = null,

        @ApiModelProperty(value = "본인인증 수단 - 0:미인증, 1:주민번호인증, 2:아이핀인증, 3:핸드폰인증?")
        val certificateType // 본인인증 수단
        : Int? = null,

        @ApiModelProperty(value = "성인인증 여부")
        val isAdult // 성인인증 여부
        : Boolean? = null,

        @ApiModelProperty(value = "성인인증 만료일")
        val adultCertificateExpireDate // 성인인증 인증일
        : String? = null,

        @ApiModelProperty(value = "i-pin C.I - 연계정보(Connecting Information)")
        val certCoInfo: String? = null,

        @ApiModelProperty(value = "i-pin D.I - 중복가입확인정보(Duplication Information)")
        val certDupInfo: String? = null,

        @ApiModelProperty(value = "핸드폰")
        val mobile: String? = null,

        @ApiModelProperty(value = "핸드폰 첫번째자리")
        val mobile1: String? = null,

        @ApiModelProperty(value = "핸드폰 두번째 자리")
        val mobile2: String? = null,

        @ApiModelProperty(value = "핸드폰 세번째 자")
        val mobile3: String? = null,

        @ApiModelProperty(value = "SMS수신여부")
        val isSms: Boolean? = null,

        @ApiModelProperty(value = "SMS수신여부 변경일")
        val smsYnUpdateDate: String? = null,

        @ApiModelProperty(value = "이메일")
        val email: String? = null,

        @ApiModelProperty(value = "메일링수신여부")
        val isMailing: Boolean? = null,

        @ApiModelProperty(value = "메일링수신여부 변경일")
        val mailingYnUpdateDate: String? = null,

        @ApiModelProperty(value = "우편번호")
        val zipcode: String? = null,

        @ApiModelProperty(value = "지번주소")
        val addr1 // 지번주소 parcel address
        : String? = null,

        @ApiModelProperty(value = "지번주소 상세")
        val addr2 // 지번주소 상세 parcel address
        : String? = null,

        @ApiModelProperty(value = "도로명주소")
        val roadNmAddr1 // 도로명주소
        : String? = null,

        @ApiModelProperty(value = "도로명주소 상세")
        val roadNmAddr2 // 도로명주소 상세
        : String? = null,

        @ApiModelProperty(value = "등록일자")
        val regDate: String? = null,

        @ApiModelProperty(value = "수정일자")
        val updateDate: String? = null,

        @ApiModelProperty(value = "관심지역1")
        val interestLocation1: Int? = null,

        @ApiModelProperty(value = "관심지역2")
        val interestLocation2: Int? = null,

        @ApiModelProperty(value = "관심지역3")
        val interestLocation3: Int? = null,

        @ApiModelProperty(value = "사업자구매회원-사업자번호")
        val companyNo: Long? = null,

        @ApiModelProperty(value = "사업자구매회원-사업자명")
        val companyName: String? = null,

        @ApiModelProperty(value = "환불계좌 설정 동의 여부")
        val bankAccountAgreementYn: String? = null,

        @ApiModelProperty(value = "은행 코드")
        val bankCode: String? = null,

        @ApiModelProperty(value = "은행 명")
        val bankName: String? = null,

        @ApiModelProperty(value = "환불 계좌번호")
        val bankAccountNo: String? = null,

        @ApiModelProperty(value = "예금주")
        val bankAccountHolder: String? = null,

        @ApiModelProperty(notes = "기본배송지정보", required = true)
        val shipAddressDefaultDto: ShipAddressDto? = null,

        @ApiModelProperty(value = "19금 제한여부 (Y:제한사용, N:제한미사용)", required = true)
        val adultLimitYn: String? = null,

        @ApiModelProperty(value = "인증여부", required = true, position = 1)
        @Deprecated("")
        val certicated: Boolean // 사용하지 않음 -> isCertificate
        = false,

        @ApiModelProperty(value = "기본 배송지 수취인")
        val receiverName: String? = null,

        @ApiModelProperty(value = "기본 배송지 전화번호")
        val shipMobileNo: String? = null,

        @ApiModelProperty(value = "기본 배송지 Seq")
        val mshipAddrSeq: Int? = null,

        @ApiModelProperty(value = "기본 배송지 우편번호")
        val baseShipZipcode: String? = null,

        @ApiModelProperty(value = "기본 배송지 지번주소")
        val baseShipAddr1: String? = null,

        @ApiModelProperty(value = "기본 배송지 지번주소 상세")
        val baseShipAddr2: String? = null,

        @ApiModelProperty(value = "기본 배송지 도로명주소")
        val baseShipRoadNmAddr1: String? = null,

        @ApiModelProperty(value = "기본 배송지 도로명주소 상세")
        val baseShipRoadNmAddr2: String? = null,

        /************** 주문에서 사용 시작  */
        @ApiModelProperty(value = "사업자회원여부 (Y or N)", required = true)
        val businessMember: String? = null,

        @ApiModelProperty(value = "인증여부", required = true)
        val userCertificateFlag: Boolean = false,

        @ApiModelProperty(value = "비회원여부", required = true)
        val memberOrderTrue: Boolean = false,

        @ApiModelProperty(value = "환불수단 계좌입금만", required = true)
        val refundAccountBankOnly: Boolean = false,

        @ApiModelProperty(value = "환불수단(계좌:ACCOUNT,포인트:POINT)")
        val refundType: String? = null,

        @ApiModelProperty(value = "블랙컨슈머 정보", required = true)
        val blackUserInfo: List<BlackUserInfo>? = null,

        @ApiModelProperty(value = "개인통관고유부호", required = true)
        val personalOverseaNo: String? = null,

        /************** 점유인증 추가  */
        @ApiModelProperty(value = "첫구매 SMS인증여부")
        val isSmsCert: Boolean? = null
)


data class ShipAddressDto(
        @JsonProperty(required = true)
        @ApiModelProperty(notes = "기본주소", required = true)
        val addr1 //기본주소
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "상세주소", required = true)
        val addr2 //상세주소
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "기본배송지 설정여부", required = true)
        val defaultYn //기본배송지 설정여부
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "회원키", required = true)
        val mid //회원키
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "주소지번호", required = true)
        val mshipAddrSeq //주소지번호
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "수취인 이름", required = true)
        val receiverName //수취인 이름
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "도로명 기본주소", required = true)
        val roadNmAddr1 //도로명 기본주소
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "도로명 상세주소", required = true)
        val roadNmAddr2 //도로명 상세주소
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "배송 휴대폰 번호", required = true)
        val shipMobileNo //배송 휴대폰 번호
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "배송 휴대폰 번호 첫번째", required = true)
        val shipMobileNo1 //배송 휴대폰 번호 첫번째
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "배송 휴대폰 번호 첫번째", required = true)
        val shipMobileNo2 //배송 휴대폰 번호 두번째
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "배송 휴대폰 번호 첫번째", required = true)
        val shipMobileNo3 //배송 휴대폰 번호 세번째
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "우편번호", required = true)
        val zipcode //우편번호
        : String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전화번호첫번째자리", required = true)
        val mobile1: String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전화번호두번째자리", required = true)
        val mobile2: String? = null,

        @JsonProperty(required = true)
        @ApiModelProperty(notes = "전화번호세번째자리", required = true)
        val mobile3: String? = null,

        @JsonProperty(required = false)
        @ApiModelProperty(notes = "노출수취인명", required = false)
        val expReceiverName: String? = null,

        @JsonProperty(required = false)
        @ApiModelProperty(notes = "배송지 별칭", required = false)
        val alias: String? = null
)


data class BlackUserInfo(
        @ApiModelProperty(value = "권한정지범위 1:댓글, 2:구매 3:포인트 4:블랙컨슈머")
        val blackUserType: Int? = null,

        @ApiModelProperty(value = "권한정지시작일자")
        val startDate: String? = null,

        @ApiModelProperty(value = "권한정지종료일자")
        val endDate: String? = null
)