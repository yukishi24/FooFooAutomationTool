package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.WebDriver;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

/**
 * 4 つの登録画面に共通する処理（登録ボタン → ポップアップ OK）を持つ親クラス。
 */
public abstract class RegisterPage extends BasePage {

    private final String screenName;

    protected RegisterPage(WebDriver driver, AutomationSettings settings, Duration timeout, String screenName) {
        super(driver, settings, timeout);
        this.screenName = screenName;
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

    /** ポップアップの OK を押す。出ない場合は原因が分かる {@code ScreenException} になる。 */
    protected void confirmPopup() {
        click("ポップアップのOKボタン", settings.getPopupOkButtonId());
    }
}
