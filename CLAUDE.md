# NOTI — AI-Powered Notification Prioritization & Decision Assistant

An Android app that intercepts incoming notifications, uses an LLM to extract
actionable tasks and predict urgency, scores priority, and surfaces a unified
inbox + to-do list + decision dashboard. Optionally announces high-priority
items via text-to-speech.

> **Project status: greenfield.** The directory layout below is the *target*
> structure. When scaffolding, create packages as described here rather than
> inventing your own. Once code exists, keep this file in sync with reality.

## Why this exists

Users get hundreds of notifications a day across email, chat, banking, calendar,
and social apps. Phones show them in chronological order with no sense of
importance, causing overload and missed deadlines. NOTI turns notifications into
*decisions*: it understands context, extracts tasks + deadlines, and ranks what
actually matters.

## Tech stack

- **Language:** Kotlin (2.x)
- **UI:** Jetpack Compose (Material 3)
- **Architecture:** MVVM + lightweight Clean layering (data / domain / ui)
- **Async:** Coroutines + Flow (use `StateFlow` for UI state, not `LiveData`)
- **Local storage:** Room (two databases of concern: notifications + tasks)
- **Background work:** WorkManager
- **Notification capture:** `NotificationListenerService`
- **LLM:** remote API (OpenAI / Gemini) via Retrofit + OkHttp + kotlinx.serialization
- **DI:** Hilt
- **TTS:** Android `TextToSpeech` (announcement feature)
- **minSdk 26, targetSdk/compileSdk:** latest stable — see `gradle/libs.versions.toml`

`gradle/libs.versions.toml` is the **single source of truth for all versions.**
Do not hardcode dependency versions in module `build.gradle.kts` files.

## Commands

```bash
./gradlew assembleDebug          # build debug APK
./gradlew installDebug           # build + install on connected device/emulator
./gradlew test                   # unit tests (JVM)
./gradlew connectedAndroidTest   # instrumented tests (needs device/emulator)
./gradlew lint                   # Android lint
./gradlew ktlintCheck            # style check (if ktlint configured)
./gradlew ktlintFormat           # auto-fix style
./gradlew clean                  # clear build cache
```

Prefer `installDebug` over `assembleDebug` when verifying a change end-to-end.
After any change, build must pass before declaring a task done.

## Target directory structure

```
app/src/main/java/com/noti/app/
├── NotiApplication.kt           # @HiltAndroidApp entry point
├── data/
│   ├── local/                   # Room: entities, DAOs, NotiDatabase
│   ├── remote/                  # LLM API: Retrofit service, DTOs, client
│   └── repository/              # Repository implementations
├── domain/
│   ├── model/                   # Pure Kotlin models (Notification, Task, Priority)
│   ├── repository/              # Repository interfaces
│   └── usecase/                 # ExtractTasks, ScorePriority, RecommendAction, ...
├── service/
│   ├── NotiListenerService.kt   # NotificationListenerService impl
│   └── announcement/            # TextToSpeech announcer
├── worker/                      # WorkManager workers (e.g. LLM batch processing)
├── ui/
│   ├── inbox/                   # Unified notification inbox screen + ViewModel
│   ├── tasks/                   # To-do list (editable extracted tasks) + ViewModel
│   ├── dashboard/               # Decision support dashboard + ViewModel
│   ├── settings/                # Permissions, API key, preferences
│   ├── components/              # Shared composables
│   └── theme/                   # Color, Type, Theme
└── di/                          # Hilt modules
```

## Architecture & data flow

Follow this flow when wiring features — it mirrors the system design:

1. **Capture** — `NotiListenerService` receives `StatusBarNotification`s, maps them
   to domain `Notification`, persists via the notification repository (Room).
2. **Extract** — a WorkManager worker (or use case) sends notification text to the
   LLM through `data/remote/`, which returns structured tasks + urgency.
3. **Score** — `ScorePriorityUseCase` combines LLM urgency, deadlines, and user
   behavior into a priority value; stored on the task.
4. **Present** — three Compose screens read from repositories via `StateFlow`:
   - **Inbox** (`ui/inbox`): unified list, pinned, read/unread, search, priority sort.
   - **Tasks** (`ui/tasks`): editable extracted tasks → to-do list.
   - **Dashboard** (`ui/dashboard`): decision support / recommendations.
5. **Announce** (optional) — high-priority items routed to the TTS announcer.

Rules: UI never touches Room or Retrofit directly — always go through a
repository. ViewModels expose `StateFlow`, never mutable state, to composables.

## LLM API conventions

Document the *usage pattern*, not the model's API (Claude can read those docs).

- Wrap every LLM/network call in `try/catch`; never let it crash the listener.
- Retry transient failures (429, 5xx) with exponential backoff.
- LLM calls run **off the main thread**, inside a coroutine on `Dispatchers.IO`,
  ideally from a WorkManager worker — never block `onNotificationPosted`.
- Parse responses into typed DTOs with kotlinx.serialization; prompt the model to
  return strict JSON and parse defensively (handle malformed output).
- Notification content is sensitive: send the minimum text needed, and gate any
  cloud LLM call behind an explicit user opt-in in Settings.

## Android-specific gotchas

- `NotificationListenerService` requires the user to grant **Notification access**
  in system Settings — it is NOT a runtime permission dialog. The app must guide
  the user to `Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS`.
- Declare the service in the manifest with the
  `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE` permission and the
  `android.service.notification.NotificationListenerService` intent filter.
- Listener callbacks fire on a system-managed thread; keep them fast and hand off
  heavy work to coroutines/WorkManager.
- `TextToSpeech` must be initialized before use and shut down (`tts.shutdown()`)
  when its lifecycle owner is destroyed.

## Conventions

- Naming: ViewModels `XxxViewModel`, UI state `XxxUiState`, Compose screens
  `XxxScreen`, use cases `VerbNounUseCase`.
- One screen package = screen composable + its ViewModel + its UI state.
- Don't write style rules a formatter enforces — run `ktlintFormat` instead.
- Plan before executing any change that touches 3+ files; state the approach first.

## Critical rules / off-limits

- **Never commit the LLM API key.** Keep it out of source — use
  `local.properties` / `BuildConfig` or encrypted storage, and `.gitignore` it.
- Never log full notification contents or task text to release builds.
- Don't edit `gradle/` wrapper files or generated build output by hand.
- Don't change `minSdk`/`targetSdk` or add dependencies without flagging it first.