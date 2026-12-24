package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "프론트 API 에서 받아오는 옵션 정보")
@Alias("optionData")
@JsonInclude(JsonInclude.Include.NON_DEFAULT)
public class OptionData implements Serializable{
    private static final long serialVersionUID = 7980640044832002593L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 대표 명", required = true)
    private String mainName;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문자 mId", required = true)
    private Long mId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품 ID", required = true)
    private Long prodNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 번호", required = true)
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션 값 ( ^ => 화면 상의 | 표시 )", required = true)
    private String optTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "판매자 mId", required = true)
    private Long companyMId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "판매자 Id", required = true)
    private String companyId;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "판매자 명", required = true)
    private String companyName;

    @JsonProperty
    @ApiModelProperty(notes = "옵션 합계 금액")
    private Integer totalAmount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "선택 옵션 사용 여부 - Y or N", required = true)
    private String optSelUseYn;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "텍스트 옵션 사용 여부 - Y or N", required = true)
    private String optTxtUseYn;

}
