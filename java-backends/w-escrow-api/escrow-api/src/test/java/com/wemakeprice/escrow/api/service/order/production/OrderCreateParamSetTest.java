package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.service.cart.PrdService;
import com.wemakeprice.escrow.api.service.cashReceipt.CashReceiptService;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Addition;
import com.wemakeprice.escrow.common.dto.prod.AdditionBuilder;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.green.crypto.CryptoService;
import com.wemakeprice.order.builder.create.PaymentOrderBuilder;
import com.wemakeprice.order.builder.product.ProductBuilder;
import org.assertj.core.api.Assertions;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Java6Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class OrderCreateParamSetTest {

    @Mock
    private CryptoService cryptoService;
    @Mock
    private PrdService prdService;
    @Mock
    private CashReceiptService cashReceiptService;
    @InjectMocks
    private OrderCreateParamSet orderCreateParamSet;

    @Test
    public void createProdOptionParam() {
        OrderOpt orderOpt = new OrderOpt();
        orderOpt.setOptNo(2222);

        List<OrderOpt> orderOpts = Lists.newArrayList();
        orderOpts.add(orderOpt);

        OrderProd orderProd = new OrderProd();
        orderProd.setProdNo(1234);
        orderProd.setOrderOpt(orderOpts);
        orderProd.setBranchId("GS001");

        List<OrderProd> orderProds = Lists.newArrayList();
        orderProds.add(orderProd);

        Bundle bundle = new Bundle();
        bundle.setOrderProdList(orderProds);

        List<Bundle> bundleList = Lists.newArrayList();
        bundleList.add(bundle);

        ArrayList<OptionProd> optionProds = (ArrayList<OptionProd>) orderCreateParamSet.createProdOptionParam(bundleList);

        assertThat(optionProds.size()).isEqualTo(1);
        assertThat(optionProds.get(0).getBranchId()).isEqualTo("GS001");
    }

    @Test
    public void getOrderProdIsbn13_fromIsbn13() {
        String isbn13 = "9791234567890";
        Addition addition = AdditionBuilder.anAddition().restriction("ISBN").isbn13(isbn13).build();
        Prod prod = ProductBuilder.aProduct().addition(addition).build();

        String returnIsbn = orderCreateParamSet.getOrderProdIsbn13("Y", prod);
        assertThat(returnIsbn).isEqualTo(isbn13);
    }

    @Test
    public void getOrderProdIsbn13_fromIsbn10() {
        String isbn10 = "8912345678";
        Addition addition = AdditionBuilder.anAddition().restriction("ISBN").isbn10(isbn10).build();
        Prod prod = ProductBuilder.aProduct().addition(addition).build();

        String returnIsbn = orderCreateParamSet.getOrderProdIsbn13("Y", prod);
        assertThat(returnIsbn).isEqualTo(isbn10);
    }

    @Test
    public void getOrderProdIsbn13_cultureCostN() {
        String isbn10 = "8912345678";
        Addition addition = AdditionBuilder.anAddition().restriction("ISBN").isbn10(isbn10).build();
        Prod prod = ProductBuilder.aProduct().addition(addition).build();

        String returnIsbn = orderCreateParamSet.getOrderProdIsbn13("N", prod);
        assertThat(returnIsbn).isEqualTo(null);
    }

    @Test
    public void test_KEYWORD_정상() {
        String utmTerm = "나이키위메프";
        String keyword = orderCreateParamSet.getKeyword(PaymentOrderBuilder.aPaymentOrder().withUtmTerm(utmTerm).build());
        Assertions.assertThat(keyword).isEqualTo("나이키위메프");
        // 26자릿수 -> 25자리까지
        Assertions.assertThat(orderCreateParamSet.getKeyword(PaymentOrderBuilder.aPaymentOrder().withUtmTerm("1234567890가나다라마바사아자차abcdef").build())).isEqualTo("1234567890가나다라마바사아자차abcde");
    }

    @Test
    public void test_KEYWORD_NULL() {
        Assertions.assertThat(orderCreateParamSet.getKeyword(PaymentOrderBuilder.aPaymentOrder().withUtmTerm("").build())).isNull();
        Assertions.assertThat(orderCreateParamSet.getKeyword(PaymentOrderBuilder.aPaymentOrder().withUtmTerm(null).build())).isNull();
    }
}
