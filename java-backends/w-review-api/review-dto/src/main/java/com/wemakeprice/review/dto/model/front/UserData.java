package com.wemakeprice.review.dto.model.front;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * Created by KwakJaeeun on 2016. 8. 4..
 */
@Data
@Api(description = "프론트 API 에서 받아오는 회원 정보")
public class UserData {
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 mId", required = true)
    private Integer m_id;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 Id", required = true)
    private String user_id;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 이름", required = true)
    private String user_name;

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "회원 타입 (1:개인회원, 2:md, 3:업체,셀러 4:CS)", required = true)
    private String user_type;
}
