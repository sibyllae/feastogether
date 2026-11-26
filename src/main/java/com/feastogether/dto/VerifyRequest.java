package com.feastogether.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 前端送出的驗證碼請求。
 */
public record VerifyRequest(@JsonProperty("verify") String verify) {
}
