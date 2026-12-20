package com.FooFooAutomationTool.Module.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import com.FooFooAutomationTool.Module.config.WebDriverFactory;
import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.model.OperationForm;
import com.FooFooAutomationTool.Module.model.ProcessResult;
import com.FooFooAutomationTool.Module.pages.AfterHygienePage;
import com.FooFooAutomationTool.Module.pages.AfterProductPage;
import com.FooFooAutomationTool.Module.pages.BeforeHygienePage;
import com.FooFooAutomationTool.Module.pages.BeforeProductPage;
import com.FooFooAutomationTool.Module.pages.HomePage;
import com.FooFooAutomationTool.Module.pages.LoginPage;

/**
 * {@link AutomationService#execute} のテスト。実 Chrome は使わず、WebDriver と Page Object を Mockito でモック化する。
 */
class AutomationServiceTest {

    private WebDriverFactory factory;
    private WebDriver driver;
    private LoginPage loginPage;
    private HomePage home;
    private BeforeHygienePage beforeHygiene;
    private BeforeProductPage beforeProduct;
    private AfterHygienePage afterHygiene;
    private AfterProductPage afterProduct;
    private AutomationService service;
    private OperationForm form;
    private AutomationSettings settings;

    @BeforeEach
    void setUp() {
        factory = mock(WebDriverFactory.class);
        driver = mock(WebDriver.class);
        loginPage = mock(LoginPage.class);
        home = mock(HomePage.class);
        beforeHygiene = mock(BeforeHygienePage.class);
        beforeProduct = mock(BeforeProductPage.class);
        afterHygiene = mock(AfterHygienePage.class);
        afterProduct = mock(AfterProductPage.class);
        when(factory.create()).thenReturn(driver);

        service = spy(new AutomationService(factory));
        doReturn(loginPage).when(service).createLoginPage(any(), any());
        doReturn(home).when(service).createHomePage(any(), any());
        doReturn(beforeHygiene).when(service).createBeforeHygienePage(any(), any());
        doReturn(beforeProduct).when(service).createBeforeProductPage(any(), any());
        doReturn(afterHygiene).when(service).createAfterHygienePage(any(), any());
        doReturn(afterProduct).when(service).createAfterProductPage(any(), any());

        form = new OperationForm();
        form.setUsername("user");
        form.setPassword("pass");
        form.setDateFrom(LocalDate.of(2026, 1, 1));
        form.setDateTo(LocalDate.of(2026, 1, 1));
        settings = new AutomationSettings();
        settings.setSystemUrl("http://localhost/login");
        settings.setHomeBeforeHygieneButtonId("nav1");
        settings.setHomeBeforeProductButtonId("nav2");
        settings.setHomeAfterHygieneButtonId("nav3");
        settings.setHomeAfterProductButtonId("nav4");
    }

    @Test
    void execute_singleDate_success() {
        ProcessResult result = service.execute(form, settings);

        assertTrue(result.isAllSuccess());
        assertEquals(1, result.getDateResults().size());
        verify(loginPage).login("user", "pass");
        verify(home, times(4)).inputDateAndActivate(LocalDate.of(2026, 1, 1));
        verify(home).clickNavButton("nav1");
        verify(home).clickNavButton("nav2");
        verify(home).clickNavButton("nav3");
        verify(home).clickNavButton("nav4");
        verify(beforeHygiene).register();
        verify(beforeProduct).register();
        verify(afterHygiene).register();
        verify(afterProduct).batchRegisterAndRegister();
        verify(home, times(4)).returnToHome();
        verify(driver).quit();
    }

    @Test
    void execute_multipleDates_success() {
        form.setDateTo(LocalDate.of(2026, 1, 3));

        ProcessResult result = service.execute(form, settings);

        assertTrue(result.isAllSuccess());
        assertEquals(3, result.getDateResults().size());
        verify(loginPage, times(1)).login("user", "pass"); // ログインは 1 回
        verify(afterProduct, times(3)).batchRegisterAndRegister();
        verify(driver, times(1)).quit();
    }

    @Test
    void execute_loginFails_throwsLoginException() {
        doThrow(new LoginException("失敗")).when(loginPage).login("user", "pass");

        LoginException e = assertThrows(LoginException.class, () -> service.execute(form, settings));

        assertEquals("失敗", e.getMessage());
        verify(home, never()).inputDateAndActivate(any());
        verify(driver).quit();
    }

    @Test
    void execute_urlUnreachable_throwsLoginException() {
        doThrow(new WebDriverException("net::ERR")).when(driver).get("http://localhost/login");

        LoginException e = assertThrows(LoginException.class, () -> service.execute(form, settings));

        assertEquals("システムURLにアクセスできません。設定のURLを確認してください", e.getMessage());
        verify(driver).quit();
    }

    @Test
    void execute_oneDateFails_otherDatesSucceed() {
        form.setDateTo(LocalDate.of(2026, 1, 3));
        // 3 画面目の登録を呼び出し順で制御: 1 回目（1/1）OK、2 回目（1/2）NG、3 回目（1/3）OK
        doNothing().doThrow(new ScreenException("登録ボタン（ID: reg）が見つからない、または押せません")).doNothing()
                .when(afterHygiene).register();

        ProcessResult result = service.execute(form, settings);

        assertFalse(result.isAllSuccess());
        assertTrue(result.getDateResults().get(0).isSuccess());
        assertFalse(result.getDateResults().get(1).isSuccess());
        assertTrue(result.getDateResults().get(2).isSuccess());
        String msg = result.getDateResults().get(1).getErrorMessage();
        assertTrue(msg.contains("終業前記録衛生管理で失敗"), msg);
        assertTrue(msg.contains("ID: reg"), msg);
        assertTrue(msg.contains("完了済み: 始業前記録衛生管理、始業前記録製品管理"), msg);
        // 失敗後は開き直して再ログインする（最初 + 復帰の 2 回）
        verify(loginPage, times(2)).login("user", "pass");
        verify(driver, times(2)).quit();
    }

    @Test
    void execute_lastDateFails_doesNotReopenBrowser() {
        doThrow(new ScreenException("NG")).when(beforeHygiene).register();

        ProcessResult result = service.execute(form, settings);

        assertFalse(result.isAllSuccess());
        verify(factory, times(1)).create();
        verify(driver, times(1)).quit();
    }

    @Test
    void execute_dateFromEqualsDateTo_processOneDate() {
        ProcessResult result = service.execute(form, settings);

        assertEquals(1, result.getDateResults().size());
        assertEquals(LocalDate.of(2026, 1, 1), result.getDateResults().get(0).getDate());
    }
}
