package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by we on 2017- 3- 2.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@Api(description = "장바구니수정조회결과")
public class CartOptionResponse extends BaseModel {

    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니번호", required = true)
    private long cartNo;
    @JsonProperty(required = true )
    @ApiModelProperty(notes = "회원일련번호", required = true)
    private long mid;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "세션아이디", required = true)
    private String sessionId;
    @ApiModelProperty(value = "옵션타이틀", required = true, position = 1)
    List<String> optTitles = new ArrayList<>();
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "상품정보", required = true)
    Prod prod;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "장바구니정보", required = true)
    List<Cart> cartList = new ArrayList<>();
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "성인여부(Y:성인,N:미성년자)", required = true)
    boolean adult;
    @JsonProperty(required = true)
    @ApiModelProperty(notes = "19금이미지", required = true)
    String adultImgUrl;

    public boolean isMart() {
        return cartList.stream().anyMatch(c -> !ObjectUtils.isEmpty(c.getBranchId()));
    }

    public String getBranchId() {
        return cartList.stream().filter(c -> !ObjectUtils.isEmpty(c.getBranchId())).findFirst().orElse(new Cart()).getBranchId();
    }


    /** FRONT에서 사용하는 정보 시작 **/
    private String staticUrl;
    private long prodNo;
    private String cssUrl;
    private String jsUrl;
    private String productUrl;
    private String chgVer;
    /** FRONT에서 사용하는 정보 종료 **/
}
