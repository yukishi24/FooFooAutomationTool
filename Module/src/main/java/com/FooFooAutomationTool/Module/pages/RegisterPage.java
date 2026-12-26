package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;
import java.time.LocalDate;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.service.ScreenException;

/**
 * 4 つの登録画面に共通する処理（画面を開く → 登録ボタン → ポップアップ OK）を持つ親クラス。
 */
public abstract class RegisterPage extends BasePage {

    private final String screenName;
    private final String urlTemplate;

    protected RegisterPage(WebDriver driver, AutomationSettings settings, Duration timeout, String screenName,
            String urlTemplate) {
        super(driver, settings, timeout);
        this.screenName = screenName;
        this.urlTemplate = urlTemplate;
    }

    /**
     * 設定の URL テンプレートに処理日を差し込んで、この画面を直接開く。
     * ホーム画面での日付入力や遷移ボタンの操作は不要（日付は URL パラメータで渡す）。
     */
    public void open(LocalDate date) {
        open(date, LocalDate.now());
    }

    void open(LocalDate date, LocalDate today) {
        String url = UrlTemplates.build(urlTemplate, date, today);
        try {
            driver.get(url);
        } catch (WebDriverException e) {
            throw new ScreenException("画面を開けません（URL: " + url + "）", e);
        }
    }

    /** エラーメッセージに含める画面名。 */
    public String getScreenName() {
        return screenName;
    }

    /** 登録ボタンを押し、ポップアップ（モーダル）が出るのを待って OK を押す。 */
    protected void registerAndConfirm() {
        click("登録ボタン", settings.getRegisterButtonId());
        confirmPopup();
    }

    /**
     * ブラウザ標準の JavaScript アラート（{@code alert()}）の OK を押す。
     * アラートは DOM 要素ではなく ID で探せないため、{@code switchTo().alert()} で操作する。
     * 出ない場合は原因が分かる {@code ScreenException} になる。
     */
    protected void confirmPopup() {
        try {
            wait.until(ExpectedConditions.alertIsPresent()).accept();
        } catch (TimeoutException e) {
            throw new ScreenException("登録完了のアラートが表示されません", e);
        }
    }
}
