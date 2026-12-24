package com.wemakeprice.escrow.api.controller;

import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.handler;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wemakeprice.escrow.api.service.chatBot.ChatBotService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@RunWith(MockitoJUnitRunner.class)
public class ChatBotControllerTest {

    private MockMvc mockMvc;

    @InjectMocks
    ChatBotController chatBotController;

    @Mock
    ChatBotService chatBotService;

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(chatBotController).build();
    }

    @Test
    public void chatBotCartListTest() throws Exception {
        // given
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add("wmp-mid","1000000599");
        httpHeaders.add("wmp-cart", "{\"cartNo\":11236,\"sessionId\":\"acf741f7197e4058b4231e4255595b66\",\"cartQty\":1,\"martQty\":0}");

        // when
        MvcResult result = mockMvc.perform(post("/chatbot/chatBotCartList")
            .headers(httpHeaders))
            .andDo(print())
            .andExpect(status().isOk())
            .andExpect(handler().handlerType(ChatBotController.class))
            .andReturn();

        // then
        assertThat(result.getResponse().getStatus()).isEqualTo(200);
    }
}