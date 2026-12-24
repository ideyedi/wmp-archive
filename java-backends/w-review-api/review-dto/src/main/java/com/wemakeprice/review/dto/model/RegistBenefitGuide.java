package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 등록 혜택 안내 문구.")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class RegistBenefitGuide {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "제목", required = true)
    private String title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "게시 중단 이유 목록", required = true)
    private List<String> contents;
}
