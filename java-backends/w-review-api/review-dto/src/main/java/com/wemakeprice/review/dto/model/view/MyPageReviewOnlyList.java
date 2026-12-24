package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.MyPageReviewListData;
import com.wemakeprice.review.dto.model.DefaultJsonView;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Created by khw on 2016. 7. 24..
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "마이페이지 구매후기 리스트 반환 모델")
public class MyPageReviewOnlyList extends DefaultJsonView implements Serializable {
    private static final long serialVersionUID = -1509050853126105009L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "마이페이지 구매후기 리스트", required = true)
    private MyPageReviewListData data;
}
