# Personal-use Settings architecture

This fork is maintained for one personal device and one primary user. The Settings UI should expose controls that affect the owner's actual download, browser, media, network, storage, appearance, backup, or update workflow—not upstream promotional or broad-audience presentation.

## Category order

1. **Downloads** — connection count, simultaneous tasks, duplicate warnings, disk preallocation, copied-link detection, deletion behaviour, and downloaded-file safety.
2. **Media Downloads** — video tools, supported media sites, preferred quality, containers, audio output, and media download behaviour.
3. **Browser** — popup permission prompts and saved website sign-ins.
4. **Network & Data** — mobile-data limits, Wi-Fi rules, bandwidth priority, speed limits, overnight scheduling, DNS, proxy, and debrid link services.
5. **Background & Reliability** — battery and background execution permissions, automatic resume/refresh, and device-specific background restrictions.
6. **Storage** — default download folder, category folders, and storage information.
7. **Appearance** — System/Light/Dark theme, automatic wallpaper colours, app icon, card size, and previews.
8. **Backup & Restore** — local backup and restore.
9. **App Updates** — update status and automatic update checks.

## Personal-use simplification rules

- Do not add donation, supporter, promotional, public-community, or generic onboarding content to Settings.
- Do not duplicate a setting in a Quick Access panel and its actual category.
- Do not expose developer-only diagnostics such as the old Nerd Mode toggle in ordinary Settings.
- Keep security, file integrity, background reliability, mobile-data protection, backups, and update controls; these protect the owner's data and device.
- Keep advanced connectivity settings available but place them under **Network & Data** instead of presenting them as a separate "Advanced" area.
- Preserve actual app workflows when removing UI. A hidden setting must not silently disable the feature or discard saved data.
- Keep English (India) UI, Material 3 Expressive typography, and System/Light/Dark wallpaper-derived theme behaviour from the preceding appearance PR.

## Code organisation for future AI-assisted changes

- `SettingsSection.kt` is the single source of truth for category route keys and display titles. Update it whenever a category is renamed or added.
- `SettingsTab.kt` is the state/persistence boundary: it observes preference flows and passes explicit values and callbacks to the screen.
- `SettingsScreen.kt` owns category navigation and places each control in exactly one category.
- Feature panels should remain in focused files under `ui/components/` (for example media, storage, backup, file safety, and network panels).
- Add tests for route uniqueness and route-to-category resolution when editing the category catalogue.
- Avoid broad search-and-replace across preference storage or download engine code for a Settings-only change. Keep persisted preferences backward-compatible unless a separate migration is justified.
