package com.feastogether.controller;

import com.feastogether.dto.BookingResultResponse;
import com.feastogether.exception.FeastogetherApiException;
import com.feastogether.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookingService bookingService;

    @Test
    void getSvgShouldReturnSvgContent() throws Exception {
        when(bookingService.fetchSvg()).thenReturn("<svg></svg>");

        mockMvc.perform(get("/svg"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/svg+xml"))
                .andExpect(content().string("<svg></svg>"));
    }

    @Test
    void getSvgShouldReturnBadGatewayWhenApiFails() throws Exception {
        when(bookingService.fetchSvg()).thenThrow(new FeastogetherApiException("upstream error"));

        mockMvc.perform(get("/svg"))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentType("image/svg+xml"));
    }

    @Test
    void postVerifyShouldReturnBadRequestWhenBlank() throws Exception {
        mockMvc.perform(post("/svg")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verify\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void postVerifyShouldReturnBookingResult() throws Exception {
        when(bookingService.book("ABCD")).thenReturn(BookingResultResponse.success("訂位成功"));

        mockMvc.perform(post("/svg")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verify\":\"ABCD\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("訂位成功"));
    }
}
