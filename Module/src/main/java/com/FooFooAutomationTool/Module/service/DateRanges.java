package com.FooFooAutomationTool.Module.service;

import java.time.LocalDate;
import java.util.List;

/**
 * 日付範囲の生成。単体でテストできるよう {@link AutomationService} から分離している。
 */
public final class DateRanges {

    private DateRanges() {
    }

    /**
     * {@code from} から {@code to} まで（両端を含む）の日付を昇順で返す。
     *
     * @throws IllegalArgumentException {@code from} が {@code to} より後の場合
     */
    public static List<LocalDate> generate(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("開始日は終了日以前を指定してください");
        }
        return from.datesUntil(to.plusDays(1)).toList();
    }
}
