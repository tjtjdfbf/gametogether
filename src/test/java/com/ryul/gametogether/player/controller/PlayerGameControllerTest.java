package com.ryul.gametogether.player.controller;

import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ryul.gametogether.player.DTO.UpdateTogetherRequest;
import com.ryul.gametogether.player.service.PlayerGameService;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@WebMvcTest(PlayerGameController.class)
class PlayerGameControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private PlayerGameService playerGameService;

    @Test
    void 투게더_등록_목록이_null이면_400반환() throws Exception{
        String request = """
            {
                "onGameIds": null,
                "offGameIds": [1]
            }
            """;
        
        mockMvc.perform(patch("/player/my/games/together")
            .contentType(APPLICATION_JSON)
            .content(request))
        .andExpect(status().isBadRequest());
    }

    @Test
    void 투게더_등록_리스트_내_목록이_null이면_400반환() throws Exception{
        String request = """
            {
                "onGameIds": [1, null],
                "offGameIds": [3]
        }
        """;

        mockMvc.perform(patch("/player/my/games/together")
            .contentType(APPLICATION_JSON)
            .content(request))
        .andExpect(status().isBadRequest());
    }

    @Test
    void 투게더_등록_내용이_정상_시_200반환() throws Exception{
        String requestString = """
            {
                "onGameIds": [1],
                "offGameIds": []
        }
        """;
        UpdateTogetherRequest request = new UpdateTogetherRequest(List.of(1L), List.of());
        mockMvc.perform(patch("/player/my/games/together")
            .with(jwt().jwt(builder -> builder
                .subject("1")
                .tokenValue("test-token")))
            .contentType(APPLICATION_JSON)
            .content(requestString))
        .andDo(print())
        .andExpect(status().isOk());

        verify(playerGameService).updateTogether(request, 1L);
    }
}