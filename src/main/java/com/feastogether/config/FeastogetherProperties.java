package com.feastogether.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 饗賓餐旅設定綁定，對應 {@code application.yml} 中 {@code feastogether.*} 設定項目。
 */
@ConfigurationProperties(prefix = "feastogether")
public record FeastogetherProperties(
        ApiProperties api,
        UserProperties user,
        RestaurantProperties restaurant,
        ParamProperties params
) {

    public FeastogetherProperties {
        api = api != null ? api : new ApiProperties(null, null, null, null);
        user = user != null ? user : new UserProperties(null, null, null, null);
        restaurant = restaurant != null ? restaurant : new RestaurantProperties(null, 0, null, null, null);
        params = params != null ? params : new ParamProperties(null, null, null, null);
    }

    /**
     * 外部 API 端點設定。
     */
    public record ApiProperties(
            String login,
            String svg,
            String saveSeats,
            String booking
    ) {
    }

    /**
     * 使用者帳號與 Cookie 設定。
     */
    public record UserProperties(
            String account,
            String password,
            String ga,
            String ga9pqxqp3qd6
    ) {
    }

    /**
     * 訂位餐廳與時段設定。
     */
    public record RestaurantProperties(
            String storeId,
            int peopleCount,
            String mealPeriod,
            String mealDate,
            String mealTime
    ) {
    }

    /**
     * 請求附帶參數設定。
     */
    public record ParamProperties(
            String zked,
            String yuuu,
            String storeCode,
            String brandId
    ) {
    }
}
