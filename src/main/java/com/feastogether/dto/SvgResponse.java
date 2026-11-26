package com.feastogether.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * SVG 驗證碼回應。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SvgResponse(
        @JsonProperty("statusCode") int statusCode,
        @JsonProperty("timestamp") String timestamp,
        @JsonProperty("message") String message,
        @JsonProperty("result") SvgResult result
) {

    /**
     * 判斷 API 回應是否成功。
     */
    public boolean isSuccess() {
        return statusCode == ApiResponse.SUCCESS_STATUS_CODE;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SvgResult(
            @JsonProperty("code") String code,
            @JsonProperty("svg") String svg
    ) {
    }
}
