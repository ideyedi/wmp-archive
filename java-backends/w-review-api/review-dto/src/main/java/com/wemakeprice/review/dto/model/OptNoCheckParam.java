package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("동일 상품의 동일 옵션을 구매했는지 확인하기 위한 쿼리의 파라미터")
@Alias("optNoCheckParam")
public class OptNoCheckParam implements Serializable{
    private static final long serialVersionUID = 5054455722957742504L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "mId", required = true)
    private long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "option id", required = true)
    private long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "동일 옵션 구매후기 작성 제한 일수", required = true)
    private int sameOptNoIntervalDays;

    public OptNoCheckParam(long mId, long optNo) {
        this.mId = mId;
        this.optNo = optNo;
    }
}
