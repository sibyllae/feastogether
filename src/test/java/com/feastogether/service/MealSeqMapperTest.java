package com.feastogether.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MealSeqMapperTest {

    private final MealSeqMapper mapper = new MealSeqMapper();

    @ParameterizedTest
    @CsvSource({
            "11:30, 1",
            "12:30, 1",
            "14:30, 3",
            "17:30, 4",
            "18:00, 4",
            "18:30, 4"
    })
    void shouldReturnExpectedSeqForSupportedMealTimes(String mealTime, int expectedSeq) {
        assertThat(mapper.getSeq(mealTime)).isEqualTo(expectedSeq);
    }

    @Test
    void shouldThrowForUnsupportedOrNullMealTime() {
        assertThatThrownBy(() -> mapper.getSeq("21:00"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("21:00");

        assertThatThrownBy(() -> mapper.getSeq(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
