package com.FooFooAutomationTool.Module;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * アプリケーション全体が起動できること（Spring の設定に矛盾がないこと）を確認するテスト。
 *
 * <p>
 * テスト中に、実際にブラウザが開かないよう {@code foofoo.open-browser=false} を指定している。
 * </p>
 */
@SpringBootTest(properties = "foofoo.open-browser=false")
class ModuleApplicationTests {

	/**
	 * アプリケーションの設定が読み込め、起動できる。
	 */
	@Test
	void contextLoads() {
	}

}
