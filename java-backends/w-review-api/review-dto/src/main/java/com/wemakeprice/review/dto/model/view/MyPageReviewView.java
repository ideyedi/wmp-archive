package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.MyPageReviewViewData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by we on 2016. 7. 24..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "마이페이지 구매후기 페이지 뷰 반환 모델")
public class MyPageReviewView extends DefaultJsonView implements Serializable{
    private static final long serialVersionUID = 2928212015336901068L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 페이지 뷰 데이터", required = true)
    private MyPageReviewViewData data;
}
