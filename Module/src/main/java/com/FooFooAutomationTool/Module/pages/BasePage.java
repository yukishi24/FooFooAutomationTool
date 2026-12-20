package com.FooFooAutomationTool.Module.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.service.ScreenException;

/**
 * ログイン後の画面の Page Object の共通部分。ID は {@link AutomationSettings} から受け取る。
 * 待機は {@link WebDriverWait} のみで行い、{@code Thread.sleep} は使わない。
 */
abstract class BasePage {

    protected final WebDriver driver;
    protected final AutomationSettings settings;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, AutomationSettings settings, Duration timeout) {
        this.driver = driver;
        this.settings = settings;
        this.wait = new WebDriverWait(driver, timeout);
    }

    /** クリックできる状態になるまで待ってクリックする。見つからなければ {@link ScreenException}。 */
    protected void click(String label, String id) {
        try {
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(By.id(id)));
            element.click();
        } catch (TimeoutException e) {
            throw new ScreenException(label + "（ID: " + id + "）が見つからない、または押せません", e);
        }
    }
}
