package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

/** 終業前記録衛生管理画面の Page Object。 */
public class AfterHygienePage extends RegisterPage {

    public static final String SCREEN_NAME = "終業前記録衛生管理";

    public AfterHygienePage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        super(driver, settings, timeout, SCREEN_NAME, settings.getAfterHygieneUrl());
    }

    /** 登録ボタン → ポップアップ OK。 */
    public void register() {
        registerAndConfirm();
    }
}
