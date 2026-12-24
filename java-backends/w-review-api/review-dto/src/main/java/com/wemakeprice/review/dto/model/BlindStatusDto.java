package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api("마이페이지 구매후기 블라인드 사유")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BlindStatusDto {

    @ApiModelProperty(notes = "블라인드 제목")
    private String blindTitle;

    @ApiModelProperty(notes = "블라인드 사유")
    private String reasonContent;

    @ApiModelProperty(notes = "블라인드 일시")
    private String regDate;

    public BlindStatusDto(){
        setBlindTitle("게시중단 사유");
    }
}
