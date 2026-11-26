package com.feastogether.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 登入請求。
 */
public record LoginRequest(
        @JsonProperty("act") String account,
        @JsonProperty("pwd") String password,
        @JsonProperty("memberAccessToken") String memberAccessToken
) {

    public static LoginRequest of(String account, String password) {
        return new LoginRequest(account, password, "");
    }
}
