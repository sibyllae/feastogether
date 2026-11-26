package com.feastogether.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 鎖定座位請求。
 */
public record SaveSeatsRequest(
        @JsonProperty("storeId") String storeId,
        @JsonProperty("peopleCount") int peopleCount,
        @JsonProperty("mealPeriod") String mealPeriod,
        @JsonProperty("mealSeq") int mealSeq,
        @JsonProperty("mealDate") String mealDate,
        @JsonProperty("mealTime") String mealTime,
        @JsonProperty("zked") String zked,
        @JsonProperty("svgCode") String svgCode,
        @JsonProperty("scgVerifyStr") String scgVerifyStr
) {
}
