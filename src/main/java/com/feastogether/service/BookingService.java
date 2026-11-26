package com.feastogether.service;

import com.feastogether.dto.BookingResultResponse;
import com.feastogether.dto.SvgResponse;
import com.feastogether.exception.FeastogetherApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 訂位流程協調服務，以執行緒安全的方式管理 Token 與驗證碼狀態。
 */
@Slf4j
@Service
public class BookingService {

    private final FeastogetherApiClient apiClient;
    private final AtomicReference<String> cachedToken = new AtomicReference<>();
    private final AtomicReference<String> cachedSvgCode = new AtomicReference<>();

    public BookingService(FeastogetherApiClient apiClient) {
        this.apiClient = apiClient;
    }

    /**
     * 初始化並快取登入 Token。
     */
    public void initToken() {
        try {
            String token = apiClient.getToken();
            cachedToken.set(token);
        } catch (FeastogetherApiException ex) {
            log.error("啟動時取得 Token 失敗，請確認帳號密碼設定: {}", ex.getMessage());
        }
    }

    /**
     * 取得最新 SVG 驗證碼並更新快取的後端驗證序號。
     *
     * @return SVG 圖片內容字串
     */
    public String fetchSvg() {
        SvgResponse svgResponse = apiClient.getSvg(cachedToken.get());
        cachedSvgCode.set(svgResponse.result().code());
        return svgResponse.result().svg();
    }

    /**
     * 執行完整訂位流程：鎖定座位 → 重新取得 Token → 確認訂位。
     *
     * @param verifyCode 使用者輸入的驗證碼
     * @return 訂位結果
     */
    public BookingResultResponse book(String verifyCode) {
        if (!StringUtils.hasText(verifyCode)) {
            return BookingResultResponse.failure("請輸入驗證碼");
        }

        String currentToken = cachedToken.get();
        String currentSvgCode = cachedSvgCode.get();

        log.info("開始執行訂位流程");
        try {
            apiClient.saveSeats(currentToken, currentSvgCode, verifyCode.trim());
        } catch (FeastogetherApiException ex) {
            log.error("鎖定座位失敗: {}", ex.getMessage());
            return BookingResultResponse.failure("鎖定座位失敗: " + ex.getMessage());
        }

        String bookingToken = refreshTokenOrFallback(currentToken);

        try {
            String message = apiClient.saveBooking(bookingToken);
            return BookingResultResponse.success(message);
        } catch (FeastogetherApiException ex) {
            log.error("確認訂位失敗: {}", ex.getMessage());
            return BookingResultResponse.failure("確認訂位失敗: " + ex.getMessage());
        }
    }

    private String refreshTokenOrFallback(String fallbackToken) {
        try {
            String refreshed = apiClient.getToken();
            cachedToken.set(refreshed);
            return refreshed;
        } catch (FeastogetherApiException ex) {
            log.warn("重新取得 Token 失敗，改用既有 Token 繼續訂位: {}", ex.getMessage());
            return fallbackToken;
        }
    }
}
