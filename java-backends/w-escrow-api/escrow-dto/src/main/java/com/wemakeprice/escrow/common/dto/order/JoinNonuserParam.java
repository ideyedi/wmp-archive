package com.wemakeprice.escrow.common.dto.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 6. 26..
 */
@Data
public class JoinNonuserParam {
    @ApiModelProperty(value = "유저일련번호")
    private long mid;
    @ApiModelProperty(value = "회원 상태")
    private String userStatus;
    @ApiModelProperty(value = "이름")
    private String userName;
    @ApiModelProperty(value = "실명인증 여부")
    private Boolean isRealName; // 실명인증 여부
    @ApiModelProperty(value = "실명인증 수단")
    private int realNameCertificateType; // 실명인증 수단 - 2: i-pin ,3: 휴대폰
    @ApiModelProperty(value = "핸드폰")
    private String mobile;
    @ApiModelProperty(value = "이메일")
    private String email;
    @ApiModelProperty(value = "생일")
    private String birth;
}
