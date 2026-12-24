package com.wemakeprice.order.cart.validator;

import com.google.common.collect.ImmutableList;
import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.service.order.production.OrderTicketLogic;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.order.TicketIssue;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.OptionSel;
import com.wemakeprice.escrow.common.dto.prod.OptionSelValue;
import com.wemakeprice.escrow.common.dto.prod.OptionTxt;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.user.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;

import static com.wemakeprice.escrow.common.Constants.PROD_OPT_DEPTH_1;
import static com.wemakeprice.escrow.common.Constants.PROD_OPT_DEPTH_2;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50047;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class LinkTicketValidatorTest {

    @InjectMocks
    private LinkTicketValidator validator;

    @Mock
    private OrderTicketLogic orderTicketLogic;

    private User user;

    private List<CartOptionSave> EMPTY_CART_OPTION_LIST = ImmutableList.of();

    @Before
    public void setup() {
        user = new User();
        user.setMid(12L);
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_텍스트옵션_empty_체크() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");
        prod.getTicket().setValidPeriod(null);

        given(orderTicketLogic.getTicketPartnerInfo(prod.getBasic().getPartnerId()))
                .willReturn(null);

        assertThatThrownBy(() -> validator.validate(prod, EMPTY_CART_OPTION_LIST, user.getMid()))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_텍스트옵션_정상주문() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");
        prod.getTicket().setValidPeriod(null);

        TicketIssue ticketIssue = aTicketIssue("Y", "Y");

        given(orderTicketLogic.getTicketPartnerInfo(prod.getBasic().getPartnerId()))
                .willReturn(ticketIssue);

        validator.validate(prod, EMPTY_CART_OPTION_LIST, user.getMid());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_텍스트옵션_주문실패() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");
        prod.getTicket().setValidPeriod(null);

        TicketIssue ticketIssue = aTicketIssue("Y", "N");
        given(orderTicketLogic.getTicketPartnerInfo(prod.getBasic().getPartnerId()))
                .willReturn(ticketIssue);

        assertThatThrownBy(() -> validator.validate(prod, EMPTY_CART_OPTION_LIST, user.getMid()))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());

        ticketIssue = aTicketIssue("N", "Y");

        given(orderTicketLogic.getTicketPartnerInfo(prod.getBasic().getPartnerId()))
                .willReturn(ticketIssue);

        assertThatThrownBy(() -> validator.validate(prod, EMPTY_CART_OPTION_LIST, user.getMid()))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_정상주문() {
        Prod prod = aProduct();
        prod.getBasic().setProdType("L");
        prod.getTicket().setLinkType("EXTERNAL");
        prod.getTicket().setValidPeriod(null);

        TicketIssue ticketIssue = aTicketIssue("Y", "Y");

        given(orderTicketLogic.getTicketPartnerInfo(prod.getBasic().getPartnerId()))
                .willReturn(ticketIssue);

        validator.validate(prod, EMPTY_CART_OPTION_LIST, user.getMid());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_1단계_업체옵션코드체크() {
        Prod product = aProduct();
        product.getBasic().setProdType("L");
        product.getTicket().setLinkType("EXTERNAL");
        product.getTicket().setValidPeriod(null);

        product.getOption().getSel().setOptUseYn("Y");
        product.getOption().getSel().setOptDepth(PROD_OPT_DEPTH_1);
        product.getOption().getSel().setOptTitle1("타이틀");

        OptionSelValue optionSelValue = new OptionSelValue();
        optionSelValue.setOptNo(111);

        product.getOption().getSel().setValueList(Collections.singletonList(optionSelValue));

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(111);

        assertThatThrownBy(() -> validator.validate(product, Collections.singletonList(cartOptionSave), user.getMid()))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50047.getMessage(), product.getBasic().getProdNo());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_1단계_통과() {
        Prod product = aProduct();
        product.getBasic().setProdType("L");
        product.getTicket().setLinkType("EXTERNAL");
        product.getTicket().setValidPeriod(null);

        product.getOption().getSel().setOptUseYn("Y");
        product.getOption().getSel().setOptDepth(PROD_OPT_DEPTH_1);
        product.getOption().getSel().setOptTitle1("타이틀");

        OptionSelValue optionSelValue = new OptionSelValue();
        optionSelValue.setOptNo(111);
        optionSelValue.setSellerOptCd("sellerCode");

        product.getOption().getSel().setValueList(Collections.singletonList(optionSelValue));

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(111);

        TicketIssue ticketIssue = aTicketIssue("Y", "Y");

        given(orderTicketLogic.getTicketPartnerInfo(product.getBasic().getPartnerId()))
                .willReturn(ticketIssue);

        validator.validate(product, Collections.singletonList(cartOptionSave), user.getMid());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_2단계_업체옵션코드체크() {
        Prod product = aProduct();
        product.getBasic().setProdType("L");
        product.getTicket().setLinkType("EXTERNAL");
        product.getTicket().setValidPeriod(null);

        product.getOption().getSel().setOptUseYn("Y");
        product.getOption().getSel().setOptDepth(PROD_OPT_DEPTH_2);
        product.getOption().getSel().setOptTitle1("타이틀");

        OptionSelValue optionSelValue = new OptionSelValue();
        optionSelValue.setOptNo(111);

        OptionSelValue optionSelValue2 = new OptionSelValue();
        optionSelValue2.setOptNo(222);
        optionSelValue.setValueList(Collections.singletonList(optionSelValue2));

        product.getOption().getSel().setValueList(Collections.singletonList(optionSelValue));

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(222);

        assertThatThrownBy(() -> validator.validate(product, EMPTY_CART_OPTION_LIST, user.getMid()))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50047.getMessage(), product.getBasic().getProdNo());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_선택옵션_2단계_통과() {
        Prod product = aProduct();
        product.getBasic().setProdType("L");
        product.getTicket().setLinkType("EXTERNAL");
        product.getTicket().setValidPeriod(null);

        product.getOption().getSel().setOptUseYn("Y");
        product.getOption().getSel().setOptDepth(PROD_OPT_DEPTH_2);
        product.getOption().getSel().setOptTitle1("타이틀");

        OptionSelValue optionSelValue = new OptionSelValue();
        optionSelValue.setOptNo(111);

        OptionSelValue optionSelValue2 = new OptionSelValue();
        optionSelValue2.setOptNo(222);
        optionSelValue2.setSellerOptCd("sellerCode");
        optionSelValue.setValueList(Collections.singletonList(optionSelValue2));

        product.getOption().getSel().setValueList(Collections.singletonList(optionSelValue));

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(222);

        TicketIssue ticketIssue = aTicketIssue("Y", "Y");

        given(orderTicketLogic.getTicketPartnerInfo(product.getBasic().getPartnerId()))
                .willReturn(ticketIssue);


        validator.validate(product, Collections.singletonList(cartOptionSave), user.getMid());
    }

    @Test
    public void prodTypeValidation_지역상품_외부연동_텍스트옵션_업체상품코드_체크() {
        Prod product = aProduct();
        product.getBasic().setProdType("L");
        product.getTicket().setLinkType("EXTERNAL");
        product.getTicket().setValidPeriod(null);

        product.getOption().getSel().setOptUseYn("N");

        CartOptionSave cartOptionSave = new CartOptionSave();
        cartOptionSave.setOptNo(222);

        assertThatThrownBy(() -> validator.validate(product, Collections.singletonList(cartOptionSave), user.getMid()))
                .isInstanceOf(CartValidationException.class)
                .hasMessage(PROD_VALIDATION_50047.getMessage(), product.getBasic().getProdNo());
    }


    private TicketIssue aTicketIssue(String isIssue, String isOrder) {
        TicketIssue ticketIssue = new TicketIssue();
        ticketIssue.setIsIssue(isIssue);
        ticketIssue.setIsOrder(isOrder);
        return ticketIssue;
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