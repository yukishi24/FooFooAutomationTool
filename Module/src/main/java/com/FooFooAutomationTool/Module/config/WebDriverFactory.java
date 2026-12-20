package com.FooFooAutomationTool.Module.config;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * 実行ごとに {@link WebDriver}（Chrome）を生成するファクトリ。
 *
 * <p>
 * {@code WebDriver} は Bean（シングルトン）にしない。呼び出し側が実行ごとに {@link #create()} し、
 * {@code finally} で必ず {@code quit()} する。
 * </p>
 */
@Component
public class WebDriverFactory {

    private final boolean headless;
    private final int waitSeconds;

    public WebDriverFactory(
            @Value("${foofoo.headless:false}") boolean headless,
            @Value("${foofoo.wait-seconds:10}") int waitSeconds) {
        this.headless = headless;
        this.waitSeconds = waitSeconds;
    }

    /**
     * Chrome を起動して {@link WebDriver} を返す。ウィンドウは最大化する。
     * {@code foofoo.headless=true} の時だけヘッドレスで起動する（開発・テスト用）。
     */
    public WebDriver create() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        if (headless) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }

    /** 要素・ポップアップ待機のタイムアウト。 */
    public Duration getWaitTimeout() {
        return Duration.ofSeconds(waitSeconds);
    }
}
