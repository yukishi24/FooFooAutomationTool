package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

/** 始業前記録製品管理画面の Page Object。 */
public class BeforeProductPage extends RegisterPage {

    public static final String SCREEN_NAME = "始業前記録製品管理";

    public BeforeProductPage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        super(driver, settings, timeout, SCREEN_NAME, settings.getBeforeProductUrl());
    }

    /** 登録ボタン → ポップアップ OK。 */
    public void register() {
        registerAndConfirm();
    }
}
