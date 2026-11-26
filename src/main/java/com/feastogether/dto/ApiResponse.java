package com.feastogether.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 饗賓 API 通用回應。
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiResponse(
        @JsonProperty("statusCode") int statusCode,
        @JsonProperty("timestamp") String timestamp,
        @JsonProperty("message") String message,
        @JsonProperty("result") Result result,
        @JsonProperty("path") String path
) {

    public static final int SUCCESS_STATUS_CODE = 1000;

    /**
     * 判斷 API 回應是否成功。
     */
    public boolean isSuccess() {
        return statusCode == SUCCESS_STATUS_CODE;
    }

    /**
     * 取得錯誤訊息，若無明確訊息則回傳預設描述。
     */
    public String errorMessage() {
        if (result != null && result.msg() != null && !result.msg().isBlank()) {
            return result.msg();
        }
        return message != null && !message.isBlank() ? message : "未知錯誤";
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Result(
            @JsonProperty("_ACT") String act,
            @JsonProperty("_P") String p,
            @JsonProperty("customerLoginResp") CustomerLoginResp customerLoginResp,
            @JsonProperty("expirationTime") String expirationTime,
            @JsonProperty("bookingId") String bookingId,
            @JsonProperty("bookingState") String bookingState,
            @JsonProperty("brandName") String brandName,
            @JsonProperty("expireTime") String expireTime,
            @JsonProperty("mealDate") String mealDate,
            @JsonProperty("mealPeriod") String mealPeriod,
            @JsonProperty("mealTime") String mealTime,
            @JsonProperty("paymentState") String paymentState,
            @JsonProperty("storeName") String storeName,
            @JsonProperty("msg") String msg
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CustomerLoginResp(
            @JsonProperty("address") String address,
            @JsonProperty("area") String area,
            @JsonProperty("birthDay") String birthDay,
            @JsonProperty("birthMonth") String birthMonth,
            @JsonProperty("birthYear") String birthYear,
            @JsonProperty("city") String city,
            @JsonProperty("email") String email,
            @JsonProperty("gender") String gender,
            @JsonProperty("memberShip") String memberShip,
            @JsonProperty("name") String name,
            @JsonProperty("phoneNumber") String phoneNumber,
            @JsonProperty("token") String token
    ) {
    }
}
