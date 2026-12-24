package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 페이지 뷰 데이터 API")
@Alias("optionDayLimitParam")
public class OptionDayLimitParam implements Serializable {
    private static final long serialVersionUID = -2210027229680102284L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 mId", required = true)
    private long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "동일한 옵션 번호 에 대해 다시 구매후기를 작성할 수 있는 일자.", required = true)
    private int sameOptNoIntervalDays;

    public OptionDayLimitParam(long mId){
        this.mId = mId;
    }

}