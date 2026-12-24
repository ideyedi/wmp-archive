package com.wemakeprice.escrow.api.service.stock;

import com.wemakeprice.escrow.api.mapper.order.OrderProdSlaveMapper;
import com.wemakeprice.escrow.common.dto.claim.ClaimOrderCancelParam;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.stock.StockCancelRequest;
import com.wemakeprice.order.builder.claim.ClaimOrderCancelParamBuilder;
import com.wemakeprice.order.builder.stock.StockCancelRequestBuilder;
import com.wemakeprice.order.product.ProductType;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_M;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class StockServiceManagerTest {
    @InjectMocks
    private StockServiceManager processor;

    @Mock
    private OrderProdSlaveMapper orderProdSlaveMapper;

    @Mock
    private StockServiceNormalProduct normalRestore;

    @Mock
    private StockServiceMartProduct martProduct;

    private Long purchaseNo = 30L;

    @Test
    public void testRestore_normal() {
        StockCancelRequest stockCancelRequest = StockCancelRequestBuilder.aStockCancelRequest().withProdList(Lists.newArrayList(anOrderProd("A"))).build();
        given(orderProdSlaveMapper.selectOrderProdByPurchaseNo(purchaseNo)).willReturn(stockCancelRequest.getOrderProdList());

        processor.restore(stockCancelRequest);
        verify(normalRestore).restore(stockCancelRequest);
    }

    @Test
    public void testRestore_mart상품() {
        StockCancelRequest stockCancelRequest = StockCancelRequestBuilder.aStockCancelRequest().withProdList(Lists.newArrayList(anOrderProd(ORDER_PROD_PROD_TYPE_M))).build();
        given(orderProdSlaveMapper.selectOrderProdByPurchaseNo(purchaseNo)).willReturn(
                Lists.newArrayList(stockCancelRequest.getOrderProdList()));

        processor.restore(stockCancelRequest);

        verify(martProduct).restore(stockCancelRequest);
    }

    @Test
    public void testUse_normal() {
        PaymentOrder paymentOrder = aPaymentOrder(anOrderProd("A"));
        processor.use(paymentOrder);

        verify(normalRestore).use(paymentOrder);
    }

    @Test
    public void testUse_mart() {
        PaymentOrder paymentOrder = aPaymentOrder(anOrderProd(ORDER_PROD_PROD_TYPE_M));
        processor.use(paymentOrder);

        verify(martProduct).use(paymentOrder);
    }

    @Test
    public void testClaimRestore_일반상품() {
        ClaimOrderCancelParam claimOrderCancelParam = ClaimOrderCancelParamBuilder.aClaimOrderCancelParam().build();

        processor.claimRestore(claimOrderCancelParam);
        verify(normalRestore).claimRestore(claimOrderCancelParam);
    }

    @Test
    public void testClaimRestore_마트상품() {
        ClaimOrderCancelParam claimOrderCancelParam = ClaimOrderCancelParamBuilder.aClaimOrderCancelParam().withProductType(ProductType.MART).build();

        processor.claimRestore(claimOrderCancelParam);
        verify(martProduct).claimRestore(claimOrderCancelParam);
    }

    private OrderProd anOrderProd(String productType) {
        OrderProd orderProd = new OrderProd();
        orderProd.setProdType(productType);
        return orderProd;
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