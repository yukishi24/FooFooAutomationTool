# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**FooFooAutomationTool** is a web automation tool that automates repetitive daily record submissions in a restaurant management web system. The client is a chain izakaya store manager who currently does a full year's worth of manual web form entries at year-end.

## Reference Documents

The `Reference/` directory contains requirements and design documents:

- `Reference/要求整理.md` — RFI document with customer requirements and the target automation flow (Mermaid sequence diagram included)
- `Reference/アジャイル設計書/00_ロードマップ.md` — Entry point: Scrum events/timeboxes (1-week fixed sprints) and how the docs map to Scrum artifacts
- `Reference/アジャイル設計書/01_プロダクトバックログ.md` — Product Goal, ordered PBIs, roles, Definition of Done (tests are part of DoD, not a separate sprint)
- `Reference/アジャイル設計書/02_アーキテクチャ設計書.md` — Tech stack, component diagram, project structure, jpackage build steps
- `Reference/アジャイル設計書/03_画面設計書.md` — Screen layouts and component definitions for all 3 screens
- `Reference/アジャイル設計書/04_クラス設計書.md` — Class responsibilities, field definitions, Gradle config
- `Reference/アジャイル設計書/05_処理フロー設計書.md` — Full sequence diagram, error handling policy, date input workaround
- `Reference/アジャイル設計書/06_テスト計画書.md` — JUnit test cases and Gradle test commands
- `Reference/アジャイル設計書/07_スプリント手順書.md` — Per-sprint Sprint Goal, selected PBIs, detailed tasks (steps, verification, risks) and Issue tickets
- `Reference/アジャイル設計書/08_環境構築手順書.md` — JDK21 setup, complete build.gradle with pinned versions, application.properties
- `Reference/アジャイル設計書/09_スプリントレビューテンプレート.md` — Sprint Review (inspect/adapt) + Retrospective (KPT) template to copy per sprint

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
   - 終業前記録製品管理 (post-work product) — completes with a 一括登録 (batch register) button click → confirm alert (no separate 登録 button)

The date field is a native `type="date"` input with a calendar popup. `sendKeys` is locale-dependent and popup DOM is fragile, so the design bypasses the popup by assigning the value directly via JavaScript (see Key Design Decisions).

## Current State

Gradle プロジェクトは **`Module/`** 配下（Spring Boot **4.2.0 固定・バージョン変更禁止**、Gradle 9.9.2、パッケージ `com.FooFooAutomationTool.Module`）。画面テンプレート（`home.html` / `settings.html` / `executed.html` と `static/css/common.css`）は作成済みで、Controller・Form・Service など Java 側は未実装。実装は `Reference/アジャイル設計書/07_スプリント手順書.md` のスプリント順に進める。

## Tech Stack & Commands

Java 21 / Spring Boot 4.2.0（Web + Thymeleaf + Validation）/ Selenium 4.27.0 + WebDriverManager 5.9.2 / Gradle 9.9.2（`gradlew` 使用）/ JUnit 5 + Mockito / jpackage。コマンドは `Module/` で実行する（Java 側が揃うまで一部は動かない）：

```bash
cd Module
./gradlew bootRun                 # 起動 → http://localhost:8080
./gradlew test                    # 全テスト
./gradlew test --tests "com.FooFooAutomationTool.Module.service.AutomationServiceTest.execute_singleDate_success"  # 単一テスト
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
- 4画面目（終業前製品管理）のみ「一括登録 → OK」で完了する（通常の「登録」ボタンは押さない。実機で確認済み）。
- 顧客端末の Chrome 必須（デフォルトブラウザが Chrome である前提）。
- **配布は Windows / Mac の両方**。コードは共通だが、jpackage は実行した OS 向けのバイナリしか作れないため、各 OS 上でビルドする（Windows: exe/msi、Mac: dmg/pkg）。GitHub Actions による CI ビルドは不要と判断済み。

## Workflow (Scrum Guide 2020)

- スプリントは **1週間固定**。計画（初日・2h）/ デイリー（15分）/ レビュー（最終日・1h、顧客フィードバック）/ レトロ（45分）。PO・SM・開発者は本人が兼任、顧客（店長）はステークホルダー。
- バックログは `01_プロダクトバックログ.md`、各スプリントの計画案は `07_スプリント手順書.md`。**スプリントへの割当は予測**で、レビューの結果で変わる。
- **完成の定義（DoD）**は `01_プロダクトバックログ.md` に定義。**JUnit テストは各スプリントで書く**（最終スプリントにまとめない）。未完了項目は自動で持ち越さずバックログに戻す。
- 設定画面（`/settings`）は利用者に触らせない方針のため、**どの画面からもリンクを張らない**（URL 直接入力のみ）。
- IDE は VSCode。各スプリントのタスクは GitHub Issue に起票（タイトル・ラベル `sprint-N` × `setup`/`feature`/`selenium`/`test`/`release` は `07_スプリント手順書.md` に定義）。レビュー/レトロは `09_…テンプレート.md` をコピーして `Sprint{N}_レビュー.md` に記録。

## Language

設計書・コメント・コミットは日本語で書かれている。ユーザーへの応答も日本語。
