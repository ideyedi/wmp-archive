package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class OptionInfo {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 고유 번호", required = true)
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문 옵션 고유 번호", required = true)
    private Long orderOptNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택옵션명1", required = true)
    private String sopt1Title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택옵션값1", required = true)
    private String sopt1Val;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택옵션명2", required = true)
    private String sopt2Title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택옵션값2", required = true)
    private String sopt2Val;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션명1", required = true)
    private String topt1Title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션값1", required = true)
    private String topt1Val;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션명2", required = true)
    private String topt2Title;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트옵션값2", required = true)
    private String topt2Val;
}
