package com.wemakeprice.escrow.api.service.order.production.validator;

import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.service.order.production.OrderTicketLogic;
import com.wemakeprice.escrow.common.dto.order.TicketIssue;
import com.wemakeprice.escrow.common.dto.order.production.OrderDiscount;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.OptionTxt;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class OrderProdTypeValidationTest {

    @InjectMocks
    private CreateOrderProdValidator createOrderProdValidator;

    @Mock
    private OrderTicketLogic orderTicketLogic;

    @Test
    public void prodTypeValidation_비배송상품이_아닌경우_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("N");

        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);
    }

    @Test
    public void prodTypeValidation_지역상품_내부_구매기간_구매일_텍스트옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("INTERNAL");

        prod.getOption().getTxt().setOptUseYn("Y");
        prod.getOption().getTxt().setOptDepth(1);
        prod.getOption().getTxt().setOptTitle1("타이틀1");

        prod.getTicket().setValidPeriod("PERIOD");
        prod.getTicket().setValidStartDt("2019-11-14 00:00:00");
        prod.getTicket().setValidEndDt("2019-11-15 00:00:00");
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);

        // or

        prod.getTicket().setValidPeriod("DATE");
        prod.getTicket().setValidDay(3);
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);
    }

    @Test
    public void prodTypeValidation_지역상품_내부_구매기간_구매일_선택옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("INTERNAL");

        prod.getOption().getSel().setOptUseYn("Y");
        prod.getOption().getSel().setOptDepth(1);
        prod.getOption().getSel().setOptTitle1("타이틀1");

        prod.getTicket().setValidPeriod("PERIOD");
        prod.getTicket().setValidStartDt("2019-11-14 00:00:00");
        prod.getTicket().setValidEndDt("2019-11-15 00:00:00");
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);

        // or

        prod.getTicket().setValidPeriod("DATE");
        prod.getTicket().setValidDay(3);
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);
    }

    @Test
    public void prodTypeValidation_지역상품_외부_구매기간_구매일_텍스트옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("PARTNER");

        prod.getOption().getTxt().setOptUseYn("Y");
        prod.getOption().getTxt().setOptDepth(1);
        prod.getOption().getTxt().setOptTitle1("타이틀1");

        prod.getTicket().setValidPeriod("PERIOD");
        prod.getTicket().setValidStartDt("2019-11-14 00:00:00");
        prod.getTicket().setValidEndDt("2019-11-15 00:00:00");
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);

        // or

        prod.getTicket().setValidPeriod("DATE");
        prod.getTicket().setValidDay(3);
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);
    }


    @Test
    public void prodTypeValidation_지역상품_외부_구매기간_구매일_선택옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("PARTNER");

        prod.getOption().getSel().setOptUseYn("Y");
        prod.getOption().getSel().setOptDepth(1);
        prod.getOption().getSel().setOptTitle1("타이틀1");

        prod.getTicket().setValidPeriod("PERIOD");
        prod.getTicket().setValidStartDt("2019-11-14 00:00:00");
        prod.getTicket().setValidEndDt("2019-11-15 00:00:00");
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);

        // or

        prod.getTicket().setValidPeriod("DATE");
        prod.getTicket().setValidDay(3);
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod);
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(Arrays.asList(aOrderOpt(1)));

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("Y", "Y"));

        prod.getOption().getSel().setOptUseYn("Y");
        prod.getOption().getSel().setOptDepth(1);
        prod.getOption().getSel().setOptTitle1("타이틀1");
        prod.getOption().getSel().setValueList(Arrays.asList(aOptionSelValue()));

        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod);


        OptionSelValue optionSelValue = aOptionSelValue();
        optionSelValue.setValueList(Arrays.asList(aOptionSelValue()));
        prod.getOption().getSel().setOptDepth(2);
        prod.getOption().getSel().setOptTitle2("타이틀1");
        prod.getOption().getSel().setValueList(Arrays.asList(optionSelValue));
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod);
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_텍스트옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(Arrays.asList(aOrderOpt(1)));

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("Y", "Y"));

        prod.getOption().getSel().setOptUseYn("N");
        prod.getOption().getTxt().setOptUseYn("Y");
        prod.getOption().getTxt().setOptDepth(1);
        prod.getOption().getTxt().setOptTitle1("타이틀1");
        prod.getEtc().setSellerProdCd("someone");

        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod);
    }

    @Test
    public void prodTypeValidation_E티켓_선택옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("E");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(Arrays.asList(aOrderOpt(1)));

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("Y", "Y"));

        prod.getOption().getSel().setOptUseYn("Y");
        prod.getOption().getSel().setOptDepth(1);
        prod.getOption().getSel().setOptTitle1("타이틀1");
        prod.getOption().getSel().setValueList(Arrays.asList(aOptionSelValue()));

        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod);


        OptionSelValue optionSelValue = aOptionSelValue();
        optionSelValue.setValueList(Arrays.asList(aOptionSelValue()));
        prod.getOption().getSel().setOptDepth(2);
        prod.getOption().getSel().setOptTitle2("타이틀1");
        prod.getOption().getSel().setValueList(Arrays.asList(optionSelValue));
        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod);
    }

    @Test
    public void prodTypeValidation_E티켓_텍스트옵션_통과() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("E");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(Arrays.asList(aOrderOpt(1)));

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("Y", "Y"));

        prod.getOption().getSel().setOptUseYn("N");
        prod.getOption().getTxt().setOptUseYn("Y");
        prod.getOption().getTxt().setOptDepth(1);
        prod.getOption().getTxt().setOptTitle1("타이틀1");
        prod.getEtc().setSellerProdCd("someone");

        createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod);
    }

    // 정상 검증 성공 테스트 케이스 종료


    @Test
    public void prodTypeValidation_직매입_구매제한() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getBasic().setTransType("D");

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_티켓정보_empty() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType(null);

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

        prod.setTicket(null);

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_지역상품_낙전발생() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("INTERNAL");

        PaymentOrder paymentOrder = aPaymentOrder();

        OrderProd orderProd = aOrderProd();
        orderProd.setProdQty(2);

        paymentOrder.setOrderDiscount(Arrays.asList(aOrderDiscount(47)));

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(paymentOrder, orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_티켓유형_직접연동_제한() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("DIRECT");

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_유효기간_구분값_empty() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("INTERNAL");

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_유효기간_기간값_empty() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("INTERNAL");
        prod.getTicket().setValidPeriod("PERIOD");

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

        prod.getTicket().setValidStartDt(null);
        prod.getTicket().setValidEndDt("2019-12-20 19:00:00");
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

        prod.getTicket().setValidStartDt("2019-12-20 19:00:00");
        prod.getTicket().setValidEndDt(null);
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

    }

    @Test
    public void prodTypeValidation_유효기간_발급일_empty() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("INTERNAL");
        prod.getTicket().setValidPeriod("DATE");

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_E티켓_내부_외부_구매제한() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("E");

        prod.getTicket().setLinkType("INTERNAL");
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

        prod.getTicket().setLinkType("PARTNER");
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), aOrderProd(), prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }


    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_업체옵션코드_empty() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(Arrays.asList(aOrderOpt(1)));

        prod.getOption().getSel().setOptUseYn("Y");
        prod.getOption().getSel().setOptDepth(1);
        prod.getOption().getSel().setOptTitle1("타이틀1");
        OptionSelValue optionSelValue = aOptionSelValue();
        optionSelValue.setSellerOptCd(null);
        prod.getOption().getSel().setValueList(Arrays.asList(optionSelValue));

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());


        OptionSelValue optionSelValue2 = aOptionSelValue();
        optionSelValue2.setSellerOptCd(null);
        optionSelValue.setValueList(Arrays.asList(optionSelValue2));
        prod.getOption().getSel().setOptDepth(2);
        prod.getOption().getSel().setOptTitle2("타이틀1");
        prod.getOption().getSel().setValueList(Arrays.asList(optionSelValue));

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_텍스트옵션_업체옵션코드_empty() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(Arrays.asList(aOrderOpt(1)));

        prod.getOption().getSel().setOptUseYn("N");
        prod.getOption().getTxt().setOptUseYn("Y");
        prod.getOption().getTxt().setOptDepth(1);
        prod.getOption().getTxt().setOptTitle1("타이틀1");
        prod.getEtc().setSellerProdCd(null);

        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_티켓발급_구매제한() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(new ArrayList<>());

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("N", "Y"));
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("Y", "N"));
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(aTicketIssue("N", "N"));
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }

    @Test
    public void prodTypeValidation_티켓발급_파트너업체정보없음() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");

        OrderProd orderProd = aOrderProd();
        orderProd.setOrderOpt(new ArrayList<>());

        given(orderTicketLogic.getTicketPartnerInfo("escrow"))
                .willReturn(null);
        assertThatThrownBy(() -> createOrderProdValidator.prodTypeValidation(aPaymentOrder(), orderProd, prod))
                .isInstanceOf(InvalidRequestParameterException.class)
                .hasMessage(EscrowApiResult.ORDER_CREATE_ERROR_5228.getMessage());
    }





    private TicketIssue aTicketIssue(String isIssue, String isOrder) {
        TicketIssue ticketIssue = new TicketIssue();
        ticketIssue.setIsIssue(isIssue);
        ticketIssue.setIsOrder(isOrder);
        return ticketIssue;
    }

    private OrderProd aOrderProd() {
        OrderProd orderProd = new OrderProd();
        orderProd.setOrderOpt(new ArrayList<>());
        return orderProd;
    }

    private OrderOpt aOrderOpt(int quantity) {
        OrderOpt orderOpt = new OrderOpt();
        orderOpt.setOptNo(1234567);
        orderOpt.setOptQty(quantity);
        return orderOpt;
    }

    private OptionSelValue aOptionSelValue() {
        OptionSelValue optionSelValue = new OptionSelValue();
        optionSelValue.setOptNo(1234567);
        optionSelValue.setSellerOptCd("escrow");
        return optionSelValue;
    }

    private PaymentOrder aPaymentOrder() {
        PaymentOrder paymentOrder = new PaymentOrder();
        return paymentOrder;
    }

    private OrderDiscount aOrderDiscount(long discountPrice) {
        OrderDiscount orderDiscount = new OrderDiscount();
        orderDiscount.setProdNo(1234567L);
        orderDiscount.setDiscountPrice(discountPrice);
        return orderDiscount;
    }

    private Prod aProduct() {
        //Prod 빈 껍데기 객체 생성
        Prod prod = new Prod();
        Basic basic = new Basic();
        basic.setProdNo(1234567);
        basic.setPartnerId("escrow");
        Etc etc = new Etc();
        Ticket ticket = new Ticket();
        Option option = new Option();
        OptionSel optionSel = new OptionSel();
        OptionTxt optionTxt = new OptionTxt();
        option.setSel(optionSel);
        option.setTxt(optionTxt);
        prod.setBasic(basic);
        prod.setEtc(etc);
        prod.setTicket(ticket);
        prod.setOption(option);
        return prod;
    }
}