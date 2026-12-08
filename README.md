# GSaathi — Multilingual Government Scheme Assistant (Frontend)

GSaathi is an accessible, chat-first Jetpack Compose Android application designed to help students, farmers, senior citizens, and first-time smartphone users discover Indian government schemes, review eligibility criteria, organize documents locally, and track application progress.

> **Disclaimer**: GSaathi is an independent informational assistant and is **not affiliated with any government agency**. The current build operates in **Frontend Preview Mode** (local Room + DataStore persistence with sample scheme guidance); live backend AI, RAG, OCR, and portal sync are intentionally deferred pending architectural review.

## Key Capabilities (Current Frontend Build)
- **Chat-First Multilingual Home & Conversation**:
  - Localized interface in **English**, **मराठी (Marathi)**, and **हिंदी (Hindi)** with independent auto-detection for chat queries (including initial Romanized Marathi/Hindi token detection).
  - Soft navy-tinted (`#EBF2FC`) user message bubbles, structured scheme reference cards, bold formatting, labeled `Save Scheme` / `Copy` / `Retry` actions, and offline/preview mode banners.
  - Zero-permission Android Photo Picker (`PickVisualMedia`) and `OpenDocument` attachment support, plus speech-to-text intent with graceful fallback dialog.
- **Navigation Drawer & History**:
  - Highlights active route, supports conversation search, conversation renaming, confirmation-protected deletion, and empty/no-search-result states.
- **Discover Schemes, My Documents & My Applications**:
  - Filterable scheme catalog (`All`, `Scholarships`, `Farmers`, `Health`, `Women`, `Senior Citizen`, `Housing`).
  - Local document vault (`Upload Document`, `Scan Document` honest Photo Picker guidance, `View Document`, `Check Eligibility`, and confirmed `Delete Document`).
  - Local application tracker (`View Application`, 3-step `Track Application` progress modal, icon+text status chips, and confirmed deletion).
- **Profile & Settings**:
  - Local device profile editing, independent UI language switching (preserves active chat context), Light/Dark/System appearance, local notification preference switches, Privacy/Data management, and `Reset Local Preferences`.

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3 (`enableEdgeToEdge()`, centralized M3 color/typography/shape/spacing tokens)
- **Persistence**: Room (`conversations`, `messages`, `saved_schemes`, `user_documents`, `scheme_applications`) + Jetpack DataStore Preferences
- **Navigation**: Navigation Compose
- **Typography**: Bundled `Inter` (Latin) and `Noto Sans Devanagari` (Marathi / Hindi)
- **Media**: Coil + Android Photo Picker (`PickVisualMedia`)

## Architecture Note (`applicationId`)
- `namespace`: `com.example`
- Current `applicationId` in `app/build.gradle.kts`: `com.aistudio.gsaathi.k9mpxq` (retained unchanged during frontend review; intended final ID `com.gsaathi.app` is flagged for explicit release sign-off).
