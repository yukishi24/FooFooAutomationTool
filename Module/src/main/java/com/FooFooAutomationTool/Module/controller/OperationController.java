package com.FooFooAutomationTool.Module.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.concurrent.atomic.AtomicBoolean;

import com.FooFooAutomationTool.Module.model.AutomationSettings;
import com.FooFooAutomationTool.Module.model.OperationForm;
import com.FooFooAutomationTool.Module.model.ProcessResult;
import com.FooFooAutomationTool.Module.service.AutomationService;
import com.FooFooAutomationTool.Module.service.LoginException;
import com.FooFooAutomationTool.Module.service.SettingsService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 操作画面（{@code home.html}）のリクエストを処理する Controller。
 *
 * <p>
 * 利用者が毎回入力する画面（ユーザー名・パスワード・日付の範囲）の表示、入力検証、
 * 実行、アプリの終了を担当する。
 * </p>
 *
 * <table border="1">
 * <caption>エンドポイント一覧</caption>
 * <tr>
 * <th>メソッド</th>
 * <th>URL</th>
 * <th>処理</th>
 * <th>返す画面</th>
 * </tr>
 * <tr>
 * <td>GET</td>
 * <td>{@code /}</td>
 * <td>空のフォームを渡して操作画面を表示する</td>
 * <td>{@code home}</td>
 * </tr>
 * <tr>
 * <td>POST</td>
 * <td>{@code /execute}</td>
 * <td>入力を検証し、問題がなければ 4 画面の登録を実行する</td>
 * <td>エラー時は {@code home}、成功時は {@code /result} へリダイレクト</td>
 * </tr>
 * <tr>
 * <td>GET</td>
 * <td>{@code /result}</td>
 * <td>実行結果を表示する（結果が無ければ {@code /} へ）</td>
 * <td>{@code executed}</td>
 * </tr>
 * <tr>
 * <td>POST</td>
 * <td>{@code /exit}</td>
 * <td>アプリを終了する</td>
 * <td>なし（空の応答）</td>
 * </tr>
 * </table>
 *
 * <p>
 * {@code /execute} は同期処理で、完了後に結果画面（{@code /result}）へリダイレクトする。
 * </p>
 *
 * @see OperationForm
 */
@Controller
public class OperationController {

    private final SettingsService settingsService;
    private final AutomationService automationService;

    /** 実行中フラグ。二重実行を防ぐ。 */
    private final AtomicBoolean running = new AtomicBoolean(false);

    public OperationController(SettingsService settingsService, AutomationService automationService) {
        this.settingsService = settingsService;
        this.automationService = automationService;
    }

    /**
     * 操作画面を表示する。
     *
     * <p>
     * 画面は {@code th:object="${operationForm}"} でフォームを参照するため、
     * 空の {@link OperationForm} を {@code operationForm} という名前でモデルに積む。
     * この名前が画面側と一致していないと、画面の描画時にエラーになる。
     * </p>
     *
     * @param model 画面へ値を渡すためのモデル
     * @return ビュー名 {@code home}（{@code templates/home.html}）
     */
    @GetMapping("/")
    public String getHome(Model model) {
        // 画面のフォームが参照する入れ物。属性名は home.html の th:object と同じ
        model.addAttribute("operationForm", new OperationForm());
        return "home";
    }

    /**
     * 実行ボタンの入力を検証し、問題がなければ受け付ける。
     *
     * <p>
     * 処理の流れ:
     * </p>
     * <ol>
     * <li>{@code @Valid} により {@link OperationForm} の各項目を検証する（未入力など）。
     * 結果は {@code result} に入る。</li>
     * <li>開始日が終了日より後でないかを確認する。後なら全体エラーを追加する。</li>
     * <li>エラーがあれば、リダイレクトせずに {@code home} を返す。
     * リダイレクトすると入力値とエラーが消えてしまうため。</li>
     * <li>設定（URL と各 ID）が未入力なら、設定を促すメッセージを付けて {@code home} を返す。
     * 自動処理には進まない。この場合はリダイレクトしないので、入力値は画面に残る。</li>
     * <li>4 画面の登録を実行する。{@link LoginException} なら全体エラーにして {@code home} を返す。
     * 実行中の再リクエストは拒否する。</li>
     * <li>完了したら、結果を設定して {@code /result} へリダイレクトする。</li>
     * </ol>
     *
     * <p>
     * 引数の {@code result}（{@link BindingResult}）は、検証対象の引数の<b>直後</b>に置く必要がある。
     * 間に別の引数を挟むと、エラーが {@code result} に入らず例外になる。
     * </p>
     *
     * @param form  画面から送られた入力値。検証済み
     * @param result 検証結果（項目ごとのエラーと全体エラー）
     * @param attrs リダイレクト先へ値を引き継ぐための入れ物
     * @param model 画面へ値を渡すためのモデル（設定未入力のメッセージ用）
     * @return エラー・設定未入力の時は {@code home}、完了時は {@code redirect:/result}
     */
    @PostMapping("/execute")
    public String execute(
            @Valid @ModelAttribute("operationForm") OperationForm form,
            BindingResult result,
            RedirectAttributes attrs,
            Model model) {
        // 日付が両方入っている時だけ前後を比較する。
        // 未入力（null）は @NotNull が別途エラーにするので、ここでは二重にエラーにしない
        if (form.getDateFrom() != null && form.getDateTo() != null
                && form.getDateFrom().isAfter(form.getDateTo())) {
            // reject は特定の項目に紐づかない「全体エラー」。画面では errGlobal に表示される
            result.reject("dateRange", "終了日付は開始日以降を指定してください");
        }
        if (result.hasErrors()) {
            // リダイレクトしない。入力値（パスワードを除く）とエラーを画面に残して再表示する
            return "home";
        }

        // 設定が空のまま自動処理に進まないようにする。再表示なので model に積む（画面では messageArea に出る）
        AutomationSettings settings = settingsService.load();
        if (!settings.isComplete()) {
            model.addAttribute("message", "先に設定画面で設定してください");
            return "home";
        }

        // 二重実行の防止。実行中に別のリクエストが来たら拒否する
        if (!running.compareAndSet(false, true)) {
            result.reject("running", "実行中です。完了するまでお待ちください");
            return "home";
        }
        try {
            // 同期処理のため、完了までリクエストがブロックする（画面は runningMessage を表示）
            ProcessResult processResult = automationService.execute(form, settings);
            attrs.addFlashAttribute("result", processResult);
        } catch (LoginException e) {
            result.reject("loginFailed", e.getMessage());
            return "home";
        } finally {
            running.set(false);
        }

        // 結果はフラッシュ属性で /result へ引き継ぐ（リダイレクト先の 1 回の表示にだけ有効）
        return "redirect:/result";
    }

    /**
     * 実行結果画面を表示する。結果が無い（リロードされた等）場合は操作画面へ戻す。
     */
    @GetMapping("/result")
    public String getResult(Model model) {
        if (!model.containsAttribute("result")) {
            return "redirect:/";
        }
        return "executed";
    }

    /**
     * アプリを終了する。画面の「終了」ボタンから呼ばれる。
     *
     * <p>
     * その場で終了すると、応答が返る前にプロセスが止まり、画面側の通信が失敗する。
     * そのため、別スレッドで少し待ってから終了し、応答（空の 200）を先に返す。
     * 画面側は応答を受け取ったあと「終了しました」を表示する。
     * </p>
     *
     * <p>
     * 戻り値が {@code void} で {@code @ResponseBody} が付いているため、画面遷移は行わず、本文が空の応答になる。
     * </p>
     */
    @PostMapping("/exit")
    @ResponseBody
    public void exit() {
        new Thread(() -> {
            try {
                // 応答がブラウザへ届くのを待つ
                Thread.sleep(500);
            } catch (InterruptedException e) {
                // 割り込まれた事実を消さずに保持する
                Thread.currentThread().interrupt();
            }
            System.exit(0);
        }).start();
    }
}
