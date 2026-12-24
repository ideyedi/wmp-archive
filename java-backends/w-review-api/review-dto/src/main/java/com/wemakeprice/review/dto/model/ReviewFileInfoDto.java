package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Api("구매후기에 첨부된 이미지 정보 DTO")
@Alias("reviewFileInfoDto")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewFileInfoDto {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "구매후기첨부파일시퀀스 (DataType Long)", required = true)
    private Long attachSeq;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "파일 타입(IMG, VOD)", required = true)
    private String attachType;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일 URL", required = true)
    private String attachUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일 가로 사이즈", required = true)
    private Integer attachWidth;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일 세로 사이즈", required = true)
    private Integer attachHeight;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일 용량", required = true)
    private Integer attachSize;

    /*
     * 페이스북 공유시 캐시 업데이트를 위해 수정일자가 필요하여 추가함. (2018.06.14)
     */
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "첨부파일 수정 일자", required = true)
    private String attachModifyDate;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "pc용 썸네일 URL", required = true)
    private String thumbPcUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 용 썸네일 URL", required = true)
    private String thumbMobileUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "이미지 URL", required = true)
    private String imageUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 섬네일 이미지 URL", required = true)
    private String pcThumbImageUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 썸네일 이미지 용량", required = true)
    private Integer pcThumbImageSize;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 섬네일 이미지 width", required = true)
    private Integer pcThumbImageWidth;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "PC 섬네일 이미지 height", required = true)
    private Integer pcThumbImageHeight;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 섬네일 이미지 URL", required = true)
    private String mobileThumbImageUrl;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 썸네일 이미지 용량", required = true)
    private Integer mobileThumbImageSize;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 섬네일 이미지 width", required = true)
    private Integer mobileThumbImageWidth;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "모바일 섬네일 이미지 height", required = true)
    private Integer mobileThumbImageHeight;
}
