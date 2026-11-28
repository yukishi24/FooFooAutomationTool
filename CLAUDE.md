# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**FooFooAutomationTool** is a web automation tool that automates repetitive daily record submissions in a restaurant management web system. The client is a chain izakaya store manager who currently does a full year's worth of manual web form entries at year-end.

## Reference Documents

The `Reference/` directory contains requirements and design documents:

- `Reference/要求整理.md` — RFI document with customer requirements and the target automation flow (Mermaid sequence diagram included)
- `Reference/アジャイル設計書/00_ロードマップ.md` — Entry point: how to use all docs and run each sprint
- `Reference/アジャイル設計書/01_プロダクトバックログ.md` — User stories and sprint plan
- `Reference/アジャイル設計書/02_アーキテクチャ設計書.md` — Tech stack, component diagram, project structure, jpackage build steps
- `Reference/アジャイル設計書/03_画面設計書.md` — Screen layouts and component definitions for all 3 screens
- `Reference/アジャイル設計書/04_クラス設計書.md` — Class responsibilities, field definitions, Gradle config
- `Reference/アジャイル設計書/05_処理フロー設計書.md` — Full sequence diagram, error handling policy, date input workaround
- `Reference/アジャイル設計書/06_テスト計画書.md` — JUnit test cases and Gradle test commands
- `Reference/アジャイル設計書/07_スプリント手順書.md` — Sprint-by-sprint task breakdown with files to create and completion criteria
- `Reference/アジャイル設計書/08_環境構築手順書.md` — JDK21 setup, complete build.gradle with pinned versions, application.properties
- `Reference/アジャイル設計書/09_スプリントレビューテンプレート.md` — KPT retrospective template to copy per sprint

## Target Automation Flow

The automation must handle one date at a time, repeating this sequence across 4 screens:

1. **Login** → Home screen
2. For each of the 4 record screens, from Home:
   - Input date in the date field (`<input type="date">`; set via JavascriptExecutor, see Key Design Decisions)
   - Click the 臨時入力 (temporary input) button to activate navigation buttons
   - Navigate to the target screen
   - Click the register button → confirm the popup's OK button
   - Return to Home
3. The 4 screens in order:
   - 始業前記録衛生管理 (pre-work hygiene)
   - 始業前記録製品管理 (pre-work product)
   - 終業前記録衛生管理 (post-work hygiene)
   - 終業前記録製品管理 (post-work product) — also requires a 一括登録 (batch register) button click before the standard register flow

The date field is a native `type="date"` input with a calendar popup. `sendKeys` is locale-dependent and popup DOM is fragile, so the design bypasses the popup by assigning the value directly via JavaScript (see Key Design Decisions).

## Current State

リポジトリは現在**設計ドキュメントのみ**（`build.gradle` やソースコードは未作成）。実装は `Reference/アジャイル設計書/07_スプリント手順書.md` のスプリント順に進める。初期の `build.gradle` / `settings.gradle` / `application.properties` は `08_環境構築手順書.md` にコピペ用の確定版がある（Spring Boot 3.3.6、selenium-java 4.27.0、webdrivermanager 5.9.2）。

## Tech Stack & Commands

Java 21 / Spring Boot 3.x（Web + Thymeleaf + Validation）/ Selenium WebDriver 4.x + WebDriverManager / Gradle 8.x（`gradlew` 使用）/ JUnit 5 + Mockito / jpackage。以下は設計書に基づくコマンド（コード作成後に有効）：

```bash
./gradlew bootRun                 # 起動 → http://localhost:8080
./gradlew test                    # 全テスト
./gradlew test --tests "com.example.foofoo.service.AutomationServiceTest.execute_singleDate_success"  # 単一テスト
./gradlew bootJar                 # 実行可能JAR → jpackage で exe 化（手順は 02_アーキテクチャ設計書.md）
```

## Architecture (big picture)

ローカルで動く Spring Boot アプリ。起動時に `ApplicationRunner` が `Desktop.browse` で `localhost:8080` を開き、Thymeleaf の操作画面（ユーザ名/パスワード/日付From-To）から実行する。

- `controller` → `service`（`AutomationService` がオーケストレーション、`SettingsService` が設定の読み書き）→ `pages`（Selenium の Page Object: `LoginPage`, `HomePage`, `BeforeHygienePage` など画面ごと）
- `AutomationService.execute` は1回のログイン後、`dateFrom〜dateTo` の各日付で `processOneDate`（4画面を順に処理）を実行し、`ProcessResult`（日付ごとの成否）を返す。
- 設定は `~/.foofoo/settings.json`（URL と各ボタン/入力欄のコンポーネントIDのみ）。初回起動時にデフォルトで自動生成。ID は設定化されており、Page Object はハードコードせず `AutomationSettings` から取得する。
- **パスワードは設定ファイルに保存しない**（操作画面の揮発性入力のみ）。

## Key Design Decisions

- **日付入力**: カレンダーポップアップは操作せず、`JavascriptExecutor` で `<input type="date">` の `value` に `YYYY-MM-DD` を直接代入し、`change` イベントを dispatch する（`sendKeys` はロケール依存で不安定なため）。
- **エラー方針**: ログイン失敗は即中断（全日付エラー）。特定日付の失敗は記録して次の日付へ継続。ポップアップ等の待機は `WebDriverWait` のタイムアウトで検知。
- 4画面目（終業前製品管理）のみ「一括登録 → OK」の後に通常の「登録 → OK」を行う。
- 顧客端末の Chrome 必須（デフォルトブラウザが Chrome である前提）。
- **配布は Windows / Mac の両方**。コードは共通だが、jpackage は実行した OS 向けのバイナリしか作れないため、各 OS 上でビルドする（Windows: exe/msi、Mac: dmg/pkg）。GitHub Actions による CI ビルドは不要と判断済み。

## Workflow

- IDE は VSCode（拡張: Extension Pack for Java / Spring Boot Extension Pack / Gradle for Java）。
- 各スプリントのタスクは GitHub Issue に起票する。チケットのタイトル・ラベル（`sprint-N` × `setup`/`feature`/`selenium`/`test`/`release`）は `07_スプリント手順書.md` に定義済み。スプリント終了時は `09_スプリントレビューテンプレート.md` をコピーして記録する。

## Language

設計書・コメント・コミットは日本語で書かれている。ユーザーへの応答も日本語。
