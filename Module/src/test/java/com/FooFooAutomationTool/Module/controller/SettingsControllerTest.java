package com.FooFooAutomationTool.Module.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import org.hamcrest.Matchers;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.service.SettingsService;

/** {@link SettingsController}（設定画面）の画面遷移と入力検証を確認するテスト。 */
@WebMvcTest(SettingsController.class)
class SettingsControllerTest {

    private static final String[] FIELDS = {
            "systemUrl", "loginUsernameId", "loginPasswordId", "loginButtonId",
            "homeDateInputId", "homeTempInputButtonId", "homeBeforeHygieneButtonId",
            "homeBeforeProductButtonId", "homeAfterHygieneButtonId", "homeAfterProductButtonId",
            "registerButtonId", "popupOkButtonId", "batchRegisterButtonId" };

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SettingsService settingsService;

    /** 13 項目すべて正しい値を入れた POST リクエストを作る。 */
    private MockHttpServletRequestBuilder validPost() {
        return postWith(null, null);
    }

    /** 13 項目を正しい値にしたうえで、指定した 1 項目だけを差し替えた POST リクエストを作る。 */
    private MockHttpServletRequestBuilder postWith(String field, String value) {
        MockHttpServletRequestBuilder req = post("/settings");
        for (String f : FIELDS) {
            String v = f.equals(field) ? value
                    : "systemUrl".equals(f) ? "http://localhost:9999/login" : "id_" + f;
            req.param(f, v);
        }
        return req;
    }

    @Test
    void getSettings_returnsSettingsView() throws Exception {
        AutomationSettings saved = new AutomationSettings();
        saved.setSystemUrl("http://example.com/login");
        when(settingsService.load()).thenReturn(saved);

        mockMvc.perform(get("/settings"))
                .andExpect(status().isOk())
                .andExpect(view().name("settings"))
                .andExpect(model().attributeExists("settingsForm"))
                .andExpect(content().string(Matchers.containsString("http://example.com/login")));
    }

    @Test
    void postSettings_validForm_savesAndRedirectsToTop() throws Exception {
        mockMvc.perform(validPost())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attribute("message", "設定を保存しました"));

        verify(settingsService).save(any(AutomationSettings.class));
    }

    @Test
    void postSettings_emptySystemUrl_showsError() throws Exception {
        mockMvc.perform(postWith("systemUrl", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("settings"))
                .andExpect(model().attributeHasFieldErrors("settingsForm", "systemUrl"));

        verify(settingsService, never()).save(any());
    }

    @Test
    void postSettings_invalidSystemUrl_showsError() throws Exception {
        mockMvc.perform(postWith("systemUrl", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("settings"))
                .andExpect(model().attributeHasFieldErrors("settingsForm", "systemUrl"))
                .andExpect(model().attributeErrorCount("settingsForm", 1));
    }

    @Test
    void postSettings_allEmpty_showsErrorForEveryField() throws Exception {
        mockMvc.perform(post("/settings"))
                .andExpect(status().isOk())
                .andExpect(view().name("settings"))
                .andExpect(model().attributeHasFieldErrors("settingsForm", FIELDS));

        verify(settingsService, never()).save(any());
    }

    @Test
    void postSettings_emptyOneId_showsErrorOnlyForThatField() throws Exception {
        mockMvc.perform(postWith("loginButtonId", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("settings"))
                .andExpect(model().attributeHasFieldErrors("settingsForm", "loginButtonId"))
                .andExpect(model().attributeErrorCount("settingsForm", 1));
    }
}
