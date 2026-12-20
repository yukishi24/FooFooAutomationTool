package com.FooFooAutomationTool.Module.model;

import java.time.LocalDate;

import lombok.Getter;

/**
 * 1 日分の処理結果。{@code executed.html} が {@code date} / {@code success} / {@code errorMessage} を参照する。
 */
@Getter
public class DateProcessResult {

    private final LocalDate date;
    private final boolean success;
    /** 失敗時のみ値を持つ。成功時は {@code null}。 */
    private final String errorMessage;

    public DateProcessResult(LocalDate date, boolean success, String errorMessage) {
        this.date = date;
        this.success = success;
        this.errorMessage = errorMessage;
    }

    public static DateProcessResult success(LocalDate date) {
        return new DateProcessResult(date, true, null);
    }

    public static DateProcessResult failure(LocalDate date, String errorMessage) {
        return new DateProcessResult(date, false, errorMessage);
    }
}
