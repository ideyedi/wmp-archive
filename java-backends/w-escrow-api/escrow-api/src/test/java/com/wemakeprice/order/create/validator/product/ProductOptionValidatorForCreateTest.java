package com.wemakeprice.order.create.validator.product;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.prod.Item;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import com.wemakeprice.order.builder.product.ProductBuilder;
import com.wemakeprice.order.product.ProductType;
import com.wemakeprice.order.product.TransType;
import org.junit.Test;

import static com.wemakeprice.order.builder.create.OrderOptBuilder.anOrderOpt;
import static com.wemakeprice.order.builder.create.OrderProdBuilder.anOrderProd;
import static com.wemakeprice.order.builder.product.OptionBuilder.anOption;
import static com.wemakeprice.order.builder.product.OptionTextBuilder.anOptionText;
import static com.wemakeprice.order.builder.product.OptionValueBuilder.anOptionValue;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ProductOptionValidatorForCreateTest {
    private ProductOptionValidatorForCreate validator = new ProductOptionValidatorForCreate();

    @Test
    public void testValidate_1단계() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withOptQty(4)).withProdQty(3).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).optTitles("title1").values(
                        anOptionValue().optNo(optionNo).optVal("val1").sellerOptCd("sellerOptCD")
                )
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testValidate_1단계_2option() {
        long optionNo1 = 3L;
        long optionNo2 = 11L;
        OrderProd orderProd = anOrderProd().withOrderOpt(
                anOrderOpt().withOptNo(optionNo1).withOptQty(4),
                anOrderOpt().withOptNo(optionNo2).withOptQty(2)
        ).withProdQty(3).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).optTitles("title1").values(
                        anOptionValue().optNo(optionNo1).optVal("val1").sellerOptCd("sellerOptCD"),
                        anOptionValue().optNo(optionNo2).optVal("val1_2").sellerOptCd("sellerOptCD_2")
                )
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testValidate_1단계_옵션없음() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(90))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5102.getMessage());
    }

    @Test
    public void testValidate_1단계_품절() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo).outOfStock())
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.NOT_SALE.getMessage());
    }

    @Test
    public void testValidate_1단계_전시중지() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo).display(false))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5102.getMessage());
    }

    @Test
    public void testValidate_1단계_직매입_정상() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withTransType(TransType.DIRECT).withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo).items(new Item()))
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testValidate_1단계_직매입_자재정보없음() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withTransType(TransType.DIRECT).withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5072.getMessage());
    }

    @Test
    public void testValidate_2단계() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withOptQty(4)).withProdQty(3).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).optTitles("title1", "title2").values(
                        anOptionValue().values(anOptionValue().optNo(optionNo).optVal("val2").sellerOptCd("sellerOptCD2"))
                )
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testValidate_2단계_옵션없음() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().values(anOptionValue().optNo(90)))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5102.getMessage());
    }

    @Test
    public void testValidate_2단계_품절() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().values(anOptionValue().optNo(optionNo).outOfStock()))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.NOT_SALE.getMessage());
    }

    @Test
    public void testValidate_2단계_전시중지() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().values(anOptionValue().optNo(optionNo).display(false)))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5102.getMessage());
    }

    @Test
    public void testValidate_2단계_직매입_정상() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withTransType(TransType.DIRECT).withOption(anOption()
                .optionUse(true).values(anOptionValue().values(anOptionValue().optNo(optionNo).items(new Item())))
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testValidate_2단계_직매입_자재정보없음() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withTransType(TransType.DIRECT).withOption(anOption()
                .optionUse(true).values(anOptionValue().values(anOptionValue().optNo(optionNo)))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5072.getMessage());
    }

    @Test
    public void testTextOption_1단계() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withTopt1("1", null)).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(1).optTitle("1", null)).values(anOptionValue().optNo(optionNo))
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testTextOption_1단계_invalid_title() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo)).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(1).optTitle("1", null)).values(anOptionValue().optNo(optionNo))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.DIFFERENT_OPT.getMessage());
    }

    @Test
    public void testTextOption_1단계_invalid_depth() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withTopt1("1", null)).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(2).optTitle("1", null)).values(anOptionValue().optNo(optionNo))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5047.getMessage());
    }

    @Test
    public void testTextOption_1단계_옵션정보없음() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withTopt1("1", null)).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(1).optTitle("1", null)).values(anOptionValue().optNo(30))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5102.getMessage());
    }

    @Test
    public void testTextOption_2단계() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withTopt("1", "2")).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(2).optTitle("1", "2")).values(anOptionValue().optNo(optionNo))
        ).build();

        validator.validate(orderProd, product);
    }

    @Test
    public void testTextOption_2단계_invalid_title() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withTopt("1", null)).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(1).optTitle("1", "2")).values(anOptionValue().optNo(optionNo))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.DIFFERENT_OPT.getMessage());
    }

    @Test
    public void testTextOption_2단계_invalid_depth() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withDepth(1).withTopt("1", "2")).build();
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optUse(true).optDepth(1).optTitle("1", "2")).values(anOptionValue().optNo(optionNo))
        ).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5047.getMessage());
    }

    @Test
    public void validateOrderOpt_마트상품_재고체크_제외() {
        Prod martProd = ProductBuilder.aProduct().withProductType(ProductType.MART).build();
        Prod normalProd = ProductBuilder.aProduct().build();

        assertThat(martProd.isStockCheck()).isFalse();
        assertThat(normalProd.isStockCheck()).isTrue();
    }

    @Test
    public void validateOrderOpt_옵션상품_금액변경() {
        long optionNo = 3L;
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withDepth(1).withOptPrice(100)).build();
        Prod product = aProduct().withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo).optPrice(-100))).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_SALE_PRICE.getMessage());
    }

    @Test
    public void validateOrderOpt_옵션상품_옵션가_마이너스() {
        long optionNo = 3L;
        Sale sale = new Sale();
        sale.setSalePrice(4500);
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withDepth(1).withOptPrice(-5000)).build();
        Prod product = aProduct().withSale(sale).withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo).optPrice(-5000))).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_SALE_PRICE.getMessage());
    }

    @Test
    public void validateOrderOpt_옵션상품_옵션적용가() {
        long optionNo = 3L;
        Sale sale = new Sale();
        sale.setSalePrice(3500);
        OrderProd orderProd = anOrderProd().withOrderOpt(anOrderOpt().withOptNo(optionNo).withDepth(1).withOptPrice(2500)).build();
        Prod product = aProduct().withSale(sale).withOption(anOption()
                .optionUse(true).values(anOptionValue().optNo(optionNo).optSalePrice(7000).optPrice(2500))).build();

        assertThatThrownBy(() -> validator.validate(orderProd, product))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.NOT_SALE_PRICE.getMessage());
    }
}