package com.FooFooAutomationTool.Module.pages;

import org.openqa.selenium.By;

/**
 * 設定値から Selenium のロケータを作る。
 *
 * <p>
 * 英数字・{@code _}・{@code -} だけなら ID として扱う。それ以外（{@code #box input}、
 * {@code .btn-login}、{@code input[type=submit]} など）は CSS セレクタとして扱う。
 * ID が無い要素は、ID を持つ親要素から辿る CSS セレクタ（例: {@code #loginBox input}）で指定できる。
 * </p>
 */
final class Locators {

    private Locators() {
    }

    static By of(String value) {
        String v = value.trim();
        return v.matches("[\\w-]+") ? By.id(v) : By.cssSelector(v);
    }
}
