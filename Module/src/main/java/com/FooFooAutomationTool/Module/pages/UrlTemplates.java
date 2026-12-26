package com.FooFooAutomationTool.Module.pages;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 画面 URL のテンプレートに日付を差し込む。
 *
 * <ul>
 * <li>{@code {date}} … 処理日（{@code yyyy-MM-dd}。例: 2026-12-25）</li>
 * <li>{@code {today}} … 実行日（{@code yyyy,MM,dd}。例: 2026,12,26）。システムの {@code RecDate} 用</li>
 * </ul>
 */
public final class UrlTemplates {

    private static final DateTimeFormatter TODAY_FORMAT = DateTimeFormatter.ofPattern("yyyy,MM,dd");

    private UrlTemplates() {
    }

    public static String build(String template, LocalDate date, LocalDate today) {
        return template.trim()
                .replace("{date}", date.toString())
                .replace("{today}", today.format(TODAY_FORMAT));
    }
}
