package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.service.LoginException;

/**
 * ログイン画面の Page Object。要素の ID は {@link AutomationSettings} から取得する。
 *
 * <p>
 * ログイン成功は「ホーム画面の日付入力欄が表示されること」で判定する。
 * パスワードはメッセージ・ログに含めない。
 * </p>
 */
public class LoginPage {

    private final WebDriver driver;
    private final AutomationSettings settings;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        this.driver = driver;
        this.settings = settings;
        this.wait = new WebDriverWait(driver, timeout);
    }

    /**
     * ログインし、ホーム画面が表示されるまで待つ。
     *
     * @throws LoginException 要素が見つからない、またはホーム画面に遷移しなかった場合
     */
    public void login(String username, String password) {
        find("ユーザー名欄", settings.getLoginUsernameId()).sendKeys(username);
        find("パスワード欄", settings.getLoginPasswordId()).sendKeys(password);
        find("ログインボタン", settings.getLoginButtonId()).click();

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(settings.getHomeDateInputId())));
        } catch (TimeoutException e) {
            throw new LoginException(
                    "ログインに失敗しました。ユーザー名・パスワード、または設定のホーム画面の日付入力ID（"
                            + settings.getHomeDateInputId() + "）を確認してください",
                    e);
        }
    }

    private WebElement find(String label, String id) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
        } catch (TimeoutException e) {
            throw new LoginException(label + "（ID: " + id + "）が見つかりません。設定を確認してください", e);
        }
    }
}
