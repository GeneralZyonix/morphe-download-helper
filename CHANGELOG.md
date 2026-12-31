# Changelog

All notable changes to Morphe Download Helper are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows a simple `MAJOR.MINOR` version scheme.

## Signing key migration (3.3.0+)

Builds before **3.3.0-rc.3** were signed with temporary GitHub Actions debug
keys, so Android cannot update them in place. 3.3.0-rc.3 and all later releases
use the permanent release key.

**Before uninstalling**, open the helper and use **Settings → Backup → Export
configuration**. Then uninstall the helper once, install the new build, and
restore the backup. Download history and cached APKs are removed; Morphe Manager
and your patches are not affected.

The full steps are in [SIGNING.md](SIGNING.md). Include this notice in stable
release notes until the migration is complete.

## [3.6-rc.6] - 2026-12-31

<!-- prerelease -->
Sixth release candidate for 3.6. 3.5 remains the latest stable release. Fixes
preferred manual links being deferred during split-archive requests.

### Fixed

- Manual links with **Try before other sources** enabled are now tried first
  even when Morphe requests a split archive (`apks`/`apkm`) and the link points
  to a plain APK. Previously such a link stayed queued while the helper tried
  other split-capable sources first. Manual links with the preference off are
  still tried after the enabled sources.

Thanks to @nightznero for reporting this in
[#69](https://github.com/GeneralZyonix/morphe-download-helper/issues/69).

## [3.6-rc.5] - 2026-12-25

<!-- prerelease -->
Fifth release candidate for 3.6. 3.5 remains the latest stable release. Changes
the default download location and cleanup for new installs.

### Changed

- New installs now save downloaded APKs in the in-app cache and delete them
  after 1 hour by default, keeping APKs out of shared storage. Both defaults
  remain configurable in **Settings → Storage**. Existing installs keep their
  previous effective defaults (**Downloads/Morphe Helper** and **Keep
  downloads** on Android 10+) unless the user already chose another option.

Thanks to @StarDust-rs for the suggestion in
[#94](https://github.com/GeneralZyonix/morphe-download-helper/issues/94).

## [3.6-rc.4] - 2026-12-24

<!-- prerelease -->
Fourth release candidate for 3.6. 3.5 remains the latest stable release. Adds
safe sharing of the helper log through dpaste and fixes stale Morphe detection,
log redaction, and cancelled download retries.

### Added

- **Share log via dpaste**: the Helper log sheet can upload the sanitized log
  to dpaste.com as an unlisted paste that expires after 7 days. A confirmation
  dialog is shown first, no account or API key is required, and the only
  uploaded content is the already-sanitized export. After upload the link is
  copied automatically and shown with **Copy link**, **Open link**, and
  **Share link** actions.
- The new log-sharing strings use the English fallback until community
  translators add them to the other languages.

### Fixed

- Log exports no longer replace a single numeric build-code entry (for example
  `versionCodes=[80600112]`) with `<redacted-ip>` while sanitizing. Bracketed
  IPv6 addresses are still redacted.
- The Home **Morphe** status chip now refreshes when returning to the helper,
  so installing or removing Morphe no longer leaves a stale **Morphe not
  installed** badge until the app is recreated.
- Cancelling a download now stops immediately instead of retrying APKPure or
  continuing to the plain-APK pass after the user has cancelled. This removes
  misleading `Cancelled` and interrupted errors from the log.

## [3.6-rc.3] - 2026-12-22

<!-- prerelease -->
Third release candidate for 3.6. 3.5 remains the latest stable release. Fixes
APKPure selecting an incompatible CPU architecture for apps that publish
multiple ABI-specific assets.

### Fixed

- APKPure now selects downloaded assets using `native_code` and the device's
  supported ABI order, instead of taking the first asset with a matching
  version and versionCode. For example, 17TRACK `3.1.6988` on an arm64-only phone
  now gets the `arm64-v8a` bundle instead of the `armeabi-v7a` one.
- Downloaded APKs and split archives are checked for native-library ABI
  compatibility before hand-off. Incompatible cached files are dropped and the
  request can continue with other sources or the correct asset.

## [3.6-rc.2] - 2026-12-21

<!-- prerelease -->
Second release candidate for 3.6. 3.5 remains the latest stable release. Adds
manual patched marks with opt-in backup, more official app sources, and a
desktop-helper link.

### Added

- **Manual patched marks**: in the Patches tab, installed apps whose patch state
  cannot be read can be marked as patched. They appear in a **Marked as patched**
  section with a badge and can be unmarked at any time.
- **Opt-in backup for manual patched apps**: **Settings → Backup** has a **Back up
  manual patched apps** switch, off by default. When enabled, exported
  configuration files and `helper-settings.txt` include the marked packages; when
  off, they are excluded.
- Official app registry additions:
  - **Qwen** (`com.tongyi.intl`, 2.9.1 / versionCode `2090100`, arm64-v8a)
  - **Signal** (`org.thoughtcrime.securesms`, 8.39.5 / versionCode `179701`, universal)
  - **Session** (`network.loki.messenger`, 1.33.12 / versionCode `4605`, universal)
  - **Status** (`app.status.mobile`, build code `29889816`, arm64-v8a)
- **Desktop version** button in the Home footer linking to the desktop helper's
  GitHub repository, plus a matching note in the README.

### Translations

- Dutch, Turkish, and Spanish were auto-translated for the manual patched marks,
  backup option, and desktop link. French, Polish, and Simplified Chinese fall
  back to English until their contributors update them.

Thanks to @nightznero for the official app suggestions in #69.

## [3.6-rc.1] - 2026-12-17

<!-- prerelease -->
First release candidate for 3.6. 3.5 remains the latest stable release. Adds
manual VirusTotal scanning for patched APKs and an official DeepSeek source,
and fixes APKMirror ABI selection.

### Added

- **Scan patched APK**: choose a patched APK from the Downloads tab or
  Settings → Security and check it with VirusTotal. It reuses the existing
  VirusTotal hash/upload settings, shows the result and SHA-256, and links to
  the report. There is no automatic post-patch scanning, and uploads still
  follow the existing opt-in settings.
- DeepSeek (`com.deepseek.chat`) in the official app registry: direct
  arm64-v8a APK, latest 2.10.3 (versionCode 307).

### Changed

- APKMirror variant selection now skips rows whose ABI the device cannot run.
  Universal rows remain as fallback, the variant picker and APKMirror WebView
  follow the same filter, and a compatible plain row can be used immediately
  when the only bundle is for another ABI.
- Deferred split-search sources are retried on the plain-APK pass instead of
  being treated as already attempted.

### Fixed

- APKMirror ABI matching is exact (`x86` no longer matches `x86_64`), and the
  plain-row fallback still honors the requested build code.

### Translations

- Dutch, Turkish, and Spanish were auto-translated for the new scan screen.
  French, Polish, and Simplified Chinese fall back to English until their
  contributors update them.

Thanks to @ComoEstaisAmigos for the APKMirror ABI fix.

## [3.5] - 2026-12-11

First stable release of 3.5. Includes every change from 3.5-rc.1 through rc.6,
plus the French, Polish, and Simplified Chinese translation updates.

### Added

- **APKMirror variant picker**: the optional **Ask when variants are available**
  mode shows the compatible variants before downloading, with format, ABI,
  minimum Android, DPI, size, signer, and build code. Automatic mode remains the
  default, and the picker currently supports APKMirror only.
- Simplified Chinese and Polish translations. The French translation is synced
  with the complete 3.5 string set.

### Changed

- Automatic APKMirror selection now infers the build code when Morphe sends
  none, prefers an exact-code ABI bundle over a universal APK when split
  archives are allowed, and removes `forcebaseapk` so the full bundle
  downloads. In normal mode this means requests such as Google Photos download
  the smaller compatible ABI bundle instead of the universal APK.
- XAPK/APKS/APKM requests now ask the enabled API sources for a split archive
  before accepting a plain APK. APKMirror and GitHub plain assets, plus the
  APKCube/Uptodown web flows, are deferred to the second pass. APKPure's
  standalone base-APK endpoint stays out of split-request fallbacks.
- When APKCube asks for a press-and-hold check, the helper scrolls the hold
  control into view and pulses a yellow outline around it. The hold remains a
  real user touch; the helper does not bypass the verification.
- Settings now describes the APK variant mode and its current APKMirror-only
  limitation.

### Fixed

- The variant picker now uses a scrollable Material dialog, so vertical swipes
  scroll the variant list instead of moving the window.
- Validated downloads cached before the variant-selection change are ignored,
  and advanced mode bypasses the validated APK cache, so an old universal APK
  cannot be served ahead of the new smaller-variant selection.
- APKCube reads the app version from the captured download filename and rejects
  a different build before downloading it, instead of downloading the whole
  file and failing validation afterwards.
- Failed split-aware APK requests now say that no source had the requested
  version and build, instead of incorrectly claiming Morphe required a
  standalone APK.
- Uptodown's standalone APK is now used on the plain-APK pass, so an app that
  Uptodown only publishes as a plain APK can still resolve.

### Upgrade note

Builds before 3.3.0-rc.3 still need the one-time reinstall described in
[SIGNING.md](SIGNING.md). Builds from 3.3.0 onward update in place.

Thanks to @a120065232, @nightznero, @foXaCe, and @ComoEstaisAmigos for the
translation and split-search contributions.

## [3.5-rc.6] - 2026-12-08

<!-- prerelease -->
Sixth release candidate. 3.4 remains the latest stable release. Adds
Simplified Chinese and makes split requests prefer a split archive.

### Added

- Simplified Chinese translation.

### Changed

- XAPK/APKS/APKM requests now ask the enabled API sources for a split archive
  before accepting a plain APK. APKMirror and GitHub plain assets, plus the
  APKCube/Uptodown web flows, are deferred to the second pass.
- APKPure's standalone base-APK endpoint stays out of split-request fallbacks.

### Fixed

- Uptodown's standalone APK is now used on the plain-APK pass, so an app that
  Uptodown only publishes as a plain APK can still resolve.

Thanks to @ComoEstaisAmigos for the split-search fix and @a120065232 for the
Simplified Chinese translation.

## [3.5-rc.5] - 2026-12-07

<!-- prerelease -->
Fifth release candidate. 3.4 remains the latest stable release. Makes
APKCube's press-and-hold verification easier to find.

### Changed

- When APKCube asks for a press-and-hold check, the helper scrolls the hold
  control into view and pulses a yellow outline around it. The hold remains a
  real user touch; the helper does not bypass the verification.

## [3.5-rc.4] - 2026-12-07

<!-- prerelease -->
Fourth release candidate. 3.4 remains the latest stable release. Improves
diagnostics when the exact requested build is unavailable.

### Fixed

- APKCube now reads the app version from the captured download filename and
  rejects a different build before downloading it, instead of downloading the
  whole file and failing validation afterwards.
- When split archives are allowed, a failed APK request now says that no source
  had the requested version and build instead of incorrectly claiming Morphe
  required a standalone APK.

## [3.5-rc.3] - 2026-12-06

<!-- prerelease -->
Third release candidate. 3.4 remains the latest stable release. Fixes old
cached APKs bypassing the variant picker.

### Fixed

- Validated downloads cached before the variant-selection change are ignored,
  so an old universal APK cannot be served ahead of the new smaller-variant
  selection.
- Advanced mode bypasses the validated APK cache, so the picker is shown and
  the chosen variant is downloaded instead of reusing a previous file.

## [3.5-rc.2] - 2026-12-06

<!-- prerelease -->
Second release candidate. 3.4 remains the latest stable release. Fixes
scrolling in the APK variant picker.

### Fixed

- The variant picker now uses a scrollable Material dialog instead of a
  draggable bottom sheet, so vertical swipes scroll the variant list instead of
  moving the window. Cancel and back still dismiss the picker.

## [3.5-rc.1] - 2026-12-06

<!-- prerelease -->
First release candidate for 3.5. 3.4 remains the latest stable release.
Adds an APKMirror variant picker and improves automatic variant selection.

### Added

- **APKMirror variant picker**: the optional **Ask when variants are available**
  mode shows the compatible variants before downloading, with format, ABI,
  minimum Android, DPI, size, signer, and build code. Automatic mode remains the
  default, and the picker currently supports APKMirror only.
- Automatic APKMirror selection now infers the build code when Morphe sends none,
  prefers an exact-code ABI bundle over a universal APK when split archives are
  allowed, and removes `forcebaseapk` so the full bundle downloads. In normal
  mode this means requests such as Google Photos now download the smaller
  compatible ABI bundle instead of the universal APK.

### Changed

- Settings now describes the APK variant mode and its current APKMirror-only
  limitation.

## [3.4] - 2026-12-04

First stable release of 3.4. Includes every change from 3.3.4-rc.1 through
3.3.4-rc.24.

### Highlights

- **Morphe helper protocol v3**: reads the form factor, device build code,
  minimum Android SDK, app accent color, and Morphe's build-specific web
  search. Older protocol versions still work.
- **Official app sources**: an online registry with a bundled offline fallback,
  direct HTTPS and page + APK-pattern entries, host allowlists, and per-ABI
  variants. Supported apps: Proton Pass, Proton Calendar, Proton Drive, Proton
  Wallet, Telegram (`org.telegram.messenger.web`), Viber, and Quetta.
- **Device-aware Patches tab**: opt-in installed-app scan, patched and clone
  detection (`.morphe`, `.hush`), newer-APK and clone chips, real installed
  icons, app-and-source search, source-only adds, GitLab/Codeberg/Forgejo
  repositories, and manual-link inspection.
- **Material 3 Expressive**: dialogs, switches, tonal and outlined buttons,
  cards, radio rows, and Material You on fresh Android 12+ installs. Existing
  installs keep their saved accent and theme.
- **Downloads and sources**: search and filters, multi-select deletion, storage
  dashboard, source health with pause/resume after repeated connection
  failures, source-switch cancellation, settings search, notification cancel,
  predictive back, and wide-screen content caps.
- **Quick Settings tile**: open the helper from the pull-down panel without a
  launcher icon. Available in both the icon and no-icon builds.

### Reliability

- Uptodown now stays on the requested build, opens release-specific pages,
  fails fast on zero-byte or no-progress transfers, skips segmented downloads
  when the range probe stalls, and handles TeraBox and MovieBox correctly.
- APKCube handles its new layout, ad-gated Download button, press-and-hold
  check, adblock wall, `files.apkcf.com` downloads, and direct Morphe links.
- APKMirror and APKPure select the exact requested build and report timeouts
  accurately.
- Split APKS/XAPK/APKM bundles are rejected when Morphe asks for a plain APK.
- Deleting an APK removes every cached copy, and source switching aborts the
  old transfer before starting the new source.

### Changed

- APK size increased from about 2.03 MB to 3.93 MB because of the Material
  Components resources; R8 and resource shrinking remain enabled.
- Spanish, Dutch, and Turkish translations are complete for the current strings.
- Settings search now finds individual settings, not just section cards.

### Notes

- 3.3.3 remains available on the Releases page. 3.4 is the new latest stable.
- The package name and permanent signing key are unchanged. Users on 3.3.0 or
  later can update in place. Users on 3.2.1, 3.3.0-rc.1, or 3.3.0-rc.2 must
  follow the one-time reinstall steps in [SIGNING.md](SIGNING.md).
- The no-icon build can be opened from the **Morphe Helper** Quick Settings
  tile. Some OEM Settings apps do not show **Open** for apps without a launcher
  activity.

## [3.3.4-rc.24] - 2026-12-04

<!-- prerelease -->
Twenty-fourth release candidate. 3.3.3 remains the latest stable release.
Adds a Quick Settings tile for opening the helper without a launcher icon.

### Added

- **Morphe Helper Quick Settings tile**: opens the helper from the pull-down panel
  without adding a launcher icon. Available in both the icon and no-icon builds;
  add it from the panel's **Edit** screen.

### Changed

- The no-icon build now points users to the Quick Settings tile instead of claiming
  Android Settings always has an **Open** button. Some OEM settings apps do not
  honor `CATEGORY_INFO`, so App info has no Open action there.
- README, setup guide, and settings docs describe the tile and the OEM limitation.

## [3.3.4-rc.23] - 2026-12-03

<!-- prerelease -->
Twenty-third release candidate. 3.3.3 remains the latest stable release.
Improves Uptodown page navigation and stalled-download recovery.

### Fixed

- Uptodown release pages now open at `descargar/<fileId>` directly instead of
  going through the generic page, which briefly shows Uptodown's latest build.
- If an Uptodown resume attempt makes no progress before timing out, the helper
  now fails that source immediately instead of retrying for several more
  minutes.

Verified on the emulator: MovieBox `4.0.03.1020.03` downloads through the
Uptodown API, the direct release page shows the requested build, and the retry
logic passes its unit tests.

## [3.3.4-rc.22] - 2026-12-03

<!-- prerelease -->
Twenty-second release candidate. 3.3.3 remains the latest stable release.
Keeps Uptodown on the requested build and tightens the verification hint.

### Fixed

- When a specific Uptodown version could not be resolved, the helper no longer
  opens Uptodown's generic download page, which shows the latest build. It now
  reports the requested version as unavailable and continues with the remaining
  sources. Verified on the emulator: MovieBox `4.0.03.1020.03` still downloads,
  the version page opens the requested build, and an unavailable version is
  skipped instead of opening the latest page.
- The Uptodown verification card is more compact and uses a short instruction
  pointing at the green Download button. The WebView section title and
  explanation are smaller as well.

## [3.3.4-rc.21] - 2026-12-03

<!-- prerelease -->
Twenty-first release candidate. 3.3.3 remains the latest stable release.
Improves source switching and Uptodown failure handling.

### Changed

- The **Search in: Apps + sources** control is now an outlined button with a
  filter icon instead of a static-looking chip.

### Fixed

- Switching sources now cancels an in-flight APKMirror metadata request instead
  of waiting for its timeout; the selected source starts promptly.
- The Uptodown WebView now shows the correct “tap the green Download button”
  hint instead of the generic verification text.
- If the Uptodown API already rejected a build/version mismatch, the helper no
  longer opens the WebView for the same file.
- Uptodown downloads that time out before receiving any bytes now fail fast and
  move to the next source instead of retrying for minutes.

## [3.3.4-rc.20] - 2026-12-02

<!-- prerelease -->
Twentieth release candidate. 3.3.3 remains the latest stable release. Makes
the Patches tab searchable by patch source and fixes Codeberg add-source links.

### Added

- The Patches search now matches patch-source names, repos, providers and
  descriptions as well as apps. Source results show the provider, repo, update
  time, patch count and the usual Add, repository and add-link actions.
- An **Apps + sources** / **Apps only** filter chip under the search field. The
  choice is remembered.
- A source-only add flow, so a bundle found through source search can be added
  to Morphe without being scoped to an app.

### Fixed

- Codeberg sources now use `codeberg.org` and `?codeberg=` add-source links
  instead of being rewritten as GitHub. This fixes bundles such as Hoodles and
  kveld9.
- The **Awesome Morphe** attribution is no longer translatable; the Dutch
  “Geweldige Morphe” and localized copies were removed.

### Changed

- Helper logs now record the provider, repo, generated add-source link and
  hand-off when a source is added, making failed source additions diagnosable.

## [3.3.4-rc.19] - 2026-12-02

<!-- prerelease -->
Nineteenth release candidate. 3.3.3 remains the latest stable release. Adds
Quetta and per-ABI official variants.

### Added

- Quetta official source (`net.quetta.browser.official`) with both the
  `arm64-v8a` and `armeabi-v7a` builds. The resolver picks the variant matching
  the device's supported ABIs.
- Official registry entries can now list per-ABI `variants`. Apps without a
  universal APK can use their matching official build and fall through to the
  normal sources when no variant matches.

### Fixed

- Avoid a crash when a WebView source failed while the download screen was
  closing.

## [3.3.4-rc.18] - 2026-12-02

<!-- prerelease -->
Eighteenth release candidate. 3.3.3 remains the latest stable release. Adds
download diagnostics and protects the helper/Morphe format contract.

### Fixed

- A split APKS/XAPK/APKM is now rejected when Morphe requests a plain APK and
  does not allow split archives. The helper continues to the next source
  instead of handing Morphe a format it cannot use.

### Changed

- Helper request logs now include `allowSplitArchive`, so a bug report shows
  whether Morphe can accept a split bundle.

## [3.3.4-rc.17] - 2026-12-02

<!-- prerelease -->
Seventeenth release candidate. 3.3.3 remains the latest stable release. Follows
up on the installed-icon feedback in issue #78.

### Changed

- Installed app icons are rendered without an extra mask, so the app's own
  icon shape and any system-provided treatment are preserved. The helper no
  longer forces a circle or a rounded square; Android still does not expose the
  launcher's icon-pack mask.
- Catalog artwork for apps that are not installed remains circular.

## [3.3.4-rc.16] - 2026-12-02

<!-- prerelease -->
Sixteenth release candidate. 3.3.3 remains the latest stable release. Refines
the device-aware Patches tab.

### Changed

- The **Newer APK** chip only appears for confirmed patched or clone builds.
  It is no longer shown under **Installed (patch status unknown)**, where the
  helper cannot know whether an update is needed.
- Clone detection now recognises `.morphe` and `.hush` package suffixes, and
  clone rows show a **Clone** chip instead of **Patched build**.
- Installed app icons use a neutral rounded-square shape instead of being
  forced into a circle; Android does not expose the launcher's OEM icon mask.

## [3.3.4-rc.15] - 2026-12-02

<!-- prerelease -->
Fifteenth release candidate. 3.3.3 remains the latest stable release. Fixes
APKCube downloads that stalled after the site's verification.

### Fixed

- APKCube's file CDN (`files.apkcf.com`) puts the real filename in the
  Content-Disposition query parameter instead of the URL path. The helper
  treated that navigation as an off-site ad and blocked it, so the site
  reported that the download had started while the helper kept waiting. Those
  URLs are now recognised and captured.
- Content-Disposition filenames are parsed up to the first parameter, so
  APKS/XAPK files keep their real name instead of a sanitized query string.

## [3.3.4-rc.14] - 2026-12-01

<!-- prerelease -->
Fourteenth release candidate. 3.3.3 remains the latest stable release. Expands
the online official-app registry from one app to six.

### Added

- Official sources for Proton Calendar, Proton Drive, Proton Wallet, Telegram
  and Viber, alongside Proton Pass. Telegram uses
  `org.telegram.messenger.web`, the package of the direct APK from telegram.org.
- Every new entry was downloaded and validated end-to-end through the official
  resolver with the normal sources disabled. The bundled offline fallback now
  contains all six apps.

TeraBox, Quetta and Telegram's Play package remain unsupported: TeraBox has no
stable APK URL, Quetta only publishes an `arm64-v8a` APK, and
`org.telegram.messenger` has no official direct APK.

## [3.3.4-rc.13] - 2026-12-01

<!-- prerelease -->
Thirteenth release candidate. 3.3.3 remains the latest stable release. Adds
online official-app sources, starting with Proton Pass.

### Added

- **Official app sources** in Settings → Sources. The supported-app list is
  fetched from the project's online registry, so new direct-link apps can be
  added without an app release.
- Proton Pass is the first entry. The resolver uses the latest official APK
  only when the requested version matches, then falls through to the normal
  sources on a mismatch or failure.
- The registry supports direct HTTPS URLs and optional page + APK-link
  patterns. Hosts are allowlisted and every file still goes through package,
  version and signature validation.
- The registry has an ETag cache and a bundled offline fallback. The official
  source does not appear as a normal row in the Sources tab or source order;
  it only appears in download diagnostics when it is used.

## [3.3.4-rc.12] - 2026-12-01

<!-- prerelease -->
Twelfth release candidate. 3.3.3 remains the latest stable release. Moves the
app to the Material 3 Expressive component set and clarifies the Patches scan.

### Added

- Material 3 Expressive component migration: all dialogs, switches, tonal and
  outlined buttons, and card surfaces now use the Material Components widgets.
  The primary brand CTA keeps its gradient by design.
- Fresh Android 12+ installs default to Material You; existing installs keep
  their saved accent. Dark, AMOLED, Light, System, custom schemes and the accent
  presets still work.
- Single-choice dialogs now use explicit radio rows, and custom-view dialogs
  keep their existing layouts.
- The Patches tab now distinguishes **Patched with a new package name** from
  **Installed (patch status unknown)**. Apps patched in place with the stock
  package name are no longer described as “not patched”.

### Changed

- The app theme now uses `Theme.Material3Expressive.DayNight.NoActionBar`; the
  debug-only Material preview activity was removed.
- Release APK size increased from about 2.03 MB to 3.93 MB due to the Material
  Components resources; R8 and resource shrinking remain enabled.

## [3.3.4-rc.11] - 2026-12-01

<!-- prerelease -->
Eleventh release candidate. 3.3.3 remains the latest stable release. Fixes
Uptodown downloads that stalled on the multi-connection range probe.

### Fixed

- Multi-connection downloads are skipped for Uptodown and APKMirror CDNs. Their
  range probe can stall even when the single-stream URL works, which used to
  consume the whole source turn before the fallback ran. The exact MovieBox
  `4.0.04.1127.03` request used in issue #59 now downloads and validates the
  80.5 MB APK.

## [3.3.4-rc.10] - 2026-12-01

<!-- prerelease -->
Tenth release candidate. 3.3.3 remains the latest stable release. Adds
device-aware Patches sections, split-archive link inspection, complete Dutch
and Turkish translations, and clearer download timeout reporting.

### Added

- Repository sources now accept GitLab and Codeberg/Forgejo repositories in
  addition to GitHub. Existing GitHub `owner/repo` entries keep working.
- The Patches tab has an opt-in **Scan installed apps** toggle. It is off by
  default and only reads installed app packages on the device. Installed apps
  are grouped into **Patched on this phone**, **Installed, not patched**, and an
  optional **Not installed** list. Patched builds that use their own package
  name, such as Morphe YouTube (`app.morphe.android.youtube`), are matched to
  the catalog app, shown with the real installed icon, and marked with a
  **Patched build** chip. A second chip points out when a patch source lists a
  newer compatible APK version.
- The manual-link dialog can inspect a direct APK URL, a split archive, or a
  repository release URL and prefill the package, app name and icon. Sharing an
  APK link to the helper opens the manual-link form prefilled and inspects it
  automatically.
- The Spanish, Dutch and Turkish translations are complete for all current
  strings.

### Fixed

- A failed request that timed out while downloading now says so instead of
  reporting that no standalone APK exists. Uptodown transfers get a longer
  stall window before the helper retries.
- Manual-link inspection no longer mistakes an arbitrary HTTPS file URL for a
  Forgejo repository.

## [3.3.4-rc.9] - 2026-11-30

<!-- prerelease -->
Ninth release candidate. 3.3.3 remains the latest stable release. Fixes the
Morphe-link status and improves APKCube verification guidance.

### Changed

- The APKCube verification hint now explains the hold and Cloudflare steps and
  points to the page’s reload button.
- APKCube challenge waits now time out after 2 minutes instead of 5, so a
  stuck challenge continues to the next source sooner.

### Fixed

- The Morphe Link row no longer shows Failed when its resolver or web-search
  link is what opened APKCube; it now shows OK with an “APKCube link” detail.

## [3.3.4-rc.8] - 2026-11-30

<!-- prerelease -->
Eighth release candidate. 3.3.3 remains the latest stable release. Uses the
APKCube link from Morphe directly and avoids the Uptodown web stall for
TeraBox 4.30.0.

### Changed

- A Morphe resolver or web-search link that points at APKCube now opens the
  exact APKCube version page immediately, before APKMirror, APKPure and
  Uptodown, instead of being rejected as an unsupported fallback.
- The APKCube manual fallback hint now waits 15 seconds before appearing.

### Fixed

- TeraBox 4.30.0 no longer stalls on Uptodown's latest page when the patch
  source already supplies an APKCube link.

## [3.3.4-rc.7] - 2026-11-30

<!-- prerelease -->
Seventh release candidate. 3.3.3 remains the latest stable release. Improves
APKCube recovery and the message shown for APK-only requests.

### Changed

- APKCube now falls back to an explicit “tap Download” hint if the helper
  cannot find and press the page’s Download button within ten seconds.
- Failed APK-only requests now explain that some sources may only have split
  bundles (APKS/XAPK), instead of the generic “no source found an APK”.

### Fixed

- APKCube’s client-side navigation now restarts the download-button watcher on
  each page, so the version page is still handled after the result page.

## [3.3.4-rc.6] - 2026-11-30

<!-- prerelease -->
Sixth release candidate. 3.3.3 remains the latest stable release. Fixes the
Uptodown fallback that could stall on an older TeraBox request.

### Fixed

- Uptodown's WebView fallback is skipped when the requested version is not
  Uptodown's latest. An older request no longer stalls on the latest download
  page, and the remaining sources, including APKCube, can run.

## [3.3.4-rc.5] - 2026-11-30

<!-- prerelease -->
Fifth release candidate. 3.3.3 remains the latest stable release. Fixes a
source-switch race found in rc.4.

### Changed

- Switching to a source that has no match now shows a clear message before the
  helper continues with the remaining sources, instead of only jumping back to
  the top of the source list.

### Fixed

- Switching source during a native multi-connection download now waits for the
  old resolver, including validation, to stop before the selected source
  starts. Previously the old download kept running, updated the
  progress/source row, and could hand off while the new source was showing its
  verification page.

## [3.3.4-rc.4] - 2026-11-30

<!-- prerelease -->
Fourth release candidate. 3.3.3 remains the latest stable release. Includes all
changes from 3.3.4-rc.1 through rc.3, plus the source-switch and APKCube fixes
below.

### Changed

- The WebView engine moved into `WebFlowView` (settings, cookies, ad
  blocking, navigation forwarding, download capture and lifecycle). Page
  decisions still live in `DownloadActivity`.

### Fixed

- Switching the source now starts with the chosen source and continues through
  the rest of the configured order if it fails, instead of stopping after that
  one source.
- Opening the source picker now pauses the active transfer and stops the
  WebView while the dialog is open. Cancelling resumes; choosing a source
  closes the old flow.
- **APKCube downloads work again after the site changed its layout.** The helper
  follows APKCube's new result page, presses its ad-gated Download button, and
  confirms the bundle chooser. APKCube can now ask for a one-time
  press-and-hold check; hold until the ring is full. The helper pauses its
  timeout while that check is open.
- APKCube no longer reloads its page after 30 seconds while a download is
  pending, which could replace a working page with an HTTP 503.
- APKCube's "Adblocker detected" wall no longer blocks downloads: ad blocking
  is disabled for that source, because APKCube refuses to serve files while
  its ads are blocked. Off-site ad links are still blocked.

## [3.3.4-rc.3] - 2026-11-30

<!-- prerelease -->
Third release candidate. 3.3.3 remains the latest stable release. Includes all
changes from 3.3.4-rc.1 and 3.3.4-rc.2.

### Added

- **Settings search now finds individual settings**, not only section cards.
  Action rows open their dialog directly, and switch rows open their section
  with the matching row highlighted.
- **Sources pause after 5 consecutive connection failures.** Missing apps,
  version mismatches, and cancellations do not count. Paused sources show in
  **Source health** with a **Resume** action and are skipped with a visible
  reason in download diagnostics.

### Fixed

- Switching the source during a download now aborts the current transfer
  immediately instead of waiting for the APK to finish.
- Deleting an APK removes every copy the helper keeps — internal/external
  cache, public Downloads, and the custom folder — so it no longer reappears
  under **On this device** until the history entry is also removed.

### Changed

- The APKPure API resolver moved into `ApkPureSource`.
- APKMirror search, app-page, variant, and key-page flows moved into
  `ApkMirrorSource`; version-page selection moved into `ApkMirrorSearch` with
  tests for stable/beta preference, exact versions, and related-app filtering.

## [3.3.4-rc.2] - 2026-11-30

<!-- prerelease -->
Second release candidate. 3.3.3 remains the latest stable release. Includes the
Morphe protocol v3 support from 3.3.4-rc.1.

### Added

- **Downloads search and filters**: search by app, package, version, source,
  or file name; filter **All**, **On device**, and **Missing**; long-press a
  local APK to select several and delete them together. Changing the search or
  filter leaves selection mode so hidden files cannot be deleted by accident.
- **Storage dashboard**: **Settings → Downloads & storage** shows how many
  APKs are cached and how much space they use.
- **Source health**: per-source success counts, success rate, and last result,
  with a Reset action. Source rows show a compact success rate once a source
  has been tried at least three times.
- **Settings search** on the Settings tab and the full settings screen.
- **Share details** on a failed download, using the same sanitized report as
  **Copy details**.
- **Cancel** from the download notification.
- Predictive back on Android 13+ for the main screen and the download screen.
- Wide-screen content is capped at 720dp on the download screen and main tabs.

### Changed

- Morphe request parsing moved into `MorpheRequest`.
- The F-Droid resolver moved into `FdroidSource`, the first source-level
  extraction from `DownloadActivity`.
- Added instrumented protocol 1, 2, and 3 boundary tests for request fields,
  the minimum-SDK gate, and the device build code.

## [3.3.4-rc.1] - 2026-11-30

<!-- prerelease -->
Pre-release build for testing. 3.3.3 remains the latest stable release.

### Added

- **Morphe helper protocol v3 support**: reads the requested form factor,
  device-specific build code, minimum Android SDK, app accent color, and
  Morphe's build-specific web search URL. Older protocol versions still work.
  Requested by [@StarDust-rs](https://github.com/StarDust-rs) in
  [#74](https://github.com/GeneralZyonix/morphe-download-helper/issues/74).
- Prefer the device build code for source searches and validation, reject a
  build that needs a newer Android before downloading it, and try Morphe's
  build-specific web search before the generic fallback. Non-phone builds use
  that search first.
- Use the patch bundle's accent color for the app icon fallback.

## [3.3.3] - 2026-11-29

Fix release for the Downloads tab. 3.3.2 remains the previous stable release.

### Changed

- **Downloads tab redesign**: separated APKs still on the device from the
  download history, added explicit actions for deleting files, removing missing
  history entries, and clearing history, and added a **Removed** badge plus
  history details for entries whose APK is gone.

### Notes

- Users on 3.3.0 or later can update in place.
- Users on 3.2.1, 3.3.0-rc.1, or 3.3.0-rc.2 must export settings, uninstall the
  helper once, install this build, then restore the backup. Full guide:
  [SIGNING.md](SIGNING.md).

## [3.3.2] - 2026-11-29

Patch release adding the Spanish translation to the stable channel. 3.3.1 remains
the previous stable release.

### Added

- **Spanish translation** (`es`), covering the full interface. Requested by
  [@JhthnR](https://github.com/JhthnR) in
  [#73](https://github.com/GeneralZyonix/morphe-download-helper/issues/73). This is a
  first pass and is still being reviewed for correct Spanish.

### Notes

- Users on 3.3.0 or later can update in place.
- Users on 3.2.1, 3.3.0-rc.1, or 3.3.0-rc.2 must export settings, uninstall the
  helper once, install this build, then restore the backup. Full guide:
  [SIGNING.md](SIGNING.md).

## [3.3.1] - 2026-11-26

First stable 3.3.1 release. This includes all changes from 3.3.1-rc.1 and
3.3.1-rc.2.

### Added

- **Manual links** on the Sources tab: map a package to a direct APK/APKM/XAPK/
  APKS HTTPS URL and try it before or after the normal sources. Links are
  matched by package name, validated like every other download, and skipped
  automatically when they fail. Requested by
  [@nightznero](https://github.com/nightznero) in
  [#69](https://github.com/GeneralZyonix/morphe-download-helper/issues/69).
- Each manual link can be enabled, disabled, edited, or removed without changing
  the normal source order. The Sources tab shows FIRST, AFTER, or OFF state.
- **Live DNS checks** can use **AdGuard**, **ControlD**, or a custom HTTPS DoH
  URL. Live lookups use DNS wireformat, so providers that do not support the
  JSON API work too.
- **Turkish translation** (`tr`), covering the full interface. This is a
  maintainer-requested first pass and is still being reviewed for correct
  Turkish.
- The selected DNS provider and custom URL are exported in `helper-settings.txt`.
- Manual link failures are recorded in the download source details, and the
  normal source chain continues.

### Changed

- Renamed **Live AdGuard checks** to **Live DNS checks** and added a provider
  picker under WebView settings.
- Manual link URLs are only included in an exported configuration when secrets
  are explicitly included, because a link can contain a private token. They are
  restored only through the explicit import flow.

### Notes

- Manual links use direct file URLs; this is not a general website scraper.
- Users on 3.3.0, 3.3.0-rc.3 through rc.7, or 3.3.1-rc.1/rc.2 can update in place.
- Users on 3.2.1, 3.3.0-rc.1, or 3.3.0-rc.2 must export settings, uninstall the
  helper once, install this build, then restore the backup. Full guide:
  [SIGNING.md](SIGNING.md).

## [3.3.1-rc.2] - 2026-11-25

<!-- prerelease -->
Pre-release build for testing. 3.3.0 remains the latest stable release.

### Added

- **Manual links** on the Sources tab: map a package to a direct APK/APKM/XAPK/
  APKS HTTPS URL and try it before or after the normal sources. Links are
  matched by package name, validated like every other download, and skipped
  automatically when they fail. Requested by
  [@nightznero](https://github.com/nightznero) in
  [#69](https://github.com/GeneralZyonix/morphe-download-helper/issues/69).
- Each manual link can be enabled, disabled, edited, or removed without changing
  the normal source order. The Sources tab shows FIRST, AFTER, or OFF state.
- Manual link failures are recorded in the download source details, and the
  normal source chain continues.

### Privacy

- Manual link URLs are only included in an exported configuration when secrets
  are explicitly included, because a link can contain a private token. They are
  restored only through the explicit import flow.

### Notes

- Manual links use direct file URLs; this is not a general website scraper.
- Users on 3.3.0, 3.3.0-rc.3 through rc.7, or 3.3.1-rc.1 can update in place.
- The one-time export/uninstall/reinstall migration still applies only to 3.2.1,
  3.3.0-rc.1, and 3.3.0-rc.2.

## [3.3.1-rc.1] - 2026-11-25

<!-- prerelease -->
Pre-release build for testing. 3.3.0 remains the latest stable release.

### Added

- **Live DNS checks** can use **AdGuard**, **ControlD**, or a custom HTTPS DoH
  URL. Live lookups now use DNS wireformat, so providers that do not support the
  JSON API work too.
- The selected provider and custom URL are exported in `helper-settings.txt`.

### Changed

- Renamed **Live AdGuard checks** to **Live DNS checks** and added a provider
  picker under WebView settings.

### Notes

- Users on 3.3.0 or 3.3.0-rc.3 through rc.7 can update in place.
- The one-time export/uninstall/reinstall migration still applies only to 3.2.1,
  rc.1, and rc.2.

## [3.3.0] - 2026-11-23

First stable 3.3.0 release. This includes all changes from 3.3.0-rc.1 through
3.3.0-rc.7.

### Added

- **Manual APK import** when automatic sources fail.
- **Mobile-data policy**: Ask, Wi-Fi only, or Always allow.
- **File details and history actions**: SHA-256, package, version, source URL,
  signing certificate, share, and copy source link.
- **WebView toolbar**: Reload, open in browser, and copy page URL.
- **Automatic update check interval**: 6 hours, 12 hours, 24 hours (default),
  3 days, or 7 days, with a background alarm that reschedules after reboot.
- **Dutch translation**, with English fallback until community review is done.
- Type-aware version badge: **RC**, **BETA**, **ALPHA**, **PRE**, or **R**.

### Changed

- Update channels are now **Stable only** and **Include release candidates**.
- Settings section **Downloads & storage** groups downloads and storage options.
- **Download pages** is now **WebView settings**.
- The multi-connection description is configurable from 2 to 32 connections.
- The default automatic update check is **24 hours**.

### Fixed

- Shizuku self-update no longer times out.
- Stable builds no longer see pre-releases from the changelog.
- APKMirror variant selection respects the minimum Android version.
- Resolver APKMirror links choose the requested build and are credited to the
  Morphe link row.
- APKMirror search skips unrelated results and no longer accepts a version match
  without an app/package match.
- Long accent names shrink instead of wrapping mid-word.
- Dutch Downloads wording, source-switch label, connection labels, and
  **Material You** naming are corrected.

### Migration

- Users on **3.2.1 or older** must export settings, uninstall once, install
  3.3.0, then restore. Those builds used temporary CI keys.
- Users on **3.3.0-rc.3 through rc.7** can update in place with the permanent key.

## [3.3.0-rc.7] - 2026-11-23

<!-- prerelease -->
Pre-release fix build for testing. This is not the latest stable release.

### Changed

- Dutch: the source-switch action now reads **Wissel bron** and the button can
  grow for longer translations instead of clipping the second line.
- The APKMirror verification note now explains that a CAPTCHA must be completed
  manually and cannot be bypassed by the helper.

### Fixed

- A Morphe link that resolves to APKMirror and needs WebView verification is now
  credited to the **Morphe link** row instead of the APKMirror row.
- Resolver APKMirror links are rechecked against the release page so the
  requested build is chosen even when the link points at another build.
- APKMirror search now skips unrelated results instead of opening a provider
  page for the wrong app.
- A matching version string alone no longer makes an unrelated APKMirror result
  look plausible.

### Notes

- This is a fix build for rc.6. Users on rc.3 through rc.6 can update in place
  with the same permanent signing key.
- The one-time export/uninstall/reinstall migration still applies only to 3.2.1,
  rc.1, and rc.2.

## [3.3.0-rc.6] - 2026-11-22

<!-- prerelease -->
Pre-release fix build for testing. This is not the latest stable release.

### Changed

- Renamed the **Download pages** settings section to **WebView settings**.
- The multi-connection description no longer claims a 4-connection limit. The
  configured maximum can be 2, 4, 8, 16, or 32.
- Dutch: the Downloads screen now says **Recente downloads** instead of
  **Recente overdrachten**, connection counts use **verbindingen** instead of
  **aansluitingen**, and **Material You** stays untranslated.

### Fixed

- Long accent names such as **Zonsondergang** now shrink to fit on one line
  instead of wrapping mid-word.
- APKMirror variant selection now respects the minimum Android version. When a
  version offers an Android 8 universal build, it is chosen on Android 8 instead
  of an arm64 build that requires Android 10.

### Notes

- This is a fix build for rc.5. Users on rc.3, rc.4, or rc.5 can update in place
  with the same permanent signing key.
- The one-time export/uninstall/reinstall migration still applies only to 3.2.1,
  rc.1, and rc.2.

## [3.3.0-rc.5] - 2026-11-22

<!-- prerelease -->
Pre-release build for testing. This is not the latest stable release.

### Added

- **Automatic update check interval**: choose every 6 hours, 12 hours,
  24 hours (default), 3 days, or 7 days. A background alarm runs the check at
  that interval, reschedules after each run and after reboot, and is cancelled
  when **Check for updates** is turned off.
- **Dutch translation** (`nl`), covering the full interface. This is a
  maintainer-approved first pass and is still being reviewed for correct Dutch.

### Changed

- The Home version badge is now type-aware: **RC** for release candidates,
  **BETA**, **ALPHA**, **PRE**, or **R** for a stable release.
- The update selector now says **Include release candidates** instead of
  **Include pre-releases**. It still accepts any GitHub pre-release marker.
- New installs default to a **24-hour** automatic update check instead of the
  previous 6-hour in-app throttle.

### Notes

- Already on rc.3 or rc.4? This build uses the same permanent signing key, so it
  installs in place. The one-time export/uninstall/reinstall migration still
  applies only to 3.2.1, rc.1, and rc.2.

## [3.3.0-rc.4] - 2026-11-22

<!-- prerelease -->
Pre-release build for testing. This is not the latest stable release.

### Changed

- Renamed the **Storage** settings section to **Downloads & storage**.
- Grouped **Mobile data**, multi-connection downloads, and maximum connections
  under **Downloads**.
- Grouped download folder, retention, cleanup, and delete-all under **Storage**.

### Notes

- Already on rc.3? This build uses the same permanent signing key, so it installs
  in place. The one-time export/uninstall/reinstall migration still applies only
  to 3.2.1, rc.1, and rc.2.

## [3.3.0-rc.3] - 2026-11-22

<!-- prerelease -->
Pre-release build for testing. This is not the latest stable release.
This is the first build signed with the permanent release key.

### Added

- **Manual APK import**: when automatic sources fail, choose an APK, APKS, XAPK,
  or APKM you downloaded yourself. It is validated against the request and handed
  to Morphe through the normal path.
- **Mobile-data policy**: Ask on mobile data, Wi-Fi only, or Always allow.
  Wi-Fi only shows a one-time override button and applies before every source,
  including the Uptodown WebView.
- **File details**: SHA-256, package, version, version code, source URL, and the
  signing certificate for downloads in the Downloads tab. If the app is installed,
  the certificate is compared for information only; a difference is expected when
  the installed app is patched, so it never blocks the hand-off.
- **WebView toolbar**: Reload, open in browser, and copy page URL on verification
  pages.
- **History actions**: file details, share file, and copy source link.

### Changed

- **Update channels are now Stable only and Include pre-releases.** Auto is
  removed. Existing Auto users are migrated once to Stable only, or to Include
  pre-releases if they are already on a pre-release build.
- **Include pre-releases** still installs a newer stable release when it is the
  newest version, and the channel stays selected afterwards.
- The release notes and source labels now use the existing download history
  source URL for new downloads.

### Fixed

- Stable installs no longer see pre-releases from the changelog.
- Shizuku self-update no longer times out because R8 keeps the user-service class.

## [3.2.1] - 2026-11-22

### Fixed

- Share log now attaches the sanitized log as a `.txt` file and opens the
  system share sheet. Sharing the full log as intent text could fail silently
  on large logs.
- APKMirror no longer treats its own installer promotion
  (`com.apkmirror.helper.prod`) or a download page as a package mismatch. The
  false mismatch aborted valid Cloudflare verification before the download
  could continue.
- Removed the height-changing header collapse on scroll. Slow scrolling could
  fight the layout and glitch the screen; fast scrolling did not. Tab headers
  now stay fixed without changing height.

### Changed

- Moved the Help question-mark button into the sticky Home header.
- Removed the duplicate “Developer of Morphe Download Helper” line. The
  developer block now shows only “Developed by GeneralZyonix”.
- Restored the GZ GitHub avatar in the developer block; tapping it opens the
  GitHub profile.

## [3.2.0] - 2026-11-21

### Added

- App icons and source avatars in the Patches tab, loaded from the upstream
  index with gradient-monogram fallbacks and on-disk caching.
- The stars badge is always visible at the end of each source card and uses the
  theme gradient instead of scrolling with the other chips.
- French translation parity at 802/802 strings with 0 placeholder mismatches,
  including the new Patches, icon, quick-section, and relative-date strings.
- Patches quick sections for **Installed with patch sources**, **Popular apps**,
  and **Recent** apps.
- Source trust details: descriptions, stars, relative update times, and a menu
  to view the repository, copy the add-source link, or report the source.
- Tap a source's patch count to see patch names and target versions on demand.
  Details are stored in a separate cached index so the main catalog stays small.
- Patch search accepts common abbreviations and ignores punctuation and spacing,
  with a clear button and keyboard search action.
- Automatically scroll the expanded app into view.
- **Test sources** on the Sources tab now offers enabled-only or all sources and
  runs up to two checks at a time.
- Collapsing sticky tab headers with a divider under the header.

### Changed

- Catalog refreshes compare `dataHash` and preserve scroll, search, and expanded
  state when the data did not change.
- Relative dates now follow the app language instead of the system locale, with
  explicit minutes/hours/days strings.
- Added a retry action when the catalog check fails.
- Increased Patches chip text and per-source Test touch targets for readability
  and accessibility.
- Enabled R8 minification and resource shrinking for release builds. The icon APK
  dropped from about 3.63 MB to about 1.66 MB.
- Added a tag-driven release workflow that runs unit tests, builds both flavors,
  writes checksums, and publishes the GitHub release.
- Added a Patches instrumentation test with a fake catalog.

## [3.1.0] - 2026-11-21

### Added

- A **Patches** tab between Sources and Downloads. Search an app, expand it
  inline to see which community patch sources currently support it, review each
  source's official/community status, patch count, and last update, then hand the
  source to Morphe's add-source screen scoped to that app.
- Sort sources by recommended order, name, last update, or most patches, and
  filter the expanded list to official sources only.
- A compact app-aware catalog generated from Awesome Morphe's `bundles.json`.
  The same index is refreshed hourly by a GitHub Actions workflow.
- ETag revalidation on tab open and a mandatory network re-check before adding a
  source, with a 30-day hard stale limit. No offline catalog is bundled.
- Attribution to Awesome Morphe and the upstream indexes.
- App monograms in the Patches results use the same theme gradient as the
  Settings section icons.

### Changed

- Removed the redundant **General** Settings section. Its language and launcher
  icon information now live in **Appearance**, so there is only one Appearance
  entry and one theme editor.
- Removed the Appearance preview card. Theme, accent, and navigation changes are
  visible on the screen immediately; the compact **Current** summary remains.
- Release and Reddit links on Home now have icons, Help is a compact
  question-mark button, and Updates has more space before the Shizuku options.
- Tag headers on every shell tab now stay fixed while the page scrolls.
- **Test all sources** is back on the Sources tab. Each source row keeps its
  detailed result (HTTP status, error, or API detail) and relative time, instead
  of a summary count. The duplicate Test all button was removed from
  Settings → Sources.
- The Patches hotbar slot is now shown by default. Existing custom hotbar orders
  gain it before Downloads.

## [3.0.4] - 2026-11-21

### Changed

- Replaced the fullscreen glyph on the Sources tab and compact Sources sheet
  with an advanced-settings gear, since the action opens advanced source
  options rather than a second source list.

## [3.0.3] - 2026-11-21

### Changed

- Consolidated source editing on the Sources tab. Settings → Sources now
  contains only Fast source checks, Test all, the Appteka warning, and GitHub
  apps.
- Added a per-source Test action to the Sources tab.

### Fixed

- Source reset is available on the single source editor, and the reset icon is
  now a properly centered standard glyph.
- Re-tapping the active Sources or Downloads tab no longer rebuilds the page and
  replays the slide.
- Corrected the 3.0.2 note that claimed the full Sources settings already had a
  reset button.

## [3.0.2] - 2026-11-21

### Added

- Reset-to-default action on the Sources tab and in the compact Sources sheet.

### Changed

- Appearance now sits between General and Updates in Settings.
- Back from any tab returns to Home; Back on Home exits the shell.
- Removed the redundant **Done** button from Appearance; changes already apply
  immediately and Back returns to the shell.

### Fixed

- APKCube now shows its description on the Sources tab.
- More spacing between the Current chip and the Preview card in Appearance.

## [3.0.1] - 2026-11-21

3.0.1 is a patch release on top of the 3.0.0 Expressive redesign.

### Added

- Hotbar tabs can be reordered in Appearance. The default order is Home,
  Sources, Downloads, and Settings. The Patches tab is reserved between Sources
  and Downloads for the upcoming patch-source search.

## [3.0.0] - 2026-11-20

3.0.0 is a full Material 3 Expressive redesign. Morphe is now the only home
design, and every screen shares its gradient language. It includes everything
from the 2.4–2.7 pre-release series and replaces 2.3.10 as the latest stable
release.

### Added

- **Full Expressive redesign:** Home, Downloads, Sources, Settings, Guide,
  Update, Appearance, and the download/failure screens use Morphe gradient
  hero cards, display typography, tonal surfaces, and sheet motion.
- **Four-tab Morphe shell:** Home, Downloads, Sources, and Settings with a
  floating pill navigation bar and horizontal page slides.
- **Downloads:** persisted history of the last 40 hand-offs, current APKs from
  the cache and public `Downloads/Morphe Helper` folder, and delete-all in the
  tab header.
- **Sources:** an in-shell source list with live toggles, ordering, and a
  full-settings shortcut.
- **Settings:** in-shell section cards with gradient tiles. Each section opens
  in a sheet over the shell, and the handle drags to dismiss.
- **Helper log:** one action sheet with Share, Copy, Save, Preview, Report,
  Suggest, and Clear. Every export is sanitized first; Save uses the system
  file picker.
- **Guide, Update, Download, and Appearance:** Morphe gradient backgrounds,
  display headers, and gradient update/step tiles.
- **Download failure:** a dedicated error hero with Retry all, Retry failed,
  Switch source, Copy details, Edit sources, Open download page, and Close,
  followed by a source-attempt diagnostics card.
- Help dialog, developer links, shared-link import, and update checks in the
  new shell.

### Changed

- The Classic home screen is removed; Morphe is the launcher entry point and
  the only home design.
- The Appearance **Design** switch is gone. Legacy `design_style` values are
  removed on first launch.
- Notification permission, cleanup, launcher-icon state, and update checks now
  run in the shell.
- The redundant **Done** and **Open all settings** buttons are removed.
- The redundant close button on Home is removed; system back exits the shell.
- Delete-all moved from Home to Downloads.
- The hero action is tinted from the selected accent instead of staying white.

### Fixed

- Dark / AMOLED / Light / System, accents, custom schemes, and Material You
  reapply when returning to the shell.
- Vertical scrolling works from cards and buttons, and the last row clears the
  floating navigation bar.
- Source toggles and ordering, Test all, Check now, Update mode, Shizuku, and
  other settings update in place without closing the sheet.
- Log exports are sanitized across Share, Copy, Save, Preview, and GitHub
  reports.

### Upgrade notes

- Upgrading from 2.3.10 or any 2.7.x build keeps app data and settings.
- 2.7.0 predates the pre-release flag; install 2.7.2/2.7.3 or later once if you
  were relying on Auto from that build.
- The release APKs are still signed with the Android debug key for sideloading
  and are non-debuggable.

## [2.7.3] - 2026-11-20

2.7.3 finishes the in-place settings work across Storage, Security, and Backup.

### Fixed

- **Storage:** Maximum connections updates the row directly; keep-downloads retention, download folder, custom folder, and storage permission changes rebuild the Storage sheet in place instead of reloading Settings.
- **Security:** VirusTotal detection action, quota behaviour, and API key save/clear rebuild the Security sheet in place.
- **Backup:** Creating or deleting the settings file rebuilds the Backup sheet in place.

### Notes

- Language changes and bulk settings import still reload intentionally.
- 2.7.0 predates the pre-release flag, so Auto update on 2.7.0 cannot see 2.7.1+. Install 2.7.2/2.7.3 manually once.

## [2.7.2] - 2026-11-20

2.7.2 finishes the in-place settings changes and tightens the quick Source
Manager sheet.

### Fixed

- **No sheet reopen after a settings change:** source toggles and reordering,
  Test all completion, **Check now**, Update mode changes, and Shizuku package
  changes now rebuild the open section in place and preserve scroll.
- **Bottom border in the quick Sources sheet:** navigation-bar contrast/divider
  is removed so the sheet no longer shows a white line at the bottom.

### Changed

- **Quick Source Manager header:** now says **Sources**, with the same bundle
  icon as the Settings section. The hint text scrolls with the list, and the
  sheet is slightly shorter.

### Notes

- 2.7.0 predates the pre-release flag, so Auto update on 2.7.0 cannot see 2.7.1
  or 2.7.2. Install 2.7.1/2.7.2 manually once; later pre-releases are detected
  automatically.

Thanks to [@ran-some](https://github.com/ran-some) for the feedback
([#61](https://github.com/GeneralZyonix/morphe-download-helper/issues/61)).

## [2.7.1] - 2026-11-20

2.7.1 makes settings changes apply in place instead of closing and reopening
the bottom sheet, adds the pre-release/release badge, and adds a stable or
pre-release update channel.

### Added

- **P/R version badge:** the helper version chip shows a rounded **P** badge on
  pre-release builds and a green **R** badge on stable builds. The badge has a
  TalkBack description.
- **Update channel:** Settings → Updates now offers **Auto**, **Stable only**,
  and **Pre-release**. Auto follows the installed build; Pre-release lets a
  stable build opt into pre-release versions.
- **Compact quick Source Manager:** a full-screen icon opens the full Settings
  Sources sheet, and a close icon dismisses the quick sheet. The extra Test all,
  Full source settings, and Done buttons were removed; changes apply
  immediately.

### Fixed

- **Settings sheet no longer reopens after a setting change:** source toggles,
  source reordering, test-all completion, and update-channel changes update in
  place and keep the sheet open. Source changes preserve the sheet scroll
  position.

### Changed

- The main action is now labelled **Open Morphe Manager**.

Thanks to [@ran-some](https://github.com/ran-some) for the update-channel and
quick-source-sheet ideas
([#61](https://github.com/GeneralZyonix/morphe-download-helper/issues/61)).

## [2.3.10] - 2026-11-18

2.3.10 makes diagnostic log exports safe to share by default and adds a
sanitized preview before copying or posting.

### Security

- **Sanitized log exports:** Share log, Copy log, Save log, GitHub reports, and
  saved full-log copies now go through one sanitizer. It redacts GitHub tokens,
  Bearer/Basic auth, Authorization and Cookie headers, password/API-key
  assignments, signed URL query parameters, Uptodown/winudf signed paths, JWTs,
  private keys, local IPv4/IPv6 addresses, and email addresses. Thanks to
  [@neverknownlolz-lab](https://github.com/neverknownlolz-lab) for the report
  ([#55](https://github.com/GeneralZyonix/morphe-download-helper/issues/55)).
- **Preview sanitized log:** the Helper log card can show the exact redacted
  text before it is copied or shared.
- The raw log stays in app-specific storage for debugging; only sanitized
  copies are exported.

### Changed

- Full GitHub reports now save `helper-sanitized.log` in
  Downloads/Morphe Helper instead of the raw log.

## [2.3.9] - 2026-11-18

2.3.9 fixes APKMirror verification and wrong-page handling, makes retries escape
the negative cache cleanly, and tidies the main screen with a collapsible log
card and GitHub links.

### Added

- **Collapsible Helper log:** the log card on the main screen is collapsed by
  default. Tap the header to reveal Share, Copy, Save, Clear, **Report a bug on
  GitHub**, and **Suggest a feature on GitHub**. Thanks to
  [@IkoMosiEntertainmentHub](https://github.com/IkoMosiEntertainmentHub) for the
  request ([#50](https://github.com/GeneralZyonix/morphe-download-helper/issues/50)).
- **Feature request link:** the log card opens the repository's feature request
  template directly.

### Fixed

- **APKMirror verification on blocked or timed-out HTTP requests:** the helper
  now opens the APKMirror WebView when its HTTP client times out, cannot
  connect, or is blocked, instead of silently marking the source failed. This
  gives Cloudflare a chance to show the verification page on networks where the
  background HTTP request fails. Thanks to
  [@zennki-arch](https://github.com/zennki-arch) for the log
  ([#51](https://github.com/GeneralZyonix/morphe-download-helper/issues/51)).
- **APKMirror wrong-app pages:** the verification WebView now checks the page's
  Play package and fails the source before downloading if it does not match. A
  cached app page is also dropped when the requested version is missing, so a
  wrong search result cannot poison later requests.
- **Negative-cache skip messages:** skipped sources no longer wrap their own
  reason (`Skipped: recent not found (Skipped: ...)`) or re-record the same
  result. They stay in the report so **Retry failed sources** can bypass the
  cache.

## [2.3.8] - 2026-11-17

2.3.8 finishes the source-speed work with APKPure/Uptodown prefetch and a
short-lived negative-result cache, and adds per-source timings. Everything from
2.3.7 is included.

### Added

- **APKPure and Uptodown metadata prefetch:** both resolve alongside APKMirror,
  F-Droid, and Aptoide. Neither is waited on; if the prefetch is not ready, the
  source uses its normal path.
- **Negative-result cache:** definitive “not found” results are remembered for
  two hours and skipped with a visible reason. **Retry all sources** and **Retry
  failed sources** bypass the cache. Transient failures such as timeouts, 403/429,
  and Cloudflare challenges are never cached.
- **Per-source timings** in the final report and diagnostics list.

### Changed

- The Fast source checks description now names APKPure/Uptodown and explains that
  source order is still respected.
- The multi-connection description now states that APKMirror stays single-stream.

## [2.3.7] - 2026-11-17

2.3.7 prefetches HTTP source metadata while the earlier sources run. Everything
from 2.3.6 is included.

### Added

- **Request-scoped metadata prefetch:** APKMirror search, F-Droid, and Aptoide
  lookups start alongside the first source and are reused when those sources are
  reached. A prefetch is never waited on; if it is not ready, that source makes
  its normal request.
- Mobilism no-match resolution improved from **3.7s** to **2.8s** on the emulator.

## [2.3.6] - 2026-11-17

2.3.6 adds a validated local-cache fast path for repeat requests. Everything
from 2.3.5 is included.

### Added

- **Local cache fast path:** an exact repeat request for a package, version, and
  build code now revalidates and returns the helper’s existing APK instead of
  resolving and downloading it again. A hit took **135 ms** in testing.
  **Retry all sources** and **Retry failed sources** bypass the cache.

## [2.3.5] - 2026-11-17

2.3.5 speeds up source resolution and large downloads, makes the optional settings
file opt-in, and finishes the GitHub search improvements. Everything from 2.3.4
is included.

### Added

- **Fast source checks** (Settings → Sources, on by default): APKPure's API and direct
  endpoints are probed together, APKCube's server-rendered no-match page is checked in
  the background before opening its WebView, and unrelated APKMirror search results are
  rejected before their app page is fetched.
- **Create settings file** and **Delete settings file** in Settings → Backup for users
  who want the editable `Downloads/Morphe Helper/helper-settings.txt` or want to stop
  syncing and remove it.
- **Multi-connection downloads are on by default** for files of 5 MB and larger when the
  server supports HTTP Range. APKMirror stays on the single-stream path because its
  download endpoint rejects the range probe.
- GitHub package-name and app-name searches now run together.

### Changed

- `helper-settings.txt` is no longer created automatically on startup or when a setting
  changes. This keeps it out of Downloads and recent files for new installs. Existing
  files are still applied and kept in sync; deleting the file stops syncing and it is
  not recreated. The old icon toggle no longer needs the file because the icon and
  no-icon builds are separate.

## [2.3.4] - 2026-11-15

2.3.4 makes skipped sources explain themselves and detects APKCube no-match
pages even when the message appears only briefly. Everything from 2.3.3 is
included.

### Added

- Updated the French translation with all missing strings, including the build
  name chip, skipped-source state, and APKCube messages. Thanks to
  [@foXaCe](https://github.com/foXaCe) for the translation update.

### Changed

- The main-screen helper chip now shows the installed build:
  `Helper v2.3.4 · Icon` or `Helper v2.3.4 · No icon`.
- Automatic GitHub search requires a version again. When Morphe supplies no
  version, the GitHub row shows **NO VERSION** with the reason, and the report
  records `SKIPPED - No version supplied for automatic search` instead of
  leaving GitHub looking like an untried source. Remembered and pinned GitHub
  repositories are still tried.

### Fixed

- APKCube “app not found” / “no match” pages are detected as soon as the page
  renders the result, including a message that appears briefly before the page
  reloads. The helper no longer depends on `onPageFinished` or a two-second poll
  for these pages, so a verification/reload loop cannot hold the WebView until
  the timeout.

## [2.3.3] - 2026-11-15

2.3.3 replaces the launcher-icon toggle with two installable builds. Everything
from 2.3.2 is included.

### Added

- **Icon build** (`...-universal.apk`): the launcher entry is always enabled.
  The icon appears immediately after installation and is never hidden.
- **No-icon build** (`...-universal-noicon.apk`): the launcher entry is always
  disabled. There is no app-drawer icon; open the helper from Morphe or Android
  Settings → Apps → Morphe Download Helper → Open.

### Changed

- The **Show app icon** toggle and its confirmation dialog are gone. Settings
  now shows which launcher behavior the installed build uses.
- The in-app updater downloads the asset for the installed variant, so an icon
  build never updates itself into the no-icon build (or the reverse).

### Fixed

- GitHub-only apps are now found by searching the package name in repository
  READMEs as well as the app name. This handles repositories renamed after the
  patch was written, such as Myspoti → Orpheon.
- GitHub release assets named with `ARMv8`/`ARMv7` are now scored for the
  device ABI instead of falling back to the first asset.
- APKCube “no match” / “package isn’t in the catalog” pages are detected
  immediately. The helper marks APKCube as failed and continues with the next
  source instead of waiting for the WebView timeout.

### Notes

- Android 10+ cannot support both an icon that is visible immediately after
  install and cleanly hidden later by the same package. The two builds are the
  clean way to offer both behaviors.

## [2.3.2] - 2026-11-15

2.3.2 adds a GitHub report flow, a cleaner main screen, fixes the fresh-install
launcher icon, and continues past failed WebView sources. Everything from
2.3.1 is included.

### Added

- **Report on GitHub** in the Helper log section. The user can choose a short
  report with recent log lines or the full log. Reports open a pre-filled
  GitHub issue with the helper version, Morphe version, device, target app, and
  redacted log. Full logs are copied to the clipboard and saved to Downloads
  for pasting or attaching.
- Morphe's installed version and the helper version are shown in theme-aware
  pills at the top of the main screen. The Morphe pill is red with a 🚫 marker
  when Morphe is missing.

### Changed

- The Helper log actions now sit above About, inside their own card.
- **Share log** has a subtle accent tint; Copy, Save, and Clear stay neutral.
- The helper version is no longer shown as plain text at the bottom.

### Fixed

- A fresh install now shows the launcher icon immediately instead of waiting
  for the first app launch. The hide-icon confirmation notes that some
  launchers may keep an old home-screen shortcut.
- If a verification WebView times out, errors, or cannot capture a download,
  the helper now records that source as failed and continues with the next
  enabled source. It no longer ends the whole resolution at the WebView. The
  report keeps every attempt, so the final result shows which sources were
  skipped and which one succeeded.

## [2.3.1] - 2026-11-15

2.3.1 is a bug-fix patch for APKPure split downloads and for downloads that
stall while resuming. Everything from 2.3.0 is included.

### Fixed

- APKPure split requests (`xapk`, `apkm`, `apks`) now use the direct XAPK
  endpoint first. This works for build IDs outside the API's latest-20 list and
  never falls back to APKPure's standalone APK, which is only `base.apk` for
  split apps and cannot be installed.
- The APKPure API asset picker now refuses standalone APK assets for split
  requests.
- APKPure's `apkpure://install-app` link is intercepted in the verification
  WebView and replaced with the direct download URL instead of failing with
  `ERR_UNKNOWN_URL_SCHEME`.
- A download that stalls after partially completing now makes one clean retry
  from 0 bytes if the resumed Range request also fails. This avoids looping on
  a CDN resume path that never returns headers (seen with Uptodown downloads on
  some cellular/NAT64 connections).
- A Morphe resolver link to Uptodown no longer jumps ahead of the configured
  source order. Uptodown is tried at its configured position, and its API and
  WebView fallback still apply.

Verified with Instagram `452.1.0.53.64` (`385811006`): the helper downloads the
full 147,825,243-byte XAPK and validates the package, version name, and version
code.

## [2.3.0] - 2026-11-15

2.3.0 adds Uptodown as a first-class API source, groups the log actions with
icons, adds Save log and Help, and ships a non-debuggable release build signed
with the existing key so current installs can update in place.

### Added

- **Uptodown API source:** the helper resolves the app ID, exact version, file
  ID, direct CDN URL, and SHA-256 through Uptodown's mobile eAPI. The file is
  verified before hand-off. If the API fails, the existing in-app verification
  page is still available as a fallback.
- **Save log:** saves `helper.log` through Android's document picker.
- **Help & troubleshooting** dialog covering logs, Play Protect, Uptodown
  verification, app icons, and sources.
- **Source type badges** (`DIRECT`, `API + WEB`, `WEBVIEW`, `RESOLVER`) and a
  per-source **Test** action in Settings.
- **SHA-256 and build-check lines** in the download result report.
- **Non-debuggable release builds** signed with the existing debug certificate,
  so they install over previous versions without losing data.

### Changed

- Uptodown is now in the ordered source list and can be reordered or disabled
  like any other source. The separate non-draggable fallback row is gone.
- The main screen groups **Share log**, **Copy log**, **Save log**, and
  **Clear log** in one 2x2 action group, with share/copy/save/delete icons.
- The log area explains that the log is a file and is not displayed in-app.

### Notes

- Play Protect warnings were not caused by a signing or manifest change:
  v2.2.2 and v2.2.3 use the same certificate, permissions, target SDK, and
  signature schemes. The release build is now non-debuggable to test whether
  that removes the warning; the signing key is unchanged.

## [2.2.4] - 2026-11-15

2.2.4 adds a Copy log action so users can paste the diagnostic log into an
issue without dealing with the Android share sheet or file attachments.

### Added

- **Copy log** button on the main screen, next to **Clear log**. It copies the
  current log to the clipboard (newest 300k characters) and shows a clipboard
  preview. This is useful when the share sheet has no GitHub/Files target or
  when the user cannot attach a `.log` file.

### Notes

- The Play Protect warning on v2.2.3 is not caused by a signing or manifest
  change. v2.2.2 and v2.2.3 use the same debug certificate
  (`f3ce4224...`), the same permissions, and the same `targetSdkVersion`.
  Play Protect warns for new sideloaded APK hashes that it has not scanned
  before; tap **More details → Install anyway**. The helper is distributed
  outside the Play Store and is debug-signed.

## [2.2.3] - 2026-11-15

2.2.3 restores the Uptodown fallback entry, makes the Uptodown verification
flow tolerate real user taps, and adds real icons for apps that are not
installed.

### Fixed

- **Uptodown missing from Sources:** the separate "Uptodown fallback" row is
  back in Settings and the quick Sources dialog. It is intentionally not
  draggable: Uptodown is not a catalogue search source, it only opens when a
  Morphe resolver/fallback link points to an Uptodown page. The row has its own
  toggle, health status, and "Test all sources" coverage.
- **Uptodown downloads timing out:** Uptodown's Download button needs a real
  user tap to obtain a Cloudflare Turnstile token; a programmatic click does
  not count. The helper no longer auto-reloads the page or triggers the 30s
  ad-block reload while the user verifies, shows the verification hint after
  3 seconds, and gives the page 3 minutes before timing out. A failed native
  download retries once with a fresh Uptodown URL instead of giving up.
- **Icons for uninstalled apps:** when an APK is resolved from APKMirror, its
  app-page icon is cached and shown while the download is still running. After
  a plain APK is downloaded, its real icon is extracted and cached for future
  requests. The helper no longer falls back to a letter placeholder when one of
  these icons is available.

### Notes

- Android/One UI does not expose the active icon pack for a package that is not
  installed, so the helper cannot guarantee the custom icon-pack artwork in
  that case. It now uses the source/APK icon instead of a generic initial
  whenever possible.
- Uptodown remains a WebView fallback; it is not part of the ordered catalogue
  and cannot be moved above or below the searchable sources.

## [2.2.2] - 2026-11-15

2.2.2 fixes launcher-icon hiding and the notification status-bar icon, restores
direct APKMirror resolution for many apps, and speeds up the APKMirror WebView.

### Fixed

- Hiding the launcher icon no longer leaves Android's synthetic "app info"
  shortcut in the app drawer. The launcher alias now starts disabled in the
  manifest and is enabled when the app runs, after an update, or after a boot.
  On a fresh sideload, open the app once with the installer's **Open** button to
  make the icon appear.
- The notification status-bar icon now uses a dedicated transparent monochrome
  drawable with a new resource name. This removes the old solid app-icon square
  and bypasses Android's cached notification icon.
- APKMirror search now uses the WordPress `?s=` endpoint, which is not
  Cloudflare-challenged for many apps, instead of the advanced
  `post_type=app_release` endpoint that returned 403. Direct HTTP downloads work
  again for apps such as YouTube, TikTok, Telegram, Netflix, and Google Play.
- APKMirror search results are scored by app slug, app name, and package
  tokens, and the selected app page is checked against its Play Store package
  before downloading. This avoids developer-name collisions and "latest
  uploads" entries.
- APKMirror app pages are cached per package. Repeat downloads open the app
  page directly and skip the search.
- APKMirror WebView keeps its cache and cookies, so Cloudflare clearance and
  challenge assets are reused instead of forcing a fresh verification.
- Version validation ignores a trailing parenthetical build suffix such as
  `9.3 (1003616371)` when the base version matches.

### Changed

- The APKMirror WebView fallback recognizes `?s=` search URLs and can resume
  from a cached app page.

## [2.2.1] - 2026-11-14

2.2.1 hotfix: launcher icon after install/update, APKCube source test,
GitHub badge layout, and the Sources WebView hint.

### Fixed

- The launcher icon now appears immediately after a fresh install or a
  sideloaded update. The alias starts enabled, and the "Show app icon" setting
  still hides it when turned off.
- "Test all sources" now includes APKCube and reports its host as reachable
  instead of "Unknown source". A Cloudflare 403/429 is shown as a verification
  page rather than a source failure.
- Long GitHub app names now ellipsize so the USER/AUTO badge and the
  share/remove actions keep their layout.

### Changed

- The Sources WebView hint now mentions APKCube.

## [2.2.0] - 2026-11-14

2.2.0 adds APKCube, GitHub source sharing/import, challenge-aware WebView
resolution, and configurable segmented downloads.

### Added

- APKCube is available as a dedicated download source with its own source
  toggle, order entry, health status, and download-screen row. The helper opens
  the requested build and ABI on APKCube; after the page's verification and
  download action, the file is downloaded and validated locally.
- GitHub repository links can be shared into the helper from Android's share
  sheet. The Sources screen opens with the repository and package prefilled.
- GitHub sources can be shared from their row, and Obtainium/ObtainX JSON
  exports can be imported from Settings → Sources. GitHub entries become user
  sources; unsupported entries are skipped.
- Multi-connection downloads now expose a configurable maximum of 2, 4, 8, 16,
  or 32 connections in Settings → Web pages. The count is capped by file size.

### Fixed

- Opening Sources from the main screen no longer flickers or shows a black
  screen on devices where the helper is exempt from battery optimization. The
  Sources-only screen skipped battery-state initialization, so it recreated
  itself endlessly.
- APKMirror release pages now choose a variant by the requested build code.
  Every row carries a `BUNDLE` badge, which was previously mistaken for the
  archive type, so the helper fell back to the first variant and downloaded
  the wrong build.
- APK requests no longer download the full split bundle from APKMirror when
  split archives are not allowed; the base APK is requested instead.

### Changed

- WebView source resolution now detects verification challenges and logs the
  `READY`, `CHALLENGE`, `CHALLENGE_CLEARED`, and `STALLED` states. While a
  challenge is open, the watchdog, ad-block retry, and Uptodown reload are
  suspended. Uptodown is reloaded only after a stalled page, and click/poll
  delays were reduced. A challenge that stays open for five minutes now fails
  cleanly instead of waiting forever.
- Segmented downloads now use HTTP/1.1 and a 4 MiB chunk work queue instead of
  fixed-size splits. Failed chunks resume from their written offset, 403/429/5xx
  responses back off before retrying, and a failed segmented download falls
  back to a single stream.
- When a Morphe fallback link resolves to an incompatible APKMirror build, the
  APKMirror source is no longer marked exhausted. It is tried independently
  with its own catalogue search before the helper moves on.

## [2.1.2] - 2026-11-14

2.1.2 hotfix: avoid downloading an incompatible APKMirror WebView build.

### Changed

- APKMirror WebView pages are checked for their build number before the file is
  downloaded. If the page build is incompatible, the source is skipped without
  downloading the APK, and resolution continues with the next source.

## [2.1.1] - 2026-11-14

First 2.1.1 hotfix: stop repeated fallback downloads after an incompatible
build.

### Fixed

- A fallback link that resolves to an incompatible APKMirror/Uptodown build is
  now marked rejected. The helper continues with the other sources instead of
  resolving the same wrong link and downloading the same APK again.

## [2.1] - 2026-11-13

First 2.1 release. This rolls up all final changes from the 2.0.1 beta series.

### Added

- **Per-app GitHub sources**: map a package name to a GitHub repository, with an
  optional asset-name filter and a **Try this repo first** switch. Preferred
  mappings run before the Morphe link; fallback mappings stay available in
  **Switch source**. User-added entries are marked **USER** and are included in
  exported configurations.
- **Download screen redesign**: target app icon and name, version/format/ABI
  chips, Source/Size/Connections metrics with icons and the active source logo
  beside the Source value, highlighted package pill, progress ring, source logos
  with **NOW/NEXT** states, and distinct Pause/Switch/Cancel actions.
- **Verification warning card** with a shield icon, explanation, and **Verify
  now** action.
- **Speed/ETA pill** with speed and time-left icons during active downloads.
- **Collapsible source card**: expanded while resolving, compact during an
  active download, auto-expanded on failure, a fallback note, or **Switch
  source**, and tappable to toggle.
- **Tappable source rows** in the source card to switch sources directly.
- **Automatic resume** for single-stream downloads (up to three retries with
  `Range`/`If-Range`) and segmented downloads (segments resume from their
  written offsets).
- **Source switching** during resolution or download, including WebView
  handoffs; the picker pauses an active download and resumes it when dismissed.
- **Retry all sources** on the failure screen, plus **Edit sources** from the
  failure screen.
- **WebView state logging and fail-fast** for main-frame errors, renderer
  crashes, and permanent HTTP errors.
- **YouTube and YouTube Music fallback icons** when those apps are not installed.
- **Complete French translations** for the download flow and remaining UI
  strings.

### Changed

- The main screen no longer lists all sources. A **Sources** button opens the
  Sources section in Settings directly.
- The failure screen now uses the same app card layout as the download screen.
- The final APKPure WebView fallback is labelled **Opening APKPure as a last
  resort** and updates the source list, Source metric, and logo consistently.
- Source descriptions use neutral colours; warning colours are reserved for
  real warnings.
- Source labels are shortened (for example, `Uptodown WebView` becomes
  `Uptodown`) and long version strings drop build qualifiers such as
  `-release-arm64-v8a`.
- The active source and **NOW** are green in the collapsed source summary, and
  the source-card chevron has a circular style.
- Download hand-off to Morphe happens before the public/custom-folder copy; the
  copy continues in the background with the foreground service alive.
- Metadata and download timeouts are shorter, with a tighter stall timeout;
  APKMirror keeps extra room for Cloudflare.
- Dark-theme surfaces are darker and muted text is brighter for better contrast.

### Fixed

- Settings changes to retention, download folder/custom folder, storage
  permission, and the VirusTotal API key now persist instead of being
  overwritten by `helper-settings.txt` on reload.
- GitHub downloads no longer reject an official APK because the installed app is
  signed with a different key. Package/version/build validation still runs;
  Morphe handles the patch signature step.
- APKMirror navigation prefers the exact requested version (or the app page
  listing it) instead of the newest release. A rejected automatic build no
  longer blocks an exact resolver-supplied APKMirror link, and **Retry all
  sources** clears per-request rejection flags.
- The source metric, active-source logo, and source list no longer keep the
  previous source after **Retry all sources**; they update as soon as each new
  source attempt starts.
- The APKPure last-resort WebView marks APKPure as **NOW** even if the earlier
  APKPure API/direct attempt failed, and shows the correct source logo.
- Missing French translations for the final download progress captions, the
  verification hint, and the short **Switch source** label.

## [2.0] - 2026-11-08

First stable release of the 2.0 redesign. Further fixes will be handled in a
2.0.1 beta if needed.

### Added

- **Patch Pass launcher icon**, with adaptive foreground/background/monochrome
  layers and a fixed cyan → purple → magenta palette.
- **Theme-aware in-app logo**: the Main and Settings headers, the Appearance
  preview, and each accent option render Patch Pass in the selected scheme.
- Theme overhaul: AMOLED, light, dark, and system modes; accent presets, custom
  scheme HEX, custom accent HEX, tinted surfaces, and consistent dialog/theming.
- Focused source manager on Main, arbitrary **Stop & switch source** picker,
  multi-connection downloads, detailed download information, and the
  Morphe-style gradient progress ring.
- VirusTotal three-way detection action (**Ask / Always block / Always
  continue**), flagged engine names, report link, and explicit
  **Continue anyway / Delete and cancel** decisions.
- Shizuku fork support via a configurable manager package, with live-binder
  status detection before package checks.
- Update reliability: HTTP/1.1 GitHub traffic, retries, release-feed fallback,
  raw-changelog fallback, and **Open release page**.
- Uptodown WebView improvements: HTTP/1.1 CDN downloads, automatic cookie
  banner rejection, no automatic scroll away from the download screen, and a
  verification hint when the page is still waiting.
- XAPK/APKS validation hardening and fixture tests, including manifest/APK
  cross-checks and package checks for unversioned requests.

### Fixed

- Exact `versionCode` matching when Morphe supplies one, including APKMirror
  and split-archive paths.
- Retry failed sources re-includes the parent Morphe link after a failed
  Uptodown/APKMirror/APKPure attempt.
- Uptodown now keeps **Morphe link** marked as the active source instead of
  advancing the list to APKMirror while the WebView is still working.
- Automatic update checks and downloads no longer depend on a healthy
  `api.github.com` or `github.com` connection.

## [2.0.0-beta.8] - 2026-11-08

Update check recovery when GitHub's API and website are both unavailable.

### Fixed

- Update checks now read the `CHANGELOG.md` served by
  `raw.githubusercontent.com` as their first source. That host is separate from
  both `api.github.com` and `github.com`.
- Beta.7 could still fail on networks where the GitHub API returned 503/504 and
  `github.com` itself could not be resolved or served the Atom feed. Update
  checks now succeed through the raw changelog in that situation.
- Release notes and the APK URL are reconstructed from the changelog when the
  GitHub API is unavailable.
- The HTTP/1.1, retry, release-feed, **Open release page**, and Shizuku fork
  fixes from beta.6/beta.7 remain in place.

## [2.0.0-beta.7] - 2026-11-08

Update network follow-up for GitHub HTTP/2 failures.

### Fixed

- Update checks and downloads now use HTTP/1.1 for GitHub. Mobile networks that
  reset HTTP/2 streams with `REFUSED_STREAM` no longer break **Check for
  updates**.
- Update checks retry up to three times with a short delay before reporting a
  failure, matching the download retry behaviour.
- If `api.github.com` is unavailable, update checks fall back to GitHub's release
  Atom feed, so a working GitHub website is enough to find new versions.
- Update check attempts are now written to the helper log so future failures are
  easier to diagnose.

## [2.0.0-beta.6] - 2026-11-08

Update reliability follow-up.

### Added

- The Shizuku manager package is now configurable under Settings → Updates for
  forks that use a different package name (for example Shizuku+). Forks that
  keep the original package, such as Shizuku Next, need no change. A live binder
  is trusted first, so a running fork with permission granted is recognised.

### Fixed

- Shizuku status now trusts a live Shizuku binder before checking the manager
  package name, so a renamed fork is recognised even though its package differs.
- Update downloads now retry GitHub asset requests up to three times. A 504 from
  GitHub's release CDN no longer leaves the update stuck at "Installing with
  Shizuku".
- The "found update" message now says it is downloading the APK for Shizuku,
  rather than claiming installation has already started.
- Failed update downloads now offer **Open release page** so the APK can be
  downloaded manually.
- The Shizuku installer now passes `--user 0`, merges stderr into the result,
  and logs the `pm install` output for diagnosis.

## [2.0.0-beta.5] - 2026-11-08

Test beta completing the remaining follow-up work from beta.4.

### Added

- **Focused source manager on Main.** Manage now opens a dialog over the Main
  screen with toggles, reordering arrows, and Test all sources. It no longer
  opens the full Settings screen.
- **Stop & switch source** now opens a source picker. Pick any enabled source
  and the current attempt is cancelled and restarted from that source.
- **VirusTotal detections** now has three modes: **Ask me**, **Always block**,
  and **Always continue**. The default is Ask.
- Detection results now include the names of flagged VirusTotal engines, with
  the report link still available.
- The progress ring now uses a gradient sweep and a rotating comet-style
  indeterminate arc, closer to the Morphe updater.

### Changed

- Existing `virustotal_block_detections` settings migrate to the new three-way
  setting.
- Settings backup includes `virustotal_detection_action` while keeping the old
  boolean for compatibility.

## [2.0.0-beta.4] - 2026-11-08

Follow-up beta focused on safer downloads, source recovery, and theme polish.

### Added

- **Continue anyway / Delete and cancel** choices after a VirusTotal detection,
  quota abort, or pending analysis. The fixed five-second wait is gone for clean
  and unscanned results.
- A **View on VirusTotal** link and a safer cancel confirmation when a validated
  file already exists. Back during the result stage no longer deletes the file.
- **Delete all downloaded APKs** on Main, with a confirmation dialog. Settings
  backups are preserved.
- **Expand all / Collapse all** in Settings and a focused Sources view when
  opening **Manage** from Main.
- **Stop & switch source** while downloading. It aborts the current attempt and
  moves to the next enabled source.
- Download details under the progress ring: package, version/build, format, ABI,
  size, and whether the transfer used a single stream or multiple connections.

### Changed

- Theme surface tinting now respects the accent's saturation. **Mono** stays
  neutral grey while **Ice** keeps its blue surfaces.
- Uptodown CDN downloads use HTTP/1.1, avoiding HTTP/2 header stalls. DoH checks
  fall back to Google DNS when the AdGuard certificate chain is rejected.
- Retrying failed sources now re-includes the Morphe fallback when an Uptodown,
  APKMirror, or APKPure sub-source failed.
- The custom-scheme HEX field no longer leaves extra scroll space after the
  keyboard is dismissed.
- XAPK manifest/APK mismatches now name the field and both values.

### Fixed

- Back during the VirusTotal result message no longer cancels and deletes a
  finished download.
- Custom scheme scrolling no longer leaves the Settings page out of view.
- Failed Uptodown web downloads no longer retry with “Sources tried: None”.

## [2.0.0-beta.3] - 2026-11-07

Follow-up UI beta with transparent logos, richer themes, and a custom colour
scheme.

### Added

- **Custom colour scheme** in Appearance. Tap the colour-wheel row and the
  Accent card expands downward with a HEX field and Save button. One base HEX
  generates tinted backgrounds, cards, borders, controls, and an accent
  gradient. A valid HEX is required. Requested by @IkoMosiEntertainmentHub in
  [#12](https://github.com/GeneralZyonix/morphe-download-helper/issues/12).
- **Tint backgrounds from accent** in Appearance, on by default. Turn it off to
  keep the neutral blue-black or light surfaces. The custom scheme always keeps
  its tint.
- The Custom scheme swatch is now a **colour wheel**, placed below Material You,
  so it is visually distinct from the solid accent presets.
- **Transparent source logos**, including cleaner APKPure and official F-Droid
  artwork, plus a chain-link icon for the Morphe link source.

### Changed

- The separate **Custom accent HEX** card was merged into the Custom scheme
  editor. Existing custom-accent HEX values carry over.
- Every accent preset now tints backgrounds, cards, borders, and controls, not
  just buttons. Light mode uses stronger tints so schemes read clearly instead
  of washing out to white.
- Card borders are accent-tinted and more visible in dark, light, and AMOLED
  modes. AMOLED keeps true-black backgrounds.
- The **Open Morphe** button now has the external-link box-and-arrow icon.
- The **Manage** button in Download sources is a distinct outlined pill with a
  chevron.

### Fixed

- Custom scheme no longer silently uses a default indigo when no HEX has been
  saved.

## [2.0.0-beta.2] - 2026-11-07

Second UI beta, with validation fixes and backup improvements.

### Added

- Import/export now includes the **download folder** and **retention** setting.
  Custom folder access may need to be re-approved after importing on a new
  device. Requested by @IkoMosiEntertainmentHub in
  [#12](https://github.com/GeneralZyonix/morphe-download-helper/issues/12).
- **Real source logos** in the source lists, shown in the rounded tile style.
  Concept feedback from @thegodfather-hub and @IkoMosiEntertainmentHub in
  [#12](https://github.com/GeneralZyonix/morphe-download-helper/issues/12).
- One **Test all sources** button at the bottom of the Sources card. Individual
  Test buttons were removed so the list stays compact. Each result is still
  saved and shown under its source.
- Rounded, theme-aware dialogs and tinted icon tiles for Settings sections.
  Reported as inconsistent by @IkoMosiEntertainmentHub in
  [#12](https://github.com/GeneralZyonix/morphe-download-helper/issues/12).
- Optional **Faster multi-connection downloads** in Storage. It is off by
  default and falls back to the normal single stream automatically. Requested
  by @thegodfather-hub in
  [#20](https://github.com/GeneralZyonix/morphe-download-helper/issues/20).

### Changed

- The separate **Source order** section is gone. Sources and source order are
  now one list: drag a row by its handle to change the priority. Enabled
  sources stay at the top; disabled sources move to the bottom. Requested by
  @IkoMosiEntertainmentHub in
  [#11](https://github.com/GeneralZyonix/morphe-download-helper/issues/11) and
  [#12](https://github.com/GeneralZyonix/morphe-download-helper/issues/12).
- Main now shows **all enabled sources** instead of stopping after four and
  saying "more sources enabled". This also fixes the missing-source report from
  @IkoMosiEntertainmentHub in
  [#11](https://github.com/GeneralZyonix/morphe-download-helper/issues/11).
- The **Uninstall Helper** button was removed from Main. Suggested by
  @IkoMosiEntertainmentHub in
  [#12](https://github.com/GeneralZyonix/morphe-download-helper/issues/12).
- Multi-connection downloads stay opt-in because testing on a fast Wi-Fi
  connection showed no speed gain over the normal OkHttp stream, and it can be
  slower on some servers.

### Fixed

- XAPK/APKS validation no longer trusts `manifest.json` before reading the
  APKs. Package checks also run for unversioned requests, readable APKs
  override the manifest, and mismatches are rejected. Reported by
  @thegodfather-hub in
  [#21](https://github.com/GeneralZyonix/morphe-download-helper/issues/21).
- Added 10 fixture tests for the split-archive validator.
- Settings and Appearance no longer jump to the top after a theme change.
  Originally reported by @rowi123 in
  [#5](https://github.com/GeneralZyonix/morphe-download-helper/issues/5).

## [2.0.0-beta.1] - 2026-11-07

First public beta of the redesigned interface.

### Added

- New **Appearance** screen with **Dark**, **AMOLED**, **Light**, and
  **Follow system** modes.
- Accent presets: Original, Aurora, Mint, Forest, Gold, Sunset, Rose, Berry,
  Ice, Ocean, and Mono.
- **Material You** accent on Android 12+, using the device wallpaper colours.
- Custom HEX accent with automatic light or dark button text for contrast.
- Live preview and one-tap reset on the Appearance screen.
- Collapsible Settings sections with icons: General, Updates, Download pages,
  Sources, Storage, Security, and Background.
- Redesigned Main screen with a hero action card, compact source list, and a
  direct **Edit order** link.
- Redesigned Download screen with a circular progress ring, live source steps,
  and a clearer failure screen with retry, edit sources, and copy details.
- French translations for the new UI.

### Changed

- **Follow system** is now the default theme. Reset returns to System + Aurora.
- Source order and other settings save immediately; the Done button only closes
  Settings.
- Switches use a vivid checked state and a dimmed unchecked state.
- Settings and Appearance keep their scroll position when the theme changes.
- Dialogs, system bars, switches, progress indicators, and WebView chrome follow
  the selected theme.
- The Download screen hands the APK back to Morphe immediately on success.

### Fixed

- Settings and Appearance jumping to the top after a theme change.
- The Reset appearance card only reacting when its title text was tapped.
- Update action buttons becoming unreadable with light accent colours.

### Notes

- This is a pre-release for testing. Stable remains `v1.6.15`.
- Includes the opt-in **Live AdGuard checks** and the 512 KB log cap from
  `v1.6.16-beta.1`.

## [1.6.16-beta.1] - 2026-11-07

### Added

- Optional **Live AdGuard checks** under **Settings → Download pages**. When the
  bundled list does not know a host, the helper asks AdGuard DNS-over-HTTPS
  whether it is blocked and caches the answer. It is off by default, uses a
  short timeout, fails open, and falls back to the bundled list if AdGuard is
  unavailable. It sends the checked hostnames to AdGuard. Requested in
  [#18](https://github.com/GeneralZyonix/morphe-download-helper/issues/18).
- The helper log is capped at 512 KB and keeps its most recent 128 KB, so a
  long-running install cannot produce an unbounded log file.

## [1.6.15] - 2026-11-07

### Fixed

- Exact build-number validation: when Morphe supplies `VERSION_CODES`, the
  downloaded APK must match one of those `versionCode` values and the requested
  version name.
- APKMirror WebView fallback now selects the exact requested build and falls
  back to the remaining enabled sources if a wrong build is returned.
- Uptodown builds rejected for a wrong build number or a newer `minSdkVersion`
  now fall back to the remaining enabled sources.
- APKMirror prefers the requested CPU ABI and no longer treats every `nodpi`
  row as a universal APK.
- Update checks follow the installed channel: stable builds see only stable
  releases, while pre-release builds can see newer pre-releases.

### Added

- Optional ad and tracker blocking for the in-app download pages.
- Complete French translations for the current UI.

## [1.6.15-beta.5] - 2026-11-07

### Fixed

- APKMirror's WebView fallback now reads the build numbers shown on its version
  page and selects the row matching Morphe's requested build. This covers the
  case where the normal APKMirror request is blocked by Cloudflare and the
  helper has to navigate the page in a WebView.
- If APKMirror still hands over a wrong build, the helper now rejects it and
  retries the remaining enabled sources in the configured order, instead of
  stopping with a failure.
- Reported and confirmed for HushGram in
  [#19](https://github.com/GeneralZyonix/morphe-download-helper/issues/19).

## [1.6.15-beta.4] - 2026-11-07

### Fixed

- Morphe's version codes are now treated as exact build numbers. When a
  request supplies one or more codes, the helper only accepts an APK whose
  `versionCode` matches one of them, and requires the version name to match as
  well. This prevents a same-named build with a different build number from
  being handed to Morphe. Reported in
  [#19](https://github.com/GeneralZyonix/morphe-download-helper/issues/19).
- A Uptodown build rejected for a wrong build number now falls back to the
  remaining sources, just like a build rejected for its minimum Android
  version.
- APKMirror reads the build number from each variant row and prefers the exact
  requested build. If none matches, it stops before downloading a wrong build.
- APKPure, Aptoide, Appteka, and F-Droid source selection also prioritise exact
  build numbers when Morphe supplies them.

## [1.6.15-beta.3] - 2026-11-06

### Fixed

- APKMirror now prefers the requested CPU ABI for plain APK downloads. A
  multi-ABI version page could previously select the first plain APK (for
  example `armeabi-v7a` for an `arm64-v8a` request), download the whole file,
  and only then fail version validation.
- The universal-APK detection no longer treats every `nodpi` row as universal;
  only an explicitly labelled universal build is preferred.

## [1.6.15-beta.2] - 2026-11-06

### Fixed

- Update checks now follow the installed channel. Stable installs still see
  only stable releases; a pre-release install is compared with newer
  pre-releases instead of being told the older stable release is the latest.
  The up-to-date message now shows the installed version.
- Added the complete French translations from
  [#17](https://github.com/GeneralZyonix/morphe-download-helper/pull/17).

## [1.6.15-beta.1] - 2026-11-06

### Added

- Optional ad and tracker blocking for the in-app source pages. A small bundled
  host list stops known ad/tracker requests in the Uptodown, APKMirror, and
  APKPure WebViews, and the overlay hider now runs on all of them. Cloudflare
  Turnstile, reCAPTCHA/hCaptcha, and the download/CDN hosts are allowlisted.
  The setting is under **Settings → Download pages**, enabled by default, and
  can be turned off if a verification page ever misbehaves. This is a content
  filter, not a DNS/VPN: it needs no extra permissions or notification and adds
  no network round trip. Requested in
  [#18](https://github.com/GeneralZyonix/morphe-download-helper/issues/18).

## [1.6.14-beta.2] - 2026-11-06

### Fixed

- Uptodown builds whose `minSdkVersion` is newer than the device are now rejected
  during validation, and the helper automatically retries the remaining sources.
  Android 12's package parser cannot read the base APK of such a bundle, which made
  Morphe show **The selected file is not a valid APK** even though the helper could
  read its manifest. Uptodown's Gboard APKS requires SDK 32; APKPure's build for the
  same version requires SDK 26 and is now used instead. Reported in
  [#15](https://github.com/GeneralZyonix/morphe-download-helper/issues/15).

## [1.6.14-beta.1] - 2026-11-06

### Fixed

- Uptodown **APKS/XAPK** downloads now read the split APKs' binary
  `AndroidManifest.xml` directly when Android's package parser cannot read the base
  split. This fixes Gboard's 44.33 MB package being rejected on Android 12, including
  the split-set format used by Uptodown. Reported in
  [#15](https://github.com/GeneralZyonix/morphe-download-helper/issues/15).

### Changed

- The launcher setting is now **Show app icon**. The launcher alias starts disabled so
  Android does not leave a synthetic icon behind, and the helper can still be opened
  from **Android Settings → Apps → Morphe Download Helper → Open** when the icon is
  hidden. The saved state is restored after updates and reboots. Reported in
  [#14](https://github.com/GeneralZyonix/morphe-download-helper/issues/14).
- Turning off the VirusTotal master switch now hides the API-key, block, upload, quota,
  and help rows, leaving a compact Security card.

## [1.6.13] - 2026-11-06

### Fixed

- Uptodown XAPK downloads now fall back to `manifest.json` for package and version
  validation when the embedded split base APK cannot be parsed by the device. This
  covers Gboard's 44.33 MB XAPK on Android 12. Reported in
  [#13](https://github.com/GeneralZyonix/morphe-download-helper/issues/13).

## [1.6.12] - 2026-11-06

### Fixed

- GitHub release versions written with a leading `v` (for example `v1.0.14`) are now
  treated as the same version as the APK manifest's `1.0.14`.
- When a GitHub APK is rejected because its version or signing certificate does not match
  the installed app, the helper now shows that reason instead of opening the APKPure
  WebView as a last resort.

## [1.6.11] - 2026-11-06

### Added

- **After hand-off** cleanup option under **Settings → Keep downloads**. It skips the
  public Downloads copy, keeps the temporary cache file for a short grace period, and
  removes it on a later launch. Requested by
  [@thegodfather-hub](https://github.com/thegodfather-hub) in
  [#10](https://github.com/GeneralZyonix/morphe-download-helper/issues/10).
- More detailed download diagnostics: device, Android version, ABIs, free storage,
  network type and link speed, final URL, HTTP protocol, CDN headers, TLS details, and
  DNS/connect/TLS/header/body timings. This is intended to isolate the slow-download
  reports in [#7](https://github.com/GeneralZyonix/morphe-download-helper/issues/7).

### Changed

- The default source order is now **Morphe link → APKMirror → APKPure → F-Droid →
  Aptoide → Appteka → GitHub releases**. The APKPure fast path now runs in its configured
  position instead of before the Morphe resolver.
- The APKMirror WebView now hides the fixed **APKMirror Premium** banner. Requested by
  [@thegodfather-hub](https://github.com/thegodfather-hub) in
  [#9](https://github.com/GeneralZyonix/morphe-download-helper/issues/9).

### Fixed

- The **Download sources** list on the main screen and the download screen now use the
  same saved order as the resolver, so they cannot drift from **Settings → Source order**.
  Existing custom orders are preserved, and the old auto-generated APKPure-first order is
  migrated to the new default. Reported by
  [@IkoMosiEntertainmentHub](https://github.com/IkoMosiEntertainmentHub) in
  [#11](https://github.com/GeneralZyonix/morphe-download-helper/issues/11).
- Retention cleanup now also removes expired `Downloads/Morphe Helper` and custom-folder
  copies, not only the internal cache.
- The public settings file is found under its actual `.txt`/`.conf.txt` names, and the
  helper no longer creates a new `helper-settings ... (1).txt` duplicate.
- Restoring the hidden launcher icon with `show_launcher_icon=true` now works with the
  existing `helper-settings.conf.txt` file. Public settings are no longer overwritten or
  deleted when the helper cannot read or update them, and the log records the file found
  and the launcher component state.
- The settings file is preserved by cleanup and **Delete all downloaded APKs**.

## [1.6.10] - 2026-11-06

### Added

- Optional **Hide launcher icon** setting under **Settings → Launcher icon**. It removes
  the app from the launcher without disabling the helper. The setting and confirmation
  warn that Settings and the changelog cannot be reopened afterwards; restoring requires
  uninstalling and reinstalling the APK, or using ADB. Requested by
  [@thegodfather-hub](https://github.com/thegodfather-hub) in
  [#8](https://github.com/GeneralZyonix/morphe-download-helper/issues/8).

## [1.6.9] - 2026-11-06

### Fixed

- The **In-app update popup** setting is now hidden and inactive when **Automatic via
  Shizuku** update mode is selected. Switching back to notification mode restores the
  setting with its saved value.

## [1.6.8] - 2026-11-06

### Added

- Opt-in **In-app update popup** under **Settings → Updates**. When enabled, the helper
  shows a dialog on app launch when an update is available, with **Update**, **Later**,
  and **Skip this version** actions.
- The popup respects the update-check master switch, snooze and skipped-version state,
  and Shizuku automatic-update mode.

## [1.6.7] - 2026-11-06

### Fixed

- Disabling **GitHub releases** now only blocks the automatic GitHub search and remembered
  repositories. GitHub links supplied by Morphe's resolver remain available as part of the
  Morphe fallback source.
- Resolver-supplied GitHub downloads still receive the package, version, and installed-app
  signature checks.

## [1.6.6] - 2026-11-06

### Added

- **GitHub releases** is now a normal source in Settings: it has its own toggle and can
  be reordered alongside the other sources.

### Fixed

- GitHub downloads now verify the package name, version, and signing certificate against
  the installed app when that app is available.
- Disabling **GitHub releases** now blocks remembered repositories, automatic GitHub
  searches, and GitHub links supplied by Morphe's resolver.

## [1.6.5] - 2026-11-05

### Fixed

- VirusTotal uploads no longer abort after a few seconds while the analysis is still
  queued. The helper now waits up to 5 minutes and checks both the analysis and the
  existing file report before continuing.
- Re-uploading a file that VirusTotal is still processing no longer fails with HTTP 409;
  the helper waits for the existing report instead.

### Changed

- The VirusTotal scanning screen now explains that analysis can take several minutes,
  shows a live elapsed-time counter, and offers a visible **Skip scan** button.
- VirusTotal polling now updates once per second and stays within the public
  four-requests-per-minute API limit.

## [1.6.4] - 2026-11-05

### Fixed

- APKMirror downloads no longer stall in the WebView when the Morphe resolver fallback
  is disabled. The WebView now follows search results, release pages, and variant pages
  automatically before pressing the download button.
- APKMirror scroll links such as **Scroll to available downloads** and **Download** are
  no longer mistaken for the final download button.

## [1.6.3] - 2026-11-05

### Fixed

- APKMirror search and app pages that return an HTTP 403 now open in the in-app WebView
  instead of failing immediately, allowing the Cloudflare check to be completed.
- Improved the changelog page: its loading bar now stops after loading, and a version
  selector can show notes for recent releases.

## [1.6.2] - 2026-11-05

### Fixed

- Settings no longer jump back to the top after saving the VirusTotal API key or changing
  another setting that recreates the screen. The current scroll position is saved and
  restored.

## [1.6.1] - 2026-11-05

### Fixed

- Clarified that **VirusTotal checks** is the master switch. Its subtitle and help text now
  explicitly say that turning it off disables all VirusTotal lookups, uploads, quota
  handling, and blocking.
- The language selector now discovers supported languages from `locales_config.xml`, so a
  newly merged translation appears automatically under **Settings → App language**.
- Updated the translation documentation and current language list.

## [1.6] - 2026-11-05

### Added

- Complete French translation and Android string-resource extraction, contributed by
  [@foXaCe](https://github.com/foXaCe) in
  [PR #4](https://github.com/GeneralZyonix/morphe-download-helper/pull/4).
- In-app **App language** selector in Settings for English, French, or the system default
  on Android 13+.
- Translation guide at [TRANSLATING.md](TRANSLATING.md), linked from the README, with the
  English source strings, placeholder rules, and pull-request instructions.
- Optional **VirusTotal hash check** in Settings. When enabled, the helper calculates the
  downloaded file's SHA-256 hash and looks it up through the VirusTotal API before handing
  the APK to Morphe.
- A user-supplied VirusTotal API key setting. By default only the SHA-256 hash is sent,
  and the key stays on the device.
- **Upload unknown files** setting, off by default. If VirusTotal has no report for the
  hash, the APK can be uploaded for analysis. This shares the file with VirusTotal and
  security vendors and is limited to files up to 650 MB.
- **Always upload to VirusTotal** setting, off by default. It skips the hash lookup and
  uploads every downloaded APK, making every download flow longer. VirusTotal documents
  new-file uploads as not consuming API lookup quota, though uploads still share the APK
  and may be rate-limited.
- **Upload if quota exceeded** setting, off by default. When a hash lookup hits the API
  quota, the helper can try the upload path instead of aborting or continuing unscanned.
- VirusTotal uploads now show a percentage while sending, followed by an analysis-waiting
  status, so large uploads no longer look stuck.
- Pressing Back during a VirusTotal upload now skips the scan and continues the handoff to
  Morphe instead of cancelling the entire download.
- VirusTotal results now remain on screen for five seconds before the handoff continues.
  A still-pending analysis aborts the handoff rather than passing on an unscanned file.
- **Block detected files** toggle. When enabled, files with VirusTotal detections are
  deleted instead of being returned. Unknown hashes, missing keys, and lookup errors fail
  open and allow the download.
- VirusTotal public API quota guidance in Settings: about 4 requests/minute and 500/day,
  with 32 MB direct uploads or 650 MB through VirusTotal's upload URL. If the API reports a
  quota limit or denied key, the message is shown to the user.
- **Quota exceeded** setting: choose **Continue unscanned** (default) or abort the handoff
  to Morphe when VirusTotal reports that the API quota has been exceeded.

### Contributors

Huge thanks to [@foXaCe](https://github.com/foXaCe) for the excellent localization work in
[PR #4](https://github.com/GeneralZyonix/morphe-download-helper/pull/4): extracting the UI
strings, adding the French translation, and making the diagnostics, source names, Shizuku
states, and error messages translatable. This release would not have its language support
without that contribution.

## [1.5.2] - 2026-11-04

### Fixed

- When Morphe's resolver points to a GitHub release, that release is now treated as the
  patch source's intended source and used immediately. This fixes patch sources such as
  kveld9's Brave patches, which require the GitHub standalone APK even when APKPure has the
  same version as an XAPK.
- APKPure's same-version XAPK is skipped for plain-APK requests when GitHub is the intended
  source, preventing a successful download that would later fail patching.
- Aptoide and other generic sources are bypassed when the resolver explicitly selects a
  GitHub release for the patch source.

### Changed

- GitHub is still the automatic final fallback for normal requests. The resolver pointing
  at GitHub is the signal that GitHub should be used first for that request.
- Updated the README and Reddit release notes to explain the distinction.

## [1.5.1] - 2026-11-04

### Fixed

- Installed-app version codes are now reused only when the installed version name matches
  Morphe's requested version. This prevents downloading an older build such as Brave 1.92.140
  when the patch requests 1.98.62.
- Split archives are validated against the requested package and version. A wrong XAPK can
  no longer reach Morphe just because split-archive validation was previously skipped.
- APKPure no longer retries its alternate APK/XAPK endpoint after a version mismatch, which
  removes the duplicate large downloads users saw.
- GitHub release assets now prefer the requested ABI, so Brave downloads
  `BraveMonoarm64.apk` instead of a universal build.

### Changed

- GitHub releases are now an automatic last resort. After the normal APK sources fail, the
  helper uses the remembered repository or searches GitHub automatically.
- The manual **Search GitHub releases** and **This app is on GitHub** buttons have been
  removed because GitHub is automatic now.
- GitHub repositories detected from Morphe's resolver are remembered automatically. The
  helper stores the repository, not a fixed APK, and fetches the matching release each time.
- The changelog and README now describe the automatic GitHub behavior.

## [1.5] - 2026-11-03

### Added

- Built-in update checker for new GitHub releases, checked on launch at most every six hours.
- **Updates** settings card with a check toggle, manual check, update mode, Shizuku status,
  and a changelog button.
- **Notify me when available** mode: a single notification opens an update screen with the
  version, release notes, and installation choices.
- **Automatically update via Shizuku** mode: the helper checks, downloads, and installs a
  new release silently when Shizuku is installed, running, and approved.
- Completion notification after a successful automatic self-update: “Morphe Download Helper
  was updated to version X.” Android may close the helper while replacing its own APK, so a
  delayed check confirms the installed version before posting this.
- Update choices in the update screen: **Install normally**, **Install via Shizuku** (when
  Shizuku is ready), **Remind me later** (24 hours), and **Skip this version**.
- Battery optimization checker in Settings, with a green **Unrestricted ✓** state and a
  request-exemption action when Android may delay background checks or notifications.
- Download folder choices: **Downloads/Morphe Helper** by default on Android 10+, internal
  app cache, app external storage, or a custom folder chosen with Android’s folder picker.
- Update APKs are staged in `Download/Morphe Helper/updates` and cleaned up after install.
- **GitHub release downloads**: an optional **Search GitHub releases** fallback for apps
  distributed through GitHub instead of regular APK sites. Successful repositories are
  remembered and can be managed from Settings.

### GitHub downloads

- When the normal sources fail, the failure screen offers **Search GitHub releases**.
- The helper searches GitHub repositories by app name or package, then checks release tags
  for the requested version.
- It accepts APK, APKM, APKS, XAPK, and other APK-family release assets, preferring the
  format Morphe requested.
- The downloaded file is still checked against the requested package and version before it
  is handed back to Morphe.
- A successful repository is remembered in **Settings → GitHub apps** and is tried first on
  the next request for that package. It can be removed with the **X** button if the app
  becomes available on a regular source.
- A **This app is on GitHub** shortcut is also available in the fallback WebView area.

### Update choices explained

- **Notify me when available** — the helper posts one notification. Tapping it opens the
  update screen, where you can read the changelog and choose normally, via Shizuku, remind
  later, or skip this version. This is the default and works without Shizuku.
- **Automatically update via Shizuku** — the helper installs new releases silently after
  Shizuku permission is granted. If Shizuku is unavailable, the helper falls back to the
  notify flow so an update is never silently missed.
- **Install normally** — opens Android’s package installer. This is the safest choice if
  you do not use Shizuku or want to confirm the install manually.
- **Install via Shizuku** — installs without the normal package-installer prompts, but only
  appears when Shizuku is ready.
- **Remind me later** — hides the update for 24 hours, then checks again.
- **Skip this version** — suppresses notifications for that release until a newer one appears.
- Turning off **Check for updates** disables both notification and automatic update checks.

### Changed

- Update notifications are now a single tap target instead of three small action buttons.
- The default download folder is `Downloads/Morphe Helper` on Android 10 and newer; older
  devices keep the internal default until public storage permission is granted.
- The update screen uses navigation-bar insets, so its buttons never sit inside the gesture
  or three-button navigation bar.

### Fixed

- Shizuku updates now copy the staged APK to a location readable by Android’s package
  manager, fixing installs that previously failed with exit code 255.
- Update installation works with the new public Downloads staging area and cleans up staged
  files on the next helper launch if the process was closed during an update.

### Notes

- Automatic updates require the Shizuku app, Shizuku running, and helper permission. No root
  is required.
- The update checker uses GitHub’s latest-release API and requires a release asset ending in
  `.apk`. The universal APK is preferred when present.
- Battery optimization exemptions are requested through Android’s standard system dialog;
  they can be revoked at any time in Android settings.

## [1.4] - 2026-11-02

### Added

- **Appteka** source for SnapTube, clearly marked with a hazard warning.
- SnapTube-only Appteka scope by default, with an opt-in to use Appteka as an extra source
  for all apps.
- Settings for download folder, retention cleanup, and deleting downloaded APKs.
- Source order controls with move up/down and reset to default.

### Changed

- APKM/APKS requests use APKMirror first, with an APKPure XAPK fallback.
- Settings now combines storage, source order, source toggles, and the Appteka warning.

### Fixed

- Uptodown pages that provide a plain APK now save it with the correct `.apk` extension
  instead of the requested split-archive extension.
- Appteka downloads resolve the exact SnapTube version and version code.

### Notes

- Appteka hosts modded APKs. It is limited to SnapTube by default, and using it for other
  apps is not recommended because those builds may contain altered code.

## [1.3] - 2026-11-01

### Added

- Morphe resolver result cache for three hours, plus a four-second resolver timeout.
- Clearer APKMirror progress states: page, download key, and starting download.

### Changed

- APKPure is tried first when Morphe supplies a numeric `versionCode`.
- If Morphe supplies no `versionCode`, the Morphe resolver is followed first.
- APKPure WebView is now the last resort, so a broken page cannot block APKMirror or the resolver.
- Source list order and Source settings now show APKPure → Morphe link → APKMirror → fallbacks.
- README clarifies the Morphe resolver link versus the patch-bundle fallback URL.
- Settings and Visual guide use navigation-bar insets, so bottom buttons clear both gesture and 3-button navigation.

### Notes

- Apps with a versionCode should start faster through APKPure.
- Requests without a versionCode may still take longer because the helper follows Morphe’s resolver page first, by design.
## [1.2] - 2026-11-01

### Added

- Installed-app `versionCode` fallback for requests that omit `VERSION_CODES`.
- APKPure mobile API resolution, with a direct-asset fast path before the WebView fallback.
- Pause and Resume controls for active downloads.
- Source labels above the progress bar, plus download speed, ETA, and resumable partial downloads.
- Foreground download notification so long downloads are less likely to be killed.
- Per-source **Test** buttons and last-known source health in Source settings.
- Granular status updates: installed version, Morphe resolver, source lookup, and download start.
- **About** section with the GeneralZyonix logo and links to GitHub, Releases, and Reddit.
- In-app **Visual guide** with the setup screenshots.
- Adaptive content width for tablets.
- `IDEAS.md` backlog for deferred features.

### Changed

- Moved Uptodown/APKPure browser-fallback warnings from the main screen into Source settings.
- APKPure WebView fallback no longer loops on repeated page loads or ad overlays.
- APKMirror retries only transient rate-limit/server errors, with backoff.
- APKPure direct download is attempted first when a numeric versionCode is available.

### Notes

- Resolution can take a little longer for some apps now. The helper performs extra checks
  (installed versionCode, Morphe resolver, APKPure API, source health, retries, and
  fallbacks) before downloading. This is intentional: it makes the flow more robust and
  less likely to break when a source changes or omits metadata.

## [1.1] - 2026-10-30

### Added

- Morphe resolver API support, so the helper follows the same download page Morphe's own
  dialog uses.
- Uptodown support through an inline WebView verification page, including an automatic
  refresh if the download button stays stuck.
- APKPure WebView fallback when a direct APKPure request cannot be resolved.
- XAPK/APKS awareness: split archives are accepted when Morphe sends
  `ALLOW_SPLIT_ARCHIVE=true`.
- F-Droid and Aptoide as additional download sources.
- Source settings screen for enabling or disabling individual download sources.

### Changed

- APKPure now uses the numeric `versionCode` supplied by Morphe. This fixes the previous
  `HTTP 403` responses and downloads the exact requested build.
- Replaced the launcher icon with the **Orbit Download** mark: cyan -> blue -> purple ->
  magenta ring, download arrow, and a small M orb in the GeneralZyonix palette.

## [1.0] - 2026-10-30

### Added

- First public release of **Morphe Download Helper**.
- Implements Morphe's `app.morphe.manager.action.DOWNLOAD_ORIGINAL_APK` helper contract.
- Tries the patch bundle's fallback link first, then APKMirror, then APKPure.
- Returns a `content://` URI with read permission so Morphe can validate the APK.
- Dark modern UI with an indigo "M + download arrow" logo and launcher icon.
- Download sources card showing the resolution order.
- Clear warnings that Uptodown is unsupported and that automatic resolution is best-effort.
- Local diagnostic log with **Share log** and **Clear log** actions.
- Illustrated setup guide for enabling and trusting the helper in Morphe.
- Universal APK for Android 6.0+ (arm64-v8a, armeabi-v7a, x86, x86_64).



