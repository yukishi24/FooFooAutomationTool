package com.FooFooAutomationTool.Module.model;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
/** 旧バージョンの設定ファイルに残る未知のキーは無視する。 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class AutomationSettings {

    /** 対象システムのログイン画面の URL。 */
    private String systemUrl = "https://facilis.jp/login/login";

    // ログイン画面
    private String loginUsernameId = "";
    private String loginPasswordId = "";
    private String loginButtonId = "";

    // URL 系の項目は、顧客システム（facilis.jp）の値を初期値にしている。ログイン成功の判定に使うメイン画面の URL（この URL に遷移したらログイン成功とみなす）
    private String mainUrl = "https://facilis.jp/main/main";

    // 各登録画面の URL テンプレート。{date}（処理日 yyyy-MM-dd）と {today}（今日 yyyy,MM,dd）を差し込める
    private String beforeHygieneUrl = "https://facilis.jp/hygnmgmt/hygnmgmt?ItemTypeCD=10&HygnMgmtRecSN=&RecDate={today}&Rinji_Jyotai=ON&Rinji_Date={date}";
    private String beforeProductUrl = "https://facilis.jp/prodmgmt_open/prodmgmt_open?ItemTypeCD=20&ProdMgmtRecSN=&RecDate={today}&Rinji_Jyotai=ON&Rinji_Date={date}";
    private String afterHygieneUrl = "https://facilis.jp/hygnmgmt/hygnmgmt?ItemTypeCD=11&HygnMgmtRecSN=&RecDate={today}&Rinji_Jyotai=ON&Rinji_Date={date}";
    private String afterProductUrl = "https://facilis.jp/prodmgmt_close/prodmgmt_close?ItemTypeCD=21&ProdMgmtRecSN=,,,,&RecDate={today}&Rinji_Jyotai=ON&Rinji_Date={date}";

    // 各登録画面（共通）
    private String registerButtonId = "";

    // 終業前記録製品管理画面（追加）
    private String batchRegisterButtonId = "";

    /**
     * 11 項目がすべて入力済みかを返す。未設定のまま自動処理に進まないためのガードに使う。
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
                mainUrl, beforeHygieneUrl, beforeProductUrl, afterHygieneUrl, afterProductUrl,
                registerButtonId, batchRegisterButtonId)
                .allMatch(v -> v != null && !v.isBlank());
    }
}
