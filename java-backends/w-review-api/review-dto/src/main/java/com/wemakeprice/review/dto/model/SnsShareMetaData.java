package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class SnsShareMetaData implements Serializable {

	private static final long serialVersionUID = -5843032493425749063L;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 구매후기 번호")
	private Long reviewSeq = 0L;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 상품번호")
	private Long prodNo = 0L;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 제목(상품명)")
	private String ogTitle;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 이미지(구매후기 첨부 혹은 상품 이미지)")
	private String ogImage;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 이미지 가로 픽셀 사이즈")
	private int ogImageWidth = 0;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 이미지 세로 픽셀 사이즈")
	private int ogImageHeight = 0;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기 SNS 공유 - 내용 (구매후기 작성 내용)")
	private String ogDescription;
}
