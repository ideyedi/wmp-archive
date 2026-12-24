package com.wemakeprice.api.order.helper.ordersheet;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProductRequest {
    private List<Product> products;

    @Getter
    @Setter
    public static class Product {
        private int productNo;
        private long salePrice;
        private List<Item> items;
    }

    @Getter
    @Setter
    public static class Item {
        private int optionNo;
        private int quantity;
    }
}
