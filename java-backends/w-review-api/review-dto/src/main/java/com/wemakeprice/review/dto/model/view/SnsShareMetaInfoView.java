package com.wemakeprice.review.dto.model.view;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.review.dto.model.DefaultJsonView;
import com.wemakeprice.review.dto.model.SnsShareMetaData;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Api("구매후기 SNS 공유용 메타 데이터 모델")
public class SnsShareMetaInfoView extends DefaultJsonView implements Serializable {

	private static final long serialVersionUID = 5329142976929357145L;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유용 - OpenGraphic Protocol 스펙에 맞는 데이터")
	private SnsShareMetaData data;
}
