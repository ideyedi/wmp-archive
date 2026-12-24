package com.wemakeprice.escrow.api.controller;

import com.wemakeprice.escrow.api.service.chatBot.ChatBotService;
import com.wemakeprice.escrow.common.dto.chatBot.ChatBotCartResponse;
import com.wemakeprice.green.header.WmpHeaders;
import com.wemakeprice.green.web.client.ResourceConverter;
import com.wemakeprice.green.web.client.header.CartHeader;
import com.wemakeprice.green.web.client.header.WmpHeaderKey;
import com.wemakeprice.green.web.client.model.ResponseObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by 주문개발팀 on 2019- 1- 18.
 */
@Api(description = "ChatBot 제공 API")
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/chatbot")
@RestController
public class ChatBotController {

    private final ChatBotService chatBotService;

    /**
     * 장바구니 조회
     */
    @ApiOperation(value = "ChatBot - 장바구니-조회")
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Success", response = ChatBotCartResponse.class)
    })
    @PostMapping(value="/chatBotCartList")
    public ResponseObject<ChatBotCartResponse> chatBotCartList(
            @ApiParam(value = "로그인 유저의 mid", required = true, defaultValue = "0") @RequestHeader(value = WmpHeaderKey.MID, defaultValue = "0") Long mid
            , @ApiParam(value = "장바구니 정보 헤더", required = true) @RequestHeader(value = WmpHeaderKey.CART_INFO, defaultValue = "") String cartHeaderStr) {

        // 필수 헤더값이 비어있으면 빈 객체 리턴
        if (StringUtils.isEmpty(cartHeaderStr)) {
            return ResourceConverter.toResponseObject(new ChatBotCartResponse());
        }

        CartHeader cartHeader = WmpHeaders.getCart(cartHeaderStr);
        ChatBotCartResponse response = chatBotService.chatBotCartList(mid, cartHeader);

        return ResourceConverter.toResponseObject(response);
    }
}
