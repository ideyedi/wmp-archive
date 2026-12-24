package com.wemakeprice.order.builder.product;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.prod.Item;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import org.assertj.core.util.Lists;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.escrow.common.Constants.OPTION_SALE_STATUS_A;
import static com.wemakeprice.escrow.common.Constants.OPTION_SALE_STATUS_S;

public class OptionValueBuilder {
    private long optNo = 1;
    private String optVal;
    private String saleStatus = OPTION_SALE_STATUS_A;
    private Integer priority;
    private Integer stockCount = 10;
    private String sellerOptCd;
    private String dispYn = Constants.Y;
    private long optPrice;
    private long optSalePrice;

    private List<Item> itemList = null;

    private List<OptionSelValue> valueList = new ArrayList<>();

    public static OptionValueBuilder anOptionValue() {
        return new OptionValueBuilder();
    }

    public OptionValueBuilder optNo(long optNo) {
        this.optNo = optNo;
        return this;
    }

    public OptionValueBuilder stockCount(int stockCount) {
        this.stockCount = stockCount;
        return this;
    }

    public OptionValueBuilder optVal(String optVal) {
        this.optVal = optVal;
        return this;
    }

    public OptionValueBuilder sellerOptCd(String sellerOptCd) {
        this.sellerOptCd = sellerOptCd;
        return this;
    }

    public OptionValueBuilder values(OptionValueBuilder ... values) {
        this.valueList = Arrays.stream(values).map(OptionValueBuilder::build).collect(Collectors.toList());
        return this;
    }

    public OptionValueBuilder items(Item ... items) {
        this.itemList = Lists.newArrayList(items);
        return this;
    }

    public OptionValueBuilder optPrice(long optPrice) {
        this.optPrice = optPrice;
        return this;
    }

    public OptionValueBuilder optSalePrice(long optSalePrice) {
        this.optSalePrice = optSalePrice;
        return this;
    }

    public OptionSelValue build() {
        OptionSelValue result = new OptionSelValue();
        result.setOptNo(optNo);
        result.setSaleStatus(saleStatus);
        result.setPriority(priority);
        result.setStockCount(stockCount);
        result.setSellerOptCd(sellerOptCd);
        result.setDispYn(dispYn);
        result.setValueList(valueList);
        result.setOptVal(optVal);
        result.setItemList(itemList);
        result.setOptSalePrice(optSalePrice);
        result.setOptPrice(optPrice);
        return result;
    }

    public OptionValueBuilder outOfStock() {
        this.saleStatus = OPTION_SALE_STATUS_S;
        return this;
    }

    public OptionValueBuilder display(boolean display) {
        this.dispYn = display ? Constants.Y : Constants.N;
        return this;
    }

}
