package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.EscrowApiApplication;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.order.builder.claim.ClaimOrderCancelParamBuilder;
import com.wemakeprice.order.builder.create.OrderOptBuilder;
import com.wemakeprice.order.builder.create.OrderProdBuilder;
import com.wemakeprice.order.builder.stock.StockCancelRequestBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.IfProfileValue;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static org.assertj.core.api.Assertions.assertThat;


@RunWith(SpringRunner.class)
@SpringBootTest(classes = StockServiceMartProduct.class)
@EnableAutoConfiguration
@ActiveProfiles(profiles = {"support"})
@IfProfileValue(name = "spring.profiles.active", values = {"dev", "local", "test"})
public class StockServiceMartProductTest {

    @Autowired
    private StockServiceMartProduct stockServiceMartProduct;

    @Test
    public void 마트상품_주문시_재고처리() {
        OrderProd orderProd = OrderProdBuilder.anOrderProd().withProductNo(12345).withProdQty(5).withOrderOpt(OrderOptBuilder.anOrderOpt().withOptNo(1).withOptQty(5), OrderOptBuilder.anOrderOpt().withOptNo(2).withOptQty(10)).build();
        PaymentOrder paymentOrder = aPaymentOrder(orderProd);
        boolean response = stockServiceMartProduct.use(paymentOrder);
        assertThat(response).isTrue();
    }

    @Test
    public void 마트상품_환원_무통장취소() {
        StockCancelRequest stockCancelRequest = StockCancelRequestBuilder.aStockCancelRequest().withProdList(Lists.newArrayList(OrderProdBuilder.anOrderProd().build())).build();
        boolean response = stockServiceMartProduct.restore(stockCancelRequest);

        assertThat(response).isTrue();
    }

    @Test
    public void 마트상품_환원_클레임취소() {
        ClaimOrderCancelParam claimOrderCancelParam = ClaimOrderCancelParamBuilder.aClaimOrderCancelParam().build();
        boolean response = stockServiceMartProduct.claimRestore(claimOrderCancelParam);

        assertThat(response).isTrue();
    }

    private PaymentOrder aPaymentOrder(OrderProd... orderProducts) {
        Bundle bundle = new Bundle();
        bundle.setOrderProdList(Lists.newArrayList(orderProducts));
        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setBundleList(Lists.newArrayList());
        paymentOrder.getBundleList().add(bundle);
        return paymentOrder;
    }
}