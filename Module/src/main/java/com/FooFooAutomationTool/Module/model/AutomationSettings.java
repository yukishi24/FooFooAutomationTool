package com.FooFooAutomationTool.Module.model;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

/**
 * 自動処理に必要な設定値（システムの URL と、各ボタン・入力欄のコンポーネント ID）。
 *
 * <p>
 * {@code ~/.foofoo/settings.json} に JSON として保存される。JSON への変換には
 * 引数なしコンストラクタと getter / setter が必要なため、Lombok で生成している。
 * </p>
 *
 * <p>
 * <b>パスワードは持たない。</b>パスワードは操作画面での揮発性の入力のみで、ファイルには保存しない。
 * </p>
 */
@Getter
@Setter
public class AutomationSettings {

    /** 対象システムのログイン画面の URL。 */
    private String systemUrl = "";

    // ログイン画面
    private String loginUsernameId = "";
    private String loginPasswordId = "";
    private String loginButtonId = "";

    // ホーム画面
    private String homeDateInputId = "";
    private String homeTempInputButtonId = "";
    private String homeBeforeHygieneButtonId = "";
    private String homeBeforeProductButtonId = "";
    private String homeAfterHygieneButtonId = "";
    private String homeAfterProductButtonId = "";

    // 各登録画面（共通）
    private String registerButtonId = "";
    private String popupOkButtonId = "";

    // 終業前記録製品管理画面（追加）
    private String batchRegisterButtonId = "";

    /**
     * 13 項目がすべて入力済みかを返す。未設定のまま自動処理に進まないためのガードに使う。
     *
     * <p>
     * 設定値ではないので、JSON には出力しない（{@link JsonIgnore}）。
     * </p>
     *
     * @return 全項目が空白でなければ {@code true}
     */
    @JsonIgnore
    public boolean isComplete() {
        return Stream.of(
                systemUrl, loginUsernameId, loginPasswordId, loginButtonId,
                homeDateInputId, homeTempInputButtonId,
                homeBeforeHygieneButtonId, homeBeforeProductButtonId,
                homeAfterHygieneButtonId, homeAfterProductButtonId,
                registerButtonId, popupOkButtonId, batchRegisterButtonId)
                .allMatch(v -> v != null && !v.isBlank());
    }
}
