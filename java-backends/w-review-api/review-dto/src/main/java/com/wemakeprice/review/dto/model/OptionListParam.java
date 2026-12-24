package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기 옵션 리스트 가져오기 파라미터")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OptionListParam {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문번호", required = true)
    private Long orderNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "옵션번호", required = true)
    private Long optNo;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "주문옵션번호", required = true)
    private Long orderOptNo;

    @JsonProperty
    @ApiModelProperty(notes = "page - 0 일 경우에는 페이징 업음.")
    private Integer page = 0;

    @JsonProperty
    @ApiModelProperty(notes = "list limit - 0 일 경우에는 limit 없음.")
    private Integer limit = 0;

    @JsonProperty
    @ApiModelProperty(notes = "limit offset")
    private Integer offset = 0;

    @JsonProperty
    @ApiModelProperty(notes = "optNo 리스트 (구매후기 재작성 제한기간 이내에 존재하는 optNo)")
    private List<Long> optNoList;

}
