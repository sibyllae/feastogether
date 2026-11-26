package com.feastogether.service;

import com.feastogether.config.FeastogetherProperties;
import com.feastogether.dto.SvgResponse;
import com.feastogether.exception.FeastogetherApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class FeastogetherApiClientTest {

    private static final String LOGIN_URL = "https://example.test/api/login";
    private static final String SVG_URL = "https://example.test/api/svg";
    private static final String SAVE_SEATS_URL = "https://example.test/api/saveSeats";
    private static final String BOOKING_URL = "https://example.test/api/booking";

    private MockRestServiceServer mockServer;
    private FeastogetherApiClient apiClient;

    @BeforeEach
    void setUp() {
        FeastogetherProperties properties = new FeastogetherProperties(
                new FeastogetherProperties.ApiProperties(LOGIN_URL, SVG_URL, SAVE_SEATS_URL, BOOKING_URL),
                new FeastogetherProperties.UserProperties("0912341234", "secret", "GA1", "GS1"),
                new FeastogetherProperties.RestaurantProperties("S2212290001", 2, "lunch", "2026-01-01", "11:30"),
                new FeastogetherProperties.ParamProperties("zked-val", "yuuu-val", "NTBQ", "BR00008")
        );

        RestClient.Builder builder = RestClient.builder();
        this.mockServer = MockRestServiceServer.bindTo(builder).build();
        this.apiClient = new FeastogetherApiClient(properties, new MealSeqMapper(), builder);
    }

    @Test
    void getTokenShouldReturnTokenOnSuccess() {
        mockServer.expect(requestTo(LOGIN_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("act", "0912341234"))
                .andRespond(withSuccess(
                        """
                        {
                          "statusCode": 1000,
                          "result": {
                            "customerLoginResp": { "token": "jwt-token-123" }
                          }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        String token = apiClient.getToken();

        assertThat(token).isEqualTo("jwt-token-123");
        mockServer.verify();
    }

    @Test
    void getTokenShouldThrowOnApiFailure() {
        mockServer.expect(requestTo(LOGIN_URL))
                .andRespond(withSuccess(
                        """
                        {
                          "statusCode": 2001,
                          "result": { "msg": "帳號或密碼錯誤" }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        assertThatThrownBy(() -> apiClient.getToken())
                .isInstanceOf(FeastogetherApiException.class)
                .hasMessageContaining("帳號或密碼錯誤");
    }

    @Test
    void getSvgShouldReturnSvgResponseWithBearerAuth() {
        mockServer.expect(requestTo(SVG_URL))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer jwt-token-123"))
                .andRespond(withSuccess(
                        """
                        {
                          "statusCode": 1000,
                          "result": { "code": "code-1", "svg": "<svg/>" }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        SvgResponse response = apiClient.getSvg("jwt-token-123");

        assertThat(response.result().code()).isEqualTo("code-1");
        assertThat(response.result().svg()).isEqualTo("<svg/>");
        mockServer.verify();
    }

    @Test
    void saveSeatsShouldReturnExpirationTime() {
        mockServer.expect(requestTo(SAVE_SEATS_URL))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer jwt-token-123"))
                .andRespond(withSuccess(
                        """
                        {
                          "statusCode": 1000,
                          "result": { "expirationTime": "2026-01-01 12:00:00" }
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        String expirationTime = apiClient.saveSeats("jwt-token-123", "code-1", "ABCD");

        assertThat(expirationTime).isEqualTo("2026-01-01 12:00:00");
        mockServer.verify();
    }

    @Test
    void saveBookingShouldReturnConfirmationMessage() {
        mockServer.expect(requestTo(BOOKING_URL))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer jwt-token-123"))
                .andRespond(withSuccess(
                        """
                        {
                          "statusCode": 1000,
                          "message": "訂位成功"
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        String message = apiClient.saveBooking("jwt-token-123");

        assertThat(message).isEqualTo("訂位成功");
        mockServer.verify();
    }
}
