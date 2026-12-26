package com.FooFooAutomationTool.Module.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** {@link SettingsService} の保存・読込・初回生成を、一時ディレクトリを使って確認するテスト。 */
class SettingsServiceTest {

    @TempDir
    Path tempDir;

    private AutomationSettings buildTestSettings() {
        AutomationSettings s = new AutomationSettings();
        s.setSystemUrl("http://localhost:9999/mock");
        s.setLoginUsernameId("txtUser");
        s.setLoginPasswordId("txtPass");
        s.setLoginButtonId("btnLogin");
        s.setMainUrl("http://localhost:9999/main");
        s.setBeforeHygieneUrl("http://localhost:9999/a?d={date}");
        s.setBeforeProductUrl("http://localhost:9999/b?d={date}");
        s.setAfterHygieneUrl("http://localhost:9999/c?d={date}");
        s.setAfterProductUrl("http://localhost:9999/d?d={date}");
        s.setRegisterButtonId("btnRegister");
        s.setBatchRegisterButtonId("btnBatchRegister");
        return s;
    }

    @Test
    void save_and_load_roundtrip() {
        SettingsService service = new SettingsService(tempDir.resolve("settings.json"));
        service.save(buildTestSettings());

        AutomationSettings loaded = service.load();

        assertEquals("http://localhost:9999/mock", loaded.getSystemUrl());
        assertEquals("txtUser", loaded.getLoginUsernameId());
        assertEquals("btnBatchRegister", loaded.getBatchRegisterButtonId());
        assertTrue(loaded.isComplete());
    }

    @Test
    void load_fileNotExists_returnsDefault() {
        Path file = tempDir.resolve("settings.json");
        SettingsService service = new SettingsService(file);

        AutomationSettings loaded = service.load();

        assertEquals("https://facilis.jp/login/login", loaded.getSystemUrl()); // URL は初期値入り
        assertEquals("", loaded.getLoginButtonId());
        assertFalse(loaded.isComplete());
        assertFalse(Files.exists(file), "load は書き込みをしない");
    }

    @Test
    void save_createsDirectoryIfNotExists() {
        Path file = tempDir.resolve(".foofoo").resolve("settings.json");
        SettingsService service = new SettingsService(file);

        service.save(buildTestSettings());

        assertTrue(Files.exists(file));
    }

    @Test
    void load_brokenJson_returnsDefault() throws Exception {
        Path file = tempDir.resolve("settings.json");
        Files.writeString(file, "{ これはJSONではない");

        AutomationSettings loaded = new SettingsService(file).load();

        assertFalse(loaded.isComplete());
    }

    @Test
    void initializeIfAbsent_createsFileWith13EmptyItems_andDoesNotOverwrite() throws Exception {
        Path file = tempDir.resolve(".foofoo").resolve("settings.json");
        SettingsService service = new SettingsService(file);

        service.initializeIfAbsent();
        JsonNode json = JsonMapper.builder().build().readTree(Files.readString(file));
        assertEquals(11, json.size(), "11 項目だけが保存される（isComplete は出力しない）");
        assertTrue(json.has("systemUrl"));
        assertTrue(json.has("batchRegisterButtonId"));
        assertFalse(json.has("password"), "パスワードは保存しない");
        assertEquals("", json.get("loginUsernameId").asString());

        service.save(buildTestSettings());
        service.initializeIfAbsent();
        assertEquals("txtUser", service.load().getLoginUsernameId(), "既存の設定は上書きしない");
    }
}
