package com.FooFooAutomationTool.Module;

import java.awt.Desktop;
import java.net.URI;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * アプリの起動が完了したあと、既定のブラウザで操作画面を自動的に開く。
 *
 * <p>
 * 利用者はバイナリをダブルクリックするだけで操作画面にたどり着ける。URL を手で入力する必要はない。
 * {@link ApplicationRunner} は、Spring Boot の起動（Web サーバーの待ち受け開始）が終わった直後に呼ばれる。
 * </p>
 *
 * <p>
 * <b>動作の順序:</b>
 * </p>
 * <ol>
 * <li>操作画面の URL をログに出力する（ブラウザが開かない環境でも、URL を確認できるようにするため）。</li>
 * <li>{@link Desktop#browse(URI)} でブラウザを開く。</li>
 * <li>{@link Desktop} が使えない環境（画面を持たない環境など）では、OS ごとのコマンドで開く。</li>
 * <li>それも失敗したら、手動で開くよう警告を出す。<b>起動自体は失敗させない。</b></li>
 * </ol>
 *
 * <p>
 * <b>無効にする方法:</b> {@code foofoo.open-browser=false}（{@code application.properties}）。
 * 開発中に、画面を持たない環境（WSL など）で実行する時や、テスト中に使う。
 * </p>
 *
 * <p>
 * <b>前提:</b> {@link Desktop} を使うには、{@code java.awt.headless=false} が必要。
 * Spring Boot は既定で {@code true} にするため、{@link ModuleApplication#main} で
 * 起動前に {@code false} へ上書きしている。
 * </p>
 */
@Component
@ConditionalOnProperty(name = "foofoo.open-browser", havingValue = "true", matchIfMissing = true)
public class BrowserLauncher implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BrowserLauncher.class);

    /** 開く操作画面の URL（例: {@code http://localhost:8080/}）。 */
    private final String url;

    /**
     * 操作画面の URL を組み立てる。
     *
     * <p>
     * ポート番号は {@code server.port} から取得する。設定が無い場合は 8080 とする。
     * 設定を変えても、ここは自動的に追従する。
     * </p>
     *
     * @param port Web サーバーのポート番号
     */
    public BrowserLauncher(@Value("${server.port:8080}") int port) {
        this.url = "http://localhost:" + port + "/";
    }

    /**
     * 操作画面をブラウザで開く。開けなくても例外は投げず、警告を出して終了する。
     *
     * @param args 起動引数（使用しない）
     */
    @Override
    public void run(ApplicationArguments args) {
        // ブラウザが開かない場合に備え、まず URL をログに残す
        log.info("操作画面: {}", url);

        if (openWithDesktop() || openWithOsCommand()) {
            return;
        }
        log.warn("ブラウザを自動で開けませんでした。次の URL を手動で開いてください: {}", url);
    }

    /**
     * {@link Desktop} を使ってブラウザを開く。
     *
     * @return 開けたら {@code true}。使えない環境、または失敗したら {@code false}
     */
    private boolean openWithDesktop() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
                return true;
            }
        } catch (Exception e) {
            // 画面を持たない環境では例外になることがある。次の手段に進むため握りつぶす
            log.debug("Desktop でブラウザを開けませんでした: {}", e.toString());
        }
        return false;
    }

    /**
     * OS 標準のコマンドでブラウザを開く（{@link Desktop} が使えない場合の予備）。
     *
     * @return コマンドを起動できたら {@code true}。対応する OS でない、または失敗したら {@code false}
     */
    private boolean openWithOsCommand() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String[] command;
        if (os.contains("win")) {
            command = new String[] { "rundll32", "url.dll,FileProtocolHandler", url };
        } else if (os.contains("mac")) {
            command = new String[] { "open", url };
        } else {
            command = new String[] { "xdg-open", url };
        }
        try {
            new ProcessBuilder(command).start();
            return true;
        } catch (Exception e) {
            log.debug("OS コマンドでブラウザを開けませんでした: {}", e.toString());
            return false;
        }
    }
}
