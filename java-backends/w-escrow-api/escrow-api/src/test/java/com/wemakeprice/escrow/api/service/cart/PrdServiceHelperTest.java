package com.wemakeprice.escrow.api.service.cart;

import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartOptionParam;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.cart.CartSave;
import com.wemakeprice.escrow.common.dto.cart.DealCartSave;
import com.wemakeprice.escrow.common.dto.cart.ProdCartSave;
import com.wemakeprice.escrow.common.dto.prod.OptionProd;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Java6Assertions.assertThat;

public class PrdServiceHelperTest {

    @Test
    public void Test_CreateProdOptionParamFromDealCartSave() {
        // given
        long prodNo = 22222;
        String branchId = "GS_2222222";
        ProdCartSave prodCartSave = new ProdCartSave();
        prodCartSave.setProdNo(prodNo);

        DealCartSave dealCartSave = new DealCartSave();
        List<ProdCartSave> prodCartSaveList = Lists.newArrayList();
        prodCartSaveList.add(prodCartSave);

        dealCartSave.setProdCartSave(prodCartSaveList);
        dealCartSave.setBranchId(branchId);

        // when
        List<OptionProd> optionProds = PrdServiceHelper.createProdOptionsFrom(dealCartSave);

        // then
        assertThat(optionProds).isNotEmpty();

        OptionProd optionProd = optionProds.get(0);
        assertThat(optionProd).isNotNull();
        assertThat(optionProd.getProdNo()).isEqualTo(prodNo);
        assertThat(optionProd.getBranchId()).isEqualTo(branchId);
    }

    @Test
    public void Test_CreateProdOptionParamFrom() {
        // given
        long prodNo = 22222;
        String branchId = "GS_2222222";
        CartSave cartSave = new CartSave();
        cartSave.setProdNo(prodNo);
        cartSave.setBranchId(branchId);

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(111);

        cartSave.setCartOptionSave(Lists.newArrayList(cartOptionSave));

        // when
        List<OptionProd> optionProds = PrdServiceHelper.createProdOptionsFrom(cartSave);

        // then
        assertThat(optionProds).isNotEmpty();

        OptionProd optionProd = optionProds.get(0);
        assertThat(optionProd).isNotNull();
        assertThat(optionProd.getProdNo()).isEqualTo(prodNo);
        assertThat(optionProd.getBranchId()).isEqualTo(branchId);

        List<Long> optNoList = optionProd.getOptNoList();
        assertThat(optNoList).isNotEmpty();
        assertThat(optNoList.get(0)).isEqualTo(111);
    }

    @Test
    public void test_createProdOption() {
        // given
        long prodNo = 1234;
        String branchId = "GS001";
        CartOptionParam cartOptionParam = new CartOptionParam();
        cartOptionParam.setProdNo(prodNo);
        cartOptionParam.setBranchId(branchId);

        // when
        List<OptionProd> optionProds = PrdServiceHelper.createProdOption(cartOptionParam);

        // then
        assertThat(optionProds).isNotEmpty();

        OptionProd optionProd = optionProds.get(0);
        assertThat(optionProd).isNotNull();
        assertThat(optionProd.getProdNo()).isEqualTo(prodNo);
        assertThat(optionProd.getBranchId()).isEqualTo(branchId);
    }

    @Test
    public void test_createProdOptions() {
        // given
        long prodNo = 1234;
        long optNo = 10001;
        String branchId = "GS001";

        CartOption cartOption = new CartOption();
        cartOption.setOptNo(optNo);

        List<CartOption> cartOptions = new ArrayList<>();
        cartOptions.add(cartOption);

        Cart cart = new Cart();
        cart.setProdNo(prodNo);
        cart.setBranchId(branchId);
        cart.setCartOption(cartOptions);

        List<Cart> cartList = new ArrayList<>();
        cartList.add(cart);

        // when
        List<OptionProd> optionProds = PrdServiceHelper.createProdOptions(cartList);

        // then
        assertThat(optionProds).isNotEmpty();

        OptionProd optionProd = optionProds.get(0);
        assertThat(optionProd.getProdNo()).isEqualTo(prodNo);
        assertThat(optionProd.getBranchId()).isEqualTo(branchId);
        assertThat(optionProd.getOptNoList()).isNotEmpty();
        assertThat(optionProd.getOptNoList().get(0)).isEqualTo(optNo);
    }

    @Test
    public void test_createProdOptionsFromProdNoList() {
        // given
        long prodNo = 100;

        List<Long> prodNoList = Lists.newArrayList(prodNo);

        // when
        List<OptionProd> optionProds = PrdServiceHelper.createProdOptionsFrom(prodNoList);

        // then
        assertThat(optionProds).isNotEmpty();

        OptionProd optionProd = optionProds.get(0);
        assertThat(optionProd.getProdNo()).isEqualTo(prodNo);
    }

    @Test
    public void test_makeUrlForCategoryByProdNo() {
        // given
        String prodNoListWithComa = "123123,99";

        // when
        String url = PrdServiceHelper.makeUrlForCategoryByProdNo(prodNoListWithComa);

        // then
        assertThat(url).isEqualTo("order/prod/category?prodNoList=123123,99");
    }
}
