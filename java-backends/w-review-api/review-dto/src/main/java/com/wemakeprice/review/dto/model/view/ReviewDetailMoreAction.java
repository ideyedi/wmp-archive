package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;

@Data
@Api(value = "모바일앱 마이페이지의 구매후기 상세에서 취할 수 있는 추가 액션을 정의")
public class ReviewDetailMoreAction implements Serializable {

    private static final long serialVersionUID = 3038258890426791832L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "추가 액션의 명칭 (공유 | 수정 | 삭제)", required = true)
    private String actionTitle;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "액션이 수행해야 할 링크 정보", required = true)
    private String actionLink;
}
