package com.wemakeprice.escrow.common.dto.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.wemakeprice.escrow.common.dto.BaseModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.util.ObjectUtils;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by we on 2017- 2- 14.
 */
@Data
@EqualsAndHashCode(callSuper=false)
@NoArgsConstructor
@ApiModel("장바구니-딜(상품)-저장")
public class DealCartSave extends BaseModel implements Serializable{

    @ApiModelProperty(value = "장바구니번호")
    private long cartNo;

    @ApiModelProperty(value = "회원일련번호")
    private long mid;

    @ApiModelProperty(value = "세션아이디")
    private String sessionId;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "구매하기여부(Y/N)", required = true)
    private String selectionYn;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "딜여부(Y:딜상세접근,N:상품상세접근)", required = true)
    private String dealYn;

    public String getDealYn() {
        if (ObjectUtils.isEmpty(dealYn)) {
            return dealNo > 0 ? "Y" : "N";
        } else {
            return dealYn;
        }
    }

    @ApiModelProperty(value = "딜번호", position = 6)
    private long dealNo;

    @ApiModelProperty(value = "지점번호")
    private String branchId;

    @JsonProperty(required = true)
    @ApiModelProperty(value = "상품정보", required = true, position = 7)
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<ProdCartSave> prodCartSave;

    @Builder
    private DealCartSave(long cartNo, long mid, String sessionId, String selectionYn, String dealYn, long dealNo,
        String branchId, List<ProdCartSave> prodCartSave) {
        this.cartNo = cartNo;
        this.mid = mid;
        this.sessionId = sessionId;
        this.selectionYn = selectionYn;
        this.dealYn = dealYn;
        this.dealNo = dealNo;
        this.branchId = branchId;
        this.prodCartSave = prodCartSave;
    }

    public static DealCartSave create(String selectionYn, long dealNo, String branchId, List<ProdCartSave> prodCartSave) {
        DealCartSave dealCartSave = new DealCartSave();
        dealCartSave.setSelectionYn(selectionYn);
        dealCartSave.setDealNo(dealNo);
        dealCartSave.setBranchId(branchId);
        dealCartSave.setProdCartSave(prodCartSave);
        return dealCartSave;
    }

    public Map<String, List<CartOptionSave>> createOptionMap() {
        Map<String, List<CartOptionSave>> prodOptionMap = new HashMap<>();

        prodCartSave.forEach(p -> {
            String prodNo = Long.toString(p.getProdNo());
            List<CartOptionSave> cartOptionSaveList = p.getCartOptionSave();
            prodOptionMap.put(prodNo, cartOptionSaveList);
        });

        return prodOptionMap;
    }

}
