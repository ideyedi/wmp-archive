package com.wemakeprice.order.builder.cart;

import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import org.assertj.core.util.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.order.builder.cart.ProdCartSaveBuilder.anItem;

public class DealCartSaveBuilder {
    private String selectionYn = "N";
    private String dealYn = "N";

    private List<ProdCartSave> items = Lists.newArrayList(anItem().build());

    public static DealCartSave aDealCartSave(long mid) {
        DealCartSave request = new DealCartSave();
        request.setProdCartSave(Lists.newArrayList());
        request.setMid(mid);
        return request;
    }

    public static DealCartSave aDealCartSave() {
        return aDealCartSave(10L);
    }

    public static DealCartSaveBuilder anRequest() {
        return new DealCartSaveBuilder();
    }

    public DealCartSaveBuilder withItem(ProdCartSaveBuilder ... items) {
        this.items = Arrays.stream(items).map(ProdCartSaveBuilder::build).collect(Collectors.toList());
        return this;
    }

    public DealCartSaveBuilder directOrder() {
        this.selectionYn = "Y";
        return this;
    }

    public DealCartSave build() {
        DealCartSave result = new DealCartSave();
        result.setSelectionYn(selectionYn);
        result.setProdCartSave(items);
        result.setDealYn(dealYn);
        return result;
    }

    public DealCartSaveBuilder deal() {
        this.dealYn = "Y";
        return this;
    }
}
