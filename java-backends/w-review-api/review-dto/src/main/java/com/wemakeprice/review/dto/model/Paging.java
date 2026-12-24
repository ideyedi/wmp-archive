package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.util.Optional;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@Api(description = "페이징 정보")
public class Paging implements Serializable{

    private static final long serialVersionUID = -8447837287622753202L;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블럭 시작 번호", required = true)
    private Integer blockStart;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "블럭 끝 번호", required = true)
    private Integer blockEnd;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "현재 페이지", required = true)
    private Integer page;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "페이지당 게시물 수", required = true)
    private Integer limit;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 게시물 수", required = true)
    private Integer totalCount;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "전체 페이지 수", required = true)
    private Integer totalPage;

    public Paging(){}
    public Paging(PcPaging pcPaging){
        setBlockStart(Optional.of(pcPaging.getBlockStart()).orElse(1));
        setBlockEnd(Optional.of(pcPaging.getBlockEnd()).orElse(1));
        setPage(Optional.of(pcPaging.getPage()).orElse(1));
        setLimit(Optional.of(pcPaging.getLimit()).orElse(10));
        setTotalCount(Optional.of(pcPaging.getTotalCount()).orElse(0));
        setTotalPage(Optional.of(pcPaging.getTotalPage()).orElse(1));
    }


}
