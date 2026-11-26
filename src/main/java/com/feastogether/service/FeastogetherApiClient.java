package com.feastogether.service;

import com.feastogether.config.FeastogetherProperties;
import com.feastogether.dto.ApiResponse;
import com.feastogether.dto.BookingRequest;
import com.feastogether.dto.LoginRequest;
import com.feastogether.dto.SaveSeatsRequest;
import com.feastogether.dto.SvgResponse;
import com.feastogether.exception.FeastogetherApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * 饗賓餐旅 API 客戶端，封裝登入、取得驗證碼、鎖定座位與確認訂位請求。
 */
@Slf4j
@Service
public class FeastogetherApiClient {

    private static final int CHARGE_SEQ_ADULT = 201;
    private static final int CHARGE_SEQ_CHILD = 202;

    private static final String HEADER_ACT = "act";
    private static final String HEADER_AUTHORITY = "authority";
    private static final String HEADER_SEC_CH_UA = "sec-ch-ua";
    private static final String HEADER_SEC_CH_UA_MOBILE = "sec-ch-ua-mobile";
    private static final String HEADER_SEC_CH_UA_PLATFORM = "sec-ch-ua-platform";
    private static final String HEADER_SEC_FETCH_DEST = "sec-fetch-dest";
    private static final String HEADER_SEC_FETCH_MODE = "sec-fetch-mode";
    private static final String HEADER_SEC_FETCH_SITE = "sec-fetch-site";

    private static final String AUTHORITY_VALUE = "www.feastogether.com.tw";
    private static final String ORIGIN_VALUE = "https://www.feastogether.com.tw";
    private static final String REFERER_VALUE = "https://www.feastogether.com.tw/booking/Inparadise/search";
    private static final String USER_AGENT_VALUE =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/111.0.0.0 Safari/537.36";

    private final FeastogetherProperties properties;
    private final MealSeqMapper mealSeqMapper;
    private final RestClient restClient;

    public FeastogetherApiClient(
            FeastogetherProperties properties,
            MealSeqMapper mealSeqMapper,
            RestClient.Builder restClientBuilder
    ) {
        this.properties = properties;
        this.mealSeqMapper = mealSeqMapper;
        this.restClient = restClientBuilder
                .defaultHeaders(this::addCommonHeaders)
                .build();
    }

    /**
     * 登入並取得 JWT Token。
     *
     * @return JWT Token
     * @throws FeastogetherApiException 當登入失敗或回應缺少 Token 時拋出
     */
    public String getToken() {
        var user = properties.user();
        LoginRequest request = LoginRequest.of(user.account(), user.password());

        ApiResponse response = post(properties.api().login(), request, null, ApiResponse.class);
        if (!response.isSuccess()) {
            throw new FeastogetherApiException("登入失敗: " + response.errorMessage());
        }

        if (response.result() == null
                || response.result().customerLoginResp() == null
                || !StringUtils.hasText(response.result().customerLoginResp().token())) {
            throw new FeastogetherApiException("登入成功但未回傳有效 Token");
        }

        log.info("登入成功，已取得 Token");
        return response.result().customerLoginResp().token();
    }

    /**
     * 取得 SVG 驗證碼與後端驗證序號。
     *
     * @param token JWT Token
     * @return SVG 驗證碼回應
     * @throws FeastogetherApiException 當取得驗證碼失敗時拋出
     */
    public SvgResponse getSvg(String token) {
        Map<String, String> body = Map.of("brandId", properties.params().brandId());

        SvgResponse response = post(properties.api().svg(), body, token, SvgResponse.class);
        if (!response.isSuccess() || response.result() == null) {
            throw new FeastogetherApiException("取得驗證碼失敗: " + response.message());
        }

        log.info("取得驗證碼成功");
        return response;
    }

    /**
     * 鎖定座位（訂位第一步）。
     *
     * @param token     JWT Token
     * @param svgCode   後端驗證序號
     * @param verifyStr 使用者輸入的驗證碼
     * @return 座位保留過期時間
     * @throws FeastogetherApiException 當鎖定座位失敗時拋出
     */
    public String saveSeats(String token, String svgCode, String verifyStr) {
        var restaurant = properties.restaurant();
        SaveSeatsRequest request = new SaveSeatsRequest(
                restaurant.storeId(),
                restaurant.peopleCount(),
                restaurant.mealPeriod(),
                mealSeqMapper.getSeq(restaurant.mealTime()),
                restaurant.mealDate(),
                restaurant.mealTime(),
                properties.params().zked(),
                svgCode,
                verifyStr
        );

        ApiResponse response = post(properties.api().saveSeats(), request, token, ApiResponse.class);
        if (!response.isSuccess()) {
            throw new FeastogetherApiException("鎖定座位失敗: " + response.errorMessage());
        }

        String expirationTime = response.result() != null ? response.result().expirationTime() : null;
        if (!StringUtils.hasText(expirationTime)) {
            throw new FeastogetherApiException("鎖定座位成功但未回傳過期時間");
        }

        log.info("鎖定座位成功，過期時間: {}", expirationTime);
        return expirationTime;
    }

    /**
     * 確認訂位（訂位第二步）。
     *
     * @param token JWT Token
     * @return 訂位確認訊息
     * @throws FeastogetherApiException 當確認訂位失敗時拋出
     */
    public String saveBooking(String token) {
        var restaurant = properties.restaurant();
        var params = properties.params();

        BookingRequest request = BookingRequest.of(
                restaurant.storeId(),
                restaurant.mealDate(),
                mealSeqMapper.getSeq(restaurant.mealTime()),
                restaurant.mealTime(),
                restaurant.mealPeriod(),
                restaurant.peopleCount(),
                List.of(
                        new BookingRequest.ChargeItem(CHARGE_SEQ_ADULT, restaurant.peopleCount()),
                        new BookingRequest.ChargeItem(CHARGE_SEQ_CHILD, 0)
                ),
                params.storeCode(),
                params.yuuu()
        );

        ApiResponse response = post(properties.api().booking(), request, token, ApiResponse.class);
        if (!response.isSuccess()) {
            throw new FeastogetherApiException("確認訂位失敗: " + response.errorMessage());
        }

        log.info("訂位成功: {}", response.message());
        return response.message();
    }

    private <T> T post(String uri, Object body, String token, Class<T> responseType) {
        try {
            T response = restClient.post()
                    .uri(uri)
                    .headers(headers -> {
                        addUserHeaders(headers);
                        if (StringUtils.hasText(token)) {
                            headers.setBearerAuth(token);
                        }
                    })
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(responseType);

            if (response == null) {
                throw new FeastogetherApiException("API 回應內容為空: " + uri);
            }
            return response;
        } catch (RestClientException ex) {
            throw new FeastogetherApiException("呼叫 API 失敗 (" + uri + "): " + ex.getMessage(), ex);
        }
    }

    private void addCommonHeaders(HttpHeaders headers) {
        headers.set(HEADER_AUTHORITY, AUTHORITY_VALUE);
        headers.set(HttpHeaders.ACCEPT_LANGUAGE, "zh-TW,zh;q=0.9,en-US;q=0.8,en;q=0.7");
        headers.set(HttpHeaders.CACHE_CONTROL, "no-cache");
        headers.set(HttpHeaders.ORIGIN, ORIGIN_VALUE);
        headers.set(HttpHeaders.PRAGMA, "no-cache");
        headers.set(HttpHeaders.REFERER, REFERER_VALUE);
        headers.set(HEADER_SEC_CH_UA, "\"Google Chrome\";v=\"111\", \"Not(A:Brand\";v=\"8\", \"Chromium\";v=\"111\"");
        headers.set(HEADER_SEC_CH_UA_MOBILE, "?0");
        headers.set(HEADER_SEC_CH_UA_PLATFORM, "\"macOS\"");
        headers.set(HEADER_SEC_FETCH_DEST, "empty");
        headers.set(HEADER_SEC_FETCH_MODE, "cors");
        headers.set(HEADER_SEC_FETCH_SITE, "same-origin");
        headers.set(HttpHeaders.USER_AGENT, USER_AGENT_VALUE);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
    }

    private void addUserHeaders(HttpHeaders headers) {
        var user = properties.user();
        if (StringUtils.hasText(user.account())) {
            headers.set(HEADER_ACT, user.account());
        }
        headers.set(HttpHeaders.COOKIE, String.format("_ga=%s; _ga_9PQXQP3QD6=%s",
                user.ga(), user.ga9pqxqp3qd6()));
    }
}
