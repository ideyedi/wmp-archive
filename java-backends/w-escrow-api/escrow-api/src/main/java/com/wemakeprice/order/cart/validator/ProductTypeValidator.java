package com.wemakeprice.order.cart.validator;

import com.wemakeprice.escrow.api.service.mart.MartProdValidationService;
import com.wemakeprice.escrow.common.dto.cart.CartOptionSave;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.user.User;
import com.wemakeprice.order.product.ProductType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class ProductTypeValidator {
    private ProductTypeValidatorForETicket eTicketValidator;

    private ProductTypeValidatorForLocal localValidator;

    private MartProdValidationService martProductValidator;

    public void validate(Prod prod, List<CartOptionSave> cartOptionSaveList, User user) {
        if(prod.getProductType() == ProductType.E_TICKET ){
            eTicketValidator.validate(prod, cartOptionSaveList, user.getMid());
        }
        if(prod.getProductType() == ProductType.LOCAL) {
            localValidator.validate(prod, cartOptionSaveList, user.getMid());
        }
        if(prod.getProductType() == ProductType.MART) {
            martProductValidator.validateForCartAndPurchase(prod, user);
        }
    }
}
