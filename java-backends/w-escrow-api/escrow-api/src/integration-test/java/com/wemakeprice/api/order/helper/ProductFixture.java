package com.wemakeprice.api.order.helper;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;

import java.util.ArrayList;
import java.util.List;

/**
 * 통합 테스트를 위한 상품 데이터셋
 */
public class ProductFixture {

    private ProductFixture() {
    }


    public static ProductBuilder twoDepthOption() {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100113240);
        product.setSalePrice(100);

        List<CartOptionSave> options = new ArrayList<>();
        CartOptionSave option = new CartOptionSave();
        options.add(option);
        product.setCartOptionSave(options);

        option.setOptNo(3761258);
        option.setDepth(2);
        option.setTopt1Title("각인");
        option.setTopt1Val("1");
        option.setTopt2Title("텍스트2");
        option.setTopt2Val("2");
        option.setQty(1);

        return ProductBuilder.builder().withProducts(product);
    }

    public static ProductBuilder noDepthOption() {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100113093);
        product.setSalePrice(5500);

        List<CartOptionSave> options = new ArrayList<>();
        CartOptionSave option = new CartOptionSave();
        options.add(option);
        product.setCartOptionSave(options);

        option.setOptNo(3761062);
        option.setDepth(0);
        option.setQty(1);

        return ProductBuilder.builder().withProducts(product);
    }

    public static ProductBuilder freeOneDepthOption() {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100152197);
        product.setSalePrice(0);

        List<CartOptionSave> options = new ArrayList<>();
        CartOptionSave option = new CartOptionSave();
        options.add(option);
        product.setCartOptionSave(options);

        option.setOptNo(4134078);
        option.setDepth(0);
        option.setTopt1Val("프리");
        option.setTopt2Val("블랙");
        option.setQty(1);

        return ProductBuilder.builder().withProducts(product);
    }

    /**
     * 품절, 판매중지 상품
     *
     * @return
     * @throws Exception
     */
    public static ProductBuilder soldOutProducts() {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100201906);
        product.setSalePrice(5500);

        List<CartOptionSave> options = new ArrayList<>();
        CartOptionSave option = new CartOptionSave();
        options.add(option);
        product.setCartOptionSave(options);

        option.setOptNo(3761062);
        option.setDepth(0);
        option.setQty(1);

        return ProductBuilder.builder().withProducts(product);
    }

    /**
     * 판매종료 상품
     *
     * @return
     * @throws Exception
     */
    public static ProductBuilder saleEndProducts() {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100201907);
        product.setSalePrice(5500);

        List<CartOptionSave> options = new ArrayList<>();
        CartOptionSave option = new CartOptionSave();
        options.add(option);
        product.setCartOptionSave(options);

        option.setOptNo(3761062);
        option.setDepth(0);
        option.setQty(1);

        return ProductBuilder.builder().withProducts(product);
    }

    /**
     * E-티켓
     *
     * @return
     */
    public static ProductBuilder eTicketOption() {
        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100078435);
        product.setSalePrice(5000);

        List<CartOptionSave> options = new ArrayList<>();
        CartOptionSave option = new CartOptionSave();
        options.add(option);
        product.setCartOptionSave(options);

        option.setOptNo(3734841);
        option.setDepth(0);
        option.setQty(1);

        return ProductBuilder.builder().withProducts(product);
    }


    /**
     * 전통주
     *
     * @return
     */
    public static ProductBuilder traditionalAlcoholProducts() {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(1257578);
        cartOptionSave.setQty(1);

        List<CartOptionSave> options = new ArrayList<>();
        options.add(cartOptionSave);

        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100002701);
        product.setSalePrice(1000);
        product.setCartOptionSave(options);

        return ProductBuilder.builder().withProducts(product);
    }

    /**
     * 지역상품
     *
     * @return
     */
    public static ProductBuilder localProducts() {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(4542294);
        cartOptionSave.setQty(1);

        List<CartOptionSave> options = new ArrayList<>();
        options.add(cartOptionSave);

        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100185505);
        product.setSalePrice(800);
        product.setCartOptionSave(options);

        return ProductBuilder.builder().withProducts(product);
    }

    /**
     * 본인인증상품
     *
     * @return
     */
    public static ProductBuilder certificationProducts() {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(4532290);
        cartOptionSave.setQty(1);

        List<CartOptionSave> options = new ArrayList<>();
        options.add(cartOptionSave);

        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100183760);
        product.setSalePrice(5000);
        product.setCartOptionSave(options);

        return ProductBuilder.builder().withProducts(product);
    }

    /**
     * NPU/RPU 전용상품
     *
     * @return
     */
    public static ProductBuilder npuRpuProducts() {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(3667301);
        cartOptionSave.setQty(1);

        List<CartOptionSave> options = new ArrayList<>();
        options.add(cartOptionSave);

        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100077161);
        product.setSalePrice(10000);
        product.setCartOptionSave(options);

        return ProductBuilder.builder().withProducts(product);
    }

    //해외배송상품
    public static ProductBuilder internationalProducts() {
        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(4133523);
        cartOptionSave.setQty(1);

        List<CartOptionSave> options = new ArrayList<>();
        options.add(cartOptionSave);

        ProdCartSave product = new ProdCartSave();
        product.setProdNo(100152108);
        product.setSalePrice(2000);
        product.setCartOptionSave(options);

        return ProductBuilder.builder().withProducts(product);
    }
}
