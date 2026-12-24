package com.wemakeprice.order.cart.validator.product.option;

import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import org.junit.Test;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50019;
import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.PROD_VALIDATION_50034;
import static com.wemakeprice.order.builder.cart.CartOptionSaveBuilder.aCartOption;
import static com.wemakeprice.order.builder.product.OptionBuilder.anOption;
import static com.wemakeprice.order.builder.product.OptionTextBuilder.anOptionText;
import static com.wemakeprice.order.builder.product.ProductBuilder.aProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class TextOptionValidatorTest {

    private TextOptionValidator validator = new TextOptionValidator();

    @Test
    public void testValidate_텍스트옵션아님() {
        Prod product = aProduct().withOption(anOption().optionText(anOptionText().optUse(false))).build();

        CartOptionSave cartOptionSave = aCartOption().build();

        validator.validate(product, cartOptionSave);
    }

    @Test
    public void testValidate_텍스트_invalid_depth() {
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(3))
        ).build();

        CartOptionSave cartOptionSave = aCartOption().build();

        assertThatThrownBy(() -> validator.validate(product, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50019);

        Prod product2 = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(0))
        ).build();

        assertThatThrownBy(() -> validator.validate(product2, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50019);

    }

    @Test
    public void testValidate_텍스트_1depth() {

        String optTitle1 = "option1";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(1).optTitle(optTitle1, null))
        ).build();

        CartOptionSave cartOptionSave = aCartOption().topt1Title(optTitle1).topt1Val("a").build();

        validator.validate(product, cartOptionSave);

        assertThat(cartOptionSave.getDepth()).isEqualTo(1);
    }

    @Test
    public void testValidate_텍스트_1depth_empty_value() {

        String optTitle1 = "option1";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(1).optTitle(optTitle1, null))
        ).build();

        CartOptionSave cartOptionSave = aCartOption().topt1Title(optTitle1).topt1Val("").build();

        assertThatThrownBy(() -> validator.validate(product, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50019);
    }

    @Test
    public void testValidate_텍스트_1depth_invalid_title() {

        String optTitle1 = "option1";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(1).optTitle(optTitle1, null))
        ).build();

        CartOptionSave cartOptionSave = aCartOption().topt1Title("not").topt1Val("a").build();

        assertThatThrownBy(() -> validator.validate(product, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50019);
    }

    @Test
    public void testValidate_텍스트_2depth() {

        String optTitle1 = "option1";
        String optTitle2 = "option2";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(2).optTitle(optTitle1, optTitle2))
        ).build();

        CartOptionSave cartOptionSave = aCartOption()
                .topt1Title(optTitle1).topt1Val("a")
                .topt2Title(optTitle2).topt2Val("b")
                .build();

        validator.validate(product, cartOptionSave);

        assertThat(cartOptionSave.getDepth()).isEqualTo(2);
    }

    @Test
    public void testValidate_텍스트_2depth_empty_value() {

        String optTitle1 = "option1";
        String optTitle2 = "option2";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(2).optTitle(optTitle1, optTitle2))
        ).build();

        CartOptionSave cartOptionSave = aCartOption()
                .topt1Title(optTitle1).topt1Val("a")
                .topt2Title(optTitle2).topt2Val("")
                .build();

        assertThatThrownBy(() -> validator.validate(product, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50019);
    }

    @Test
    public void testValidate_텍스트_2depth_invalid_title() {

        String optTitle1 = "option1";
        String optTitle2 = "option2";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(2).optTitle(optTitle1, optTitle2))
        ).build();

        CartOptionSave cartOptionSave = aCartOption()
                .topt1Title(optTitle1).topt1Val("a")
                .topt2Title("not").topt2Val("b")
                .build();

        assertThatThrownBy(() -> validator.validate(product, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50019);
    }

    @Test
    public void testValidate_텍스트_2depth_특수문자입력() {

        String optTitle1 = "option1";
        String optTitle2 = "option2";
        Prod product = aProduct().withOption(anOption()
                .optionText(anOptionText().optDepth(2).optTitle(optTitle1, optTitle2))
        ).build();

        CartOptionSave cartOptionSave = aCartOption()
                .topt1Title(optTitle1).topt1Val("a")
                .topt2Title(optTitle2).topt2Val("↔◎⑮")
                .build();

        assertThatThrownBy(() -> validator.validate(product, cartOptionSave))
                .hasFieldOrPropertyWithValue("escrowApiResult", PROD_VALIDATION_50034);
    }
}