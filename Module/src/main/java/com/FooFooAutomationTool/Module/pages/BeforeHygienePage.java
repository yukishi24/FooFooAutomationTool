package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

/** 始業前記録衛生管理画面の Page Object。 */
public class BeforeHygienePage extends RegisterPage {

    public static final String SCREEN_NAME = "始業前記録衛生管理";

    public BeforeHygienePage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        super(driver, settings, timeout, SCREEN_NAME, settings.getBeforeHygieneUrl());
    }

    /** 登録ボタン → ポップアップ OK。 */
    public void register() {
        registerAndConfirm();
    }
}
