package com.FooFooAutomationTool.Module.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.springframework.stereotype.Service;

import com.FooFooAutomationTool.Module.config.WebDriverFactory;
import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.model.DateProcessResult;
import com.FooFooAutomationTool.Module.model.OperationForm;
import com.FooFooAutomationTool.Module.model.ProcessResult;
import com.FooFooAutomationTool.Module.pages.AfterHygienePage;
import com.FooFooAutomationTool.Module.pages.AfterProductPage;
import com.FooFooAutomationTool.Module.pages.BeforeHygienePage;
import com.FooFooAutomationTool.Module.pages.BeforeProductPage;
import com.FooFooAutomationTool.Module.pages.HomePage;
import com.FooFooAutomationTool.Module.pages.LoginPage;

/**
 * 自動処理のオーケストレーション。
 *
 * <p>
 * ログインは 1 回。日付ごとに 4 画面を順に処理し、日付単位の失敗は記録して次の日付へ進む。
 * ログイン失敗は {@link LoginException} のまま呼び出し元へ投げる（全日付エラー扱い）。
 * </p>
 *
 * <p>
 * 失敗後の復帰は「ブラウザを閉じて開き直し、再ログイン」（確実な方式）。
 * 開き直しは次の日付の処理が始まる時に行う（最後の日付が失敗しても無駄に開かない）。
 * </p>
 */
@Service
public class AutomationService {

    private final WebDriverFactory factory;

    public AutomationService(WebDriverFactory factory) {
        this.factory = factory;
    }

    /**
     * {@code dateFrom〜dateTo} の各日付について 4 画面の登録を行う。
     *
     * @throws LoginException 最初のログインに失敗した場合
     */
    public ProcessResult execute(OperationForm form, AutomationSettings settings) {
        List<LocalDate> dates = DateRanges.generate(form.getDateFrom(), form.getDateTo());
        List<DateProcessResult> results = new ArrayList<>();

        WebDriver driver = openAndLogin(form, settings);
        try {
            for (LocalDate date : dates) {
                if (driver == null) {
                    // 前の日付で失敗したため、開き直して再ログインする
                    try {
                        driver = openAndLogin(form, settings);
                    } catch (LoginException e) {
                        results.add(DateProcessResult.failure(date, "再ログインに失敗しました: " + e.getMessage()));
                        continue;
                    }
                }
                try {
                    processOneDate(driver, settings, date);
                    results.add(DateProcessResult.success(date));
                } catch (RuntimeException e) {
                    results.add(DateProcessResult.failure(date, e.getMessage()));
                    quietQuit(driver);
                    driver = null;
                }
            }
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
        return new ProcessResult(results);
    }

    /** ブラウザを開いてログインする。失敗したらブラウザを閉じて例外を投げる。 */
    private WebDriver openAndLogin(OperationForm form, AutomationSettings settings) {
        WebDriver driver = factory.create();
        try {
            try {
                driver.get(settings.getSystemUrl());
            } catch (WebDriverException e) {
                throw new LoginException("システムURLにアクセスできません。設定のURLを確認してください", e);
            }
            createLoginPage(driver, settings).login(form.getUsername(), form.getPassword());
            return driver;
        } catch (RuntimeException e) {
            quietQuit(driver);
            throw e;
        }
    }

    /** 1 日分（4 画面）を順に処理する。失敗時は画面名・完了済み画面を含む {@link ScreenException}。 */
    private void processOneDate(WebDriver driver, AutomationSettings settings, LocalDate date) {
        HomePage home = createHomePage(driver, settings);
        List<String> done = new ArrayList<>();

        runScreen(done, BeforeHygienePage.SCREEN_NAME, () -> {
            home.inputDateAndActivate(date);
            home.clickNavButton(settings.getHomeBeforeHygieneButtonId());
            createBeforeHygienePage(driver, settings).register();
            home.returnToHome();
        });
        runScreen(done, BeforeProductPage.SCREEN_NAME, () -> {
            home.inputDateAndActivate(date);
            home.clickNavButton(settings.getHomeBeforeProductButtonId());
            createBeforeProductPage(driver, settings).register();
            home.returnToHome();
        });
        runScreen(done, AfterHygienePage.SCREEN_NAME, () -> {
            home.inputDateAndActivate(date);
            home.clickNavButton(settings.getHomeAfterHygieneButtonId());
            createAfterHygienePage(driver, settings).register();
            home.returnToHome();
        });
        runScreen(done, AfterProductPage.SCREEN_NAME, () -> {
            home.inputDateAndActivate(date);
            home.clickNavButton(settings.getHomeAfterProductButtonId());
            createAfterProductPage(driver, settings).batchRegisterAndRegister();
            home.returnToHome();
        });
    }

    private void runScreen(List<String> done, String screenName, Runnable step) {
        try {
            step.run();
            done.add(screenName);
        } catch (RuntimeException e) {
            String detail = e.getMessage() == null ? e.getClass().getSimpleName() : firstLine(e.getMessage());
            String completed = done.isEmpty() ? "" : "（完了済み: " + String.join("、", done) + "）";
            throw new ScreenException(screenName + "で失敗: " + detail + completed, e);
        }
    }

    private static String firstLine(String s) {
        int i = s.indexOf('\n');
        return i < 0 ? s : s.substring(0, i);
    }

    private static void quietQuit(WebDriver driver) {
        try {
            driver.quit();
        } catch (RuntimeException ignored) {
            // 閉じる際の失敗は元の失敗を隠さないよう無視する
        }
    }

    // --- テストで差し替えられるよう、生成をメソッド化している ---

    LoginPage createLoginPage(WebDriver driver, AutomationSettings settings) {
        return new LoginPage(driver, settings, factory.getWaitTimeout());
    }

    HomePage createHomePage(WebDriver driver, AutomationSettings settings) {
        return new HomePage(driver, settings, factory.getWaitTimeout());
    }

    BeforeHygienePage createBeforeHygienePage(WebDriver driver, AutomationSettings settings) {
        return new BeforeHygienePage(driver, settings, factory.getWaitTimeout());
    }

    BeforeProductPage createBeforeProductPage(WebDriver driver, AutomationSettings settings) {
        return new BeforeProductPage(driver, settings, factory.getWaitTimeout());
    }

    AfterHygienePage createAfterHygienePage(WebDriver driver, AutomationSettings settings) {
        return new AfterHygienePage(driver, settings, factory.getWaitTimeout());
    }

    AfterProductPage createAfterProductPage(WebDriver driver, AutomationSettings settings) {
        return new AfterProductPage(driver, settings, factory.getWaitTimeout());
    }
}
