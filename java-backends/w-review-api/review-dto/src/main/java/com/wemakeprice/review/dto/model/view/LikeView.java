package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.LikeInfo;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "좋아요 반환 정보")
public class LikeView extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -4017987830955121187L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "좋아요 반환 데이터", required = true)
    private LikeInfo data;
}
