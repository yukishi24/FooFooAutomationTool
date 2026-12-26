package com.FooFooAutomationTool.Module.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.model.DateProcessResult;
import com.FooFooAutomationTool.Module.model.ProcessResult;
import com.FooFooAutomationTool.Module.service.AutomationService;
import com.FooFooAutomationTool.Module.service.LoginException;
import com.FooFooAutomationTool.Module.service.SettingsService;

/**
 * {@link OperationController}（操作画面）の画面遷移と入力検証を確認するテスト。
 *
 * <p>
 * {@code @WebMvcTest} を使うため、Web 層（Controller・入力検証・Thymeleaf の画面描画）だけを起動する。
 * 本物のサーバーは立ち上げず、{@link MockMvc} で HTTP リクエストを疑似的に送る。
 * Selenium や設定ファイルなど、Web 層以外は読み込まれない。
 * </p>
 *
 * <p>
 * 検証するのは次の 2 点。
 * </p>
 * <ul>
 * <li>画面が正しく選ばれること（{@code home} が表示されるか、{@code /} へリダイレクトされるか）</li>
 * <li>入力が正しくない時に、意図した項目だけにエラーが付くこと</li>
 * </ul>
 *
 * <p>
 * 入力検証のルールは {@code OperationForm}（{@code @NotBlank} / {@code @NotNull}）と、
 * Controller 内の日付の前後チェックで定義されている。
 * </p>
 */
@WebMvcTest(OperationController.class)
public class OperationControllerTest {

    /**
     * HTTP リクエストを疑似的に送るための部品。Spring が自動で用意する。
     */
    @Autowired
    private MockMvc mockMvc;

    /** 設定の読み込みを差し替える。既定では「設定済み」として扱う。 */
    @MockitoBean
    private SettingsService settingsService;

    /** 自動処理を差し替える。実 Chrome は起動しない。 */
    @MockitoBean
    private AutomationService automationService;

    @BeforeEach
    void setUp() {
        AutomationSettings complete = new AutomationSettings();
        complete.setSystemUrl("http://localhost:9999/login");
        complete.setLoginUsernameId("a");
        complete.setLoginPasswordId("a");
        complete.setLoginButtonId("a");
        complete.setMainUrl("http://localhost:9999/main");
        complete.setBeforeHygieneUrl("http://localhost:9999/a?d={date}");
        complete.setBeforeProductUrl("http://localhost:9999/b?d={date}");
        complete.setAfterHygieneUrl("http://localhost:9999/c?d={date}");
        complete.setAfterProductUrl("http://localhost:9999/d?d={date}");
        complete.setRegisterButtonId("a");
        complete.setBatchRegisterButtonId("a");
        when(settingsService.load()).thenReturn(complete);
    }

    /**
     * GET {@code /} で操作画面が表示されることを確認する。
     *
     * <p>
     * 処理の流れ: {@code GET /} → Controller が空の {@code operationForm} をモデルに積む
     * → ビュー名 {@code home} を返す → {@code home.html} が描画される。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void getOperation_returnsOperationView() throws Exception {
        mockMvc.perform(get("/")) // GET / を送る
                .andExpect(status().isOk()) // HTTP 200 が返る
                .andExpect(view().name("home")); // ビュー名が home（= home.html）
    }

    /**
     * 全項目が正しい時、通知メッセージを付けて {@code /} へリダイレクトされることを確認する。
     *
     * <p>
     * 処理の流れ: {@code POST /execute} → 入力検証を通過（エラー 0 件）
     * → フラッシュ属性 {@code message} を設定 → {@code redirect:/}。
     * フラッシュ属性は、リダイレクト先の 1 回の表示にだけ引き継がれる値で、
     * 操作画面の青い通知欄（{@code messageArea}）に表示される。
     * </p>
     *
     * <p>
     * 検証エラー時のようにこの画面（{@code home}）を直接返さないのは、
     * 再読み込みでフォームが二重送信されるのを防ぐため（Post/Redirect/Get パターン）。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_validForm_redirectsToResult() throws Exception {
        when(automationService.execute(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new ProcessResult(List.of(DateProcessResult.success(LocalDate.of(2026, 1, 1)))));
        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "pass")
                .param("dateFrom", "2026-01-01")
                .param("dateTo", "2026-01-02"))
                .andExpect(status().is3xxRedirection()) // リダイレクト（3xx）が返る
                .andExpect(redirectedUrl("/result")) // 遷移先は /result
                .andExpect(flash().attributeExists("result")); // 結果が渡される
    }

    /** flash に結果がある時、結果画面が表示される（成功・失敗が混在するケース）。 */
    @Test
    void getResult_withResult_showsExecutedView() throws Exception {
        ProcessResult result = new ProcessResult(List.of(
                DateProcessResult.success(LocalDate.of(2026, 1, 1)),
                DateProcessResult.failure(LocalDate.of(2026, 1, 2), "終業前記録製品管理で失敗: テスト")));

        mockMvc.perform(get("/result").flashAttr("result", result))
                .andExpect(status().isOk())
                .andExpect(view().name("executed"));
    }

    /** 結果が無い（リロード等）場合は操作画面へ戻る。 */
    @Test
    void getResult_withoutResult_redirectsToHome() throws Exception {
        mockMvc.perform(get("/result"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    /**
     * ユーザー名が空の時、{@code username} にだけエラーが付き、操作画面が再表示されることを確認する。
     *
     * <p>
     * 処理の流れ: {@code POST /execute} → {@code @NotBlank} の検証で {@code username} がエラー
     * → リダイレクトせず {@code home} を返す（入力値とエラーを画面に残すため）。
     * </p>
     *
     * <p>
     * {@code attributeErrorCount} で「エラーが 1 件だけ」を確認することで、
     * パラメータ名のタイプミスなどで別の項目まで意図せずエラーになっていないことも検出できる。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_emptyUsername_showsError() throws Exception {
        mockMvc.perform(post("/execute")
                .param("username", "") // ← ここだけ空にする
                .param("password", "pass")
                .param("dateFrom", "2026-01-01")
                .param("dateTo", "2026-01-02"))
                .andExpect(status().isOk()) // エラー時は 200 で同じ画面を返す
                .andExpect(view().name("home")) // リダイレクトしない
                .andExpect(model().attributeHasFieldErrors("operationForm", "username")) // username にエラー
                .andExpect(model().attributeErrorCount("operationForm", 1)); // エラーは 1 件だけ
    }

    /**
     * パスワードが空の時、{@code password} にだけエラーが付き、操作画面が再表示されることを確認する。
     *
     * <p>
     * 処理の流れは {@link #postExecute_emptyUsername_showsError()} と同じ。
     * 空にする項目だけが異なる。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_emptyPassword_showsError() throws Exception {
        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "") // ← ここだけ空にする
                .param("dateFrom", "2026-01-01")
                .param("dateTo", "2026-01-02"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeHasFieldErrors("operationForm", "password"))
                .andExpect(model().attributeErrorCount("operationForm", 1));
    }

    /**
     * 開始日が空の時、{@code dateFrom} にだけエラーが付き、操作画面が再表示されることを確認する。
     *
     * <p>
     * 日付は {@code @NotNull} で検証される。空文字は {@code null} に変換されるため、エラーになる。
     * 開始日が {@code null} の間は日付の前後チェックを行わないので、エラーは 1 件だけになる。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_emptyDateFrom_showsError() throws Exception {
        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "pass")
                .param("dateFrom", "") // ← ここだけ空にする
                .param("dateTo", "2026-01-02"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeHasFieldErrors("operationForm", "dateFrom"))
                .andExpect(model().attributeErrorCount("operationForm", 1));
    }

    /**
     * 終了日が空の時、{@code dateTo} にだけエラーが付き、操作画面が再表示されることを確認する。
     *
     * <p>
     * {@link #postExecute_emptyDateFrom_showsError()} の終了日版。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_emptyDateTo_showsError() throws Exception {
        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "pass")
                .param("dateFrom", "2026-01-01")
                .param("dateTo", "")) // ← ここだけ空にする
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeHasFieldErrors("operationForm", "dateTo"))
                .andExpect(model().attributeErrorCount("operationForm", 1));
    }

    /**
     * 開始日が終了日より後の時、全体エラーが付き、操作画面が再表示されることを確認する。
     *
     * <p>
     * 処理の流れ: 各項目の検証は通過 → Controller が日付の前後を比較
     * → {@code BindingResult#reject} で全体エラーを追加 → {@code home} を返す。
     * </p>
     *
     * <p>
     * この種のエラーは特定の項目に紐づかない「全体エラー」なので、
     * {@code attributeHasFieldErrors}（項目エラーの確認）は使えない。
     * 代わりにエラーの総数（1 件）で確認する。
     * 画面では {@code errGlobal} の赤い欄に表示される。
     * </p>
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_dateFromAfterDateTo_showsError() throws Exception {
        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "pass")
                .param("dateFrom", "2026-01-10") // ← 開始日が
                .param("dateTo", "2026-01-01")) // ← 終了日より後
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeErrorCount("operationForm", 1)); // 全体エラー 1 件
    }

    /**
     * 設定が未入力の時、設定を促すメッセージを付けて操作画面が再表示され、自動処理に進まないことを確認する。
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_settingsIncomplete_showsWarning() throws Exception {
        when(settingsService.load()).thenReturn(new AutomationSettings()); // 設定が空

        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "pass")
                .param("dateFrom", "2026-01-01")
                .param("dateTo", "2026-01-02"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attribute("message", "先に設定画面で設定してください"));
    }

    /**
     * ログインに失敗した時、メッセージを全体エラーに出して操作画面が再表示されることを確認する。
     *
     * @throws Exception リクエスト実行中の例外（テストの失敗として扱う）
     */
    @Test
    void postExecute_loginFailed_showsGlobalError() throws Exception {
        doThrow(new LoginException("ログインに失敗しました"))
                .when(automationService).execute(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());

        mockMvc.perform(post("/execute")
                .param("username", "user")
                .param("password", "pass")
                .param("dateFrom", "2026-01-01")
                .param("dateTo", "2026-01-02"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeErrorCount("operationForm", 1));
    }
}
