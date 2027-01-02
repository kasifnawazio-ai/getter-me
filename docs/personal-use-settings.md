# Personal-use Settings architecture

This fork is maintained for one personal device and one primary user. The Settings UI should expose controls that affect the owner's actual download, browser, media, network, storage, appearance, backup, or update workflow—not upstream promotional or broad-audience presentation.

## Category order and grouping

1. **Downloads & Browser**
   - **Downloads** — connection count, simultaneous tasks, duplicate warnings, disk preallocation, copied-link detection, deletion behaviour, and downloaded-file safety.
   - **Media Downloads** — video tools, supported media sites, preferred quality, containers, audio output, and media download behaviour.
   - **Browser** — popup permission prompts and saved website sign-ins.
2. **Connectivity & Device**
   - **Network & Data** — mobile-data limits, Wi-Fi rules, bandwidth priority, speed limits, overnight scheduling, DNS, proxy, and debrid link services.
   - **Background & Reliability** — battery and background execution permissions, automatic resume/refresh, and device-specific background restrictions.
   - **Storage** — default download folder, category folders, and storage information.
3. **Personalisation**
   - **Appearance** — System/Light/Dark theme, automatic wallpaper colours, app icon, card size, and previews.
   - **Backup & Restore** — local backup and restore.
   - **App Updates** — update status and automatic update checks.

## Visual design rules

- Keep Material 3 Expressive as the core design system, including its typography, tonal colour roles, shape language and state feedback.
- The Settings landing page uses clear group headings and compact icon-led rows separated by subtle inset dividers. Do not put every category in a separate bordered or filled card.
- Category detail pages use an icon-backed back control and a restrained title hierarchy. The section title should read as the page heading, not compete with an oversized Settings title.
- Prefer continuous, edge-aligned setting content with inline labels and dividers. Avoid nesting multiple rounded cards inside one another; reserve a distinct surface for content that genuinely needs separation, such as a preview or an important status.
- Use colour and shape to communicate hierarchy and interaction, not to decorate every row. Keep spacing consistent and responsive on the target phone width.
- Preserve readable touch targets, screen-reader semantics, and clear selected/disabled states.

## Personal-use simplification rules

- Do not add donation, supporter, promotional, public-community, or generic onboarding content to Settings.
- Do not duplicate a setting in a Quick Access panel and its actual category.
- Do not expose developer-only diagnostics such as the old Nerd Mode toggle in ordinary Settings.
- Keep security, file integrity, background reliability, mobile-data protection, backups, and update controls; these protect the owner's data and device.
- Keep advanced connectivity settings available but place them under **Network & Data** instead of presenting them as a separate "Advanced" area.
- Preserve actual app workflows when removing UI. A hidden setting must not silently disable the feature or discard saved data.
- Keep English (India) UI, Material 3 Expressive typography, and System/Light/Dark wallpaper-derived theme behaviour from the preceding appearance PR.

## Code organisation for future AI-assisted changes

- `SettingsSection.kt` is the single source of truth for category route keys, landing-page group names and detail-page descriptions. Update it whenever a category is renamed or added.
- `SettingsTab.kt` is the state/persistence boundary: it observes preference flows and passes explicit values and callbacks to the screen.
- `SettingsScreen.kt` owns category navigation and places each control in exactly one category.
- Feature panels should remain in focused files under `ui/components/` (for example media, storage, backup, file safety, and network panels).
- Add tests for route uniqueness, route-to-category resolution and category-group consistency when editing the category catalogue.
- Avoid broad search-and-replace across preference storage or download engine code for a Settings-only change. Keep persisted preferences backward-compatible unless a separate migration is justified.
