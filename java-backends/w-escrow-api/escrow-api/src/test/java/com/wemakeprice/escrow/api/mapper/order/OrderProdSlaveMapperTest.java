package com.wemakeprice.escrow.api.mapper.order;

import com.wemakeprice.escrow.AbstractRepositoryTest;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.green.web.client.header.UserAgentType;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderProdSlaveMapperTest extends AbstractRepositoryTest {
    @Autowired
    private OrderProdSlaveMapper mapper;

    @Test
    public void testSelectOrderProdByPurchaseNo() {

        List<OrderProd> result = mapper.selectOrderProdByPurchaseNo(54726L);

        OrderProd orderProd = result.get(0);
        assertThat(orderProd.getOrderNo()).isEqualTo(193416L);
        assertThat(orderProd.getPurchaseNo()).isEqualTo(54726L);
        assertThat(orderProd.getBundleNo()).isEqualTo(61173L);
        assertThat(orderProd.getProdNo()).isEqualTo(100188523L);
        assertThat(orderProd.getProdNm()).isEqualTo("[에스크로]일이삼사오육칠팔구십!@#$%^&*()<>{}[]|\\:;\"'/.,?><~`+_=-1234567890q;oeiuo;vh");
        assertThat(orderProd.getProdQty()).isEqualTo(1);
        assertThat(orderProd.getProdPrice()).isEqualTo(2000L);
        assertThat(orderProd.getOrderPrice()).isEqualTo(2000L);
        assertThat(orderProd.getDiscountPrice()).isEqualTo(0L);
        assertThat(orderProd.getPartnerId()).isEqualTo("rotta");
        assertThat(orderProd.getTradeType()).isEqualTo("C");
        assertThat(orderProd.getTaxYn()).isEqualTo("Y");
        assertThat(orderProd.getSellerProdCd()).isEqualTo("");
        assertThat(orderProd.getMdEmpNo()).isEqualTo("TMD0000004");
        assertThat(orderProd.getPlatform()).isEqualTo(UserAgentType.PC);
        assertThat(orderProd.getAffiliateCd()).isNull();


        assertThat(orderProd.getOrderOpt().size()).isEqualTo(1);

        OrderOpt orderOpt = orderProd.getOrderOpt().get(0);
        assertThat(orderOpt.getOptNo()).isEqualTo(4555998L);
        assertThat(orderOpt.getStockBuyNo()).isEqualTo(74474L);
        assertThat(orderOpt.getOptQty()).isEqualTo(1);
    }

    @Test
    public void test_복수상품() {
        List<OrderProd> result = mapper.selectOrderProdByPurchaseNo(54670L);
        assertThat(result.size()).isEqualTo(6);
    }

    @Test
    public void test_복수옵션() {
        List<OrderProd> result = mapper.selectOrderProdByPurchaseNo(54693L);
        assertThat(result.size()).isEqualTo(4);
    }

}
