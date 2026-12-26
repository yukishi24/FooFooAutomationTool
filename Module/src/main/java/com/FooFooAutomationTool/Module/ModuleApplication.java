package com.FooFooAutomationTool.Module;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * アプリケーションのエントリーポイント。
 */
@SpringBootApplication
public class ModuleApplication {

	/**
	 * アプリを起動する。
	 *
	 * <p>
	 * Spring Boot は既定で {@code java.awt.headless=true}（画面を持たない動作）にする。
	 * このままだと {@link java.awt.Desktop} が使えず、起動後にブラウザを自動で開けない。
	 * そのため、{@link SpringApplication#run} より<b>前</b>に {@code false} へ上書きする。
	 * 利用者が明示的に指定した値（{@code -Djava.awt.headless=...}）がある場合は、それを優先する。
	 * </p>
	 *
	 * @param args 起動引数
	 */
	public static void main(String[] args) {
		System.setProperty("java.awt.headless", System.getProperty("java.awt.headless", "false"));
		SpringApplication.run(ModuleApplication.class, args);
	}

}
