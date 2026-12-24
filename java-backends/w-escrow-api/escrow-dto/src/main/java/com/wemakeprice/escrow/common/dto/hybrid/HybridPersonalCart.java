package com.wemakeprice.escrow.common.dto.hybrid;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.wemakeprice.escrow.common.dto.BaseModel;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "장바구니 저장/삭제/수정")
public class HybridPersonalCart extends BaseModel {

    @ApiModelProperty(notes = "장바구니번호", required = true, position = 1)
    private String cartNo;
    @ApiModelProperty(notes = "구매번호", required = true, position = 2)
    private String purchaseNo;
    @ApiModelProperty(notes = "회원일련번호", required = true, position = 3)
    private String mid;
    @ApiModelProperty(notes = "등록일시", required = true, position = 4)
    private String regTime;
    @ApiModelProperty(notes = "(1:장바구니저장,2:장바구니저장(로그인 병합),3:장바구니(딜,상품상세)바로구매,4:장바구니삭제,5:장바구니삭제(기간만료 자동삭제),6:옵션변경(CRUD가 모두 발생함),7:장바구니구매하기", required = true, position = 5)
    private String personalCartAction;
    @ApiModelProperty(notes = "장바구니상품리스트", required = true, position = 6)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<HybridPersonalCartProd> hybridPersonalCartProdList;

}