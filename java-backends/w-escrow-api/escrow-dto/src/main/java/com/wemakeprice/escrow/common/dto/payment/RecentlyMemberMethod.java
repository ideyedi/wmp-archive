package com.wemakeprice.escrow.common.dto.payment;

import com.wemakeprice.escrow.common.dto.admin.ParentMethodCd;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by hoons on 2017. 8. 3..
 */
@Data
public class RecentlyMemberMethod {
    @ApiModelProperty(notes = "최근결제수단번호", required = true)
    private long memberMethodNo;
    @ApiModelProperty(notes = "회원고유번호", required = true)
    private long mid;
    @ApiModelProperty(notes = "결제수단(CARD:카드,VBANK:가상계좌,RBANK:실시간,PHONE:핸드폰)", required = true)
    private ParentMethodCd parentMethodCd;
    @ApiModelProperty(notes = "결제수단상세코드", required = true)
    private String methodCd;
    @ApiModelProperty(notes = "최근결제수단저장여부(Y:저장)", required = true)
    private String recentlyStatus;
    @ApiModelProperty(notes = "등록일시", required = true)
    private String regDt;
    @ApiModelProperty(notes = "수정일시", required = true)
    private String chgDt;
}
