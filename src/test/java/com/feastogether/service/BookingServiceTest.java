package com.feastogether.service;

import com.feastogether.dto.BookingResultResponse;
import com.feastogether.dto.SvgResponse;
import com.feastogether.exception.FeastogetherApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private FeastogetherApiClient apiClient;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(apiClient);
    }

    @Test
    void shouldCompleteFullBookingFlow() {
        when(apiClient.getToken()).thenReturn("token-1", "token-2");
        when(apiClient.getSvg("token-1")).thenReturn(
                new SvgResponse(1000, "", "ok", new SvgResponse.SvgResult("svg-code-1", "<svg/>"))
        );
        when(apiClient.saveSeats("token-1", "svg-code-1", "1234")).thenReturn("2026-01-01 12:00:00");
        when(apiClient.saveBooking("token-2")).thenReturn("訂位成功");

        bookingService.initToken();
        String svg = bookingService.fetchSvg();
        BookingResultResponse result = bookingService.book(" 1234 ");

        assertThat(svg).isEqualTo("<svg/>");
        assertThat(result.success()).isTrue();
        assertThat(result.message()).isEqualTo("訂位成功");
        verify(apiClient).saveBooking("token-2");
    }

    @Test
    void shouldReturnFailureWhenSaveSeatsFails() {
        when(apiClient.getToken()).thenReturn("token-1");
        when(apiClient.saveSeats("token-1", null, "1234"))
                .thenThrow(new FeastogetherApiException("驗證碼錯誤"));

        bookingService.initToken();
        BookingResultResponse result = bookingService.book("1234");

        assertThat(result.success()).isFalse();
        assertThat(result.message()).contains("驗證碼錯誤");
    }

    @Test
    void shouldReturnFailureWhenVerifyCodeIsBlank() {
        BookingResultResponse result = bookingService.book("   ");

        assertThat(result.success()).isFalse();
        assertThat(result.message()).isEqualTo("請輸入驗證碼");
    }
}
