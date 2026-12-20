package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;
import java.time.LocalDate;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.service.ScreenException;

/**
 * ホーム画面の Page Object。日付入力・臨時入力・各画面への遷移・ホームへの復帰を担当する。
 */
public class HomePage extends BasePage {

    /** {@code <input type="date">} に値を直接代入し、イベントを発火する。 */
    private static final String SET_DATE_SCRIPT = "arguments[0].value = arguments[1];"
            + "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));"
            + "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));";

    public HomePage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        super(driver, settings, timeout);
    }

    /**
     * 日付欄に {@code YYYY-MM-DD} を JavaScript で代入し、臨時入力ボタンを押す。
     * カレンダーポップアップは操作しない（{@code sendKeys} はロケール依存のため）。
     */
    public void inputDateAndActivate(LocalDate date) {
        String id = settings.getHomeDateInputId();
        WebElement input;
        try {
            input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
        } catch (TimeoutException e) {
            throw new ScreenException("日付入力欄（ID: " + id + "）が見つかりません", e);
        }
        ((JavascriptExecutor) driver).executeScript(SET_DATE_SCRIPT, input, date.toString());
        click("臨時入力ボタン", settings.getHomeTempInputButtonId());
    }

    /** 遷移ボタンが押せる（活性化する）まで待ってクリックする。 */
    public void clickNavButton(String id) {
        click("遷移ボタン", id);
    }

    /** ホーム画面（日付入力欄）が表示されるまで待つ。登録後は自動でホームに戻る前提。 */
    public void returnToHome() {
        String id = settings.getHomeDateInputId();
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
        } catch (TimeoutException e) {
            throw new ScreenException("ホーム画面に戻れません（日付入力欄 ID: " + id + " が表示されません）", e);
        }
    }
}
