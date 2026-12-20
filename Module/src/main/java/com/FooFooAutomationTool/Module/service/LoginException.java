package com.FooFooAutomationTool.Module.service;

/**
 * ログインに失敗したことを表す例外。
 *
 * <p>
 * メッセージは画面の全体エラーにそのまま表示される。
 * <b>パスワードをメッセージに含めないこと。</b>
 * </p>
 */
public class LoginException extends RuntimeException {

    public LoginException(String message) {
        super(message);
    }

    public LoginException(String message, Throwable cause) {
        super(message, cause);
    }
}
