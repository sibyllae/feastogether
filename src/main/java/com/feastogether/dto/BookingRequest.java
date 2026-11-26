package com.feastogether.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 確認訂位請求。
 */
public record BookingRequest(
        @JsonProperty("storeId") String storeId,
        @JsonProperty("mealDate") String mealDate,
        @JsonProperty("mealPurpose") String mealPurpose,
        @JsonProperty("mealSeq") int mealSeq,
        @JsonProperty("mealTime") String mealTime,
        @JsonProperty("mealPeriod") String mealPeriod,
        @JsonProperty("special") int special,
        @JsonProperty("childSeat") int childSeat,
        @JsonProperty("adult") int adult,
        @JsonProperty("child") int child,
        @JsonProperty("chargeList") List<ChargeItem> chargeList,
        @JsonProperty("storeCode") String storeCode,
        @JsonProperty("redirectType") String redirectType,
        @JsonProperty("domain") String domain,
        @JsonProperty("pathFir") String pathFir,
        @JsonProperty("pathSec") String pathSec,
        @JsonProperty("yuuu") String yuuu
) {

    private static final String DEFAULT_REDIRECT_TYPE = "iEat_card";
    private static final String DEFAULT_DOMAIN = "https://www.feastogether.com.tw";
    private static final String DEFAULT_PATH_FIRST = "booking";
    private static final String DEFAULT_PATH_SECOND = "result";

    public BookingRequest {
        chargeList = chargeList != null ? List.copyOf(chargeList) : List.of();
    }

    /**
     * 以預設的固定欄位值建立標準訂位請求。
     */
    public static BookingRequest of(
            String storeId,
            String mealDate,
            int mealSeq,
            String mealTime,
            String mealPeriod,
            int adultCount,
            List<ChargeItem> chargeList,
            String storeCode,
            String yuuu
    ) {
        return new BookingRequest(
                storeId,
                mealDate,
                "",
                mealSeq,
                mealTime,
                mealPeriod,
                0,
                0,
                adultCount,
                0,
                chargeList,
                storeCode,
                DEFAULT_REDIRECT_TYPE,
                DEFAULT_DOMAIN,
                DEFAULT_PATH_FIRST,
                DEFAULT_PATH_SECOND,
                yuuu
        );
    }

    /**
     * 訂位費用項目（大人或小孩人數）。
     */
    public record ChargeItem(
            @JsonProperty("seq") int seq,
            @JsonProperty("count") int count
    ) {
    }
}
