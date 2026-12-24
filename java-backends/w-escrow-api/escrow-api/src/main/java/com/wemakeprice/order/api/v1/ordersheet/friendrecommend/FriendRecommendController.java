package com.wemakeprice.order.api.v1.ordersheet.friendrecommend;

import com.wemakeprice.escrow.api.service.friendrecommend.FriendRecommendService;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend.ReceivePolicyRequest;
import com.wemakeprice.order.adaptor.v1.ordersheet.friendrecommend.ReceivePolicyResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/ordersheet/friend-recommend")
public class FriendRecommendController {

    private final FriendRecommendService friendRecommendService;

    @GetMapping(value = "/receive/policy")
    public ReceivePolicyResponse findReceivePolicy(
            @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid,
            @RequestParam(value = "dealProdNo") Long dealProdNo,
            @RequestParam(value = "dealProdClassification") String dealProdClassification) {
        ReceivePolicyRequest request = ReceivePolicyRequest.create(mid, dealProdNo, dealProdClassification);
        return friendRecommendService.findReceivePolicy(request);
    }
}
