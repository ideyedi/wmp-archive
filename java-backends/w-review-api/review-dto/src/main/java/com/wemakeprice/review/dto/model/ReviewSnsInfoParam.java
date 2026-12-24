package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

@Data
@Api(description = "구매후기 SNS 및 팝업 정보 추출을 위한 파라미터")
@Alias("reviewSnsInfoParam")
public class ReviewSnsInfoParam implements Serializable {
    private static final long serialVersionUID = -6650916154542607355L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기 SEQ(dataType Long)", required = true)
    private Long reviewSeq;

    @JsonProperty
    @ApiModelProperty(notes = "회원 ID")
    private long mId = 0;

    public ReviewSnsInfoParam(Long reviewSeq) {
        this.reviewSeq = reviewSeq;
    }
}
