package com.FooFooAutomationTool.Module;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

/**
 * {@link BrowserLauncher} が、設定 {@code foofoo.open-browser} で有効・無効を切り替えられることを確認するテスト。
 *
 * <p>
 * 実際にブラウザは開かない。{@link ApplicationContextRunner} は、指定したクラスだけを登録した
 * 小さな Spring の入れ物を作る。{@code ApplicationRunner} の実行（= ブラウザを開く処理）は
 * 通常の起動時にだけ行われるため、ここでは呼ばれない。
 * </p>
 */
class BrowserLauncherTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(BrowserLauncher.class);

    /**
     * 設定が無い場合は有効になる（既定は自動で開く）。
     */
    @Test
    void enabledByDefault() {
        runner.run(context -> assertThat(context).hasSingleBean(BrowserLauncher.class));
    }

    /**
     * {@code foofoo.open-browser=true} の場合は有効になる。
     */
    @Test
    void enabledWhenTrue() {
        runner.withPropertyValues("foofoo.open-browser=true")
                .run(context -> assertThat(context).hasSingleBean(BrowserLauncher.class));
    }

    /**
     * {@code foofoo.open-browser=false} の場合は、{@link BrowserLauncher} が登録されない。
     */
    @Test
    void disabledWhenFalse() {
        runner.withPropertyValues("foofoo.open-browser=false")
                .run(context -> assertThat(context).doesNotHaveBean(BrowserLauncher.class));
    }
}
