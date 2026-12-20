package com.FooFooAutomationTool.Module.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import com.FooFooAutomationTool.Module.config.WebDriverFactory;
import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.model.OperationForm;
import com.FooFooAutomationTool.Module.pages.LoginPage;

/**
 * {@link AutomationService#checkLogin} のテスト（ログイン系）。
 * 実 Chrome は使わず、WebDriver と LoginPage を Mockito でモック化する。
 */
class AutomationServiceTest {

    private WebDriverFactory factory;
    private WebDriver driver;
    private LoginPage loginPage;
    private AutomationService service;
    private OperationForm form;
    private AutomationSettings settings;

    @BeforeEach
    void setUp() {
        factory = mock(WebDriverFactory.class);
        driver = mock(WebDriver.class);
        loginPage = mock(LoginPage.class);
        when(factory.create()).thenReturn(driver);

        service = spy(new AutomationService(factory));
        doReturnLoginPage();

        form = new OperationForm();
        form.setUsername("user");
        form.setPassword("pass");
        settings = new AutomationSettings();
        settings.setSystemUrl("http://localhost/login");
    }

    private void doReturnLoginPage() {
        org.mockito.Mockito.doReturn(loginPage).when(service).createLoginPage(any(), any());
    }

    @Test
    void checkLogin_success_quitsDriver() {
        assertDoesNotThrow(() -> service.checkLogin(form, settings));

        verify(driver).get("http://localhost/login");
        verify(loginPage).login("user", "pass");
        verify(driver).quit();
    }

    @Test
    void checkLogin_loginException_propagatesAndQuitsDriver() {
        doThrow(new LoginException("失敗")).when(loginPage).login("user", "pass");

        LoginException e = assertThrows(LoginException.class, () -> service.checkLogin(form, settings));

        assertEquals("失敗", e.getMessage());
        verify(driver).quit();
    }

    @Test
    void checkLogin_urlUnreachable_throwsLoginExceptionAndQuitsDriver() {
        doThrow(new WebDriverException("net::ERR")).when(driver).get("http://localhost/login");

        LoginException e = assertThrows(LoginException.class, () -> service.checkLogin(form, settings));

        assertEquals("システムURLにアクセスできません。設定のURLを確認してください", e.getMessage());
        verify(driver).quit();
    }
}
