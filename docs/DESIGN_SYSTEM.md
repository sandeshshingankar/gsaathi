# GSaathi Design System & Accessibility Specification

## 1. Color Tokens (`ui/theme/Color.kt` & `Theme.kt`)

| Token | Light Mode | Dark Mode | Role |
| :--- | :--- | :--- | :--- |
| `primary` | `#0A366B` | `#8BB8FF` | Primary Navy brand & primary actions |
| `onPrimary` | `#FFFFFF` | `#06254D` | Text/icons on Primary |
| `secondary` | `#00695C` | `#4FD1C5` | Secondary Teal accents & drawer New Chat CTA |
| `onSecondary` | `#FFFFFF` | `#00332C` | Text/icons on Secondary |
| `background` | `#FAFBFD` | `#081224` | App canvas background |
| `surface` | `#FFFFFF` | `#0F1D36` | Cards, sheets, assistant message bubbles |
| `onSurface` | `#0B1F3A` | `#F1F5F9` | Primary Text |
| `secondaryText` (ext) | `#52637A` | `#A8B8CE` | Secondary / supporting text |
| `userChatBubble` (ext) | `#EBF2FC` | `#153661` | User message bubble & composer input pill |
| `onUserChatBubble` (ext) | `#0B1F3A` | `#F1F5F9` | Text inside user chat bubble |
| `success` (ext) | `#1B7A24` | `#7CE089` | Verified / Approved states |
| `warning` (ext) | `#B45309` | `#FBBF24` | Warnings, Action Required, Preview/Offline banners |
| `error` | `#DC2626` | `#FCA5A5` | Errors & destructive actions |
| `outline` | `#64748B` | `#94A3B8` | Interactive borders (`>= 3:1` non-text contrast) |
| `outlineVariant` | `#D6E0EE` | `#2B3F63` | Hairline card/list dividers |

### Key Contrast Remediation
- Replaced previous `#EA6C00` orange (`3.05:1` with `#FFFFFF`, failing WCAG AA) with `#B45309` (`5.02:1` with `#FFFFFF`).
- Removed competing violet (`#6D28D9`) and decorative tricolor background waves; standardized cards onto Navy (`#EBF2FC` / `#0A366B`) and Teal (`#E6F4F1` / `#00695C`).
- Updated interactive `outline` from `#94A3B8` (`2.68:1` on white) to `#64748B` (`4.76:1` on white).

## 2. Typography (`ui/theme/Type.kt`)
- **Latin UI**: `Inter` (`res/font/inter.ttf`)
- **Marathi / Hindi & Devanagari chat text**: `Noto Sans Devanagari` (`res/font/noto_sans_devanagari.ttf`)
- Dynamic `fontFamilyForText(text, defaultLanguage)` ensures mixed-script chat messages and bilingual labels render cleanly regardless of selected UI language.

## 3. Spacing, Shapes & Touch Targets
- `GSaathiSpacing`: `4.dp` (xxs), `8.dp` (xs), `12.dp` (sm), `16.dp` (md), `20.dp` (lg), `24.dp` (xl), `32.dp` (xxl), `minTouchTarget = 48.dp`, `contentMaxWidth = 640.dp`.
- All interactive controls (`IconButton`, `Button`, `OutlinedButton`, `FilterChip`, `AssistChip`, `AttachmentChip` remove, drawer chat menu) enforce `>= 48.dp` touch targets.
- Destructive actions (delete conversation, delete document, delete application, clear chat history, reset preferences) require explicit confirmation dialogs.
