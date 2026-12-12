package com.FooFooAutomationTool.Module.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.FooFooAutomationTool.Module.model.SettingsForm;
import com.FooFooAutomationTool.Module.service.SettingsService;

import jakarta.validation.Valid;

/**
 * 設定画面（{@code settings.html}）のリクエストを処理する Controller。
 *
 * <p>
 * システムの URL と各ボタン・入力欄の ID を保存する。この画面は利用者に触らせない方針のため、
 * <b>どの画面からもリンクを張らない</b>（URL を直接入力して開く）。
 * </p>
 *
 * <table border="1">
 * <caption>エンドポイント一覧</caption>
 * <tr><th>メソッド</th><th>URL</th><th>処理</th><th>返す画面</th></tr>
 * <tr><td>GET</td><td>{@code /settings}</td><td>保存済みの設定をフォームに入れて表示する</td><td>{@code settings}</td></tr>
 * <tr><td>POST</td><td>{@code /settings}</td><td>検証して保存する</td>
 * <td>エラー時は {@code settings}、成功時は {@code /} へリダイレクト</td></tr>
 * </table>
 */
@Controller
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    /**
     * 設定画面を表示する。保存済みの値（未設定なら空）がフォームに入る。
     *
     * @param model 画面へ値を渡すためのモデル
     * @return ビュー名 {@code settings}
     */
    @GetMapping("/settings")
    public String getSettings(Model model) {
        // 属性名は settings.html の th:object と同じ
        model.addAttribute("settingsForm", SettingsForm.from(settingsService.load()));
        return "settings";
    }

    /**
     * 入力を検証して保存する。
     *
     * <p>
     * エラーがあれば、リダイレクトせずに {@code settings} を返す（入力値とエラーを画面に残すため）。
     * 成功時は通知メッセージを付けて操作画面へリダイレクトする。
     * {@link BindingResult} は検証対象の引数の<b>直後</b>に置く必要がある。
     * </p>
     *
     * @param form   画面から送られた入力値。検証済み
     * @param result 検証結果
     * @param attrs  リダイレクト先へ値を引き継ぐための入れ物
     * @return エラー時は {@code settings}、成功時は {@code redirect:/}
     */
    @PostMapping("/settings")
    public String saveSettings(
            @Valid @ModelAttribute("settingsForm") SettingsForm form,
            BindingResult result,
            RedirectAttributes attrs) {
        if (result.hasErrors()) {
            return "settings";
        }
        settingsService.save(form.toSettings());
        attrs.addFlashAttribute("message", "設定を保存しました");
        return "redirect:/";
    }
}
