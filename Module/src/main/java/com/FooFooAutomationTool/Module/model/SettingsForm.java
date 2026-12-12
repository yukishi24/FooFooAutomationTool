package com.FooFooAutomationTool.Module.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/**
 * 設定画面（{@code settings.html}）のフォーム。
 *
 * <p>
 * フィールド名は画面の {@code th:field} と完全に一致させている。13 項目すべて必須。
 * 保存用の {@link AutomationSettings} とは {@link #from(AutomationSettings)} /
 * {@link #toSettings()} で相互に変換する。
 * </p>
 */
@Getter
@Setter
public class SettingsForm {

    @NotBlank(message = "システムURLを入力してください")
    @Pattern(regexp = "^https?://.+", message = "システムURLは http:// または https:// で始めてください")
    private String systemUrl;

    @NotBlank(message = "ユーザー名フィールドIDを入力してください")
    private String loginUsernameId;

    @NotBlank(message = "パスワードフィールドIDを入力してください")
    private String loginPasswordId;

    @NotBlank(message = "ログインボタンIDを入力してください")
    private String loginButtonId;

    @NotBlank(message = "日付入力IDを入力してください")
    private String homeDateInputId;

    @NotBlank(message = "臨時入力ボタンIDを入力してください")
    private String homeTempInputButtonId;

    @NotBlank(message = "始業前衛生 遷移ボタンIDを入力してください")
    private String homeBeforeHygieneButtonId;

    @NotBlank(message = "始業前製品 遷移ボタンIDを入力してください")
    private String homeBeforeProductButtonId;

    @NotBlank(message = "終業前衛生 遷移ボタンIDを入力してください")
    private String homeAfterHygieneButtonId;

    @NotBlank(message = "終業前製品 遷移ボタンIDを入力してください")
    private String homeAfterProductButtonId;

    @NotBlank(message = "登録ボタンIDを入力してください")
    private String registerButtonId;

    @NotBlank(message = "ポップアップOKボタンIDを入力してください")
    private String popupOkButtonId;

    @NotBlank(message = "一括登録ボタンIDを入力してください")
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
        f.setHomeDateInputId(settings.getHomeDateInputId());
        f.setHomeTempInputButtonId(settings.getHomeTempInputButtonId());
        f.setHomeBeforeHygieneButtonId(settings.getHomeBeforeHygieneButtonId());
        f.setHomeBeforeProductButtonId(settings.getHomeBeforeProductButtonId());
        f.setHomeAfterHygieneButtonId(settings.getHomeAfterHygieneButtonId());
        f.setHomeAfterProductButtonId(settings.getHomeAfterProductButtonId());
        f.setRegisterButtonId(settings.getRegisterButtonId());
        f.setPopupOkButtonId(settings.getPopupOkButtonId());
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
        s.setHomeDateInputId(trim(homeDateInputId));
        s.setHomeTempInputButtonId(trim(homeTempInputButtonId));
        s.setHomeBeforeHygieneButtonId(trim(homeBeforeHygieneButtonId));
        s.setHomeBeforeProductButtonId(trim(homeBeforeProductButtonId));
        s.setHomeAfterHygieneButtonId(trim(homeAfterHygieneButtonId));
        s.setHomeAfterProductButtonId(trim(homeAfterProductButtonId));
        s.setRegisterButtonId(trim(registerButtonId));
        s.setPopupOkButtonId(trim(popupOkButtonId));
        s.setBatchRegisterButtonId(trim(batchRegisterButtonId));
        return s;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
