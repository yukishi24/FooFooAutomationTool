package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

/** 終業前記録製品管理画面の Page Object。登録の前に一括登録が必要。 */
public class AfterProductPage extends RegisterPage {

    public static final String SCREEN_NAME = "終業前記録製品管理";

    public AfterProductPage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        super(driver, settings, timeout, SCREEN_NAME);
    }

    /** 一括登録 → OK → 登録 → OK。 */
    public void batchRegisterAndRegister() {
        click("一括登録ボタン", settings.getBatchRegisterButtonId());
        confirmPopup();
        registerAndConfirm();
    }
}
