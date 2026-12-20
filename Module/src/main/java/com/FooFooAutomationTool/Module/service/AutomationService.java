package com.FooFooAutomationTool.Module.service;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.springframework.stereotype.Service;

import com.FooFooAutomationTool.Module.config.WebDriverFactory;
import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.model.OperationForm;
import com.FooFooAutomationTool.Module.pages.LoginPage;

/**
 * 自動処理のオーケストレーション。
 *
 * <p>
 * Sprint 3 の範囲では、ログインの確認（{@link #checkLogin}）のみ。
 * Sprint 4 で {@code execute()} に統合する。
 * </p>
 */
@Service
public class AutomationService {

    private final WebDriverFactory factory;

    public AutomationService(WebDriverFactory factory) {
        this.factory = factory;
    }

    /**
     * ブラウザを開いてログインし、閉じる。
     *
     * @throws LoginException URL にアクセスできない、またはログインに失敗した場合
     */
    public void checkLogin(OperationForm form, AutomationSettings settings) {
        WebDriver driver = factory.create();
        try {
            try {
                driver.get(settings.getSystemUrl());
            } catch (WebDriverException e) {
                throw new LoginException("システムURLにアクセスできません。設定のURLを確認してください", e);
            }
            createLoginPage(driver, settings).login(form.getUsername(), form.getPassword());
        } finally {
            driver.quit();
        }
    }

    /** テストで差し替えられるよう、生成をメソッド化している。 */
    LoginPage createLoginPage(WebDriver driver, AutomationSettings settings) {
        return new LoginPage(driver, settings, factory.getWaitTimeout());
    }
}
