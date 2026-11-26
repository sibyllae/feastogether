package com.feastogether.dto;

/**
 * 前端訂位結果回應。
 */
public record BookingResultResponse(boolean success, String message) {

    public static BookingResultResponse success(String message) {
        return new BookingResultResponse(true, message);
    }

    public static BookingResultResponse failure(String message) {
        return new BookingResultResponse(false, message);
    }
}
