package com.FooFooAutomationTool.Module.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class DateRangeTest {

    @Test
    void generateDateRange_sameDate_returnsSingle() {
        LocalDate d = LocalDate.of(2026, 1, 1);
        assertEquals(List.of(d), DateRanges.generate(d, d));
    }

    @Test
    void generateDateRange_multipleDay_returnsAll() {
        List<LocalDate> dates = DateRanges.generate(LocalDate.of(2026, 1, 30), LocalDate.of(2026, 2, 2));
        assertEquals(List.of(
                LocalDate.of(2026, 1, 30), LocalDate.of(2026, 1, 31),
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 2)), dates);
    }

    @Test
    void generateDateRange_fromAfterTo_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> DateRanges.generate(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 1)));
    }
}
