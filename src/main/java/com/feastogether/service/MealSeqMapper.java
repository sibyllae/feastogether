package com.feastogether.service;

import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 負責將用餐時間字串對應為饗賓 API 所需的 {@code mealSeq} 編號。
 */
@Component
public class MealSeqMapper {

    private static final Map<String, Integer> MEAL_SEQ_MAP = Map.of(
            "11:30", 1,
            "12:30", 1,
            "14:30", 3,
            "17:30", 4,
            "18:00", 4,
            "18:30", 4
    );

    /**
     * 根據用餐時間取得對應的 {@code mealSeq}。
     *
     * @param mealTime 用餐時間，例如 {@code "11:30"}
     * @return 對應的 {@code mealSeq} 編號
     * @throws IllegalArgumentException 若 {@code mealTime} 為 {@code null} 或不在對照表中
     */
    public int getSeq(String mealTime) {
        if (mealTime == null || !MEAL_SEQ_MAP.containsKey(mealTime)) {
            throw new IllegalArgumentException("不支援的用餐時間: " + mealTime);
        }
        return MEAL_SEQ_MAP.get(mealTime);
    }
}
