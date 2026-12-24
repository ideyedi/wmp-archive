package com.wemakeprice.escrow.common.dto.common;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by dhyoo on 2017. 6. 30..
 */
@Data
@Api(description = "배송지 조회 DTO")
public class ShipAddressDto
{
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "기본주소", required = true)
    private String addr1 ; //기본주소
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상세주소", required = true)
    private String addr2 ; //상세주소
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "기본배송지 설정여부", required = true)
    private String defaultYn; //기본배송지 설정여부
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원키", required = true)
    private String mid ;//회원키
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주소지번호", required = true)
    private String mshipAddrSeq ;//주소지번호
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "수취인 이름", required = true)
    private String receiverName ;//수취인 이름
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "도로명 기본주소", required = true)
    private String roadNmAddr1 ;//도로명 기본주소
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "도로명 상세주소", required = true)
    private String roadNmAddr2 ;//도로명 상세주소
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송 휴대폰 번호", required = true)
    private String shipMobileNo ;//배송 휴대폰 번호
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송 휴대폰 번호 첫번째", required = true)
    private String shipMobileNo1 ;//배송 휴대폰 번호 첫번째
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송 휴대폰 번호 첫번째", required = true)
    private String shipMobileNo2 ;//배송 휴대폰 번호 두번째
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "배송 휴대폰 번호 첫번째", required = true)
    private String shipMobileNo3 ;//배송 휴대폰 번호 세번째
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "우편번호", required = true)
    private String zipcode ;//우편번호
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전화번호첫번째자리", required = true)
    private String mobile1;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전화번호두번째자리", required = true)
    private String mobile2;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전화번호세번째자리", required = true)
    private String mobile3;
    @JsonProperty(required = false)
    @ApiModelProperty(notes = "노출수취인명", required = false)
    private String expReceiverName;
    @JsonProperty(required = false)
    @ApiModelProperty(notes = "배송지 별칭", required = false)
    private String alias;
}

