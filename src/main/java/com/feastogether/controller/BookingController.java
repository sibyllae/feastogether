package com.feastogether.controller;

import com.feastogether.dto.BookingResultResponse;
import com.feastogether.dto.VerifyRequest;
import com.feastogether.exception.FeastogetherApiException;
import com.feastogether.service.BookingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 訂位控制器，處理首頁顯示、SVG 驗證碼取得與訂位送出請求。
 */
@Slf4j
@Controller
public class BookingController {

    private static final String IMAGE_SVG_XML = "image/svg+xml";
    private static final MediaType MEDIA_TYPE_SVG = MediaType.valueOf(IMAGE_SVG_XML);
    private static final String FALLBACK_ERROR_SVG = "<svg><text>取得驗證碼失敗</text></svg>";

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * 首頁 — 顯示驗證碼輸入頁面。
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * 取得 SVG 驗證碼圖片。
     */
    @GetMapping(value = "/svg", produces = IMAGE_SVG_XML)
    @ResponseBody
    public ResponseEntity<String> getSvg() {
        try {
            String svgContent = bookingService.fetchSvg();
            return ResponseEntity.ok()
                    .contentType(MEDIA_TYPE_SVG)
                    .body(svgContent);
        } catch (FeastogetherApiException ex) {
            log.error("取得 SVG 驗證碼失敗: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .contentType(MEDIA_TYPE_SVG)
                    .body(FALLBACK_ERROR_SVG);
        }
    }

    /**
     * 接收驗證碼並執行訂位流程。
     */
    @PostMapping("/svg")
    @ResponseBody
    public ResponseEntity<BookingResultResponse> postVerify(@RequestBody VerifyRequest verifyRequest) {
        if (verifyRequest == null || !StringUtils.hasText(verifyRequest.verify())) {
            return ResponseEntity.badRequest()
                    .body(BookingResultResponse.failure("請輸入驗證碼"));
        }

        BookingResultResponse result = bookingService.book(verifyRequest.verify());
        return ResponseEntity.ok(result);
    }
}
