# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**FooFooAutomationTool** is a web automation tool that automates repetitive daily record submissions in a restaurant management web system. The client is a chain izakaya store manager who currently does a full year's worth of manual web form entries at year-end.

## Reference Documents

The `Reference/` directory contains requirements and design documents:

- `Reference/要求整理.md` — RFI document with customer requirements and the target automation flow (Mermaid sequence diagram included)
- `Reference/アジャイル設計書/01_プロダクトバックログ.md` — User stories and sprint plan
- `Reference/アジャイル設計書/02_アーキテクチャ設計書.md` — Tech stack, component diagram, project structure, jpackage build steps
- `Reference/アジャイル設計書/03_画面設計書.md` — Screen layouts and component definitions for all 3 screens
- `Reference/アジャイル設計書/04_クラス設計書.md` — Class responsibilities, field definitions, Gradle config
- `Reference/アジャイル設計書/05_処理フロー設計書.md` — Full sequence diagram, error handling policy, date input workaround
- `Reference/アジャイル設計書/06_テスト計画書.md` — JUnit test cases and Gradle test commands

## Target Automation Flow

The automation must handle one date at a time, repeating this sequence across 4 screens:

1. **Login** → Home screen
2. For each of the 4 record screens, from Home:
   - Input date in the date field (via calendar popup)
   - Click the 臨時入力 (temporary input) button to activate navigation buttons
   - Navigate to the target screen
   - Click the register button → confirm the popup's OK button
   - Return to Home
3. The 4 screens in order:
   - 始業前記録衛生管理 (pre-work hygiene)
   - 始業前記録製品管理 (pre-work product)
   - 終業前記録衛生管理 (post-work hygiene)
   - 終業前記録製品管理 (post-work product) — also requires a 一括登録 (batch register) button click before the standard register flow

The date input uses a calendar popup (not direct text input), so automation must interact with the popup widget.
