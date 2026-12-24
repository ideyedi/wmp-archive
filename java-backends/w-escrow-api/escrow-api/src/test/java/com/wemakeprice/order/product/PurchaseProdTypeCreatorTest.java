package com.wemakeprice.order.product;

import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.order.builder.product.ShipBuilder;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static com.wemakeprice.escrow.common.Constants.PROD_SHIP_METHOD_OP;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class PurchaseProdTypeCreatorTest {
    @InjectMocks
    private PurchaseProdTypeCreator creator;

    @Mock
    private CashReceiptService cashReceiptService;

    @Test
    public void testIsAdultLimit() {
        Prod prod = aProduct().withAdultLimit(true).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isAdultLimit()).isTrue();

        assertThat(result.isLocalLiquor()).isFalse();
        assertThat(result.isContainTicket()).isFalse();
        assertThat(result.isContainSafetyNumberNonDisp()).isFalse();
    }

    @Test
    public void testLocalLiquor() {
        Prod prod = aProduct().localLiquor().build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isLocalLiquor()).isTrue();
        assertThat(result.isAdultLimit()).isFalse();
    }

    @Test
    public void testRPU() {
        Prod prod = aProduct().withMallType(MallType.NPU).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isContainNpu()).isTrue();
        assertThat(result.isLocalLiquor()).isFalse();
    }

    @Test
    public void testTicket() {
        Prod prod = aProduct().withProductType(ProductType.E_TICKET).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isContainTicket()).isTrue();
        assertThat(result.isLocalLiquor()).isFalse();
    }

    @Test
    public void testIcp() {
        Prod prod = aProduct().withMallType(MallType.ICP).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isContainIcp()).isTrue();
        assertThat(result.isLocalLiquor()).isFalse();
    }

    @Test
    public void testExceptionMountainIsland() {
        Prod prod = aProduct().withShip(ShipBuilder.aShip().exceptShipAreaMountainIsland()).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isShipAreaNoMountainIsland()).isTrue();
        assertThat(result.isLocalLiquor()).isFalse();
    }

    @Test
    public void testLocal() {
        Prod prod = aProduct().withProductType(ProductType.LOCAL).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isContainLocalProd()).isTrue();
        assertThat(result.isLocalLiquor()).isFalse();
    }

    @Test
    public void testMart() {
        Prod prod = aProduct().withProductType(ProductType.MART).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isContainMartProd()).isTrue();
        assertThat(result.isLocalLiquor()).isFalse();
        assertThat(result.isNoCashReceipt()).isFalse();
    }

    @Test
    public void testNoSafetyDisplay() {
        Prod prod = aProduct().withShip(ShipBuilder.aShip().safetyNoDisplay()).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));

        assertThat(result.isContainSafetyNumberNonDisp()).isFalse();

        assertThat(result.isLocalLiquor()).isFalse();
        assertThat(result.isNoCashReceipt()).isFalse();
    }

    @Test
    public void setOversea() {
        Prod prod = aProduct().withShip(ShipBuilder.aShip().shipMethod(PROD_SHIP_METHOD_OP)).build();

        PurchaseProdType result = creator.create(Lists.newArrayList(prod, aProduct().build()));
        assertThat(result.isPersonalOversea()).isTrue();

        assertThat(result.isContainSafetyNumberNonDisp()).isFalse();
        assertThat(result.isNoCashReceipt()).isFalse();
    }

    @Test
    public void testCompositeCheck() {
        Prod martProd = aProduct().withProductType(ProductType.MART).build();
        Prod local = aProduct().withProductType(ProductType.LOCAL).build();
        Prod mountains = aProduct().withShip(ShipBuilder.aShip().exceptShipAreaMountainIsland()).build();

        given(cashReceiptService.isSkipCashReceiptByCategory(anySet())).willReturn(true);

        PurchaseProdType result = creator.create(Lists.newArrayList(martProd, local, mountains));

        assertThat(result.isContainMartProd()).isTrue();
        assertThat(result.isContainLocalProd()).isTrue();
        assertThat(result.isShipAreaNoMountainIsland()).isTrue();
        assertThat(result.isNoCashReceipt()).isTrue();

        assertThat(result.isLocalLiquor()).isFalse();
        assertThat(result.isContainNpu()).isFalse();
        assertThat(result.isContainTicket()).isFalse();

    }
}
