package com.wemakeprice.order.stock.crawling;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class StockFakeDeciderTest {

    private final StockFakeDecider decider = new StockFakeDecider();

    @Test
    public void test_상품상세에서_회원일_경우_넘어감() {
        //given
        boolean isMember = true;
        long requestedTotalQty = 10;
        long remainQty = 9;


        //when
        boolean check = decider.passOnProductDetail(isMember, requestedTotalQty, remainQty);

        //then
        assertThat(check).isTrue();
    }

    @Test
    public void test_상품상세에서_비회원이고_요청수량이_100이하이면_넘어감() {
        //given
        boolean isMember = false;
        long requestedTotalQty = 10;
        long remainQty = 9;


        //when
        boolean check = decider.passOnProductDetail(isMember, requestedTotalQty, remainQty);

        //then
        assertThat(check).isTrue();
    }

    @Test
    public void test_상품상세에서_비회원이고_요청수량이_100이상이더라도_재고가_있으면_넘어감() {
        //given
        boolean isMember = false;
        long requestedTotalQty = 110;
        long remainQty = 120;


        //when
        boolean check = decider.passOnProductDetail(isMember, requestedTotalQty, remainQty);

        //then
        assertThat(check).isTrue();
    }


    @Test
    public void test_상품상세에서_비회원이고_요청수량이_100이상이고_재고가_없으면_가짜재고를_주어야함() {
        //given
        boolean isMember = false;
        long requestedTotalQty = 110;
        long remainQty = 90;


        //when
        boolean check = decider.passOnProductDetail(isMember, requestedTotalQty, remainQty);

        //then
        assertThat(check).isFalse();
    }

    @Test
    public void test_장바구니에서_회원일_경우_넘어감() {
        //given
        boolean isMember = true;
        long requestedTotalQty = 10;
        long remainQty = 9;


        //when
        boolean check = decider.passOnCart(isMember, remainQty);

        //then
        assertThat(check).isTrue();
    }

    @Test
    public void test_장바구니에서_비회원이고_재고수량이_200이하이면_넘어감() {
        //given
        boolean isMember = false;
        long requestedTotalQty = 200;
        long remainQty = 199;


        //when
        boolean check = decider.passOnCart(isMember, remainQty);

        //then
        assertThat(check).isTrue();
    }

    @Test
    public void test_장바구니에서_비회원이고_재고수량이_200이상이면_가짜재고를_주어야함() {
        //given
        boolean isMember = false;
        long remainQty = 200;


        //when
        boolean check = decider.passOnCart(isMember, remainQty);

        //then
        assertThat(check).isFalse();
    }
}