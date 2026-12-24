package com.wemakeprice.review.dto.model;

import org.apache.ibatis.type.Alias;

import java.io.Serializable;

import io.swagger.annotations.Api;
import lombok.Data;

@Data
@Api("구매후기 수정 시 기본 정보 외에 추가로 사용할 파라미터들 모델")
@Alias("modifyReviewParam")
public class ModifyReviewParam implements Serializable{
    private static final long serialVersionUID = -172802921831478256L;

    private Long mId = 0L;

    private Long reviewSeq = 0L;

    private String content;

    private Long attachSeq = 0L;

    private String delYn;

    private Integer attachCount = 0;



}
