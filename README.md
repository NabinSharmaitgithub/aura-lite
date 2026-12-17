# AURA Lite — an on-device Android agent

AURA Lite reads your Android screen through an Accessibility Service, plans multi-step tasks with
your own LLM provider, executes them with a bounded step budget, and exposes the same device tools
to external MCP clients over a paired local link — as one auditable tool contract with no network
relay in between.

**No accounts. No cloud. No tracking.** AURA Lite is fully functional offline. Firebase sync,
Backblaze B2 file storage, and Tavily web search are strictly opt-in. Your LLM key lives in
EncryptedSharedPreferences on-device and never leaves except to the provider endpoint you chose.

![Build](https://img.shields.io/github/actions/workflow/status/NabinSharmaitgithub/aura-lite/android.yml?branch=main&label=build)
![Release](https://img.shields.io/github/v/release/NabinSharmaitgithub/aura-lite?label=releases&format=date)
![License](https://img.shields.io/badge/license-AGPL--3.0-red)
![minSdk](https://img.shields.io/badge/minSdk-26-blue)
![Tools](https://img.shields.io/badge/MCP%20tools-50-blueviolet)

## Quick start

```sh
git clone https://github.com/NabinSharmaitgithub/aura-lite.git
cd aura-lite
gradle :app:assembleDebug
```

Install `app/build/outputs/apk/debug/app-debug.apk`, or download the
[latest signed release](https://github.com/NabinSharmaitgithub/aura-lite/releases/latest).
First launch walks you through the required permissions (accessibility, microphone, notifications)
and provider setup. Voice models (sherpa-onnx KWS, Moonshine STT, Silero VAD) are not bundled;
see [Voice models](#voice-models) below. The wake word reports itself as unavailable until the
model is present — the rest of the app works immediately.

## Highlights

| | |
|---|---|
| 👁️ **Sees the screen** | Accessibility tree with indexed elements + ML Kit OCR. The agent never guesses coordinates — it taps by index. |
| ✅ **Acts, then verifies** | Plan → act → verify loop with a bounded step budget and on-screen confirmation for destructive actions. |
| 🤖 **50 device tools** | One catalog (`ToolCatalog.kt`) backs both the in-app agent and local MCP clients: launch apps, tap, type, fill forms, drive the in-app browser, manage notifications, reminders, contacts and files. |
| 🎙️ **Voice** | Offline wake word engine (sherpa-onnx), push-to-talk via assistant gesture or volume keys, transcription with bundled Moonshine when present, otherwise the system recognizer. |
| 🧠 **Long-term memory** | Encrypted per-app learnings, user skills registry, and a 20-task eval suite that ships in the app. |
| 🔐 **Private and offline-first** | Firebase is opt-in. The agent's only network traffic goes to your chosen LLM endpoint (and optionally Tavily) unless you turn sync on. |
| 🔌 **MCP for everyone** | The same 50-tool surface is served over LAN HTTPS/JSON-RPC with PIN pairing and a bearer token; trusted-device revocation included. |
| 📦 **Signed, reproducible releases** | CI signs every release, verifies with `apksigner`, publishes APK + certificate fingerprints + SHA-256 checksums. |

## Why not cloud-first

Cloud agents need your screen, your key, and constant connectivity. AURA Lite keeps all three on
the device by default. Cloud sync (facts, reminders, skills) ships but is off until you link a
Firebase account in `Settings → Firebase`. Backblaze B2 backup is likewise opt-in and stores under
`users/` with a scoped application key.

> **Build status:** CI passes on every push. Tagged releases (or a manual GA run with
> `workflow_dispatch input release=true`) publish a production-signed APK plus certificate
> fingerprints and checksums. No local toolchain is required to verify the build — the workflow
> is the gate.

---

## Specification documents

| # | File | Contents |
|---|---|---|
| 1 | [`01-PRD.md`](01-PRD.md) | Product definition, functional requirements, acceptance criteria, non-goals |
| 2 | [`02-TRD.md`](02-TRD.md) | Architecture, modules, dependency list, build config, agent runtime, tool surface, memory budgets |
| 3 | [`03-APP-FLOW.md`](03-APP-FLOW.md) | Every screen, route, state machine and navigation diagram |
| 4 | [`04-DESIGN-UI-UX-BRIEF.md`](04-DESIGN-UI-UX-BRIEF.md) | MONO design tokens: colour, type scale, spacing, components, layouts |
| 5 | [`05-BACKEND-SCHEMA.md`](05-BACKEND-SCHEMA.md) | Room schema, preference keys, session log format, MCP API, provider registry |
| 6 | [`06-IMPLEMENTATION-PLAN.md`](06-IMPLEMENTATION-PLAN.md) | Phase order, effort estimates, acceptance tests, do-not-repeat defect list |

The README is the map of the implementation; those six files remain the authority on behaviour.

---

## Quick facts

| Item | Value |
|---|---|
| Language / UI | Kotlin 2.1.20, Jetpack Compose (BOM 2025.04.01), Material 3 |
| Package / applicationId | `com.aura.aura_ui` / `com.aura.aura_ui.feature` (debug suffix `.debug`) |
| Modules | `:app` (Android application), `:mcp-server` (Android library) |
| SDKs | minSdk 26, compileSdk 36, targetSdk 36, JDK 17 |
| Build | AGP 8.10.1, Gradle 8.11.1, KSP, Hilt 2.56.1 |
| Source size | 81 Kotlin files, ~15,000 lines |
| Device tools | 50 tool definitions in one catalog (spec text says 45; the catalog covers every name listed there plus `run_steps`, browser helpers and the Backblaze B2 tools) |
| LLM providers | 14 built-in endpoints + custom OpenAI-compatible endpoint |
| Design | Liquid Glass over the MONO identity: frosted translucent surfaces on an aurora backdrop (pearl light / charcoal dark), black ink, blood-red live/alarm semantics, floating glass capsule navigation — see `design/liquid-glass/` |
| Storage | Room v1, DataStore preferences, EncryptedSharedPreferences, JSONL sessions, JSON learnings (+ opt-in Backblaze B2 file storage, see `backblaze/README.md`) |
| Release ABIs | `arm64-v8a`, `armeabi-v7a` |

---

## Repository map

```text
.
├── 01-PRD.md … 06-IMPLEMENTATION-PLAN.md   authoritative specs
├── README.md                               this file
├── build.gradle.kts                        root plugins
├── settings.gradle.kts                     repositories + :app, :mcp-server
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml                  version catalog (single source of dependency truth)
│   └── wrapper/gradle-wrapper.properties   Gradle 8.11.1 (no wrapper jar is committed)
├── app/
│   ├── build.gradle.kts                    application config, signing, sherpa AAR fetch
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/                         skills, eval tasks, onboarding copy, deeplinks, judge prompt
│       ├── java/com/aura/aura_ui/
│       └── res/                            Liquid Glass / MONO resources, icons, XML configs
├── mcp-server/
│   ├── build.gradle.kts
│   ├── consumer-rules.pro
│   └── src/main/kotlin/com/aura/mcp/
├── benchmark/                               AndroidWorld-compatible benchmark notes and protocol
├── docs/                                     launch, docs and decisions
├── website/                                  static site (this file's project page; no build step)
├── tools/                                    reference MCP client (tools/mcp_session.py)
├── firebase/                               OPTIONAL opt-in backend: rules, indexes, functions, README
│   ├── firestore.rules                     owner-only rules, snapshot validation, default deny
│   ├── firebase.json, .firebaserc, firestore.indexes.json
│   ├── functions/                           optional authenticated Cloud Function (Blaze)
│   └── README.md                           deploy + verify checklist
├── backblaze/                              OPTIONAL opt-in file storage (Backblaze B2), replaces Firebase Storage
│   └── README.md                           bucket, app key, layout, verify checklist
└── .github/workflows/android.yml           CI: secret scan, debug + release, artifacts, releases
```

### `:app` packages

| Package | Responsibility |
|---|---|
| `accessibility/` | Accessibility Service, UI tree extraction, gesture injection, screen capture, system controls |
| `agent/` | Plan → act → verify → answer loop, prompt builder, destructive-goal guard, approval gate, reminders, web search |
| `agent/llm/` | Provider catalog, key store, model catalog, streaming HTTP client |
| `automation/` | App/contact resolvers, calendar/alarm/media/notification data tools |
| `bridge/` | `AuraDeviceBridge` — implements the MCP `DeviceBridge` against Android APIs |
| `browser/` | Dedicated WebView `BrowserActivity` + JS-backed controller |
| `data/` | Room (`db/`), DataStore settings, secure keys, session JSONL, learnings, skills, eval catalog, restricted apps |
| `firebase/` | Optional opt-in Firebase: Auth (email/Google), Firestore sync, FCM, Remote Config, Crashlytics, Analytics wrappers |
| `b2/` | Optional opt-in Backblaze B2: hand-rolled AWS SigV4 signer + S3 client/service; screenshots backup, session exports, agent tools |
| `di/` | Hilt module wiring singletons and the in-process MCP client |
| `ime/` | Optional AURA keyboard (voice dictation surface) |
| `notifications/` | Notification listener, channels, approval action receiver |
| `overlay/` | Assistant bubble and optional visual-feedback overlay |
| `perception/` | ONNX icon detector + ML Kit OCR, lazily loaded and released per run |
| `presentation/` | Shared `AuraViewModel`, navigation shell, routes, all Compose screens, onboarding |
| `receivers/` | Boot rescheduling for reminders and workers |
| `services/` | Assistant foreground service, wake-word listening service |
| `ui/` | Liquid Glass + MONO theme tokens (`Glass.kt`, `Mono.kt`), typography, shared components |
| `voice/` | Wake word, Silero VAD, STT/TTS engine |
| `worker/` | Retention pruning worker |
| root | `AuraApplication`, `MainActivity` (consent launcher, deep links) |

### `:mcp-server` packages

| Package | Responsibility |
|---|---|
| `bridge/` | `DeviceBridge`, `ToolResult`, `ToolDefinition`, `ToolDomain` — the only Android dependency boundary |
| `tools/` | `ToolCatalog` (50 schemas) and `McpToolRegistry` (validation, dispatch, `tools/list`, `tools/call`) |
| `server/` | JSON-RPC handling, `InProcessMcpServer` / `McpClient` (agent path), Ktor HTTPS `HttpMcpServer` (LAN path) |
| `lan/` | TLS identity, QR pairing + token crypto, mDNS advertisement |
| `audit/` | Append-only MCP audit log |
| root | `McpServerController`, `McpServerHealth` |

`ToolCatalog` is authored once. The in-app agent and remote clients both resolve tools through
`McpToolRegistry`, so schemas and validation cannot drift.

---

## Building

### Prerequisites

- JDK 17
- Android SDK with platform 36 and build-tools installed
- Gradle 8.11.1+ (or let Android Studio generate the wrapper)
- Network access on the first build, to fetch the pinned sherpa-onnx AAR (or place it in `app/libs`)

### Commands

```bash
# debug (x86_64 included for emulators)
gradle :app:assembleDebug

# release (R8 + resource shrinking; arm64-v8a and armeabi-v7a)
gradle :app:assembleRelease

# unit tests
gradle :app:testDebugUnitTest
```

There is **no committed `gradlew`/`gradle-wrapper.jar`**; only
`gradle/wrapper/gradle-wrapper.properties` is present. Use a local Gradle 8.11.1 installation, or
run `gradle wrapper` once / open the project in Android Studio to materialise the wrapper.

Release signing is optional. If `keystore.properties` exists at the repository root, or
`AURA_KEYSTORE_PATH` + `AURA_KEYSTORE_PASSWORD` + `AURA_KEY_ALIAS` + `AURA_KEY_PASSWORD` are set,
the release build uses that production key. Otherwise it falls back to the debug signing key so the
APK still installs; the build report records which key signed it. None of those files or values are
(or should be) committed.

In CI, production signing is provided by the repository secrets `AURA_KEYSTORE_BASE64` (a base64
PKCS12 keystore), `AURA_KEYSTORE_PASSWORD`, `AURA_KEY_ALIAS`, and `AURA_KEY_PASSWORD`. The current
key is self-signed as `AURA Release`, valid 2026–2056; the certificate fingerprints are printed in
`build-report/certificates.txt` and in the release notes. Firebase wiring is optional too: set
`GOOGLE_SERVICES_JSON_BASE64` to your base64'd `app/google-services.json` and CI applies the Google
Services + Crashlytics plugins; without it the build is offline-only by design.

Versioning: `versionCode = 534 + git commit count`, `versionName = 1.0.<versionCode>`, with
`BuildConfig.AURA_BUILD_SHA` carrying the short SHA.

### CI

`.github/workflows/android.yml` runs on pushes to `main`/`master`, tags, pull requests and manual
dispatch:

1. rejects committed provider-key patterns with `git grep` (keys live only in
   EncryptedSharedPreferences at runtime);
2. prepares production signing from the repository secrets when set (PKCS12 keystore, base64),
   otherwise the debug-key fallback signs the APK;
3. restores `app/google-services.json` from `GOOGLE_SERVICES_JSON_BASE64` when the secret is set
   (Firebase compiled and wired in); otherwise the build is intentionally offline-only;
4. assembles debug and release APKs with Gradle 8.11.1 + JDK 17, teeing both logs;
5. verifies every APK with `apksigner verify`, then writes `build-report/certificates.txt` with APK
   size, SHA-256 and the signing certificate `V2 Signer` DN/SHA-256/SHA-1 fingerprints, plus
   `build-report/REPORT.md` (also the job summary);
6. always uploads `aura-apks-<run>` and `aura-build-report-<run>` artifacts, including failed logs;
7. publishes a GitHub release with both APKs and the report on `v*` tags, or when a manual run sets
   `release = true` (tag defaults to `v<versionName>`).

---

## Optional binaries (not in git)

The build stays valid when these are absent; the related feature simply reports itself as
unavailable.

| Path | Purpose | Behaviour when missing |
|---|---|---|
| `app/libs/sherpa-onnx-static-link-onnxruntime-1.12.28.aar` | STT/TTS + wake-word runtime | `fetchSherpaAar` downloads it before `preBuild`. The voice layer imports sherpa directly, so a missing AAR fails the build with instructions instead of unresolved-reference noise. `app/libs/*.aar` is gitignored. |
| `app/src/main/assets/models/omniparser_icon_detect.onnx` | Optional icon detector for perception | `PerceptionEngine` reports `icon_model = not_bundled`; OCR still works. |
| `app/src/main/assets/kws/` | Wake-word keywords + model | Wake word is disabled; no service auto-starts. |

Both asset paths are intentionally excluded by `.gitignore` to keep the repository small. Drop
real files in place to enable the features.

### Bundled runtime assets

| Path | Contents |
|---|---|
| `assets/skills/index.json` | Built-in skill seeds (name, description, prompt fragment, tools) |
| `assets/eval/tasks.json` | 20-task acceptance suite used by the Eval screen |
| `assets/onboarding/copy.json` | Onboarding step copy |
| `assets/deeplink_catalog.json` | Accepted `aura://` deep links |
| `assets/judge/answer.md` | Judge/verification prompt for answer scoring |

---

## Architecture notes

### Agent loop

`AgentRuntime` runs `plan → act → verify → answer` with a bounded step budget. It streams model
output, records a step-by-step trace in `AgentRunState`, detects repeated failing actions, honours
pause/cancel between steps, and requires confirmation for destructive goals
(`DestructiveGoal` + `ConfirmationBroker`). Confirmations are delivered as notification actions
(`RunActionReceiver`) — never through a server.

`PromptBuilder` injects the system prompt, user hook instructions, learned facts, active skills and
the tool catalog. Hooks are deterministic compiled rules plus user-editable before-run instructions
stored in `AuraSettings.hookInstructions`; they are appended even when a system-prompt override is
set.

Runs are persisted as JSONL by `SessionLogStore`; the Activity and session-detail screens read the
same trace the agent produced.

### Tool surface and transports

- One 50-tool catalog covering screen reading, gestures, app launch, text entry, system settings,
  media, notifications, contacts, calendar/alarms, files, browser, perception, memory, skills,
  reminders, search and the Backblaze B2 upload/download tools.
- `InProcessMcpServer` + `McpClient` serve the agent without sockets.
- `HttpMcpServer` serves LAN clients over HTTPS/JSON-RPC with mDNS discovery, QR pairing, hashed
  tokens, trusted-device management and an audit log.
- `run_steps` is handled directly by the registry (batch execution); the Android bridge treats a
  direct call as unsupported by design.

### Storage

| Store | Where | Notes |
|---|---|---|
| Room v1 (`aura.db`) | `data/db/` | contacts cache, STT corrections, reminders, user-skill inventory |
| SharedPreferences (`aura_settings`) | `data/prefs/AuraSettings.kt` | onboarding, provider/model selection, hooks, voice, MCP config, retention |
| SharedPreferences (`aura_restricted_apps`) | `data/prefs/RestrictedAppsRepository.kt` | per-app restriction flags |
| EncryptedSharedPreferences (`aura_secure`) | `data/prefs/SecureKeyStore.kt` | provider keys, Tavily key, MCP pairing secret |
| EncryptedSharedPreferences (`aura_mcp_devices`) | `mcp-server/.../lan/Pairing.kt` | trusted MCP clients (SHA-256 token hashes only) |
| JSONL (`files/sessions/*.jsonl`) | `data/session/SessionLogStore.kt` | append-only run traces, pruned by the retention worker |
| JSON (`files/learnings/learnings.json`) | `data/learnings/LearningsStore.kt` | learned facts + voice corrections, one document, rewritten atomically |
| JSON (`files/skills/`) | `data/skills/SkillsRepository.kt` | user skill packs, seeded from `assets/skills/index.json` |
| JSONL (`files/mcp/audit.jsonl`) | `mcp-server/.../audit/McpAuditLogger.kt` | MCP tool calls, pruned by retention |
| Backblaze B2 `users/` namespace | `b2/` | opt-in file storage: screenshots backup, session export bundles, `upload_file`/`download_file`; 10 MiB cap; see `backblaze/README.md` |
| PNG (`files/screen/current.png`) | `accessibility/ScreenCaptureManager.kt` | one transient screenshot, overwritten per capture |
| Firestore (`users/{uid}/snapshots/*`) | `firebase/FirebaseSync.kt` | opt-in only; facts/plans/skills two-way last-write-wins, sessions push-only; see `firebase/README.md` |

### Security and privacy

- Keys are entered at runtime and stored only in EncryptedSharedPreferences; the repository and CI
  contain no keys, and CI fails on common provider-key patterns.
- LAN MCP requires explicit pairing, a pinned self-signed TLS identity, a hashed device token and
  per-device revocation.
- Audit records never include API keys or pairing secrets.
- Offline-first by default: no telemetry, crash SDK, remote config or account system unless the user
  links Firebase (Settings → Firebase; off by default — see `firebase/README.md`).
- Restricted-app rules are enforced before actions run.

### Design system

Liquid Glass over the MONO identity (approved mockups in `design/liquid-glass/`):
`ui/theme/Glass.kt` defines the glass treatment — frosted translucent surfaces, specular
top-edge highlights, luminous gradient borders, aurora backdrop — and `ui/theme/Mono.kt` remains
the only place raw colours are defined; every Compose screen and Android View uses those tokens
(or `MonoArgb` for `Paint`/`Color` APIs). Both light (pearl glass, glossy black primary pill)
and dark (smoked glass, glossy white primary pill) ship and follow the dark-theme setting.
Navigation is a single floating glass capsule: four labelled top-level tabs with a brighter
glass selected pill, switching to back + title on subpages. No drawer, top app bar or tab bar.

---

## Feature inventory

| Area | Implemented |
|---|---|
| Shell & navigation | Capsule nav, all routes from `03-APP-FLOW.md`, deep links (`aura://mcp/oauth`) |
| Onboarding | 10 steps, persisted progress, permission steps poll live state and auto-advance |
| Agent | Streaming loop, pause/resume/stop, trace, destructive confirmation, hooks, skills, loop detection, step budget |
| Brain & models | 14 provider presets + custom, model catalog, key verification, per-provider keys |
| Tools | 50-tool catalog, tool browser, JSON schema display, MCP audit, trusted devices, LAN server health, B2 upload/download tools |
| Memory | Learned facts per scope, manual add/delete, voice corrections, clear actions |
| Companion & voice | Wake word (optional), Silero VAD, STT/TTS (sherpa), overlay pill, visual feedback |
| Perception | ML Kit OCR + optional ONNX icon detection, downscaled single-frame capture |
| Screen control | Accessibility tree, gestures, global actions, notifications, quick settings, media, keyboard |
| Automation | Apps, contacts, SMS compose, calendar, alarms, reminders, files, browser tabs, web search |
| Activity | Session list, detail trace, delete, retention pruning |
| Settings | Tavily, trusted devices, restricted apps, permissions, privacy, terms, licences |
| Eval | 20-task suite from assets, expected-tool validation through the normal agent path |

### Intentional deviations

- Settings are stored in `SharedPreferences` (`AuraSettings`) rather than DataStore so screens can
  read them synchronously during composition. DataStore remains in the dependency catalogue.
- The agent loop lives in `AgentRuntime` over an OpenAI-compatible streaming client. The MCP
  Kotlin SDK client is declared in the locked stack but does not own the loop; the unified tool
  registry is what guarantees one contract for local and remote callers. The Koog aggregator is
  intentionally not bundled: `ai.koog:koog-agents:1.0.0` declares `minSdk 35`, which conflicts with
  the required `minSdk 26`, and no runtime code imports it.
- Direct phone calls and direct SMS sending are disabled because `CALL_PHONE` and `SEND_SMS` are not
  declared; the agent opens the dialer or the SMS compose screen instead.
- File storage uses Backblaze B2, not Firebase Storage (which was removed): bucket
  `aura-lite-storage` (`allPrivate`, SSE-B2), one bucket-scoped application key restricted to
  `users/…` (`listFiles`, `readFiles`, `writeFiles`, `deleteFiles`), and a ~120-line hand-rolled
  AWS SigV4 signer (`b2/S3v4.kt`) so the app carries no AWS SDK. Keys live only in
  EncryptedSharedPreferences; the client refuses objects larger than 10 MiB and only writes under
  `users/`, matching the key restriction.
- `browser_upload` returns an explicit unsupported/handoff result rather than faking a file chooser.
- Firebase is an opt-in layer, not a cloud conversion: the app ships working offline without it;
  `app/google-services.json` locally (or the base64 secret `GOOGLE_SERVICES_JSON_BASE64` in CI)
  decides whether Firebase is compiled in, and every Firebase call site no-ops without it. Sync is
  two-way last-write-wins for facts/plans/skills, sessions are push-only, and the Firestore rules
  (`firebase/firestore.rules`) restrict each user to their own snapshot documents.
- Browser tabs are represented by the current URL history (single WebView), not a multi-tab model.
- Fonts use `SansSerif`/`Monospace` system families until TTFs are added to `res/font` and wired in
  `AuraFonts`.
- On-device verification of the memory gates (idle ≤250 MB PSS, run ≤400 MB, cold start ≤1.8 s) and
  the 20-task suite requires a physical device; CI only proves it builds.

---

## Firebase (optional, opt-in)

AURA ships offline. Firebase is compiled in only when `app/google-services.json` exists (or CI
restores it from `GOOGLE_SERVICES_JSON_BASE64`); without it the Google Services plugin is not
applied and every Firebase call site no-ops. Users opt in under Settings → Firebase: email/Google
sign-in, two-way sync of facts/plans/skills (last write wins), push-only session summaries +
hash-only audit log, FCM token display, and off-by-default Analytics and Crashlytics toggles.
`firebase/README.md` lists the console setup, deploys the rules
(`firebase/firestore.rules`), and documents the data model, conflict
policy and privacy summary. File-backed storage (screenshots/session artifacts) is provisioned on
Backblaze B2 — see `backblaze/README.md`. Deploy by the user, never by the build.

---

## Voice models

AURA Lite ships the wake-word engine and STT/VAD code, but the model weights are not committed to
the repository (licensing + size). On first run the voice screen reports them as missing; the rest
of the app works normally. To enable voice:

1. Pick a wake-word Zipformer model and STT model from the sherpa-onnx model index
   https://k2-fsa.github.io/sherpa/onnx/kws/pretrained_models/index.html and the sherpa-onnx
   "other models" collection at https://k2-fsa.github.io/sherpa/onnx/online-transducer/pretrained.html.
   Low-cost choices: a ~3 MB English KWS model; Moonshine tiny for STT; Silero VAD for gating.
2. List every asset you want in `app/src/main/assets/models.txt` (one `<target> <url>` per line)
   — see the instructions in that file.
3. Run `gradle :app:fetchSherpaModels` — files are then committed to `app/src/main/assets/` and
   included in the APK. Models are gitignored; re-run the task on a fresh checkout.
4. Rebuild. Without models, wake word and offline STT are disabled and the app uses the platform
   speech recognizer (push-to-talk via the assistant gesture).

## Verification checklist

- [ ] `gradle :app:assembleDebug` succeeds from a clean clone (CI does this).
- [ ] All routes open from the capsule and deep links resolve.
- [ ] Provider key can be saved, verified, and used without appearing in logs.
- [ ] Onboarding permission steps advance when permissions are granted in system settings.
- [ ] A multi-step agent task completes and its trace survives process death.
- [ ] MCP pairing works from a second device; revoked devices are rejected.
- [ ] With models/KWS absent, wake word and icon detection degrade cleanly rather than crash.
- [ ] Idle/run PSS and cold start meet the TRD §15 gates on a 4 GB device.
- [ ] Without `app/google-services.json` the build succeeds and Settings → Firebase reports
  "Not configured on this build"; nothing is sent.
- [ ] With a linked account: sign-in works (email + Google), "Sync now" pushes facts/plans/skills,
  a second signed-in device pulls them, and rules reject cross-user reads.
- [ ] Session sync stays off until the user enables it; exports contain no prompts, only summaries.
- [ ] Firestore rules deployed and `firebase deploy --only firestore:rules,firestore:indexes` exits 0.
- [ ] Backblaze bucket `aura-lite-storage` reachable with the scoped app key (see `backblaze/README.md`); uploads land under `users/`.
- [ ] Settings → Backblaze: save the scoped application key, "Test connection" succeeds, the masked key hint appears, and "Session screenshots backup" uploads PNGs when a run ends.
