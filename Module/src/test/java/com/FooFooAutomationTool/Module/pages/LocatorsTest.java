package com.FooFooAutomationTool.Module.pages;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

class LocatorsTest {

    @Test
    void plainId_isById() {
        assertEquals(By.id("btnLogin"), Locators.of("btnLogin"));
        assertEquals(By.id("btn-login_1"), Locators.of(" btn-login_1 "));
    }

    @Test
    void selector_isCss() {
        assertEquals(By.cssSelector("#loginBox input"), Locators.of("#loginBox input"));
        assertEquals(By.cssSelector("#loginBox .btn"), Locators.of("#loginBox .btn"));
        assertEquals(By.cssSelector("input[type=submit]"), Locators.of("input[type=submit]"));
    }
}
