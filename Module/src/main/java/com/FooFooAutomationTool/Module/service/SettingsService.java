package com.FooFooAutomationTool.Module.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.FooFooAutomationTool.Module.model.AutomationSettings;

import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * 設定（{@link AutomationSettings}）の保存・読込を担当する。
 *
 * <p>
 * 保存先は既定で {@code ~/.foofoo/settings.json}。テストで保存先を差し替えられるよう、
 * {@link Path} を受け取るコンストラクタも用意している。
 * JSON の変換には Spring Boot が管理する Jackson 3（{@code tools.jackson}）を使う。
 * </p>
 */
@Service
public class SettingsService {

    private static final Logger log = LoggerFactory.getLogger(SettingsService.class);

    /** 人が読めるよう、整形（インデント付き）して書き出す。 */
    private final JsonMapper mapper = JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .build();

    private final Path settingsPath;

    /** 既定の保存先（{@code {user.home}/.foofoo/settings.json}）で作る。Spring はこちらを使う。 */
    @Autowired
    public SettingsService() {
        this(Paths.get(System.getProperty("user.home"), ".foofoo", "settings.json"));
    }

    /**
     * 保存先を指定して作る。テストで一時ディレクトリを使うためのもの。
     *
     * @param settingsPath 設定ファイルのパス
     */
    public SettingsService(Path settingsPath) {
        this.settingsPath = settingsPath;
    }

    /**
     * 設定を読み込む。
     *
     * <p>
     * ファイルが無い時は、書き込みはせず<b>空の</b>設定を返す。
     * ファイルが壊れていて読めない時も、例外にせず空の設定を返し、警告をログに出す。
     * </p>
     *
     * @return 読み込んだ設定。読めない場合は空の設定
     */
    public AutomationSettings load() {
        if (!Files.exists(settingsPath)) {
            return new AutomationSettings();
        }
        try {
            AutomationSettings loaded = mapper.readValue(settingsPath.toFile(), AutomationSettings.class);
            return loaded != null ? loaded : new AutomationSettings();
        } catch (RuntimeException e) {
            // JSON が壊れている場合など。起動や画面表示を止めないため、既定値で続行する
            log.warn("設定ファイルを読み込めませんでした。空の設定を使います: {} ({})", settingsPath, e.toString());
            return new AutomationSettings();
        }
    }

    /**
     * 設定を保存する。保存先のディレクトリが無ければ作成する。
     *
     * @param settings 保存する設定
     * @throws UncheckedIOException 書き込みに失敗した時
     */
    public void save(AutomationSettings settings) {
        try {
            Path dir = settingsPath.toAbsolutePath().getParent();
            if (dir != null) {
                Files.createDirectories(dir);
            }
            mapper.writeValue(settingsPath.toFile(), settings);
        } catch (IOException e) {
            throw new UncheckedIOException("設定ファイルを保存できませんでした: " + settingsPath, e);
        }
    }

    /**
     * 設定ファイルが無ければ、空の設定で作成する。起動時に呼ぶ。
     * 既にある場合は何もしない（利用者の設定を上書きしない）。
     */
    public void initializeIfAbsent() {
        if (!Files.exists(settingsPath)) {
            save(new AutomationSettings());
            log.info("設定ファイルを作成しました: {}", settingsPath);
        }
    }
}
