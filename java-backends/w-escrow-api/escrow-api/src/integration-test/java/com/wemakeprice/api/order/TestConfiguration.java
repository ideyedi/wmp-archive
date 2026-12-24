package com.wemakeprice.api.order;

import com.wemakeprice.api.coupon.helper.TestCouponHelper;
import com.wemakeprice.api.order.helper.cart.TestCartHelper;
import com.wemakeprice.api.order.helper.create.TestOrderCreateHelper;
import com.wemakeprice.api.order.helper.create.assertion.BundlesAssert;
import com.wemakeprice.api.order.helper.create.assertion.OrderProdAssert;
import com.wemakeprice.api.order.helper.create.assertion.PaymentAssert;
import com.wemakeprice.api.order.helper.create.assertion.PaymentSeedAssert;
import com.wemakeprice.api.order.helper.create.assertion.PurchaseAssert;
import com.wemakeprice.api.order.helper.create.assertion.ShippingAssert;
import com.wemakeprice.api.order.helper.ordersheet.TestOrderSheetHelper;
import com.wemakeprice.api.order.mock.TestBeanPostProcessor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.transaction.ChainedTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@Import(TestBeanPostProcessor.class)
public class TestConfiguration {
    @Bean(name = "testTransactionManager")
    public ChainedTransactionManager transactionManager(
            @Qualifier("escrowTransactionManager") PlatformTransactionManager escrowTransactionManager,
            @Qualifier("escrowSubTransactionManager") PlatformTransactionManager escrowSubTransactionManager,
            @Qualifier("escrowMqTransactionManager") PlatformTransactionManager escrowMqTransactionManager
    ) {
        return new ChainedTransactionManager(escrowTransactionManager, escrowSubTransactionManager, escrowMqTransactionManager);
    }

    @Bean
    public TestCartHelper cartHelper() {
        return new TestCartHelper();
    }

    @Bean
    public TestOrderSheetHelper orderSheetHelper() {
        return new TestOrderSheetHelper();
    }

    @Bean
    public TestOrderCreateHelper orderCreateHelper() {
        return new TestOrderCreateHelper();
    }

    @Bean
    public TestCouponHelper couponHelper () {
        return new TestCouponHelper();
    }

    @Bean
    public BundlesAssert bundleAssert() {
        return new BundlesAssert();
    }

    @Bean
    public OrderProdAssert orderProdAssert() {
        return new OrderProdAssert();
    }

    @Bean
    public PaymentAssert paymentAssert() {
        return new PaymentAssert();
    }

    @Bean
    public PaymentSeedAssert paymentSeedAssert() {
        return new PaymentSeedAssert();
    }

    @Bean
    public PurchaseAssert purchaseAssert() {
        return new PurchaseAssert();
    }

    @Bean
    public ShippingAssert shippingAssert() {
        return new ShippingAssert();
    }
}
