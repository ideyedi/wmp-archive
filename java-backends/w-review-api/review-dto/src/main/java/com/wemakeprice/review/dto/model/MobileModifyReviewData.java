package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api(description = "모바일앱용 구매후기 수정화면 초기화 데이터")
@JsonInclude(Include.NON_NULL)
public class MobileModifyReviewData extends ModifyReviewData {

    private static final long serialVersionUID = -2595087678901865433L;

    @JsonProperty
    @ApiModelProperty(notes = "평점별 문구")
    private List<SatisfactionTitle> satisfactionTitleList;

    @JsonProperty
    @ApiModelProperty(notes = "경고문구 리스트")
    private List<Dialog> dialogList;

    @JsonProperty
    @ApiModelProperty(notes = "가능한 액션 리스트")
    private List<ActionLink> actionLinkList;

    @JsonProperty
    @ApiModelProperty(notes = "구매한 상품명")
    private String prodNm;
}
