package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "구매후기첨부파일테이블 모델 클래스")
@Alias("reviewAttachFile")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewAttachFile implements Serializable {
	private static final long serialVersionUID = -6747311218691122972L;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기첨부파일시퀀스 (DataType Long)", required = true)
	private Long attachSeq;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "구매후기테이블", required = true)
	private Review review;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "첨부파일 URL", required = true)
	private String attachUrl;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "첨부파일사이즈", required = true)
	private Integer attachSize;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "첨부파일 가로 사이즈", required = true)
	private Integer attachWidth;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "첨부파일 세로 사이즈", required = true)
	private Integer attachHeight;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "pc용 썸네일 URL", required = true)
	private String thumbPcUrl;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "썸네일PC사이즈", required = true)
	private Integer thumbPcSize;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "PC 썸네일 픽셀 코드", required = true)
	private Integer thumbPcPixelCode;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "PC 용 섬네일 이미지 가로 사이즈", required = true)
	private Integer thumbPcWidth;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "PC 용 섬네일 이미지 세로 사이즈", required = true)
	private Integer thumbPcHeight;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "모바일 용 썸네일 URL", required = true)
	private String thumbMobileUrl;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "썸네일모바일사이즈", required = true)
	private Integer thumbMobileSize;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "모바일 썸네일 픽셀 코드", required = true)
	private Integer thumbMobilePixelCode;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "모바일 용 섬네일 가로 사이즈", required = true)
	private Integer thumbMobileWidth;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "모바일 용 섬네일 세로 사이즈", required = true)
	private Integer thumbMobileHeight;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "삭제여부", required = true)
	private String delYn;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "생성일시", required = true)
	private String regDate;

	@JsonProperty(required = true)
	@ApiModelProperty(notes = "수정일시", required = true)
	private String modifyDate;

}
