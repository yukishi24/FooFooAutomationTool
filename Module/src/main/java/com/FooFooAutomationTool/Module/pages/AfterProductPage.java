package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

/** 終業前記録製品管理画面の Page Object。「一括登録 → OK」で完了する（通常の登録ボタンは押さない）。 */
public class AfterProductPage extends RegisterPage {

    public static final String SCREEN_NAME = "終業前記録製品管理";

    public AfterProductPage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        super(driver, settings, timeout, SCREEN_NAME, settings.getAfterProductUrl());
    }

    /** 一括登録 → OK。これで登録は完了する。 */
    public void batchRegister() {
        click("一括登録ボタン", settings.getBatchRegisterButtonId());
        confirmPopup();
    }
}
