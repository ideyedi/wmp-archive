package com.wemakeprice.escrow.api.service.order.production;

import com.wemakeprice.escrow.api.config.db.construct.TransactionManagerName;
import com.wemakeprice.escrow.api.core.exception.InvalidRequestParameterException;
import com.wemakeprice.escrow.api.mapper.order.OrderTicketMapper;
import com.wemakeprice.escrow.api.mapper.order.OrderTicketSelectMapper;
import com.wemakeprice.escrow.common.dto.order.PurchaseProdType;
import com.wemakeprice.escrow.common.dto.order.TicketIssue;
import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderOpt;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.OrderTicket;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.response.EscrowApiResult;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Created by escrow on 2017- 11- 29.
 */
@RequiredArgsConstructor
@Service
public class OrderTicketLogic {

    private final OrderCreateParamSet orderCreateParamSet;
    private final OrderTicketSelectMapper orderTicketSelectMapper;
    private final OrderTicketMapper orderTicketMapper;


    /**
     * 티켓주문정보 테이블 저장
     */
    @Transactional(value = TransactionManagerName.ESCROW, isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void createOrderTicket(PaymentOrder paymentOrder, Map<Long, Prod> prodMapApi, String orderDt, PurchaseProdType purchaseProdType) {
        if (!(purchaseProdType.isContainTicket() || purchaseProdType.isContainLocalProd())) {
            return;
        }

        for (Bundle bundle : paymentOrder.getBundleList()) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {

                Prod resultProd = prodMapApi.get(orderProd.getProdNo());
                Ticket ticket = resultProd.getTicket();

                for (OrderOpt orderOpt : orderProd.getOrderOpt()) {
                    this.createTicketProcess(orderOpt, paymentOrder.getPurchase().getPurchaseNo(), bundle.getBundleNo(), orderProd, ticket, orderDt);
                }
            }
        }
    }

    /**
     * 티켓 주문정보 옵션 수량별 저장
     */
    private void createTicketProcess(OrderOpt orderOpt, long purchaseNo, long bundleNo, OrderProd orderProd, Ticket ticket, String orderDt) {
        if (orderOpt == null) {
            throw new InvalidRequestParameterException(EscrowApiResult.INVALID_REQUEST_PARAMETER, EscrowApiResult.INVALID_REQUEST_PARAMETER.getMessage());
        }

        OrderTicket orderTicket = orderCreateParamSet.createOrderTicket(purchaseNo, bundleNo, orderOpt, orderProd, ticket, orderDt);
        for (int i = 0; i < orderOpt.getOptQty(); i++) {
            orderTicketMapper.createOrderTicket(orderTicket);
        }
    }

    /**
     * 파트너 티켓발급정보 조회
     */
    public TicketIssue getTicketPartnerInfo(String partnerId) {
        return orderTicketSelectMapper.selectTicketPartnerInfo(partnerId);
    }
}
