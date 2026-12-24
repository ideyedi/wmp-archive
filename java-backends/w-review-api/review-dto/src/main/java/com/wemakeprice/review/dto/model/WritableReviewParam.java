package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 페이지 뷰 데이터 API")
@Alias("writableReviewParam")
public class WritableReviewParam implements Serializable{
    private static final long serialVersionUID = 4372684125875405739L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 mId", required = true)
    private long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 > 구매후기 : 작성 가능한 구매후기 개수 조회기간", required = true)
    private int reviewWritableCountPeriod;

    public WritableReviewParam(long mId){
        this.mId = mId;
    }

    public WritableReviewParam(){

    }

}