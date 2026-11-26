package com.feastogether.config;

import com.feastogether.service.BookingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 應用程式啟動完成後自動初始化登入 Token。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "feastogether.startup.init-token", havingValue = "true", matchIfMissing = true)
public class BookingStartupRunner {

    private final BookingService bookingService;

    public BookingStartupRunner(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("=== Feastogether 啟動中 ===");
        bookingService.initToken();
        log.info("=== 請在瀏覽器開啟 http://localhost:8080 輸入驗證碼 ===");
    }
}
