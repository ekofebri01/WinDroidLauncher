# Authentic Windows 11 Floating Wi-Fi Panel

Refine the floating Wi-Fi panel to match your Windows 11 reference screenshot 1:1—keeping only the Back arrow, **Wi-Fi** title, and pill switch in the header, an expanded connected card with a vertical left accent indicator, an inline `i` info button, and a **Disconnect** button, clean borderless nearby rows with combined Wi-Fi + lock icons, and a minimal **More Wi-Fi settings** footer styled with the Windows 11 blue theme accent.

## User Review & Critical Decisions

> [!IMPORTANT] All three design choices below were confirmed during clarification.

- **Confirmed — Exact 1:1 Header**: Remove the Search and Refresh icons from the header—display **only** the Back arrow (`←`), **Wi-Fi** title, and right-aligned pill toggle switch.
- **Confirmed — Theme Accent Color**: Use the launcher's existing **Windows 11 blue theme accent** for the left indicator bar, ON toggle switch, and `i` info icon.
- **Confirmed — Exact 1:1 Footer**: Show **only** `More Wi-Fi settings` below a thin divider (remove the gear icon and the extra right-side `System panel` link).

> [!NOTE] On Android 10+, disconnecting from a Wi-Fi network, connecting to a new secured network, or toggling the Wi-Fi radio requires confirmation in the system sheet. The header **Switch**, **Disconnect**, and **Connect** buttons open Android's floating Wi-Fi panel seamlessly (devices on Android 9 and below toggle Wi-Fi directly).

## 1. Overview & Core Concept

- **What It Does**: Recreates the authentic Windows 11 Wi-Fi flyout down to its exact proportions, icon composition, vertical accent bar, card hierarchy, and uncluttered footer.
- **Target Audience**: Users who want a faithful, desktop-grade Windows 11 Wi-Fi menu with zero extra icons or visual noise.
- **Key Value**: Brings calm, crisp visual polish directly aligned with the reference screenshot while preserving real device Wi-Fi telemetry and live nearby scanning.

## 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Immediate Open**: Tapping `>` on the Wi-Fi Quick Settings tile opens the floating Wi-Fi card smoothly; nearby scanning starts automatically when permitted (or requests Location permission once per panel open).
  2. **Header Switch**: Displays current Wi-Fi radio status; flipping it triggers direct toggle (Android 9 and below) or opens the floating Android Wi-Fi panel (Android 10+).
  3. **Connected Network Card (Expanded by Default)**:
     - Displays the subtle rounded card surface with a `3.dp` rounded **Windows 11 blue vertical bar** along its left edge.
     - Shows a **combined Wi-Fi + tiny bottom-right lock badge** icon, the SSID, and subtle secondary text (`Connected, secured`).
     - Shows the **circular `i` (Info) button** on the right in theme accent color—tapping it smoothly reveals `IPv4`, `Link speed`, and `Frequency` right inside the card.
     - Places a neutral, low-profile rounded-rectangle **`Disconnect`** button at the bottom right (matching Windows 11's subtle dark gray action button rather than a loud blue fill).
  4. **Clean Nearby Network List**:
     - Borderless rows with generous vertical spacing, each showing the **combined Wi-Fi + lock badge icon** (signal strength conveyed through crisp icon opacity) and the **SSID** name.
     - Tapping any nearby network highlights and expands it in place with the same `3.dp` left accent indicator, subtle signal/band metadata, and a compact **`Connect`** button.
  5. **Minimal Footer**: A thin horizontal divider followed solely by the plain **`More Wi-Fi settings`** text action.
- **Visual Identity & Theme**:
  - *Surface & Depth*: Translucent Mica card (`12.dp` corner radius) with soft elevation shadow and subtle `1.dp` perimeter border.
  - *Color & Hierarchy*: Theme blue accent (`accent`) reserved strictly for the left active bar, active switch track, and `i` info icon; secondary/action buttons use subtle dark neutral fills so the card feels authentic and restrained.
  - *Typography*: Semibold SSID titles paired with calm secondary status text (`Connected, secured`) and tabular numerals (`tnum`) for speeds and IPv4 addresses.
  - *Accessibility*: `48.dp` minimum touch targets on Back, Switch, Info (`i`), `Disconnect`/`Connect`, network rows, and `More Wi-Fi settings`.
- **Interactive Feedback & Motion**:
  - Thin `2.dp` accent progress bar directly under the header while a live scan runs.
  - Smooth animated expand/collapse transitions for inline network properties (`i`) and nearby row selection.
  - Compact single-line inline notice banner only if Location permission was denied or device Location is off (never a bulky card).

## 3. Key Product Decisions & Trade-Offs

- **Combined Wi-Fi + Lock Icon vs. Separate Right Padlock**:
  - *Chosen Approach*: Render a tiny lock glyph tucked into the bottom-right corner of the Wi-Fi signal icon whenever a network is secured.
  - *Why*: Matches the exact Windows 11 icon language in your screenshot and frees up the right edge of rows exclusively for the `i` info button.
  - *Alternatives Considered*: A separate padlock on the far right adds visual clutter and deviates from Windows 11.
- **Connected Card Expanded by Default**:
  - *Chosen Approach*: Keep the active connected network card expanded immediately upon opening (with **`Disconnect`** visible), while inline technical properties (`IPv4`, speed, frequency) toggle cleanly via the `i` button.
  - *Why*: Reproduces the exact initial visual state shown in your screenshot without overcrowding the card with numbers.
  - *Alternatives Considered*: Collapsing the connected card hides the iconic Windows 11 layout.
- **Neutral `Disconnect` Button vs. Blue Fill**:
  - *Chosen Approach*: Style **`Disconnect`** and **`Connect`** with calm neutral tonal surfaces matching Windows 11's flyout button aesthetic.
  - *Why*: Prevents loud competing colors and keeps focus on the blue vertical accent indicator and header switch.
  - *Alternatives Considered*: Bright filled buttons look like Android banners rather than Windows 11.

## 4. Technical Architecture & Data Strategy

- **Architecture & Component Diagram**:
```text
┌────────────────────────────────────────────────────────────────┐
│                  Windows 11 Floating Wi-Fi Card                │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  ←   Wi-Fi                                      (ON/OFF) │  │
│  └──────────────────────────────────────────────────────────┘  │
│  ────────────────────────────────────────────────────────────  │
│  ┌─ slim inline notice (only if permission/GPS needed) ─────┐  │
│  │  ╭────────────────────────────────────────────────────╮  │  │
│  │  │▎ ◉🔒  WINPRI4G                                 (i) │  │  │
│  │  │▎      Connected, secured                           │  │  │
│  │  │▎      [inline IPv4 • Mbps • GHz when (i) tapped]   │  │  │
│  │  │▎                                [  Disconnect  ]   │  │  │
│  │  ╰────────────────────────────────────────────────────╯  │  │
│  │     ◉🔒  WINPRI5G                                        │  │
│  │     ◉🔒  fh_ssid4                                        │  │
│  │     ◉🔒  RAGATO                                          │  │
│  │     ◉    GuestNet                                        │  │
│  ├──────────────────────────────────────────────────────────┤  │
│  │  More Wi-Fi settings                                     │  │
│  └──────────────────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────────────────┘
```
- **Data Model & State**:
  - Reuses existing `WifiScanState`, `WifiNetworkItem`, and `SystemTelemetry.wifiDetails`.
  - Panel-local state tracks `expandedNetworkKey` (defaults to the connected network card so **`Disconnect`** is immediately visible), `showConnectedInfo` (toggled by the `i` button), and `hasAutoRequestedPermission`.
- **Interactive Component & State Mapping**:
  - **Header (`←`, `Wi-Fi`, `Switch`)**: Back returns to the Quick Settings grid; Switch calls `toggleWifiOrOpenPanel()`.
  - **Combined `WifiLockIcon` Component**: Reusable compact composable drawing the Wi-Fi icon with an optional subtle bottom-right padlock badge cut cleanly against the card background.
  - **Connected Card**: Left `3.dp` rounded accent bar, `WifiLockIcon`, SSID, `Connected, secured`, accent-tinted `i` button toggling inline properties (`IPv4`, link speed, frequency), and neutral bottom-right **`Disconnect`** button launching the system Wi-Fi panel.
  - **Nearby Rows**: Bounded scrollable `Column` (`heightIn(max = 264.dp)`) with borderless rows; tapping a row selects it with the same `3.dp` left accent bar, brief band/signal line, and neutral **`Connect`** button.
  - **Footer**: Plain `More Wi-Fi settings` action opening Android Wi-Fi settings.
- **Verification**:
  - Run unit tests and full app compilation after updating the floating Wi-Fi panel composable.
