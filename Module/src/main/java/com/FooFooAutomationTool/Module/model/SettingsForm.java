package com.FooFooAutomationTool.Module.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 設定画面（{@code settings.html}）のフォーム。
 *
 * <p>
 * フィールド名は画面の {@code th:field} と完全に一致させている。11 項目すべて必須。
 * 保存用の {@link AutomationSettings} とは {@link #from(AutomationSettings)} /
 * {@link #toSettings()} で相互に変換する。
 * </p>
 */
@Getter
@Setter
public class SettingsForm {

    /** http(s):// で始まり、処理日の差し込み位置 {date} を含む URL。 */
    private static final String URL_WITH_DATE = "^https?://.*\\{date\\}.*";

    @NotBlank(message = "システムURLを入力してください")
    @Pattern(regexp = "^https?://.+", message = "システムURLは http:// または https:// で始めてください")
    private String systemUrl;

    @NotBlank(message = "ユーザー名フィールドID（またはCSSセレクタ）を入力してください")
    private String loginUsernameId;

    @NotBlank(message = "パスワードフィールドID（またはCSSセレクタ）を入力してください")
    private String loginPasswordId;

    @NotBlank(message = "ログインボタンID（またはCSSセレクタ）を入力してください")
    private String loginButtonId;

    @NotBlank(message = "メイン画面URLを入力してください")
    @Pattern(regexp = "^https?://.+", message = "メイン画面URLは http:// または https:// で始めてください")
    private String mainUrl;

    @NotBlank(message = "始業前衛生管理のURLを入力してください")
    @Pattern(regexp = URL_WITH_DATE, message = "http:// または https:// で始め、{date} を含めてください")
    private String beforeHygieneUrl;

    @NotBlank(message = "始業前製品管理のURLを入力してください")
    @Pattern(regexp = URL_WITH_DATE, message = "http:// または https:// で始め、{date} を含めてください")
    private String beforeProductUrl;

    @NotBlank(message = "終業後衛生管理のURLを入力してください")
    @Pattern(regexp = URL_WITH_DATE, message = "http:// または https:// で始め、{date} を含めてください")
    private String afterHygieneUrl;

    @NotBlank(message = "終業後製品管理のURLを入力してください")
    @Pattern(regexp = URL_WITH_DATE, message = "http:// または https:// で始め、{date} を含めてください")
    private String afterProductUrl;

    @NotBlank(message = "登録ボタンID（またはCSSセレクタ）を入力してください")
    private String registerButtonId;

    @NotBlank(message = "一括登録ボタンID（またはCSSセレクタ）を入力してください")
    private String batchRegisterButtonId;

    /**
     * 保存済みの設定から、画面に表示するフォームを作る。
     *
     * @param settings 保存済みの設定
     * @return 設定値が入ったフォーム
     */
    public static SettingsForm from(AutomationSettings settings) {
        SettingsForm f = new SettingsForm();
        f.setSystemUrl(settings.getSystemUrl());
        f.setLoginUsernameId(settings.getLoginUsernameId());
        f.setLoginPasswordId(settings.getLoginPasswordId());
        f.setLoginButtonId(settings.getLoginButtonId());
        f.setMainUrl(settings.getMainUrl());
        f.setBeforeHygieneUrl(settings.getBeforeHygieneUrl());
        f.setBeforeProductUrl(settings.getBeforeProductUrl());
        f.setAfterHygieneUrl(settings.getAfterHygieneUrl());
        f.setAfterProductUrl(settings.getAfterProductUrl());
        f.setRegisterButtonId(settings.getRegisterButtonId());
        f.setBatchRegisterButtonId(settings.getBatchRegisterButtonId());
        return f;
    }

    /**
     * 入力内容を、保存用の設定に変換する。前後の空白は取り除く。
     *
     * @return 保存用の設定
     */
    public AutomationSettings toSettings() {
        AutomationSettings s = new AutomationSettings();
        s.setSystemUrl(trim(systemUrl));
        s.setLoginUsernameId(trim(loginUsernameId));
        s.setLoginPasswordId(trim(loginPasswordId));
        s.setLoginButtonId(trim(loginButtonId));
        s.setMainUrl(trim(mainUrl));
        s.setBeforeHygieneUrl(trim(beforeHygieneUrl));
        s.setBeforeProductUrl(trim(beforeProductUrl));
        s.setAfterHygieneUrl(trim(afterHygieneUrl));
        s.setAfterProductUrl(trim(afterProductUrl));
        s.setRegisterButtonId(trim(registerButtonId));
        s.setBatchRegisterButtonId(trim(batchRegisterButtonId));
        return s;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
