package com.wemakeprice.escrow.common.dto.admin;

import com.wemakeprice.green.web.client.header.UserAgentType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Created by dhyoo on 2017. 7. 6..
 */
@ToString
@Setter
@Getter
@NoArgsConstructor
@Api(description = "우선순위 높은 결제 정책에 속한 결제수단")
public class PaymentPolicyMethodResponse {

    @ApiModelProperty(notes = "플랫폼", required = true, position = 1)
    private String platform;
    @ApiModelProperty(notes = "상품번호리스트", required = true, position = 2)
    private List<Long> prodNoList;
    @ApiModelProperty(notes = "대카테고리리스트", required = true, position = 3)
    private List<Integer> lcateList;
    @ApiModelProperty(notes = "중카테고리리스트", required = true, position = 4)
    private List<Integer> mcateList;
    @ApiModelProperty(notes = "소카테고리리스트", required = true, position = 5)
    private List<Integer> scateList;
    @ApiModelProperty(notes = "세카테고리리스트", required = true, position = 6)
    private List<Integer> dcateList;
    @ApiModelProperty(notes = "제휴채널ID", required = true, position = 6)
    private Long channelId;
    @ApiModelProperty(notes = "결제수단코드", position = 8)
    private String parentMethodCd;
    @ApiModelProperty(notes = "상세결제수단", position = 9)
    private String methodCd;
    @ApiModelProperty(notes = "정책번호", position = 10)
    private List<String> ppolicyNo;
    @ApiModelProperty(notes = "PG상점설정", position = 10)
    private String pgDivisionType;
    @ApiModelProperty(notes = "os 타입", position = 10)
    private String osType;
    @ApiModelProperty(notes = "IOS제외버전")
    private String existsIos;
    @ApiModelProperty(notes = "원더페이제외버전")
    private String existsWonder;
    @ApiModelProperty(notes = "무통장제외여부")
    private String exceptVBankYn;

    @Builder
    private PaymentPolicyMethodResponse(String platform, List<Long> prodNoList, List<Integer> lcateList, List<Integer> mcateList, List<Integer> scateList, List<Integer> dcateList
    , Long channelId, String parentMethodCd, String methodCd, List<String> ppolicyNo, String pgDivisionType, String osType, String existsIos, String excludeWonder, String exceptVBankYn) {

        this.platform = platform;
        this.prodNoList = prodNoList;
        this.lcateList = lcateList;
        this.mcateList = mcateList;
        this.scateList = scateList;
        this.dcateList = dcateList;
        this.channelId = channelId != null && channelId > 0 ? channelId : null;
        this.parentMethodCd = parentMethodCd;
        this.methodCd = methodCd;
        this.ppolicyNo = ppolicyNo;
        this.pgDivisionType = pgDivisionType;
        this.osType = osType;
        this.existsIos = existsIos;
        this.existsWonder = excludeWonder;
        this.exceptVBankYn = exceptVBankYn;
    }

    public void setChannelId(Long channelId) {
        if (channelId != null && channelId > 0) {
            this.channelId = channelId;
        }
    }

    public void setUserAgentType(UserAgentType userAgentType) {
        this.platform = userAgentType == UserAgentType.PC ? "PC" : "모바일";
    }
}

