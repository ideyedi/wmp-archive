package com.wemakeprice.escrow.common.dto.user;

import org.apache.ibatis.type.Alias;

import javax.validation.constraints.Size;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 회원 주소지 수정 param
 */
@Data
@Alias("UserAddressUpdateParam")
public class UserAddressUpdateParam {

    @ApiModelProperty(value = "회원키", hidden = true)
    private Long mid;
    @ApiModelProperty(notes = "받는사람성명", required = true)
    private String receiverName;
    @ApiModelProperty(notes = "별칭")
    private String alias;
    @ApiModelProperty(notes = "전화번호", required = true)
    private String shipMobileNo;
    @Size(max = 7)
    @ApiModelProperty(value = "우편번호")
    private String zipcode;
    @Size(max = 120)
    @ApiModelProperty(value = "기본주소")
    private String addr1;
    @Size(max = 120)
    @ApiModelProperty(value = "상세주소")
    private String addr2;
    @Size(max = 120)
    @ApiModelProperty(value = "도로명 기본주소")
    private String roadNmAddr1;
    @Size(max = 120)
    @ApiModelProperty(value = "도로명 상세주소")
    private String roadNmAddr2;

}
