package com.feastogether.exception;

/**
 * 呼叫饗賓餐旅 API 失敗時拋出的領域例外。
 */
public class FeastogetherApiException extends RuntimeException {

    public FeastogetherApiException(String message) {
        super(message);
    }

    public FeastogetherApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
