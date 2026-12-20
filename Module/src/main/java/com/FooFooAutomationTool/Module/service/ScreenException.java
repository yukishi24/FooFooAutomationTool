package com.FooFooAutomationTool.Module.service;

/**
 * ログイン後の画面操作（日付入力・遷移・登録など）に失敗したことを表す例外。
 *
 * <p>
 * メッセージは結果画面のエラー詳細にそのまま表示されるため、利用者が原因を判断できる文面にする。
 * </p>
 */
public class ScreenException extends RuntimeException {

    public ScreenException(String message) {
        super(message);
    }

    public ScreenException(String message, Throwable cause) {
        super(message, cause);
    }
}
