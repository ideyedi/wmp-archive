package com.wemakeprice.order.shipping;

import static com.wemakeprice.escrow.common.Constants.D1;
import static com.wemakeprice.escrow.common.Constants.D2;
import static com.wemakeprice.escrow.common.ProdConstants.ORDER_PROD_PROD_TYPE_L;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.mapper.order.ShippingMapper;
import com.wemakeprice.escrow.api.service.order.production.OrderDateProcess;
import com.wemakeprice.escrow.api.service.order.production.request.OrderRequest;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.ship.Shipping;
import com.wemakeprice.escrow.common.dto.ship.ShippingAddress;
import com.wemakeprice.escrow.common.util.DateTimeUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class ShippingService {

    private final ShippingMapper shippingMapper;
    private final ShippingAddressCreator shippingAddressCreator;
    private final BundleShippingCreator bundleShippingCreator;
    private final OrderDateProcess orderDateProcess;

    /**
     * 주문완료 후 배송정보 상태 변경 (NN->D1)
     * 결제수단 : 무통장 이외에 수단만 변경함.
     */
    public void complete(PaymentOrder paymentOrder) {
        boolean isLocalProdContain = paymentOrder.getBundleList().stream()
                .flatMap(bundle -> bundle.getOrderProdList().stream())
                .anyMatch(prod -> ORDER_PROD_PROD_TYPE_L.equals(prod.getProdType()));

        String shipStatus = isLocalProdContain ? D2 : D1;

        for (Bundle bundle : paymentOrder.getBundleList()) {
            Shipping shipping = bundle.getShipping();
            shipping.setShipStatus(shipStatus); // Default : D1
            shipping.setChgDt(DateTimeUtils.getToday());
            shipping.setPaymentCompletedDt(paymentOrder.getPayment().getCompletedDt());
            shipping.setOriginShipDt(orderDateProcess.getOriginShipDt(bundle));
            shippingMapper.updateShipping(shipping);
        }
    }

    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void create(OrderRequest request) {

        List<Bundle> bundleList = request.getBundleList();
        for (Bundle bundle : bundleList) {
            // 고객배송지 Param Setting
            // 고객배송지 주소저장
            ShippingAddress bundleShippingAddress = shippingAddressCreator.create(request.getShippingAddress(), request.getMid());
            bundle.setShippingAddress(bundleShippingAddress);

            Shipping shipping = bundleShippingCreator.create(bundle, request);
            bundle.setShipping(shipping);
        }
    }
}
