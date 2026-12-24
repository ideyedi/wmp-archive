package com.wemakeprice.order.builder.cart;

import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.builder.UserBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.cart.validator.CartAggregate;
import com.wemakeprice.order.user.UserClassifyType;
import org.assertj.core.util.Lists;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.wemakeprice.order.builder.cart.DealCartSaveBuilder.anRequest;

public class CartAggregateBuilder {
    private UserBuilder user = UserBuilder.anUser();
    private DealCartSave dealCartSave = anRequest().build();
    private List<Prod> products = Lists.newArrayList(ProductBuilder.aProduct().build());

    public static CartAggregateBuilder aCartAggregate() {
        return new CartAggregateBuilder();
    }

    public CartAggregateBuilder withProducts(ProductBuilder ... products) {
        this.products = Arrays.stream(products).map(ProductBuilder::build).collect(Collectors.toList());
        return this;
    }

    public CartAggregateBuilder withProducts(Prod ... products) {
        this.products = Lists.newArrayList(products);
        return this;
    }

    public CartAggregate build() {
        return new CartAggregate(dealCartSave, user.build(), products);
    }

    public CartAggregateBuilder withRequest(DealCartSaveBuilder dealCartSave) {
        this.dealCartSave = dealCartSave.build();
        return this;
    }

    public CartAggregateBuilder member() {
        user = user.mid(20L);
        return this;
    }

    public CartAggregateBuilder nonmember() {
        user = user.mid(0L);
        return this;
    }

    public CartAggregateBuilder withUser(UserBuilder user) {
        this.user = user;
        return this;
    }

    public CartAggregateBuilder userClassify(UserClassifyType userClassifyType) {
        this.user = user.userClassify(userClassifyType);
        return this;
    }

    public CartAggregateBuilder directOrder() {
        dealCartSave.setSelectionYn(Constants.Y);
        return this;
    }
}
