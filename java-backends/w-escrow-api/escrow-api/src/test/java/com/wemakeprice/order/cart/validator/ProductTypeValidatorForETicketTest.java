package com.wemakeprice.order.cart.validator;

import com.google.common.collect.Lists;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.user.User;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_TRANS_TYPE_D;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50047;
import static com.wemakeprice.order.builder.UserBuilder.anUser;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ProductTypeValidatorForETicketTest {
    @InjectMocks
    private ProductTypeValidatorForETicket validator;

    @Mock
    private LinkTicketValidator linkTicketValidator;

    private User user = anUser().build();

    private List<CartOptionSave> cartOptionSaveList = Lists.newArrayList(aCartOption().build());

    @Test
    public void testValidate() {
        Prod prod = aProduct().withTicket(aTicket()).build();
        prod.getTicket().setLinkType(ORDER_PROD_TICKET_LINK_TYPE_EXTERNAL);

        validator.validate(prod, cartOptionSaveList, user.getMid());

        verify(linkTicketValidator).validate(prod, cartOptionSaveList, user.getMid());
    }

    @Test
    public void testValidate_E티켓_티켓정보_empty() {
        Prod prod = aProduct().withTicket(null).build();

        assertThatThrownBy(() -> validator.validate(prod, cartOptionSaveList, user.getMid()))
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());
    }

    @Test
    public void testValidate_티켓연동유형_empty() {
        Ticket ticket = new Ticket();
        ticket.setLinkType(null);
        Prod prod = aProduct().withTicket(ticket).build();

        assertThatThrownBy(() -> validator.validate(prod, cartOptionSaveList, user.getMid()))
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());
    }

    @Test
    public void testValidate_거래유형_직매입_구매제한() {
        Prod prod = aProduct().withTicket(aTicket()).build();
        prod.getBasic().setTransType(ORDER_PROD_TRANS_TYPE_D);

        assertThatThrownBy(() -> validator.validate(prod, cartOptionSaveList, user.getMid()))
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());
    }


    @Test
    public void testValidate_E티켓_티켓유형_내부_외부_제한() {
        Prod prod = aProduct().withTicket(aTicket()).build();
        //내부
        prod.getTicket().setLinkType("INTERNAL");

        assertThatThrownBy(() -> validator.validate(prod, cartOptionSaveList, user.getMid()))
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());

        //외부
        prod.getTicket().setLinkType("PARTNER");
        assertThatThrownBy(() -> validator.validate(prod, cartOptionSaveList, user.getMid()))
                .hasMessage(PROD_VALIDATION_50047.getMessage(), prod.getBasic().getProdNo());
    }

    private Ticket aTicket() {
        Ticket ticket = new Ticket();
        ticket.setLinkType("A");
        return ticket;
    }
}