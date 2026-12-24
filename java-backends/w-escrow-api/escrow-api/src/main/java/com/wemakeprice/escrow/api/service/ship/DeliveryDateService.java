package com.wemakeprice.escrow.api.service.ship;

import com.wemakeprice.escrow.common.dto.response.ApiName;
import com.wemakeprice.escrow.common.dto.response.ApiType;
import com.wemakeprice.escrow.common.dto.ship.DeliveryAvailableDateRequest;
import com.wemakeprice.escrow.common.dto.ship.DeliveryAvailableDateResponse;
import com.wemakeprice.green.web.client.ResourceClient;
import com.wemakeprice.green.web.client.ResourceClientException;
import com.wemakeprice.green.web.client.model.ResponseObject;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryDateService {

    private final ResourceClient resourceClient;

    /**
     * 배송가능일 조회
     */
    public List<String> getDeliveryAvailableDates(List<DeliveryAvailableDateRequest> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return Collections.emptyList();
        }

        Map<String, Integer> deliveryAvailableDateMap = new HashMap<>();
        for (DeliveryAvailableDateRequest request : requests) {
            // 배송가능일 조회 연동
            List<String> deliveryAvailableDates = this.requestDeliveryAvailableDates(request);
            for (String date : deliveryAvailableDates) {
                int dateCnt = deliveryAvailableDateMap.getOrDefault(date, 0);
                deliveryAvailableDateMap.put(date, ++dateCnt);
            }
        }

        // 상품 갯수만큼 배송가능한 날짜만 추가
        return deliveryAvailableDateMap.entrySet().stream()
            .filter(e -> e.getValue() == requests.size())
            .map(Entry::getKey)
            .sorted()
            .collect(Collectors.toList());
    }

    /**
     * 배송가능일 조회 요청
     */
    private List<String> requestDeliveryAvailableDates(DeliveryAvailableDateRequest request) {
        try {
            @SuppressWarnings("unchecked")
            ResponseObject<DeliveryAvailableDateResponse> response = resourceClient.postForResponseObject(ApiType.SHIPPING.getId(), request
                , ApiName.GET_SHIP_DELIVERY_AVAILABLE_DATE.getPath(), new ParameterizedTypeReference<ResponseObject<DeliveryAvailableDateResponse>>() {}
            );

            DeliveryAvailableDateResponse responseData = response.getData();
            return responseData != null ? responseData.getDeliveryDate() : Collections.emptyList();

        } catch (ResourceClientException e) {
            String errorMessage = e.getResponseBodyString() + ", request - " + request.toString();
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
