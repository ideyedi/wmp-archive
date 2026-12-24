package com.wemakeprice.escrow.api.service.ticket;

import com.wemakeprice.escrow.common.dto.order.production.Bundle;
import com.wemakeprice.escrow.common.dto.order.production.OrderProd;
import com.wemakeprice.escrow.common.dto.order.production.Purchase;
import com.wemakeprice.escrow.common.dto.payment.PaymentOrder;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Ticket;
import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.model.TicketLinkType;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.order.product.ProductType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class TicketServiceManager {

    private final ResourceClient resourceClient;

    /**
     * 티켓 발급 API 연동
     */
    public void issue(PaymentOrder paymentOrder, Map<Long, Prod> prodMap) {
        Purchase purchase = paymentOrder.getPurchase();
        try {
            List<TicketIssueRequest> ticketIssueRequests;
            if (this.isLocalTicket(paymentOrder.getBundleList())) {
                ticketIssueRequests = this.createLocalTicketRequestBody(paymentOrder, purchase, prodMap);
            } else {
                ticketIssueRequests = this.createETicketRequestBody(paymentOrder, purchase, prodMap);
            }
            log.info("Request TicketIssues - {}", ticketIssueRequests);

            resourceClient.postForResponseEntity(ApiType.TICKET_SERVICE.getId(), ticketIssueRequests
                , ApiName.TICKET_ISSUE.getPath(), new ParameterizedTypeReference<Map<String, Object>>() {});

        } catch (ResourceClientException e) {
            log.error("[TicketService] ResourceClientException...PurchaseNo[{}] : {}", purchase.getPurchaseNo(), e.getResponseBodyString(), e);
        } catch (Exception e) {
            log.error("Ticket Issue Error...PurchaseNo[{}] : {}", purchase.getPurchaseNo(), e.getMessage(), e);
        }
    }

    /**
     * 지역티켓인 경우 상품 당 하나의 번들만 전송
     */
    private List<TicketIssueRequest> createLocalTicketRequestBody(PaymentOrder paymentOrder, Purchase purchase, Map<Long, Prod> prodMap) {
        Map<Long, TicketIssueRequest> localTicketRequestMap = new HashMap<>();
        for (Bundle bundle : paymentOrder.getBundleList()) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                Long prodNo = orderProd.getProdNo();
                localTicketRequestMap.computeIfAbsent(prodNo, v -> this.makeTicketIssueRequest(purchase, bundle, orderProd, prodMap));
            }
        }

        return new ArrayList<>(localTicketRequestMap.values());
    }

    /**
     * E티켓은 전체 전송
     */
    private List<TicketIssueRequest> createETicketRequestBody(PaymentOrder paymentOrder, Purchase purchase, Map<Long, Prod> prodMap) {
        List<TicketIssueRequest> ticketIssueRequests = new ArrayList<>();
        for (Bundle bundle : paymentOrder.getBundleList()) {
            for (OrderProd orderProd : bundle.getOrderProdList()) {
                TicketIssueRequest ticketIssueRequest = this.makeTicketIssueRequest(purchase, bundle, orderProd, prodMap);
                ticketIssueRequests.add(ticketIssueRequest);
            }
        }

        return ticketIssueRequests;
    }

    private TicketIssueRequest makeTicketIssueRequest(Purchase purchase, Bundle bundle, OrderProd orderProd, Map<Long, Prod> prodMap) {
        Ticket ticket = prodMap.get(orderProd.getProdNo()).getTicket();

        return TicketIssueRequest.builder()
            .mid(String.valueOf(purchase.getMid()))
            .purchaseNo(purchase.getPurchaseNo())
            .bundleNo(bundle.getBundleNo())
            .shipNo(bundle.getShipping().getShipNo())
            .prodNo(orderProd.getProdNo())
            .partnerId(orderProd.getPartnerId())
            .ticketType(this.getTicketType(orderProd.getProdType(), ticket.getLinkType()))
            .linkType(ticket.getLinkType())
            .build();
    }

    private String getTicketType(String prodType, String linkType) {
        if (ProductType.LOCAL.getCode().equals(prodType)) {
            return "LOCAL_TICKET";
        } else if (TicketLinkType.DIRECT.name().equals(linkType)) {
            return "WMP_POINT";
        }

        return "E_TICKET";
    }

    private boolean isLocalTicket(List<Bundle> bundleList) {
        return bundleList.stream()
            .flatMap(bundle -> bundle.getOrderProdList().stream())
            .anyMatch(orderProd -> ProductType.LOCAL.getCode().equals(orderProd.getProdType()));
    }
}
