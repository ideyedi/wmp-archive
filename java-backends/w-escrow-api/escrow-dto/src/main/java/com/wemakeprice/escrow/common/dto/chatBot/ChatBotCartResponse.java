package com.wemakeprice.escrow.common.dto.chatBot;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;

import java.util.ArrayList;
import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "챗봇-장바구니조회결과")
public class ChatBotCartResponse extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니번호", required = true, position = 1)
    private long cartNo;
    @JsonProperty(required = true )
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 2)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "챗봇-장바구니배송정책별리스트", required = true, position = 3)
    List<ChatBotCartShipPolicyNo> chatBotCartShipPolicyNoList = new ArrayList<>();
}
