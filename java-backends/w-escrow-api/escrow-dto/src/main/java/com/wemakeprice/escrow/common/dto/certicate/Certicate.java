package com.wemakeprice.escrow.common.dto.certicate;

import com.wemakeprice.escrow.common.dto.user.BlackUserInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * Created by dhyoo on 2017. 8. 22..
 */
@Data
@Api(description = "본인인증")
public class Certicate {
    @ApiModelProperty(notes = "아이핀 일련번호")
    private String certIdentifyNo;
    @ApiModelProperty(notes = "CI값")
    private String certCoInfo;
    @ApiModelProperty(notes = "DI값")
    private String smsCertToken;
    @ApiModelProperty(notes = "이름")
    private String userName;
    @ApiModelProperty(notes = "생년월일")
    private String birthDay;
    @ApiModelProperty(notes = "성별")
    private String sex;
    @ApiModelProperty(notes = "핸드폰번호")
    private String mobile;
    @Deprecated // 안씀.
    @ApiModelProperty(notes = "인증방식구분 2:아이판인증 3:핸드폰인증")
    private String certificateType;
    @ApiModelProperty(notes = "검증완료시간")
    private String resultDateTime;
    @ApiModelProperty(notes = "나이")
    private String age;
    // URL정보
    @ApiModelProperty(notes = "staticUrl")
    private String staticUrl;
    @ApiModelProperty(notes = "인증결과")
    private Boolean isAuthenticationResult;
    @ApiModelProperty(notes = "인증성공토큰")
    private String authenticationSuccessToken;
    @ApiModelProperty(notes = "메세지")
    private String message;
    @ApiModelProperty(notes = "블랙컨슈머 정보")
    private List<BlackUserInfo> blackUserInfo;
    // captcha 인증
    private String captchaId;
    private String captchaText;
}
