package com.wemakeprice.order.api.v1.ordersheet.discount;

import com.wemakeprice.escrow.api.service.order.discount.charge.ChargeDiscountConverter;
import com.wemakeprice.escrow.api.service.user.UserHelper;
import com.wemakeprice.escrow.common.dto.cart.ChargeDiscount;
import com.wemakeprice.escrow.support.discount.charge.ChargeDiscountAdaptor;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.ChargeDiscountResponse;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountParam;
import com.wemakeprice.order.adaptor.v1.ordersheet.discount.DiscountRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderSheetChargeDiscountFinder {

    private final ChargeDiscountAdaptor chargeDiscountAdaptor;

    /**
     * 청구할인 대상 채널 ID가 존재하면서, 회원, 상품 1개인경우
     *
     * @param request
     * @return
     * @throws Exception
     */
    public List<ChargeDiscountResponse> find(DiscountRequest request) throws Exception {

        List<DiscountParam> discountParams = request.getDiscountParams();
        if (CollectionUtils.isEmpty(discountParams)) {
            return Collections.emptyList();
        }

        String directChannelId = request.getDirectChannelId();
        boolean isMember = UserHelper.isMember(request.getMid());

        if (StringUtils.isNotBlank(directChannelId) && discountParams.size() == 1 && isMember) {
            long prodNo = discountParams.get(0).getProdNo();
            List<ChargeDiscount> chargeDiscounts = ChargeDiscountConverter.toChargeDiscount(chargeDiscountAdaptor.getChargeDiscount(prodNo, directChannelId));
            return CouponDiscountConverter.fromChargeDiscount(chargeDiscounts);
        }
        return Collections.emptyList();
    }
}
