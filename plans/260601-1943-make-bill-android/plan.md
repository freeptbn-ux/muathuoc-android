# Plan: Make-Bill - Professional Drug Bill & Excel Generator for Android
Created: 2026-06-01 19:43
Status: 🟡 In Progress
Current Phase: Phase 05: Document Save/Load & SAF Integration

## 1. Overview
The **Make-Bill Android** application is a premium mobile app migrating the exact functionality of the original desktop Wails app. It allows users to automate the creation of drug billing lists and export them as professionally styled enterprise-grade Excel spreadsheets.
- **Input:** URLs of online pharmaceutical websites (such as Central Pharmacy) or offline local HTML copies, along with a specified quantity.
- **Processing:** Downloads HTML using a custom User-Agent via OkHttp, parses drug details (Name, Packaging Specification, and Brand) using Jsoup + Regex with fallback heuristic strategies, manages a reactive in-memory state of the billing list, and auto-indexes item sequence numbers (STT).
- **Output:** Professional, styled Excel (.xlsx) file matching the exact corporate typography (Inter), HSL slate-gray (#E2E8F0) headers, precise text alignments, and auto-fit column widths with Vietnamese UTF-8 optimization, exported via the Android Storage Access Framework (SAF).

## 2. Architecture & Tech Stack Mapping

| Desktop Feature (Go + Wails) | Android Equivalent (Kotlin + Compose) | Rationale |
| :--- | :--- | :--- |
| **Wails Core / Desktop** | Native Android App (Kotlin / Gradle Kotlin DSL) | Direct hardware support, native performance. |
| **UI Layer (HTML/CSS/TS)** | **Jetpack Compose + Material 3** | High-performance declarative UI, modern design patterns, custom canvas, and graphics modifiers for frosted glass/neon effects. |
| **Go Parser (goquery + Regex)** | **Jsoup + Kotlin Regex** | Jsoup is the industry standard JVM HTML parser with CSS selectors. Matches the goquery DOM selector logic perfectly. |
| **Go Excelize (excelize/v2)** | **Apache POI (XSSF)** | Standard Java office integration framework, allows full cell styling, fonts, alignments, and widths. |
| **Bidirectional Binding** | **StateFlow / ViewModel** | Modern Android Architecture (MVI/MVVM) using Flow to maintain reactive list UI state. |
| **Native Save/Open Dialogs** | **Storage Access Framework (SAF)** | Employs system Document Intents (`ACTION_CREATE_DOCUMENT` and `ACTION_OPEN_DOCUMENT`) for native file saving/loading. |
| **State Persistence** | **Room Database (SQLite)** | Robust persistence, allowing persistent tables and quick SQLite re-indexing. |

---

## 3. Progress Tracker

| Phase | Phase File | Status | Progress | Description |
| :--- | :--- | :--- | :--- | :--- |
| **01** | [phase-01-setup.md](./phase-01-setup.md) | ✅ Completed | 100% | Configure Gradle Kotlin DSL, folder structure, core dependencies, and git settings. |
| **02** | [phase-02-core-logic.md](./phase-02-core-logic.md) | ✅ Completed | 100% | Implement Jsoup HTML Parser (Regex fallback) & Apache POI Excel Export/Import. |
| **03** | [phase-03-state-viewmodel.md](./phase-03-state-viewmodel.md) | ✅ Completed | 100% | Implement Room database entities, Repository, ViewModels, and Reactive Re-indexing logic. |
| **04** | [phase-04-compose-ui.md](./phase-04-compose-ui.md) | ✅ Completed | 100% | Design the Frosted Glass Dashboard, Live Reactive Table, and Manual Entry forms. |
| **05** | [phase-05-saf-integration.md](./phase-05-saf-integration.md) | ⬜ Pending | 0% | Integrate Storage Access Framework (SAF) for document loading/saving and HTTP downloads. |
| **06** | [phase-06-testing.md](./phase-06-testing.md) | ⬜ Pending | 0% | Perform E2E Instrumented UI tests, integration tests, and production build checks. |

---

## 4. Quick Commands
- Start Phase 1: `/code phase-01`
- Check progress: `/next`
- Save context: `/save-brain`
