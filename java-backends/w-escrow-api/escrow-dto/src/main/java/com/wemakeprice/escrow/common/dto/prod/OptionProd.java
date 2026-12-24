package com.wemakeprice.escrow.common.dto.prod;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OptionProd { // 주문대상 상품 조회 - 상품정보
    private long prodNo;            // 상품번호
    private String branchId;        // 지점번호
    private List<Long> optNoList;   // 옵션번호 리스트

    public static OptionProd from(CartSave cartSave) {
        return createOptionProd(cartSave.getProdNo(), cartSave.getBranchId(), cartSave.getCartOptionSave());
    }

    public static OptionProd from(ProdCartSave prodCartSave, String branchId) {
        return createOptionProd(prodCartSave.getProdNo(), branchId, prodCartSave.getCartOptionSave());
    }

    private static OptionProd createOptionProd(long prodNo, String branchId, List<CartOptionSave> cartOptionSaves) {
        OptionProd optionProd = new OptionProd();
        optionProd.setProdNo(prodNo);
        optionProd.setBranchId(branchId);
        if (!ObjectUtils.isEmpty(cartOptionSaves)) {
            optionProd.setOptNoList(cartOptionSaves.stream().map(CartOptionSave::getOptNo).collect(Collectors.toList()));
        }
        return optionProd;
    }
}