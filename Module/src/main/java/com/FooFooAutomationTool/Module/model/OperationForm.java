package com.FooFooAutomationTool.Module.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 操作画面（{@code home.html}）の入力値を受け取るフォーム。
 *
 * <p>
 * 画面の入力欄と 1 対 1 に対応する。各フィールド名は、画面の {@code th:field="*{...}"} と
 * 同じ名前でなければならない。
 * </p>
 *
 * <p>
 * getter と setter は Lombok（{@code @Getter} / {@code @Setter}）が自動生成する。
 * </p>
 *
 * <p>
 * <b>{@code @Data} を使わない理由:</b> {@code @Data} は {@code toString()} も生成し、
 * そこへ {@code password} が含まれる。ログに出力するとパスワードが平文で残るため、
 * 必要な getter と setter だけを生成している。
 * </p>
 *
 * <p>
 * 開始日と終了日の前後関係のチェックは、このクラスではなく
 * {@link com.FooFooAutomationTool.Module.controller.OperationController#execute} で行う。
 * </p>
 */
@Setter
@Getter
public class OperationForm {

    /**
     * 自動化対象システムのログインに使うユーザー名。必須（空白のみも不可）。
     */
    @NotBlank(message = "ユーザー名を入力してください。")
    private String username;

    /**
     * 自動化対象システムのログインに使うパスワード。必須（空白のみも不可）。
     *
     * <p>
     * 設定ファイルには保存しない。画面で入力した値を、実行中だけ使う。
     * ログや画面に出さないこと。
     * </p>
     */
    @NotBlank(message = "パスワードを入力してください。")
    private String password;

    /**
     * 処理する日付範囲の開始日。必須。
     *
     * <p>
     * 画面の {@code type="date"} は {@code YYYY-MM-DD} 形式で送ってくる。
     * {@code @DateTimeFormat(iso = DATE)} を付けることで、その文字列を {@link LocalDate} に変換できる。
     * 付けないと型の変換に失敗する。
     * </p>
     *
     * <p>
     * 日付は文字列ではないので {@code @NotBlank} は使えない。{@code @NotNull} で未入力を検出する
     * （空文字は {@code null} に変換される）。
     * </p>
     */
    @NotNull(message = "開始日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFrom;

    /**
     * 処理する日付範囲の終了日。必須。開始日以降であること。
     *
     * <p>
     * 検証の考え方は {@link #dateFrom} と同じ。開始日との前後関係は Controller で確認する。
     * </p>
     */
    @NotNull(message = "終了日を入力してください。")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateTo;
}
