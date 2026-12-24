package com.wemakeprice.escrow.common.dto.external;

import com.wemakeprice.escrow.common.dto.BaseModel;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "영업일 관리")
public class BusinessDayParam extends BaseModel {

    @ApiModelProperty(notes = "시작일자(지원 포맷 : YYYYMMDD, YYYY-MM-DD)", required = true, position = 1)
    private String fewDay;

    @ApiModelProperty(notes = "추가할 일자 (n일 후, 시작일자를 기준으로 n일 후의 일자)", required = true, position = 2)
    int addDay;

    @ApiModelProperty(notes = "휴일 제외여부 (영업일 계산시 휴일을 제외한다. (Y|N), Default:N)", position = 3)
    private String holidayYn = "N";

    @ApiModelProperty(notes = "출고불가 제외여부 (영업일 계산시 출고불가를 제외한다. (Y|N), Default:N)", position = 4)
    private String nonDeliveryYn = "N";

    @ApiModelProperty(notes = "정산불가 제외여부 (영업일 계산시 정산불가를 제외한다. (Y|N), Default:N)", position = 5)
    private String nonSettleYn = "N";

    @ApiModelProperty(notes = "전일 제외여부(영업일 계산시 전일 제외 여부 (Y|N), Default:N)", position = 6)
    private String ignorePrevDay = "N";

    @ApiModelProperty(notes = "영업일리턴값", position = 7)
    private String businessDay;
}