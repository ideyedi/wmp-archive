package com.wemakeprice.order;

public interface OrderableItem {
    long getProductNo();

    int getQuantity();

    long getSalePrice();
}
