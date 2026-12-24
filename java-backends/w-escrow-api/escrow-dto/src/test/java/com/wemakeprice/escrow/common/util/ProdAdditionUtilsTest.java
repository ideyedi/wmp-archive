package com.wemakeprice.escrow.common.util;


import com.wemakeprice.escrow.common.dto.prod.Addition;
import com.wemakeprice.escrow.common.dto.prod.AdditionBuilder;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ProdAdditionUtilsTest {

    @Test
    public void hasCultureWithNormalProducts() {
        String isbn13 = "9791234567890";
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        prodList.add(aProd(new Addition()));
        assertThat(ProdAdditionUtils.hasCultureWithNormalProducts(prodList)).isTrue();
    }

    @Test
    public void hasCultureWithNormalProducts_onlyCultureProd() {
        String isbn13 = "9791234567890";
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        assertThat(ProdAdditionUtils.hasCultureWithNormalProducts(prodList)).isFalse();
    }

    @Test
    public void isAllCultureProduct() {
        String isbn13 = "9791234567890";
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        assertThat(ProdAdditionUtils.isAllCultureProduct(prodList)).isTrue();
    }

    @Test
    public void isAllCultureProduct_notOnly() {
        String isbn13 = "9791234567890";
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        prodList.add(aProd(anIsdnAddition(isbn13, null)));
        prodList.add(aProd(new Addition()));
        assertThat(ProdAdditionUtils.isAllCultureProduct(prodList)).isFalse();
    }

    @Test
    public void noCultureProduct() {
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(new Addition()));
        prodList.add(aProd(new Addition()));
        assertThat(ProdAdditionUtils.hasCultureWithNormalProducts(prodList)).isFalse();
        assertThat(ProdAdditionUtils.isAllCultureProduct(prodList)).isFalse();
    }

    @Test
    public void getCultureProd() {
        String isbn13 = "9791234567890";
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(1111, anIsdnAddition(isbn13, null)));
        prodList.add(aProd(2222, anIsdnAddition(isbn13, null)));
        assertThat(ProdAdditionUtils.getCultureProd(prodList).getBasic().getProdNo()).isEqualTo(1111);
    }

    @Test
    public void getCultureProd_noCulture() {
        List<Prod> prodList = new ArrayList<>();
        prodList.add(aProd(new Addition()));
        prodList.add(aProd(new Addition()));
        assertThat(ProdAdditionUtils.getCultureProd(prodList)).isNull();

        assertThat(ProdAdditionUtils.getCultureProd(null)).isNull();
    }

    private Prod aProd(Addition addition) {
        Prod prod = new Prod();
        prod.setAddition(addition);
        return prod;
    }

    private Prod aProd(long prodNo,  Addition addition) {
        Basic basic = new Basic();
        basic.setProdNo(prodNo);

        Prod prod = new Prod();
        prod.setBasic(basic);
        prod.setAddition(addition);
        return prod;
    }

    private Addition anIsdnAddition(String isbn13, String isbn10) {
        return AdditionBuilder.anAddition()
                .restriction("ISBN")
                .isbn13(isbn13).isbn10(isbn10)
                .build();
    }
}