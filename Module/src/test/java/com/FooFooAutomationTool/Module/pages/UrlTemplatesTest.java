package com.FooFooAutomationTool.Module.pages;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class UrlTemplatesTest {

    @Test
    void build_replacesDateAndToday() {
        String url = UrlTemplates.build(
                " https://x.jp/p?RecDate={today}&Rinji_Jyotai=ON&Rinji_Date={date} ",
                LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 26));

        assertEquals("https://x.jp/p?RecDate=2026,12,26&Rinji_Jyotai=ON&Rinji_Date=2026-12-05", url);
    }

    @Test
    void build_withoutPlaceholders_returnsAsIs() {
        assertEquals("https://x.jp/p", UrlTemplates.build("https://x.jp/p", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2)));
    }
}
